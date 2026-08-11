<template>
  <div class="glass p-6">
    <h2 class="section-title hairline">节气内容维护</h2>
    <div v-loading="loading">
      <div class="grid sm:grid-cols-3 lg:grid-cols-4 gap-3 mb-5">
        <button v-for="t in terms" :key="t.id" @click="select(t)"
          class="song-nav-item p-3 text-left transition-colors border border-[rgba(105,82,50,.14)]"
          :class="current?.id === t.id ? 'is-active' : 'hover:border-[rgba(105,82,50,.28)]'">
          <span class="relative z-10 block font-semibold">{{ t.name }}</span>
          <span class="relative z-10 block text-xs ink-muted">{{ t.monthSpan }}</span>
        </button>
      </div>

      <el-form v-if="current" :model="form" label-width="80px" label-position="left" class="max-w-2xl">
        <el-form-item label="节气名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="时间跨度"><el-input v-model="form.monthSpan" /></el-form-item>
        <el-form-item label="时令短句"><el-input v-model="form.custom" /></el-form-item>
        <el-form-item label="简介"><el-input v-model="form.intro" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="由来"><el-input v-model="form.origin" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="诗词"><el-input v-model="form.poem" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="图标名"><el-input v-model="form.iconName" placeholder="如：lichun" /></el-form-item>
        <el-button type="primary" @click="save">保存修改</el-button>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi, solarApi } from '@/api'

const terms = ref([])
const current = ref(null)
const form = ref({})
const loading = ref(true)

function select(t) {
  current.value = t
  form.value = {
    id: t.id,
    name: t.name,
    monthSpan: t.monthSpan,
    custom: t.custom,
    intro: t.intro,
    origin: t.origin,
    poem: t.poem,
    iconName: t.iconName
  }
}

async function save() {
  await adminApi.updateTerm(current.value.id, form.value)
  ElMessage.success('已保存')
  current.value = { ...current.value, ...form.value }
}

onMounted(async () => {
  terms.value = await solarApi.list()
  loading.value = false
  select(terms.value.find(t => new Date().getMonth() >= 1) || terms.value[0])
})
</script>
