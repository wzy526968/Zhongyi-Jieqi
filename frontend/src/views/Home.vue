<template>
  <div v-loading="loading" class="animate-fade-in">
    <!-- 预警 -->
    <div v-if="rec?.warnings?.length" class="mb-5 space-y-2">
      <div v-for="(w, i) in rec.warnings" :key="i"
        class="glass border-l-4 px-4 py-3 text-sm flex items-center gap-3 card-lift" :style="{ borderLeftColor: '#e6a23c' }">
        <el-icon :size="18" style="color:#e6a23c"><WarningFilled /></el-icon>
        <span class="font-semibold">{{ w.title }}</span>
        <span class="ink-body flex-1">{{ w.advice }}</span>
        <el-button v-if="w.consultEntry" size="small" type="warning" plain @click="$router.push('/consultation/start')">一键问诊</el-button>
      </div>
    </div>

    <!-- 主视觉：当前节气 -->
    <section class="relative rounded-lg overflow-hidden mb-6 card-lift song-panel min-h-[360px] md:min-h-[430px]">
      <img :src="heroImage" alt="宋代山水画局部" class="absolute inset-0 w-full h-full object-cover animate-kenburns opacity-90" />
      <div class="absolute inset-0" :style="heroText.overlay"></div>

      <div class="relative p-6 md:p-10 flex items-center justify-between gap-4 min-h-[300px] md:min-h-[350px]">
        <!-- 此处卷轴展开：文字留白压住山水，不与画面抢色。 -->
        <div class="absolute inset-y-0 left-0 w-[72%]" :style="{ background: heroScrim }"></div>
        <div class="relative z-10" :style="{ color: heroText.ink }">
          <p class="eyebrow mb-3" :style="{ color: heroText.faint }">Song Yun · Seasonal TCM</p>
          <div class="flex items-end gap-4">
            <div class="font-title text-5xl md:text-6xl leading-tight tracking-widest">{{ term?.name }}</div>
            <div class="mb-1">
              <div class="seal px-2.5 py-1 text-sm" :style="{ borderColor: heroText.seal, color: heroText.seal, background: heroText.sealBg }">{{ heroYear }} · {{ seasonCn }}</div>
            </div>
          </div>
          <div class="mt-3 text-sm md:text-base tracking-widest" :style="{ color: heroText.soft }">
            {{ term?.monthSpan }} · {{ term?.custom }}
          </div>
          <div class="mt-1 text-xs md:text-sm" :style="{ color: heroText.faint }">
            {{ startDate }} ~ {{ endDate }} · 第 {{ term?.orderNo }} 个节气
          </div>
          <div class="mt-4 flex flex-wrap gap-2">
            <el-button plain size="small" class="song-button" :style="heroBtnStyle" @click="$router.push('/culture')">进入节气文化馆</el-button>
            <el-button plain size="small" class="song-button" :style="heroBtnStyle" @click="$router.push('/recommend')">获取今日三维养生建议</el-button>
          </div>
          <router-link v-if="term?.intro" to="/culture"
            class="mt-4 inline-block max-w-md text-xs leading-relaxed" :style="{ color: heroText.faint }">
            <span class="font-semibold" :style="{ color: heroText.soft }">{{ term.name }} ·</span>
            {{ termTeaser }} ›
          </router-link>

          <!-- 管理员专属：切换主页日期，按所选日期模拟节气/天气/推荐 -->
          <div v-if="user.isAdmin" class="mt-4 flex items-center gap-2">
            <el-date-picker v-model="viewDate" type="date" size="small" placeholder="选择日期查看节气"
              format="YYYY-MM-DD" value-format="YYYY-MM-DD" :disabled-date="disabledDemoDate"
              :clearable="true" @change="onViewDateChange" style="width: 176px" />
            <el-button v-if="viewDate" size="small" text :style="{ color: heroText.soft }" @click="resetViewDate">
              恢复今天
            </el-button>
          </div>
        </div>

        <div class="hidden md:flex flex-col items-end relative z-10" :style="{ color: heroText.soft }">
          <div class="vertical-text text-lg font-title mb-3">应天顺时 · 以养其生</div>
          <div class="vertical-text text-xs" :style="{ color: heroText.faint }">{{ term?.name }} · 三候</div>
        </div>
      </div>

      <!-- 三候 -->
      <div class="relative grid md:grid-cols-3 divide-y md:divide-y-0 md:divide-x divide-[rgba(120,100,70,.12)] paper-strip">
        <div v-for="p in pentads" :key="p.id" class="p-4">
          <div class="text-xs ink-muted mb-1 font-title tracking-wider">一候 · {{ p.name }}</div>
          <div class="text-sm ink-head leading-relaxed">{{ p.description }}</div>
        </div>
      </div>
    </section>

    <div class="grid lg:grid-cols-3 gap-5 mb-6">
      <!-- 天气卡 -->
      <section class="glass song-panel p-5 card-lift relative overflow-hidden">
        <div class="flex items-center justify-between mb-4">
          <h3 class="font-title text-lg">{{ viewDate ? '模拟天气' : '今日天气' }}</h3>
          <el-select v-model="cityCode" size="small" filterable style="width: 150px" placeholder="选择城市" @change="loadWeather">
            <el-option v-for="c in cities" :key="c.cityCode" :label="c.name" :value="c.cityCode" />
          </el-select>
        </div>
        <div v-if="weather" class="flex items-center gap-4">
          <div class="w-14 h-14 well song-stat flex items-center justify-center">
            <el-icon v-if="weatherIcon(weather.text)" :size="28" style="color: var(--ink)"><component :is="weatherIcon(weather.text)" /></el-icon>
            <span v-else class="text-sm" style="color: var(--ink-soft)">{{ weather.text }}</span>
          </div>
          <div>
            <div class="text-4xl font-bold font-title">{{ Math.round(weather.temp) }}°C</div>
            <div class="ink-muted text-sm">{{ weather.cityName }} · {{ weather.text }} · 体感 {{ Math.round(weather.feelsLike) }}°C</div>
          </div>
        </div>
        <div v-if="weather" class="mt-4 grid grid-cols-3 gap-2 text-center text-sm">
          <div class="well song-stat py-2"><div class="ink-muted">湿度</div><div class="font-semibold">{{ Math.round(weather.humidity) }}%</div></div>
          <div class="well song-stat py-2"><div class="ink-muted">风</div><div class="font-semibold">{{ weather.windScale }}级</div></div>
          <div class="well song-stat py-2"><div class="ink-muted">空气质量</div><div class="font-semibold">{{ weather.aqi }}</div></div>
        </div>
      </section>

      <!-- 体质 -->
      <section class="glass song-panel p-5 card-lift flex flex-col justify-between relative overflow-hidden">
        <div>
          <h3 class="font-title text-lg mb-2">我的体质</h3>
          <template v-if="constitution">
            <div class="text-3xl font-bold font-title" style="color: var(--ink)">{{ constitutionName }}</div>
            <div class="text-sm ink-muted mt-1">三维推荐已按你的体质个性化</div>
          </template>
          <template v-else>
            <div class="ink-muted text-sm py-4 leading-relaxed">尚未完成体质自测<br />九种体质各有养生之道</div>
          </template>
        </div>
        <el-button :type="constitution ? 'primary' : 'danger'" plain class="song-button mt-3 w-full" @click="$router.push('/constitution')">
          {{ constitution ? '重新自测' : '开始体质自测' }}
        </el-button>
      </section>

      <!-- 快捷入口 -->
      <section class="glass song-panel p-5 card-lift">
        <h3 class="font-title text-lg mb-4">快捷入口</h3>
        <div class="grid grid-cols-2 gap-3">
          <router-link v-for="e in entries" :key="e.path" :to="e.path"
            class="well well-hover song-choice p-3 text-center">
            <el-icon :size="22" class="mb-1" style="color: var(--ink)"><component :is="e.icon" /></el-icon>
            <div class="text-sm font-medium">{{ e.label }}</div>
          </router-link>
        </div>
      </section>
    </div>

    <!-- 三维推荐概览 -->
    <section class="grid md:grid-cols-3 gap-5 mb-6">
      <article class="song-asset-card md:col-span-2">
        <img :src="songSeasonImgs[seasonKey]" :alt="`${seasonCn}季国画`" loading="lazy" style="aspect-ratio: 3/1; height: auto; min-height: 0; object-fit: cover" />
        <div class="song-asset-caption">
          <div class="seal px-2 py-0.5 text-[10px] !text-white !border-white/70 mb-2">四时之景</div>
          <h3 class="font-title text-xl">{{ guoXi[seasonKey] }}</h3>
          <p class="text-sm opacity-85">{{ songPaintDesc[seasonKey] }}</p>
        </div>
      </article>
      <article class="song-asset-card" :style="{ background: seasonGrad }">
        <img :src="healthImgs[seasonKey]" :alt="`${seasonCn}季养生`" loading="lazy" />
        <div class="song-asset-caption">
          <div class="seal px-2 py-0.5 text-[10px] !text-white !border-white/70 mb-2">顺时养生</div>
          <h3 class="font-title text-xl">{{ neiJing[seasonKey]?.title }}</h3>
          <p class="text-sm opacity-85">{{ neiJing[seasonKey]?.desc }}</p>
        </div>
      </article>
    </section>

    <section v-if="recGroups" class="glass song-panel p-5 card-lift">
      <div class="flex items-center justify-between mb-4">
        <h3 class="font-title text-lg">{{ viewDate ? '演示' : '今日' }}三维养生建议</h3>
        <el-button text type="primary" @click="$router.push('/recommend')">查看全部 ›</el-button>
      </div>
      <div class="grid md:grid-cols-2 xl:grid-cols-4 gap-4">
        <div v-for="(rules, type) in recGroups" :key="type" class="song-choice border border-[var(--line)] rounded-lg p-4 hover:border-[rgba(120,100,70,.3)] transition-colors">
          <div class="flex items-center gap-2 text-sm font-semibold mb-2 ink-head">
            <span class="w-5 h-5 rounded-md inline-flex items-center justify-center text-xs" :style="{ background: adviceColors[type] + '22', color: adviceColors[type] }">{{ adviceGlyphs[type] }}</span>
            {{ adviceNames[type] }}
          </div>
          <div v-for="r in rules.slice(0, 3)" :key="r.ruleId" class="text-sm ink-body mb-1.5 leading-relaxed">
            <span class="text-xs well px-1.5 py-0.5 rounded mr-1">{{ r.title }}</span>
            {{ r.items?.[0] }}
          </div>
        </div>
      </div>
    </section>

    <!-- 当季时令药膳：真实食物图 + 跳详情 -->
    <section v-if="termRecipes?.length" class="glass song-panel p-5 card-lift">
      <div class="flex items-center justify-between mb-4">
        <h3 class="font-title text-lg">当季时令药膳 · {{ term?.name }}</h3>
        <el-button text type="primary" @click="$router.push('/knowledge/recipes')">更多药膳 ›</el-button>
      </div>
      <div class="grid sm:grid-cols-2 xl:grid-cols-4 gap-4">
        <router-link v-for="r in termRecipes" :key="r.id" :to="`/knowledge/recipes/${r.id}`"
          class="group overflow-hidden rounded-lg border border-[var(--line)] hover:border-[rgba(120,100,70,.35)] transition-colors">
          <div class="h-28 overflow-hidden">
            <img :src="r.images || seasonImgs[seasonKey]" :alt="r.name" loading="lazy"
              class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
              @error="e => (e.target.src = seasonImgs[seasonKey])" />
          </div>
          <div class="p-3">
            <div class="text-sm font-semibold ink-head line-clamp-1">{{ r.name }}</div>
            <div class="text-xs ink-muted mt-1 line-clamp-1">{{ r.mainIngredients }}</div>
          </div>
        </router-link>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { solarApi, weatherApi, recommendApi, knowledgeApi } from '@/api'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { computeTheme, applyTheme, TERM_THEMES, TERM_KEY_ALIAS } from '@/theme'
