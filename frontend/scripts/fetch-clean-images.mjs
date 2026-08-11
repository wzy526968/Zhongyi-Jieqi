// 重新下载带文字的食谱图：候选图下载后经 Vision 检测，无文字才采用
// 输入：/tmp/recipes-work/replace-list.json（[{id,...},...]）
// 依赖：/tmp/recipes-work/detect-text-acc（swift Vision 检测器）
// 用法：node frontend/scripts/fetch-clean-images.mjs
import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'
import { execFileSync } from 'node:child_process'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const OUT_DIR = path.join(__dirname, '..', 'public', 'recipes')
const MANIFEST_PATH = path.join(OUT_DIR, 'manifest.json')
const DETECT = '/tmp/recipes-work/detect-text-acc'
const THRESHOLD = 0.0005 // 文字面积占比 < 0.05% 视为干净

const UA = 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120 Safari/537.36'
const DELAY = 500

const manifest = JSON.parse(fs.readFileSync(MANIFEST_PATH, 'utf8'))
const byId = Object.fromEntries(manifest.map(x => [x.recipeId, x]))
const ids = process.argv[2]
  ? process.argv[2].split(',').map(Number)
  : JSON.parse(fs.readFileSync('/tmp/recipes-work/replace-list.json', 'utf8')).map(x => x.id)

const sleep = ms => new Promise(r => setTimeout(r, ms))

async function search(q, pn = 0) {
  const url = new URL('https://image.baidu.com/search/acjson')
  url.search = new URLSearchParams({
    tn: 'resultjson_com', word: q, pn: String(pn), rn: '30', ie: 'utf-8'
  })
  const res = await fetch(url, { headers: { 'User-Agent': UA, 'Referer': 'https://image.baidu.com/' } })
  if (!res.ok) throw new Error(`HTTP ${res.status}`)
  const j = await res.json()
  return (j.data || []).filter(Boolean)
}

function detect(file) {
  try {
    const out = execFileSync(DETECT, [file], { encoding: 'utf8' }).split('\n')[0]
    const parts = out.split('|')
    if (parts[1] === 'ERR') return null
    return +parts[2]
  } catch { return null }
}

// 下载到临时文件并压到 800px，返回 jpg 临时路径
async function downloadToTmp(url) {
  const res = await fetch(url, { headers: { 'User-Agent': UA, 'Referer': 'https://image.baidu.com/' } })
  if (!res.ok) throw new Error(`HTTP ${res.status}`)
  const raw = path.join(OUT_DIR, '.cand-raw')
  const jpg = path.join(OUT_DIR, '.cand.jpg')
  fs.writeFileSync(raw, Buffer.from(await res.arrayBuffer()))
  try {
    execFileSync('sips', ['-Z', '800', '-s', 'format', 'jpeg', raw, '--out', jpg], { stdio: 'ignore' })
  } finally {
    fs.unlinkSync(raw)
  }
  return jpg
}

function candidates(name) {
  const clean = s => s.replace(/（[^）]*）.*$/, '').trim()
  const dish = clean(name).replace(/^[^·]+·/, '')
  return [...new Set([dish, `${dish} 高清`, `${dish} 成品`, `${dish} 菜`])].slice(0, 4)
}

let replaced = 0, kept = 0
for (const id of ids) {
  const entry = byId[id]
  const dest = path.join(OUT_DIR, `${id}.jpg`)
  const origRatio = detect(dest) ?? 1
  if (entry.origRatio === undefined) entry.origRatio = origRatio

  let accepted = null   // {url, q, page, tmp}
  let best = { ratio: Infinity, url: null, q: null, page: '' }
  let tried = 0

  outer:
  for (const q of candidates(entry.name)) {
    for (const pn of [0, 30]) {
      let items
      try { items = await search(q, pn) } catch (e) { continue }
      for (const it of items) {
        const u = it.middleURL || it.thumbURL || it.objURL
        if (!u) continue
        tried++
        let tmp
        try { tmp = await downloadToTmp(u) } catch { continue }
        const ratio = detect(tmp)
        if (ratio === null) { fs.unlinkSync(tmp); continue }
        if (ratio < best.ratio) best = { ratio, url: u, q, page: it.fromPageTitle || '', tmp }
        if (ratio < THRESHOLD) { accepted = { url: u, q, page: it.fromPageTitle || '', tmp }; break outer }
      }
      await sleep(DELAY)
    }
  }

  const chosen = accepted || (best.ratio < entry.origRatio ? best : null)
  if (chosen) {
    fs.copyFileSync(chosen.tmp, dest)
    entry.searchQuery = chosen.q
    entry.sourceUrl = chosen.url
    entry.pageTitle = (chosen.page || '').slice(0, 60)
    entry.textFree = accepted ? true : false
    entry.bestRatio = accepted ? (entry.bestRatio || 0) : chosen.ratio
    console.log(`[${id}] ${accepted ? '干净 ✅' : `改善 ${(chosen.ratio * 100).toFixed(1)}%`} ${entry.name} ← 「${chosen.q}」 (试${tried}张, 原${(entry.origRatio * 100).toFixed(2)}%)`)
    replaced++
  } else {
    console.log(`[${id}] 保留原图 ${entry.name} (原${(entry.origRatio * 100).toFixed(2)}%, 最好候选${(best.ratio * 100).toFixed(2)}%)`)
    kept++
  }
  fs.unlinkSync(path.join(OUT_DIR, '.cand.jpg')) // 清理临时
  fs.writeFileSync(MANIFEST_PATH, JSON.stringify(manifest, null, 2), 'utf8')
  await sleep(DELAY)
}

console.log(`\n完成：替换/改善 ${replaced}，保留原图 ${kept}（共处理 ${ids.length} 张）`)
