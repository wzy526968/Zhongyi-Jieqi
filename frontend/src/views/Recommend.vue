<template>
  <div v-loading="loading" class="page animate-fade-in">
    <!-- 三维参数 -->
    <header class="page-head pb-5">
      <p class="eyebrow mb-3">养生 · 推荐</p>
      <h1 class="page-title">三维养生建议</h1>
      <p class="mt-2 text-sm" style="color: var(--ink-soft)">节气 × 天气 × 体质，三维聚合时令建议</p>
    </header>

    <!-- 信笺：筛选参数 -->
    <section class="song-letter p-6 mb-5">
      <div class="flex flex-wrap items-center gap-4">
        <div class="flex items-center gap-2">
          <span class="text-sm ink-muted">城市</span>
          <el-select v-model="cityCode" size="large" filterable style="width: 170px" @change="load">
            <el-option v-for="c in cities" :key="c.cityCode" :label="c.name" :value="c.cityCode" />
          </el-select>
        </div>
        <div class="flex items-center gap-2">
          <span class="text-sm ink-muted">体质</span>
          <el-select v-model="constitution" size="large" style="width: 170px" @change="load">
            <el-option v-for="(n, k) in typeNames" :key="k" :label="n" :value="k" />
          </el-select>
          <el-button v-if="!hasTest" size="small" text type="primary" @click="$router.push('/constitution')">去自测</el-button>
        </div>
        <div class="ml-auto text-sm ink-muted">
          <template v-if="rec">
            {{ rec.term?.term?.name }} · {{ rec.weather?.cityName }} {{ rec.weather?.text }} {{ Math.round(rec.weather?.temp) }}°C
          </template>
        </div>
      </div>
    </section>

    <!-- 朱批：天气预警 -->
    <div v-if="rec?.warnings?.length" class="mb-5 space-y-2">
      <div v-for="(w, i) in rec.warnings" :key="i" class="glass border-l-4 px-4 py-3 text-sm flex items-center gap-3"
        :style="{ borderLeftColor: '#a84235' }">
        <span class="seal px-1.5 py-0.5 text-[10px] shrink-0">批</span>
        <span class="font-semibold">{{ w.title }}</span>
        <span class="ink-body flex-1">{{ w.advice }}</span>
        <el-button v-if="w.consultEntry" size="small" type="warning" plain @click="$router.push('/consultation/start')">一键问诊</el-button>
      </div>
    </div>

    <!-- 装裱册页：分组建议 -->
    <template v-if="rec">
      <section v-for="(rules, type) in rec.groups" :key="type" class="glass song-panel p-6 mb-5">
        <div class="flex items-center gap-3 mb-4">
          <span class="term-seal term-seal--sm shrink-0" :style="{ color: adviceColors[type] }">{{ typeIcons[type] }}</span>
          <h2 class="font-title text-lg tracking-wider">{{ adviceNames[type] }}</h2>
          <span class="text-xs ink-muted">{{ rules.length }} 条建议</span>
        </div>
        <div class="grid md:grid-cols-2 gap-4">
          <div v-for="r in rules" :key="r.ruleId"
            class="song-choice border border-[var(--line)] rounded-lg p-4 hover:border-[rgba(120,100,70,.3)] transition-colors">
            <div class="font-semibold text-sm mb-2 flex items-center gap-2">
              <span class="w-1.5 h-4 rounded" :style="{ background: theme.primary }" />
              {{ r.title }}
            </div>
            <ul class="text-sm ink-body space-y-1.5">
              <li v-for="(it, i) in r.items" :key="i" class="leading-relaxed pl-1">{{ it }}</li>
            </ul>
            <div v-if="r.tip" class="mt-2 text-xs text-[#8a3a2e] bg-[rgba(168,66,53,.08)] rounded-lg px-2 py-1.5 flex items-start gap-2">
              <span class="shrink-0">批</span>{{ r.tip }}
            </div>
          </div>
        </div>
      </section>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { weatherApi, recommendApi } from '@/api'
import { computeTheme } from '@/theme'

const loading = ref(true)
const cities = ref([])
const cityCode = ref(localStorage.getItem('jq_city') || '101010100')
const constitution = ref(localStorage.getItem('jq_constitution') || 'PINGHE')
const hasTest = ref(!!localStorage.getItem('jq_constitution'))
const rec = ref(null)
const theme = ref(computeTheme('春分', '', ''))

const adviceNames = { CLOTHING: '穿衣指南', DIET: '食疗药膳', ACUPOINT: '重点穴位', ROUTINE: '起居注意', EXERCISE: '导引运动', TRAVEL: '出行参考' }
const typeIcons = { CLOTHING: '衣', DIET: '食', ACUPOINT: '穴', ROUTINE: '居', EXERCISE: '动', TRAVEL: '行' }
const adviceColors = { CLOTHING: '#8A6A4F', DIET: '#A67C2E', ACUPOINT: '#B0473E', ROUTINE: '#6B8299', EXERCISE: '#5E8A62', TRAVEL: '#4A4640' }
const typeNames = { PINGHE: '平和质', QIXU: '气虚质', YANGXU: '阳虚质', YINXU: '阴虚质', TANSHI: '痰湿质', SHIRE: '湿热质', XUEYU: '血瘀质', QIYU: '气郁质', TEBING: '特禀质' }

async function load() {
  loading.value = true
  try {
    rec.value = await recommendApi.recommend({ cityCode: cityCode.value, constitution: constitution.value })
    localStorage.setItem('jq_city', cityCode.value)
    theme.value = computeTheme(rec.value.term?.term?.name || '春分', rec.value.weather?.text, rec.value.weather?.icon)
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  try {
    cities.value = await weatherApi.cities()
    await load()
  } finally {
    loading.value = false
  }
})
</script>