import springImg from '@/assets/season/spring.jpg'
import summerImg from '@/assets/season/summer.jpg'
import autumnImg from '@/assets/season/autumn.jpg'
import winterImg from '@/assets/season/winter.jpg'
import springHealth from '@/assets/health/spring.jpg'
import summerHealth from '@/assets/health/summer.jpg'
import autumnHealth from '@/assets/health/autumn.jpg'
import winterHealth from '@/assets/health/winter.jpg'
import songSpring from '@/assets/songyun/season/spring.jpg'
import songSummer from '@/assets/songyun/season/summer.jpg'
import songAutumn from '@/assets/songyun/season/autumn.jpg'
import songWinter from '@/assets/songyun/season/winter.jpg'

const user = useUserStore()
const loading = ref(true)
const term = ref(null)
const pentads = ref([])
const startDate = ref('')
const endDate = ref('')
// 管理员演示：选定日期后主页按该日期模拟展示（'' = 今天）
const viewDate = ref('')
const dateParam = computed(() => viewDate.value || undefined)
// 节气历覆盖 2024-2099，超出范围的日期会查不到（超界 404）
function disabledDemoDate(d) {
  return d < new Date(2024, 0, 1) || d > new Date(2099, 11, 31)
}

const weather = ref(null)
const cities = ref([])
const cityCode = ref(localStorage.getItem('jq_city') || '101010100')

