<template>
  <div class="page animate-fade-in">
    <header class="page-head relative">
      <img :src="herbImg" alt="" class="absolute right-0 -top-4 w-56 h-40 object-cover rounded-lg opacity-[.12] pointer-events-none" />
      <p class="eyebrow mb-3">本草 · 四性五味</p>
      <h1 class="page-title">中药材百科</h1>
      <p class="mt-3 text-sm max-w-xl" style="color: var(--ink-soft)">支持 汉字 / 拼音 / 首字母 / 别名 检索，如「白术」「baizhu」「bz」</p>
      <div class="mt-6 flex flex-wrap gap-3">
        <el-input v-model="keyword" placeholder="搜索药材…" clearable style="width: 320px" :prefix-icon="Search"
          @keyup.enter="load(1)" @clear="load(1)" />
        <el-button type="primary" :icon="Search" @click="load(1)">搜索</el-button>
        <el-radio-group v-model="edible" @change="load(1)">
          <el-radio-button :label="null">全部</el-radio-button>
          <el-radio-button :label="1">药食同源</el-radio-button>
          <el-radio-button :label="0">纯药材</el-radio-button>
        </el-radio-group>
      </div>
    </header>

    <div v-loading="loading">
      <div class="grid sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-5">
        <router-link v-for="h in records" :key="h.id" :to="`/knowledge/herbs/${h.id}`"
          class="glass p-5 card-hover">
          <div class="flex items-start justify-between mb-2">
            <div>
              <span class="text-lg font-bold font-title">{{ h.name }}</span>
              <el-tag v-if="h.edible === 1" size="small" type="success" class="ml-2">药食同源</el-tag>
            </div>
            <span class="w-7 h-7 rounded-full flex items-center justify-center text-xs text-white font-title shrink-0"
              :style="{ background: propertyColor(h.property) }">{{ h.property }}</span>
          </div>
          <div class="text-xs mb-2" style="color: var(--ink-soft)">{{ h.pinyin }}</div>
          <div class="text-sm line-clamp-2 leading-relaxed h-10" style="color: #5a5244">{{ h.efficacy }}</div>
          <div class="mt-3 flex gap-2 flex-wrap text-xs">
            <el-tag size="small" effect="plain">{{ h.property }}性</el-tag>
            <el-tag v-if="h.flavor" size="small" effect="plain" type="info">{{ h.flavor }}</el-tag>
            <el-tag v-if="h.conflictGroups" size="small" effect="plain" type="danger">有用药禁忌</el-tag>
          </div>
        </router-link>
      </div>
      <el-empty v-if="!loading && !records.length" description="未找到相关药材" />
      <div class="flex justify-center mt-8">
        <el-pagination background layout="prev, pager, next" :total="total" :page-size="size" :current-page="page"
          @current-change="load" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { knowledgeApi } from '@/api'
import { PROPERTY_COLORS } from '@/theme'
import herbImg from '@/assets/knowledge/herb.jpg'

const keyword = ref('')
const edible = ref(null)
const records = ref([])
const total = ref(0)
const page = ref(1)
const size = 12
const loading = ref(false)

const propertyColor = p => PROPERTY_COLORS[p] || '#9aa08a'

async function load(p) {
  loading.value = true
  page.value = p || 1
  try {
    const res = await knowledgeApi.herbs({ keyword: keyword.value, edible: edible.value, page: page.value, size })
    records.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

onMounted(() => load(1))
</script>
