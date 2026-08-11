<template>
  <div v-loading="loading" class="page animate-fade-in">
    <template v-if="detail">
      <el-page-header @back="$router.back()" class="mb-5">
        <template #content>
          <span class="font-title text-lg">{{ detail.recipe.name }}</span>
        </template>
        <template #extra>
          <div class="flex gap-2">
            <el-button :disabled="currentIndex <= 0" @click="go(currentIndex - 1)">上一道</el-button>
            <el-button :disabled="currentIndex >= siblings.length - 1 || currentIndex < 0" type="primary" plain
              @click="go(currentIndex + 1)">下一道</el-button>
          </div>
        </template>
      </el-page-header>

      <!-- 季节照片横幅 -->
      <section class="rounded-lg overflow-hidden mb-6 card-lift relative">
        <img :src="bannerImg" alt="" class="w-full h-52 md:h-64 object-cover" @error="e => (e.target.src = seasonImg)" />
        <div class="absolute inset-0" :style="{ background: 'linear-gradient(100deg, rgba(20,20,18,.72) 0%, rgba(20,20,18,.2) 60%, transparent 100%)' }"></div>
        <div class="absolute bottom-0 p-6 md:p-8 text-white">
          <div class="seal px-2.5 py-0.5 text-xs !border-white/70 !text-white mb-3">{{ seasonChar }} · 时令</div>
          <div class="font-title text-3xl md:text-4xl tracking-widest">{{ detail.recipe.name }}</div>
          <div class="mt-2 text-sm opacity-90 flex gap-2 flex-wrap">
            <el-tag v-for="t in detail.solarTerms" :key="t.id" size="small" class="!bg-white/25 !border-transparent">{{ t.name }}</el-tag>
          </div>
        </div>
      </section>

      <div class="grid md:grid-cols-2 gap-5 mb-6">
        <section class="glass p-6">
          <h3 class="section-title">主要食材</h3>
          <p class="text-sm leading-7" style="color:#5a5244">{{ detail.recipe.mainIngredients }}</p>
        </section>
        <section class="glass p-6">
          <h3 class="section-title">烹饪步骤</h3>
          <ol class="text-sm space-y-2" style="color:#5a5244">
            <li v-for="(s, i) in steps" :key="i" class="flex gap-2">
              <span class="w-5 h-5 rounded-lg flex items-center justify-center text-xs text-white shrink-0" :style="{ background: 'var(--theme-primary)' }">{{ i + 1 }}</span>
              {{ s }}
            </li>
          </ol>
        </section>
        <section class="glass p-6">
          <h3 class="section-title" style="color:#2d6a3f">适宜人群</h3>
          <p class="text-sm leading-7" style="color:#5a5244">{{ detail.recipe.suitableCrowd }}</p>
        </section>
        <section class="glass p-6">
          <h3 class="section-title" style="color:#9a2b2b">禁忌人群</h3>
          <p class="text-sm leading-7" style="color:#5a5244">{{ detail.recipe.tabooCrowd || '无明显禁忌' }}</p>
        </section>
      </div>

      <section v-if="detail.herbs?.length" class="glass p-6">
        <h3 class="section-title">涉及药材</h3>
        <div class="flex flex-wrap gap-2">
          <router-link v-for="h in detail.herbs" :key="h.id" :to="`/knowledge/herbs/${h.id}`"
            class="px-3 py-2 rounded-lg well well-hover text-sm transition">
            {{ h.name }} <span class="text-xs" style="color: var(--ink-soft)">{{ h.property }}性</span>
          </router-link>
        </div>
      </section>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { knowledgeApi } from '@/api'
import { SEASON_CHAR } from '@/theme'
import springImg from '@/assets/season/spring.jpg'
import summerImg from '@/assets/season/summer.jpg'
import autumnImg from '@/assets/season/autumn.jpg'
import winterImg from '@/assets/season/winter.jpg'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const detail = ref(null)
/** 同节气药膳 id 列表，用于上一道/下一道切换 */
const siblings = ref([])
const currentIndex = ref(-1)

const seasonImgs = { SPRING: springImg, SUMMER: summerImg, AUTUMN: autumnImg, WINTER: winterImg }
const seasonChars = { SPRING: '春', SUMMER: '夏', AUTUMN: '秋', WINTER: '冬' }

const season = computed(() => detail.value?.solarTerms?.[0]?.season || '')
const seasonImg = computed(() => seasonImgs[season.value] || springImg)
const bannerImg = computed(() => detail.value?.recipe?.images || seasonImg.value)
const seasonChar = computed(() => seasonChars[season.value] || SEASON_CHAR.spring)

const steps = computed(() => {
  const raw = detail.value?.recipe?.cookingSteps || ''
  return raw.split(/[；;\n]/).map(s => s.trim().replace(/^\d+[.、]\s*/, '')).filter(Boolean)
})

async function loadDetail() {
  loading.value = true
  try {
    detail.value = await knowledgeApi.recipe(route.params.id)
    const tid = detail.value?.solarTerms?.[0]?.id
    if (tid) {
      const res = await knowledgeApi.recipes({ termId: tid, size: 100 })
      siblings.value = res.records.map(r => r.id)
      currentIndex.value = siblings.value.indexOf(Number(route.params.id))
    } else {
      siblings.value = []
      currentIndex.value = -1
    }
  } finally {
    loading.value = false
  }
}

function go(i) {
  const id = siblings.value[i]
  if (id) router.push(`/knowledge/recipes/${id}`)
}

onMounted(loadDetail)
watch(() => route.params.id, loadDetail)
</script>
