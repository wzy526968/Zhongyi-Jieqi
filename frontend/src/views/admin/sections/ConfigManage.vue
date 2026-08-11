<template>
  <div class="glass p-6">
    <h2 class="section-title hairline">系统配置</h2>
    <div v-loading="loading" class="max-w-xl">
      <div v-for="c in configs" :key="c.configKey" class="flex items-center gap-3 mb-3">
        <div class="w-44 shrink-0">
          <div class="text-sm font-medium">{{ labelOf(c.configKey) }}</div>
          <div class="text-xs ink-muted">{{ c.remark }}</div>
        </div>
        <el-input v-model="c.configValue" :placeholder="c.configKey" />
      </div>
      <el-button type="primary" @click="save">保存配置</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/api'

const configs = ref([])
const loading = ref(true)

const labelOf = key => ({
  'weather.qweather.key': '和风天气 Key',
  'weather.qweather.encrypt': '国密加密',
  'app.default.city': '默认城市'
}[key] || key)

async function save() {
  const map = {}
  for (const c of configs.value) map[c.configKey] = c.configValue
  await adminApi.updateConfigs(map)
  ElMessage.success('已保存')
}

onMounted(async () => {
  configs.value = await adminApi.configs()
  loading.value = false
})
</script>