const constitution = ref(localStorage.getItem('jq_constitution') || '')
const constitutionName = ref(localStorage.getItem('jq_constitution_name') || '')
const rec = ref(null)
const termRecipes = ref([])

const adviceNames = { CLOTHING: '穿衣指南', DIET: '食疗药膳', ACUPOINT: '重点穴位', ROUTINE: '起居注意', EXERCISE: '导引运动', TRAVEL: '出行参考' }
const adviceGlyphs = { CLOTHING: '衣', DIET: '食', ACUPOINT: '穴', ROUTINE: '居', EXERCISE: '动', TRAVEL: '行' }
const adviceColors = { CLOTHING: '#8A6A4F', DIET: '#A67C2E', ACUPOINT: '#B0473E', ROUTINE: '#6B8299', EXERCISE: '#5E8A62', TRAVEL: '#4A4640' }
const entries = [
  { path: '/culture', icon: 'Calendar', label: '节气文化' },
  { path: '/recommend', icon: 'Compass', label: '三维养生' },
  { path: '/knowledge/recipes', icon: 'Bowl', label: '节气药膳' },
  { path: '/knowledge/herbs', icon: 'Collection', label: '药材百科' },
  { path: '/consultation/start', icon: 'FirstAidKit', label: '在线问诊' },
  { path: '/doctors', icon: 'UserFilled', label: '名医列表' }
]

