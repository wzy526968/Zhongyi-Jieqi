<template>
  <div v-loading="loading" class="page animate-fade-in">
    <!-- 节气签：二十四节气切换条 -->
    <div class="glass p-4 mb-6">
      <div class="flex gap-2 flex-wrap">
        <button v-for="t in terms" :key="t.id" @click="select(t)"
          class="song-nav-item px-3 py-2 text-sm transition flex items-center gap-2 border"
          :class="t.id === term?.id ? 'is-active border-[rgba(168,66,53,.26)]' : 'border-[var(--line)] text-[var(--ink-soft)] hover:text-[var(--ink)]'">
          <span class="term-seal term-seal--sm"
            :style="t.id === term?.id
              ? { color: '#fff', background: 'var(--song-cinnabar)', borderColor: 'var(--song-cinnabar)' }
              : { color: themeFor(t).primary }">{{ termCharOf(t.termKey) }}</span>
          {{ t.name }}
        </button>
      </div>
    </div>

    <!-- 二十四节气总述 -->
    <section class="glass p-6 mb-6">
      <div class="flex items-center gap-3 mb-3">
        <span class="w-1.5 h-6 rounded-full" :style="{ background: bannerColor }"></span>
        <h2 class="section-title !mb-0">二十四节气 · 顺时养生</h2>
      </div>
      <p class="text-sm leading-7 mb-4" style="color:#5a5244">
        二十四节气是华夏先民观察太阳周年运动确立的时间知识体系，将一年划分为立春、雨水等二十四个节点，
        指导农事、衣饰与起居。中医养生讲究「顺四时而适寒暑」，人体气血随节气流转而起伏，
        《黄帝内经》云「春夏养阳、秋冬养阴」——顺应节气变化调养身心，方能正气存内、阴阳调和。
      </p>
      <div v-if="term" class="rounded-xl px-4 py-3 text-sm flex items-start gap-3" :style="{ background: bannerColor + '14', color: '#5a5244' }">
        <span class="w-2 h-2 rounded-full shrink-0 mt-1.5" :style="{ background: bannerColor }"></span>
        <span><b class="font-title mr-1" :style="{ color: bannerColor }">{{ term.name }}</b>{{ term.intro }}</span>
      </div>
    </section>

    <template v-if="term">
      <!-- 卷首：季节照片 + 题跋 -->
      <section class="rounded-lg overflow-hidden mb-6 card-lift relative">
        <img :src="seasonImg" alt="" class="w-full h-52 md:h-64 object-cover" />
        <div class="absolute inset-0" :style="{ background: 'linear-gradient(100deg, rgba(20,20,18,.68) 0%, rgba(20,20,18,.15) 60%, transparent 100%)' }"></div>
        <div class="absolute bottom-0 p-6 md:p-8 text-white">
          <div class="seal px-2.5 py-0.5 text-xs !border-white/70 !text-white mb-3">{{ seasonChar }} · 二十四节气</div>
          <div class="flex items-baseline gap-3">
            <h1 class="font-title text-4xl md:text-5xl tracking-widest">{{ term.name }}</h1>
            <span class="text-sm opacity-80">{{ seasonName }}</span>
          </div>
          <p class="mt-2 opacity-95">{{ term.custom }}</p>
          <p class="mt-1 text-sm opacity-80">{{ startDate }} ~ {{ endDate }}</p>
        </div>
      </section>

      <!-- 历史文化：渊源 / 祭祀演变 / 得名传说 / 文学意象 -->
      <section v-if="term.history" class="glass p-6 mb-6">
        <h2 class="section-title">历史文化</h2>
        <p class="text-sm leading-7 mt-2 whitespace-pre-line" style="color:#5a5244">{{ term.history }}</p>
      </section>

      <!-- 民俗拾趣：custom_detail 换行分隔 → 主题色印章序号列表 -->
      <section v-if="term.customDetail" class="glass p-6 mb-6">
        <h2 class="section-title">民俗拾趣</h2>
        <ul class="mt-1 space-y-2">
          <li v-for="(item, i) in customDetailItems" :key="i" class="flex items-start gap-3 text-sm leading-7" style="color:#5a5244">
            <span class="seal px-1 py-0.5 text-[10px] shrink-0" :style="{ color: bannerColor, borderColor: bannerColor }">{{ i + 1 }}</span>
            <span>{{ item }}</span>
          </li>
        </ul>
      </section>

      <!-- 顺时养生：起居 / 饮食 / 情志运动 三栏 -->
      <section v-if="term.healthTips" class="glass p-6 mb-6">
        <h2 class="section-title">顺时养生</h2>
        <div class="grid md:grid-cols-3 gap-4 mt-1">
          <div v-for="h in healthTipsCols" :key="h.label" class="well p-4">
            <div class="text-sm font-title mb-2" :style="{ color: bannerColor }">{{ h.label }}</div>
            <p class="text-sm leading-7" style="color:#5a5244">{{ h.text }}</p>
          </div>
        </div>
      </section>

      <!-- 三候时间轴 -->
      <section class="glass p-6 mb-6">
        <h2 class="section-title">三候物候</h2>
        <el-timeline class="!pl-2">
          <el-timeline-item v-for="(p, i) in pentads" :key="p.id" :type="i === currentPentadIndex ? 'primary' : 'info'"
            :hollow="i !== currentPentadIndex" :timestamp="`${['初候', '二候', '三候'][i]} · ${p.name}`" :size="'large'">
            <div class="well p-4">
              <div class="text-sm leading-relaxed" style="color:#5a5244">{{ p.description }}</div>
              <div v-if="p.climateRelation" class="text-xs mt-2" style="color: var(--ink-soft)">气候关联：{{ p.climateRelation }}</div>
            </div>
          </el-timeline-item>
        </el-timeline>
      </section>

      <!-- 气温趋势：溪流温度线 -->
      <section class="glass p-6 mb-6">
        <div class="flex items-center justify-between mb-3">
          <h2 class="section-title">气温趋势（15 天预报）</h2>
          <div class="text-xs" style="color: var(--ink-soft)">和风天气实时预报 · 仅展示落在当前节气区间内的日期</div>
        </div>
        <template v-if="!forecastEmpty">
          <div class="ink-chart p-4">
            <div ref="chartEl" style="height: 280px" />
          </div>
        </template>
        <el-empty v-else description="该节气无近期预报数据" />
      </section>

      <!-- 长卷阅读：由来 / 诗词 / 漫谈 -->
      <section class="song-scroll-band rounded-lg mb-6 card-lift overflow-hidden">
        <div class="grid md:grid-cols-2 divide-y md:divide-y-0 md:divide-x divide-[rgba(120,100,70,.16)]">
          <div class="p-6 md:p-7">
            <h2 class="section-title">节气由来</h2>
            <p class="text-sm leading-7" style="color:#5a5244">{{ term.origin }}</p>
          </div>
          <div class="p-6 md:p-7">
            <h2 class="section-title">诗词</h2>
            <p class="text-sm leading-8 whitespace-pre-line italic" style="color:#5a5244">{{ term.poem }}</p>
            <div class="mt-4 flex items-center justify-end gap-3">
              <span class="seal px-2 py-0.5 text-[10px]" :style="{ color: bannerColor, borderColor: bannerColor }">{{ termCharOf(term.termKey) }} · 印</span>
              <span class="text-[10px] tracking-[.3em]" style="color:#9a8f80">题跋</span>
            </div>
          </div>
          <div class="p-6 md:p-7 md:col-span-2 border-t border-[rgba(120,100,70,.16)]">
            <h2 class="section-title">节气漫谈</h2>
            <p class="text-sm leading-7" style="color:#5a5244">{{ term.intro }}</p>
          </div>
        </div>
      </section>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick, computed } from 'vue'
