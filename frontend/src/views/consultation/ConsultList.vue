<template>
  <div class="page animate-fade-in">
    <header class="page-head flex items-end justify-between flex-wrap gap-4">
      <div>
        <p class="eyebrow mb-3">问诊 · 记录</p>
        <h1 class="page-title">我的问诊</h1>
      </div>
      <el-button type="primary" @click="$router.push('/consultation/start')">发起新问诊</el-button>
    </header>

    <div v-loading="loading">
      <div v-for="vo in orders" :key="vo.order.id" class="glass p-5 mb-4 card-hover">
        <div class="flex items-center gap-3 mb-2">
          <el-avatar :size="40" :src="vo.peerAvatar">{{ (vo.peerName || '?').slice(0, 1) }}</el-avatar>
          <div class="flex-1">
            <div class="font-semibold">{{ vo.peerName }}</div>
            <div class="text-xs" style="color: var(--ink-soft)">{{ vo.order.orderNo }}</div>
          </div>
          <el-tag :type="statusType[vo.order.status]" effect="dark">{{ statusName[vo.order.status] }}</el-tag>
        </div>
        <div class="text-sm line-clamp-2 mb-2" style="color:#5a5244">{{ vo.order.symptom }}</div>
        <div class="flex items-center justify-between">
          <span class="text-xs" style="color: var(--ink-soft)">{{ vo.order.createTime?.replace('T', ' ').slice(0, 16) }}</span>
          <div class="flex gap-2">
            <el-button size="small" type="primary" @click="$router.push(`/consultation/room/${vo.order.id}`)">
              {{ vo.order.status === 'PENDING' && isPatient(vo) ? '等待接诊' : '进入诊室' }}
            </el-button>
          </div>
        </div>
      </div>
      <el-empty v-if="!loading && !orders.length" description="暂无问诊记录">
        <el-button type="primary" plain @click="$router.push('/consultation/start')">去问诊</el-button>
      </el-empty>
      <div class="flex justify-center mt-8">
        <el-pagination background layout="prev, pager, next" :total="total" :page-size="10" :current-page="page" @current-change="load" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { consultationApi } from '@/api'

const user = useUserStore()
const orders = ref([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)

const statusName = { PENDING: '待接诊', ACCEPTED: '已接诊', IN_PROGRESS: '问诊中', COMPLETED: '已完成', CANCELLED: '已取消' }
const statusType = { PENDING: 'warning', ACCEPTED: 'info', IN_PROGRESS: 'primary', COMPLETED: 'success', CANCELLED: 'info' }

const isPatient = vo => user.info?.id === vo.order.patientId

async function load(p) {
  loading.value = true
  page.value = p || 1
  try {
    const res = await consultationApi.my({ page: page.value, size: 10 })
    orders.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

onMounted(() => load(1))
</script>
