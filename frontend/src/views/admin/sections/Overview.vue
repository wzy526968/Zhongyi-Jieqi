<template>
  <div class="glass p-6">
    <h2 class="section-title hairline">数据总览</h2>
    <div v-loading="loading" class="grid grid-cols-2 md:grid-cols-3 gap-4">
      <div v-for="(v, k) in stats" :key="k" class="well p-5 text-center card-hover">
        <div class="text-3xl font-bold gradient-text">{{ v }}</div>
        <div class="text-sm ink-muted mt-1">{{ labels[k] }}</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { adminApi } from '@/api'

const stats = ref({})
const labels = { userCount: '注册用户', doctorCount: '认证医生', consultationCount: '问诊总数', prescriptionCount: '处方数', postCount: '社区帖子', checkInCount: '打卡次数' }
const loading = ref(true)

onMounted(async () => {
  try { stats.value = await adminApi.stats() } finally { loading.value = false }
})
</script>
