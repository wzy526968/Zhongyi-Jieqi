<template>
  <div v-loading="loading" class="page animate-fade-in">
    <template v-if="herb">
      <el-page-header @back="$router.back()" class="mb-6">
        <template #content>
          <span class="font-title text-lg">{{ herb.name }}</span>
          <span class="text-sm ml-2" style="color: var(--ink-soft)">{{ herb.pinyin }} · {{ herb.aliases || '无别名' }}</span>
        </template>
      </el-page-header>

      <section class="glass p-6 mb-6">
        <div class="flex flex-wrap gap-2 mb-5">
          <el-tag size="large" effect="dark">{{ herb.property }}性</el-tag>
          <el-tag v-if="herb.flavor" size="large" effect="plain">{{ herb.flavor }}</el-tag>
          <el-tag v-if="herb.meridian" size="large" effect="plain" type="info">归经：{{ herb.meridian }}</el-tag>
          <el-tooltip v-if="herb.edible === 1 && herb.edibleNote" :content="herb.edibleNote" placement="top">
            <el-tag size="large" type="success" effect="dark" style="cursor: help">药食同源</el-tag>
          </el-tooltip>
          <el-tag v-else-if="herb.edible === 1" size="large" type="success" effect="dark">药食同源</el-tag>
          <el-tooltip v-if="herb.edibleNote && herb.edible !== 1" :content="herb.edibleNote" placement="top">
            <el-tag size="large" type="warning" effect="plain" style="cursor: help">非药食同源</el-tag>
          </el-tooltip>
          <el-tag v-if="herb.conflictGroups" size="large" type="danger">涉及十八反十九畏</el-tag>
        </div>
        <div class="grid md:grid-cols-2 gap-6 text-sm">
          <div>
            <h3 class="section-title">功效</h3>
            <p class="leading-7" style="color:#5a5244">{{ herb.efficacy }}</p>
          </div>
          <div>
            <h3 class="section-title">主治</h3>
            <p class="leading-7" style="color:#5a5244">{{ herb.indications }}</p>
          </div>
          <div>
            <h3 class="section-title" style="color:#9a2b2b">用药禁忌</h3>
            <p class="leading-7" style="color:#5a5244">{{ herb.contraindication || '无明确记载禁忌' }}</p>
          </div>
          <div>
            <h3 class="section-title">出处</h3>
            <p class="leading-7" style="color:#5a5244">{{ herb.source || '历代本草' }}</p>
          </div>
        </div>
      </section>

      <!-- 扩充详情：现代研究 / 用法用量 / 饮食忌口 / 药膳搭配 -->
      <section class="glass p-6 mb-6">
        <div class="grid md:grid-cols-2 gap-6 text-sm">
          <div v-if="herb.modernResearch">
            <h3 class="section-title">现代研究</h3>
            <p class="leading-7" style="color:#5a5244">{{ herb.modernResearch }}</p>
          </div>
          <div v-if="herb.usageDosage">
            <h3 class="section-title" style="color:#2f5d3a">用法用量</h3>
            <p class="leading-7" style="color:#5a5244">{{ herb.usageDosage }}</p>
          </div>
          <div v-if="herb.dietaryTaboos">
            <h3 class="section-title" style="color:#9a2b2b">饮食忌口</h3>
            <p class="leading-7" style="color:#5a5244">{{ herb.dietaryTaboos }}</p>
          </div>
          <div v-if="herb.dietaryPairing">
            <h3 class="section-title">药膳搭配</h3>
            <p class="leading-7" style="color:#5a5244">{{ herb.dietaryPairing }}</p>
          </div>
        </div>
        <div v-if="herb.safetyTips" class="mt-4 text-xs text-[#8a3a2e] bg-[rgba(168,66,53,.08)] rounded-lg px-3 py-2 leading-relaxed">
          <span class="seal px-1 py-0.5 mr-1">批</span>{{ herb.safetyTips }}
        </div>
      </section>

      <!-- 历史文化典故 -->
      <section v-if="herb.culturalStory" class="glass p-6 mb-6">
        <h3 class="section-title">历史文化典故</h3>
        <p class="leading-7 text-sm mt-2" style="color:#5a5244">{{ herb.culturalStory }}</p>
      </section>

      <section class="glass p-6">
        <h3 class="section-title">包含此药材的药膳</h3>
        <div class="flex flex-wrap gap-2">
          <router-link v-for="r in relatedRecipes" :key="r.id" :to="`/knowledge/recipes/${r.id}`"
            class="px-3 py-2 rounded-lg well well-hover text-sm transition">{{ r.name }}</router-link>
          <span v-if="!relatedRecipes.length" class="text-sm" style="color: var(--ink-soft)">暂无关联药膳</span>
        </div>
      </section>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { knowledgeApi } from '@/api'

const route = useRoute()
const loading = ref(true)
const herb = ref(null)
const relatedRecipes = ref([])

onMounted(async () => {
  try {
    // 并行加载：药材详情 + 包含该药材的药膳（后端一条查询）
    const [h, rs] = await Promise.all([
      knowledgeApi.herb(route.params.id),
      knowledgeApi.herbRecipes(route.params.id).catch(() => [])
    ])
    herb.value = h
    relatedRecipes.value = rs || []
  } finally {
    loading.value = false
  }
})
</script>
