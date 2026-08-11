// 从百度图片搜索下载食谱食物图 → public/recipes/{id}.jpg
// 用法：node frontend/scripts/fetch-recipe-images.mjs
// 幂等：manifest 中已 ok 且文件存在的自动跳过，可中断续传。
// 说明：原方案 Wikimedia Commons 在本网络不可达，改用国内可达的百度图片 acjson 接口。
import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'
import { execFileSync } from 'node:child_process'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const DATA_PATH = path.join(__dirname, 'recipes-images.json')
const OUT_DIR = path.join(__dirname, '..', 'public', 'recipes')
const MANIFEST_PATH = path.join(OUT_DIR, 'manifest.json')

const UA = 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120 Safari/537.36'
const DELAY = 500 // 两次搜索请求间隔 ms

// 调味料/非主体食材，生成搜索词时剔除
const STOP = ['盐','糖','姜','葱','蒜','油','料酒','味精','生抽','老抽','淀粉','冰糖','清水','酱油','醋','胡椒粉','香油','葱花','姜丝','蒜末','鸡精','蚝油','八角','花椒','适量','少许','可选']
const BAD_TITLE = /diagram|地图|图标|logo|水印|插画|海报|封面|广告|教程|步骤|图解|icon|illustration/i

const recipes = JSON.parse(fs.readFileSync(DATA_PATH, 'utf8'))
fs.mkdirSync(OUT_DIR, { recursive: true })
const manifest = fs.existsSync(MANIFEST_PATH) ? JSON.parse(fs.readFileSync(MANIFEST_PATH, 'utf8')) : []

const sleep = ms => new Promise(r => setTimeout(r, ms))

async function search(q) {
  const url = new URL('https://image.baidu.com/search/acjson')
  url.search = new URLSearchParams({
    tn: 'resultjson_com', word: q, pn: '0', rn: '20', ie: 'utf-8'
  })
  const res = await fetch(url, { headers: { 'User-Agent': UA, 'Referer': 'https://image.baidu.com/' } })
  if (!res.ok) throw new Error(`HTTP ${res.status}`)
  const j = await res.json()
  return (j.data || []).filter(Boolean)
}

// 从前到后挑第一张够大、不窄、非示意图/教程的图（百度 URL 自带 w/h 参数）
function pick(items) {
  for (const it of items) {
    const u = it.middleURL || it.thumbURL || it.objURL
    if (!u) continue
    const wm = u.match(/[?&]w=(\d+)/), hm = u.match(/[?&]h=(\d+)/)
    if (!wm || !hm) continue
    const w = +wm[1], h = +hm[1]
    if (w < 600 || h < 600) continue
    if (Math.max(w, h) / Math.min(w, h) > 2.5) continue
    const t = `${it.fromPageTitle || ''} ${it.type || ''}`
    if (BAD_TITLE.test(t)) continue
    return it
  }
  return null
}

async function download(url, dest) {
  const res = await fetch(url, { headers: { 'User-Agent': UA, 'Referer': 'https://image.baidu.com/' } })
  if (!res.ok) throw new Error(`HTTP ${res.status}`)
  const tmp = dest + '.tmp'
  fs.writeFileSync(tmp, Buffer.from(await res.arrayBuffer()))
  try {
    execFileSync('sips', ['-Z', '800', '-s', 'format', 'jpeg', tmp, '--out', dest], { stdio: 'ignore' })
  } finally {
    fs.unlinkSync(tmp)
  }
}

// 生成候选搜索词：菜名 → 主食材前2项 → 主食材首项 → 类别词（羊肉汤）
function candidates(r) {
  const clean = s => s.replace(/（[^）]*）.*$/, '').trim()
  const name = clean(r.name).replace(/^[^·]+·/, '') // 去节气前缀（如「立春·」）
  const parts = r.mainIngredients.replace(/。$/, '')
    .split(/[、，,]/)
    .map(p => clean(p.replace(/^[\d.]+/, '').replace(/[\d.]+\s*[g克两斤kgml毫升个枚片只根颗朵勺少许适量]+$/g, '')))
    .filter(Boolean)
    .filter(p => !STOP.some(s => p.includes(s)))
  const cat = (name.match(/(汤|粥|羹|茶|饭|糊|饮|饼|面|粽|饺|糕)$/) || [])[1] || ''
  const list = [name]
  if (parts.length >= 2) list.push(`${parts[0]} ${parts[1]}`)
  if (parts.length >= 1) list.push(parts[0])
  if (cat && parts[0]) list.push(`${parts[0]}${cat}`)
  return [...new Set(list)].slice(0, 4)
}

// 同类兜底池：已下载的成功图按类别登记，后续菜缺图时复用
const pool = new Map() // 类别 → 已下载路径
function category(name) {
  if (/(粥|羹|糊|汤|饮|茶|饭)/.test(name)) return (name.match(/(粥|羹|糊|汤|饮|茶|饭)/) || [])[1]
  if (/(炒|炖|烩|烧|蒸)/.test(name)) return '菜'
  return '菜'
}

let ok = 0, reuse = 0, nomatch = 0
for (const r of recipes) {
  const dest = path.join(OUT_DIR, `${r.id}.jpg`)
  const prev = manifest.find(m => m.recipeId === r.id)
  // 断点续传：已 ok 且文件在 → 直接算成功（重新登记到池）
  if (prev?.status === 'ok' && fs.existsSync(dest)) {
    ok++
    pool.set(category(r.name), dest)
    console.log(`[${r.id}] 复用已下载 ${r.name}`)
    continue
  }

  const cat = category(r.name)
  let done = false
  for (const q of candidates(r)) {
    try {
      const items = await search(q)
      const hit = pick(items)
      if (hit) {
        const u = hit.middleURL || hit.thumbURL || hit.objURL
        await download(u, dest)
        manifest.push({
          recipeId: r.id, name: r.name, status: 'ok', searchQuery: q,
          sourceUrl: u, sourcePage: hit.fromPageUrl || '', pageTitle: (hit.fromPageTitle || '').slice(0, 60)
        })
        pool.set(cat, dest)
        ok++
        console.log(`[${r.id}] OK  ${r.name} ← 「${q}」`)
        done = true
        break
      }
    } catch (e) {
      console.log(`[${r.id}] 搜索失败 ${q}: ${e.message}`)
    }
    await sleep(DELAY)
  }

  if (!done) {
    // 兜底：同类复用一张已下载的好图
    const reuseFrom = pool.get(cat)
    if (reuseFrom) {
      fs.copyFileSync(reuseFrom, dest)
      manifest.push({ recipeId: r.id, name: r.name, status: 'reuse', category: cat, reuseFrom: path.basename(reuseFrom) })
      reuse++
      console.log(`[${r.id}] REUSE ${r.name} ← ${path.basename(reuseFrom)} (${cat})`)
    } else {
      manifest.push({ recipeId: r.id, name: r.name, status: 'no-match', category: cat })
      nomatch++
      console.log(`[${r.id}] NO-MATCH ${r.name}`)
    }
  }

  fs.writeFileSync(MANIFEST_PATH, JSON.stringify(manifest, null, 2), 'utf8') // 每道菜后落盘，可续传
  await sleep(DELAY)
}

console.log(`\n完成：ok=${ok} reuse=${reuse} no-match=${nomatch} 共${recipes.length}`)
console.log(`manifest: ${MANIFEST_PATH}`)
