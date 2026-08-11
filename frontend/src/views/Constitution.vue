<template>
  <div v-loading="loading" class="page animate-fade-in">
    <!-- 结果展示 -->
    <template v-if="result">
      <section class="glass p-8 mb-6 text-center card-lift">
        <div>
          <p class="eyebrow mb-3">体质 · 辨证</p>
          <div class="font-title text-4xl tracking-widest" style="color: var(--ink)">{{ result.constitutionName }}</div>
          <div class="mx-auto mt-4 w-12 h-1 rounded-full" :style="{ background: constitutionColor(result.constitutionType) }"></div>
          <p class="mt-4 max-w-xl mx-auto leading-7" style="color:#5a5244">{{ result.summary }}</p>
        </div>
      </section>
      <!-- 花信风雷达：九瓣体质得分 -->
      <section class="glass p-6 mb-6">
        <h2 class="section-title">九种体质得分</h2>
        <div ref="radarEl" style="height: 320px" />
      </section>
      <div class="flex justify-center gap-3 mb-6">
        <el-button size="large" type="primary" @click="goRecommend">据此获取养生建议</el-button>
        <el-button size="large" plain @click="reset">重新测试</el-button>
      </div>
    </template>

    <!-- 答题：信笺选项 -->
    <template v-else>
      <section class="glass p-6 mb-5 text-center">
        <p class="eyebrow mb-3">体质 · 自测</p>
        <h1 class="page-title">九种体质自测</h1>
        <p class="mt-3 text-sm" style="color: var(--ink-soft)">共 {{ questions.length }} 题，请根据近一年的实际情况作答，无需刻意思考</p>
        <div class="mt-5">
          <el-progress :percentage="progress" :stroke-width="10" :color="'var(--theme-primary)'" />
          <span class="text-xs" style="color: var(--ink-soft)">{{ answered }} / {{ questions.length }}</span>
        </div>
      </section>

      <section v-for="(group, idx) in grouped" :key="idx" class="glass song-panel p-6 mb-5">
        <h2 class="font-title mb-4 flex items-center gap-2 tracking-wider">
          <span class="term-seal term-seal--sm shrink-0" :style="{ color: constitutionColor(group.key) }">{{ group.name.slice(0, 1) }}</span>
          {{ group.name }}
        </h2>
        <div v-for="q in group.items" :key="q.id" class="mb-5">
          <div class="text-sm mb-2">{{ q.question }}</div>
          <div class="grid grid-cols-2 gap-3">
            <button @click="choose(q, 0)"
              class="song-choice p-3 rounded-xl border text-sm text-left transition"
              :class="answers[q.id] === 0 ? 'text-white border-transparent shadow' : 'border-[var(--line)] hover:bg-[rgba(90,75,50,.06)]'"
              :style="answers[q.id] === 0 ? { background: 'var(--theme-primary)' } : {}">
              {{ q.optionA }}
            </button>
            <button @click="choose(q, 1)"
              class="song-choice p-3 rounded-xl border text-sm text-left transition"
              :class="answers[q.id] === 1 ? 'text-white border-transparent shadow' : 'border-[var(--line)] hover:bg-[rgba(90,75,50,.06)]'"
              :style="answers[q.id] === 1 ? { background: 'var(--theme-secondary)' } : {}">
              {{ q.optionB }}
            </button>
          </div>
        </div>
      </section>

      <div class="text-center pb-4">
        <el-button type="primary" size="large" class="px-12" :disabled="answered < questions.length" :loading="submitting" @click="submit">
          {{ answered < questions.length ? `还有 ${questions.length - answered} 题未答` : '提交测试' }}
        </el-button>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { constitutionApi } from '@/api'
import { CONSTITUTION_COLORS } from '@/theme'

const router = useRouter()
const loading = ref(true)
const submitting = ref(false)
const questions = ref([])
const answers = ref({})
const result = ref(null)
const radarEl = ref(null)
let radar

const typeNames = { PINGHE: '平和质', QIXU: '气虚质', YANGXU: '阳虚质', YINXU: '阴虚质', TANSHI: '痰湿质', SHIRE: '湿热质', XUEYU: '血瘀质', QIYU: '气郁质', TEBING: '特禀质' }
const constitutionColor = k => CONSTITUTION_COLORS[k] || '#9aa08a'

const grouped = computed(() => {
  const map = {}
  for (const q of questions.value) (map[q.qType] ||= []).push(q)
  return Object.entries(map).map(([key, items]) => ({ key, name: typeNames[key] || key, items }))
})
const answered = computed(() => Object.keys(answers.value).length)
const progress = computed(() => questions.value.length ? Math.round(answered.value / questions.value.length * 100) : 0)

function choose(q, opt) { answers.value[q.id] = opt }

async function submit() {
  submitting.value = true
  try {
    const list = Object.entries(answers.value).map(([questionId, option]) => ({ questionId: +questionId, option }))
    result.value = await constitutionApi.test({ answers: list })
    localStorage.setItem('jq_constitution', result.value.constitutionType)
    localStorage.setItem('jq_constitution_name', result.value.constitutionName)
    renderRadar()
  } finally {
    submitting.value = false
  }
}

function renderRadar() {
  nextTick(() => {
    if (!radarEl.value) return
    radar ||= echarts.init(radarEl.value)
    const order = ['PINGHE', 'QIXU', 'YANGXU', 'YINXU', 'TANSHI', 'SHIRE', 'XUEYU', 'QIYU', 'TEBING']
    // 花信风：圆盘分色作花瓣，青瓷墨晕填得分面，不复用默认多边形雷达
    radar.setOption({
      backgroundColor: 'transparent',
      tooltip: { backgroundColor: 'rgba(251,247,236,.96)', borderColor: 'rgba(105,82,50,.18)', textStyle: { color: '#29241d', fontFamily: '"Noto Serif SC", serif' } },
      radar: {
        indicator: order.map(k => ({ name: typeNames[k], max: 100 })),
        radius: '62%',
        shape: 'circle',
        splitNumber: 4,
        axisName: { color: '#746a5d', fontFamily: '"Noto Serif SC", serif' },
        axisLine: { lineStyle: { color: 'rgba(103,82,52,.16)' } },
        splitLine: { lineStyle: { color: 'rgba(103,82,52,.16)' } },
        splitArea: { areaStyle: { color: ['rgba(168,201,189,.10)', 'rgba(255,252,244,.5)', 'rgba(168,201,189,.08)', 'rgba(255,252,244,.42)'] } }
      },
      series: [{
        type: 'radar',
        data: [{
          value: order.map(k => result.value.scores?.[k] || 0),
          name: '得分',
          areaStyle: { color: 'rgba(111,150,138,.26)' },
          lineStyle: { color: '#6f968a', width: 1.5 },
          itemStyle: { color: '#6f968a' },
          symbol: 'circle',
          symbolSize: 3
        }]
      }],
      animationEasing: 'cubicOut',
      animationDuration: 1000
    })
  })
}

function goRecommend() {
  router.push('/recommend')
}

function reset() {
  result.value = null
  answers.value = {}
}

function onResize() { radar?.resize() }

onMounted(async () => {
  window.addEventListener('resize', onResize)
  try {
    questions.value = await constitutionApi.questions()
    const mine = await constitutionApi.my().catch(() => null)
    if (mine && mine.constitutionType) result.value = mine
  } finally {
    loading.value = false
  }
  if (result.value) renderRadar()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  radar?.dispose()
})
</script>