import * as echarts from 'echarts'
import { solarApi, weatherApi } from '@/api'
import { TERM_THEMES, computeTheme, SEASON_CHAR, termCharOf } from '@/theme'
import springImg from '@/assets/season/spring.jpg'
import summerImg from '@/assets/season/summer.jpg'
import autumnImg from '@/assets/season/autumn.jpg'
import winterImg from '@/assets/season/winter.jpg'

const loading = ref(true)
const terms = ref([])
const term = ref(null)
const pentads = ref([])
const startDate = ref('')
const endDate = ref('')
const currentPentadIndex = ref(0)
const seasonName = ref('')
const theme = ref(computeTheme('春分', '', ''))

const chartEl = ref(null)
const forecastEmpty = ref(false)
let chart

const seasonImgs = { SPRING: springImg, SUMMER: summerImg, AUTUMN: autumnImg, WINTER: winterImg }
const seasonChars = { SPRING: '春', SUMMER: '夏', AUTUMN: '秋', WINTER: '冬' }
const seasonImg = computed(() => seasonImgs[term.value?.season] || springImg)
const seasonChar = computed(() => seasonChars[term.value?.season] || SEASON_CHAR.spring)

function themeFor(t) {
  return TERM_THEMES[t.termKey] || TERM_THEMES.chunfen
}

const bannerColor = computed(() => term.value ? themeFor(term.value).primary : '#7EB66B')