const seasonImgs = { spring: springImg, summer: summerImg, autumn: autumnImg, winter: winterImg }
// 小图卡「顺时养生」季节养生主题图（commons.wikimedia.org 免费许可）
const healthImgs = { spring: springHealth, summer: summerHealth, autumn: autumnHealth, winter: winterHealth }
const seasonNames = { spring: '春', summer: '夏', autumn: '秋', winter: '冬' }
// 郭熙《林泉高致》四时山景 + 内经《四气调神大论》四时养生句（随节气季节切换）
const guoXi = {
  spring: '春山澹冶而如笑', summer: '夏山苍翠而如滴',
  autumn: '秋山明净而如妆', winter: '冬山惨淡而如睡'
}
const neiJing = {
  spring: { title: '春三月，此为发陈', desc: '夜卧早起，广步于庭，以使志生。' },
  summer: { title: '夏三月，此为蕃秀', desc: '夜卧早起，无厌于日，使华英成秀。' },
  autumn: { title: '秋三月，此为容平', desc: '早卧早起，与鸡俱兴，以缓秋刑。' },
  winter: { title: '冬三月，此为闭藏', desc: '早卧晚起，必待日光，去寒就温。' }
}

const currentYear = new Date().getFullYear()
const heroYear = computed(() => (viewDate.value ? viewDate.value.slice(0, 4) : String(currentYear)))
const seasonKey = computed(() => term.value?.season?.toLowerCase() || 'spring')
// 主视觉随节气季节切换四季照片
const heroImage = computed(() => seasonImgs[seasonKey.value] || springImg)
// 大卡「四时之景」：宋韵季节国画，横卷裁取主体段
const songSeasonImgs = { spring: songSpring, summer: songSummer, autumn: songAutumn, winter: songWinter }
const songPaintDesc = {
  spring: '北宋 王希孟《千里江山图》· 青绿山水，春山澹冶',
  summer: '南宋 李唐《长夏江寺图》· 夏山绿树，临江古寺',
  autumn: '元 赵孟頫《鹊华秋色图》· 秋山明净而如妆',
  winter: '北宋 许道宁《雪山行旅图》· 水墨雪景，行旅山中'
}
const seasonCn = computed(() => seasonNames[seasonKey.value] || '春')
// 卡片 2 背景：当前节气主题渐变（随季节/日期切换）
const seasonGrad = computed(() =>
  (TERM_THEMES[TERM_KEY_ALIAS[term.value?.name]] || TERM_THEMES.chunfen).grad)

