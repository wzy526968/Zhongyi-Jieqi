<template>
  <div class="page animate-fade-in">
    <header class="page-head">
      <p class="eyebrow mb-3">杏林 · 医家</p>
      <h1 class="page-title">认证名医</h1>
      <p class="mt-3 text-sm" style="color: var(--ink-soft)">均为中医治未病 / 节气养生方向的认证医师</p>
    </header>

    <div v-loading="loading">
      <div class="grid md:grid-cols-2 xl:grid-cols-3 gap-5">
        <div v-for="d in doctors" :key="d.profileId" class="glass p-6 card-hover">
          <div class="flex items-center gap-3 mb-4">
            <el-avatar :size="48" :src="d.avatar">{{ (d.nickname || d.realName || '医').slice(0, 1) }}</el-avatar>
            <div>
              <div class="font-bold font-title">{{ d.realName }}</div>
              <div class="text-xs" style="color: var(--ink-soft)">{{ d.title }}</div>
            </div>
            <el-tag v-if="d.hospital" size="small" type="success" class="ml-auto">{{ d.hospital }}</el-tag>
          </div>
          <div class="text-sm leading-relaxed mb-4" style="color:#5a5244">
            {{ d.dept }} · {{ d.specialty }}
          </div>
          <div class="flex justify-end">
            <el-button type="primary" plain size="small" @click="$router.push({ path: '/consultation/start', query: { doctorId: d.userId } })">
              发起问诊
            </el-button>
          </div>
        </div>
      </div>
      <el-empty v-if="!loading && !doctors.length" description="暂无认证医生" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { authApi } from '@/api'

const loading = ref(true)
const doctors = ref([])

onMounted(async () => {
  try {
    const res = await authApi.doctors()
    doctors.value = res || []
  } finally {
    loading.value = false
  }
})
</script>