// 民俗条目：customDetail 按 \n 切分
const customDetailItems = computed(() =>
  (term.value?.customDetail || '').split('\n').map(s => s.trim()).filter(Boolean)
)
// 养生三栏：healthTips 按「起居：…\n饮食：…\n情志运动：…」解析
const healthTipsCols = computed(() =>
  (term.value?.healthTips || '').split('\n').map(s => s.trim()).filter(Boolean)
    .map(line => ({ label: line.split('：')[0], text: line.slice(line.indexOf('：') + 1) }))
)

const SEASON_NAMES = { SPRING: '春', SUMMER: '夏', AUTUMN: '秋', WINTER: '冬' }

async function loadDetail(t) {
  const d = await solarApi.detail(t.id)
  term.value = d.term
  pentads.value = d.pentads
  startDate.value = d.startDate
  endDate.value = d.endDate
  seasonName.value = SEASON_NAMES[d.term.season] || ''
  theme.value = computeTheme(d.term.name, '', '')
  currentPentadIndex.value = 0
  const now = new Date()
  const today = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`
  if (today >= d.startDate && today <= d.endDate) {
    const total = Math.round((new Date(d.endDate) - new Date(d.startDate)) / 86400000) + 1
    const dayIdx = Math.round((new Date(today) - new Date(d.startDate)) / 86400000)
    currentPentadIndex.value = Math.min(2, Math.floor(dayIdx / Math.max(1, Math.round(total / 3))))
  }
  renderChart(d)
}

async function renderChart(d) {
  // 真实 15 天预报，只取落在当前节气区间 [startDate, endDate] 内的日期（字符串比较，YYYY-MM-DD）
  const city = localStorage.getItem('jq_city') || '101010100'
  let days = []
  try {
    const forecast = await weatherApi.forecast(city)
    days = (forecast || []).filter(f => f.date >= d.startDate && f.date <= d.endDate)
  } catch (e) { /* 无预报数据 */ }

  forecastEmpty.value = days.length === 0
  await nextTick()
  if (forecastEmpty.value) {
    chart?.dispose()
    chart = null
    return
  }
  if (!chartEl.value) return
  chart ||= echarts.init(chartEl.value)

  const labels = days.map(f => `${Number(f.date.slice(5, 7))}/${Number(f.date.slice(8, 10))}`)
  // 溪流温度线：朱砂作最高温、青瓷作最低温，墨晕渐变铺底，不复用默认折线样式
  chart.setOption({
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(251,247,236,.96)',
      borderColor: 'rgba(105,82,50,.18)',
      textStyle: { color: '#29241d', fontFamily: '"Noto Serif SC", serif' },
      axisPointer: { type: 'line', lineStyle: { color: 'rgba(168,66,53,.35)' } },
      extraCssText: 'box-shadow: 0 16px 46px -38px rgba(47,39,28,.48); border-radius:.2rem;'
    },
    grid: { left: 34, right: 16, top: 22, bottom: 44 },
    legend: { bottom: 0, itemWidth: 12, itemHeight: 3, textStyle: { color: '#746a5d' } },
    xAxis: {
      type: 'category', data: labels, boundaryGap: false,
      axisLine: { lineStyle: { color: 'rgba(103,82,52,.22)' } },
      axisTick: { show: false },
      axisLabel: { color: '#746a5d', interval: Math.floor(days.length / 6) || 0 }
    },
    yAxis: {
      type: 'value',
      splitNumber: 4,
      axisLabel: { color: '#9a8f80' },
      splitLine: { lineStyle: { color: 'rgba(103,82,52,.1)' } }
    },
    series: [
      { name: '最高温', type: 'line', smooth: true, data: days.map(f => f.tempMax), symbol: 'none',
        lineStyle: { color: '#a84235', width: 2 },
        areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [
          { offset: 0, color: 'rgba(168,66,53,.15)' }, { offset: 1, color: 'rgba(168,66,53,0)' } ] } } },
      { name: '最低温', type: 'line', smooth: true, data: days.map(f => f.tempMin), symbol: 'none',
        lineStyle: { color: '#6f968a', width: 2 },
        areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [
          { offset: 0, color: 'rgba(111,150,138,.13)' }, { offset: 1, color: 'rgba(111,150,138,0)' } ] } } }
    ],
    animationEasing: 'cubicOut',
    animationDuration: 1200
  })
}

async function select(t) {
  loading.value = true
  try { await loadDetail(t) } finally { loading.value = false }
}

function onResize() { chart?.resize() }

onMounted(async () => {
  window.addEventListener('resize', onResize)
  try {
    terms.value = await solarApi.list()
    const current = await solarApi.current()
    await loadDetail(current.term)
  } finally {
    loading.value = false
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  chart?.dispose()
})
</script>