// 按背景图动态取色:加载 hero 图片,采样文字区(左 55%)平均亮度与主色,驱动文字明暗与遮罩色相
// 原生 canvas,本地图同源缓存,无新依赖
function sampleHero(src) {
  return new Promise(resolve => {
    const img = new Image()
    img.onload = () => {
      try {
        const c = document.createElement('canvas'); c.width = 40; c.height = 40
        const ctx = c.getContext('2d', { willReadFrequently: true })
        ctx.drawImage(img, 0, 0, 40, 40)
        const { data } = ctx.getImageData(0, 0, 40, 40)
        const xEnd = Math.floor(40 * 0.55)
        let r = 0, g = 0, b = 0, n = 0
        for (let y = 0; y < 40; y++) for (let x = 0; x < xEnd; x++) {
          const i = (y * 40 + x) * 4; r += data[i]; g += data[i + 1]; b += data[i + 2]; n++
        }
        r /= n; g /= n; b /= n
        resolve({ lum: 0.299 * r + 0.587 * g + 0.114 * b, rgb: [r | 0, g | 0, b | 0] })
      } catch { resolve(null) }
    }
    img.onerror = () => resolve(null)
    img.src = src
  })
}
const heroColor = ref({ lum: 128, rgb: [120, 100, 70] })
watch(heroImage, async s => { const c = await sampleHero(s); if (c) heroColor.value = c }, { immediate: true })

