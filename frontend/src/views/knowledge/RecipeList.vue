<template>
  <div class="page animate-fade-in">
    <header class="page-head relative">
      <img :src="recipeImg" alt="" class="absolute right-0 -top-4 w-60 h-40 object-cover rounded-lg opacity-[.14] pointer-events-none" />
      <p class="eyebrow mb-3">四时 · 食养</p>
      <h1 class="page-title">节气药膳食谱</h1>
      <p class="mt-3 text-sm max-w-xl" style="color: var(--ink-soft)">应时而食，以味养身</p>
      <div class="mt-6 flex flex-wrap gap-3">
        <el-input v-model="keyword" placeholder="搜索药膳…" clearable style="width: 280px" :prefix-icon="Search"
          @keyup.enter="load(1)" @clear="load(1)" />
        <el-button type="primary" :icon="Search" @click="load(1)">搜索</el-button>
      </div>
    </header>

    <!-- 24 节气切换条 -->
    <div class="glass p-4 mb-6">
      <div class="flex gap-2 flex-wrap">
        <button v-for="t in terms" :key="t.id" @click="selectTerm(t)"
          class="px-3 py-2 rounded-lg text-sm transition flex items-center gap-2 border"
          :class="t.id === termId ? 'text-white !border-transparent' : 'border-[var(--line)] hover:bg-[rgba(90,75,50,.06)]'"
          :style="t.id === termId ? { background: themeFor(t).primary } : {}">
          <span class="term-seal term-seal--sm" :style="t.id === termId
            ? { color: '#fff', background: 'transparent', borderColor: 'rgba(255,255,255,.7)', boxShadow: 'none' }
            : { color: themeFor(t).primary }">{{ termCharOf(t.termKey) }}</span>
          {{ t.name }}
        </button>
      </div>
      <div class="mt-3 text-sm" style="color: var(--ink-soft)">
        {{ currentTerm ? `「${currentTerm.name} · 时令药膳」` : '全部节气药膳' }}
        <span v-if="!loading"> · 共 {{ total }} 道</span>
      </div>
    </div>

    <div v-loading="loading">
      <div class="grid md:grid-cols-2 xl:grid-cols-3 gap-5">
        <router-link v-for="r in records" :key="r.id" :to="`/knowledge/recipes/${r.id}`"
          class="glass overflow-hidden card-hover">
          <div class="h-32 overflow-hidden">
            <img :src="cardImg(r)" alt="" loading="lazy" class="w-full h-full object-cover" @error="e => (e.target.src = seasonImgOf(r))" />
          </div>
          <div class="p-5">
            <div class="flex items-center justify-between mb-2">
              <span class="text-lg font-bold font-title">{{ r.name }}</span>
              <span class="seal px-2 py-0.5 text-[10px] shrink-0">{{ termSealChar(r) }}</span>
            </div>
            <div class="text-sm line-clamp-2 leading-relaxed mb-3" style="color:#5a5244">{{ r.mainIngredients }}</div>
            <div class="text-xs line-clamp-2 mb-3" style="color: var(--ink-soft)">适合：{{ r.suitableCrowd }}</div>
            <div class="flex gap-2">
              <el-tag v-if="r.suitableCrowd" size="small" type="success" effect="plain">适宜</el-tag>
              <el-tag v-if="r.tabooCrowd" size="small" type="danger" effect="plain">有禁忌人群</el-tag>
            </div>
          </div>
        </router-link>
      </div>
      <el-empty v-if="!loading && !records.length" description="暂无药膳" />
      <div class="flex justify-center mt-8">
        <el-pagination background layout="prev, pager, next" :total="total" :page-size="size" :current-page="page"
          @current-change="load" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { knowledgeApi, solarApi } from '@/api'
import { SEASON_CHAR, TERM_THEMES, termCharOf } from '@/theme'
import recipeImg from '@/assets/knowledge/recipe.jpg'
import springImg from '@/assets/season/spring.jpg'
import summerImg from '@/assets/season/summer.jpg'
import autumnImg from '@/assets/season/autumn.jpg'
import winterImg from '@/assets/season/winter.jpg'

const keyword = ref('')
const termId = ref(null)
const terms = ref([])
const records = ref([])
const total = ref(0)
const page = ref(1)
const size = 9
const loading = ref(false)

const seasonImgs = { SPRING: springImg, SUMMER: summerImg, AUTUMN: autumnImg, WINTER: winterImg }
const seasonChars = { SPRING: '春', SUMMER: '夏', AUTUMN: '秋', WINTER: '冬' }

// 后端列表接口返回 TcmDietRecipe 实体，无 termId 字段 → 用当前选中节气兜底，
// 否则每张卡片 termOf 恒空、全部 fallback 到同一张季节图。
function termOf(r) {
  const t = terms.value.find(x => x.id === (r.termId || termId.value))
  return t?.season || ''
}

function cardImg(r) {
  return r.images || seasonImgOf(r)
}

function seasonImgOf(r) {
  return seasonImgs[termOf(r)] || springImg
}

function seasonChar(r) {
  return seasonChars[termOf(r)] || SEASON_CHAR.spring
}

function termSealChar(r) {
  const t = terms.value.find(x => x.id === (r.termId || termId.value))
  return t?.termKey ? termCharOf(t.termKey) : seasonChar(r)
}

function themeFor(t) {
  return TERM_THEMES[t.termKey] || TERM_THEMES.chunfen
}

const currentTerm = computed(() => terms.value.find(x => x.id === termId.value) || null)

function selectTerm(t) {
  termId.value = t.id
  load(1)
}

async function load(p) {
  loading.value = true
  page.value = p || 1
  try {
    const res = await knowledgeApi.recipes({ keyword: keyword.value, termId: termId.value, page: page.value, size })
    records.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  terms.value = await solarApi.list()
  try {
    const cur = await solarApi.current()
    termId.value = cur.term.id
  } catch (e) { /* 保持全部 */ }
  await load(1)
})
</script>