// 文字明暗 + 遮罩色相均由采样结果驱动;亮图(lum>150)墨字+纸白遮罩,暗图纸白字+主色深化遮罩
const heroText = computed(() => {
  const { lum, rgb } = heroColor.value
  const [r, g, b] = rgb
  if (lum > 150) return {
    ink: '#2b2620',
    soft: 'rgba(43,38,32,.78)',
    faint: 'rgba(43,38,32,.58)',
    seal: 'rgba(178,52,52,.9)',
    sealBg: 'rgba(255,255,255,.55)',
    overlay: `linear-gradient(100deg, rgba(${r},${g},${b},.18) 0%, rgba(250,247,240,.6) 45%, rgba(250,247,240,.15) 100%)`
  }
  return {
    ink: '#f5f1ea',
    soft: 'rgba(245,241,234,.9)',
    faint: 'rgba(245,241,234,.72)',
    seal: 'rgba(255,238,228,.95)',
    sealBg: 'rgba(255,255,255,.14)',
    overlay: `linear-gradient(100deg, rgba(${r},${g},${b},.82) 0%, rgba(${r},${g},${b},.55) 45%, rgba(18,15,11,.35) 100%)`
  }
})
const heroScrim = computed(() => heroColor.value.lum > 150
  ? 'linear-gradient(90deg, rgba(250,247,240,.92) 0%, rgba(250,247,240,.5) 55%, transparent 100%)'
  : 'linear-gradient(90deg, rgba(18,15,11,.72) 0%, rgba(18,15,11,.38) 55%, transparent 100%)')

// 主视觉按钮：颜色随 hero 采样走，背景保持透明不落白底；hover/active 锁回墨色，
// 避免 Element Plus 默认白底 + 节气主题色(如立秋琥珀)在按钮上撞色。
const heroBtnStyle = computed(() => ({
  borderColor: heroText.value.soft,
  color: heroText.value.ink,
  background: 'transparent',
  '--el-button-hover-bg-color': 'transparent',
  '--el-button-hover-text-color': heroText.value.ink,
  '--el-button-hover-border-color': heroText.value.soft,
  '--el-button-active-bg-color': 'transparent',
  '--el-button-active-text-color': heroText.value.ink,
  '--el-button-active-border-color': heroText.value.soft
}))

const recGroups = computed(() => rec.value?.groups || null)

// 节气文化 teaser：取 intro 首句，截断到约 60 字
const termTeaser = computed(() => {
  const s = (term.value?.intro || '').replace(/[。！？；]/g, '。').split('。').find(Boolean) || ''
  return s.length > 60 ? s.slice(0, 60) + '…' : s
})

function weatherIcon(text) {
  const t = text || ''
  if (/雷/.test(t)) return 'Lightning'
  if (/大雨|暴雨/.test(t)) return 'Pouring'
  if (/雨/.test(t)) return 'Drizzling'
  if (/雪/.test(t)) return null
  if (/雾|霾/.test(t)) return null
  if (/云|阴/.test(t)) return 'Cloudy'
  if (/晴/.test(t)) return 'Sunny'
  return 'PartlyCloudy'
}

async function loadWeather() {
  try {
    weather.value = await weatherApi.now(cityCode.value, dateParam.value)
    localStorage.setItem('jq_city', cityCode.value)
  } catch (e) { /* 忽略 */ }
}

// 主页数据加载：节气 / 天气 / 三维推荐 / 当季药膳，全部随演示日期走
async function loadAll() {
  const current = await solarApi.current(dateParam.value)
  term.value = current.term
  pentads.value = current.pentads
  startDate.value = current.startDate
  endDate.value = current.endDate
  await loadWeather()
  // 全局主题色随当前节气×天气联动（切日期演示用；恢复今天自动复原）
  applyTheme(computeTheme(term.value.name, weather.value?.text, weather.value?.icon))
  rec.value = await recommendApi.recommend({
    cityCode: cityCode.value,
    constitution: constitution.value || 'PINGHE',
    date: dateParam.value
  })
  // 当季时令药膳（锦上添花，失败不影响首页）
  try {
    termRecipes.value = (await knowledgeApi.recipes({ termId: term.value.id, size: 4 })).records
  } catch (e) { /* 忽略 */ }
}

function onViewDateChange() {
  loading.value = true
  loadAll()
    .catch(e => ElMessage.error(e?.message || '日期数据加载失败'))
    .finally(() => { loading.value = false })
}

function resetViewDate() {
  viewDate.value = ''
  onViewDateChange()
}

onMounted(async () => {
  try {
    cities.value = await weatherApi.cities()
    await loadAll()
  } finally {
    loading.value = false
  }
})
</script>
