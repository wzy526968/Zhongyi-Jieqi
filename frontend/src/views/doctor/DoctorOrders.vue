<template>
  <div class="page animate-fade-in">
    <header class="page-head pb-5">
      <p class="eyebrow mb-3">诊室 · 工作台</p>
      <h1 class="page-title">医生工作台</h1>
    </header>
    <section class="glass p-6 mb-5">
      <el-tabs v-model="status" @tab-change="load(1)">
        <el-tab-pane label="待接诊" name="PENDING" />
        <el-tab-pane label="进行中" name="IN_PROGRESS" />
        <el-tab-pane label="已完成" name="COMPLETED" />
      </el-tabs>
    </section>

    <div v-loading="loading">
      <div v-for="vo in orders" :key="vo.order.id" class="glass p-5 mb-4">
        <div class="flex items-center gap-3 mb-2">
          <el-avatar :size="40" :src="vo.peerAvatar">{{ (vo.peerName || '患').slice(0, 1) }}</el-avatar>
          <div class="flex-1">
            <div class="font-semibold">{{ vo.peerName }}</div>
            <div class="text-xs ink-muted">{{ vo.order.orderNo }} · {{ vo.order.type === 'VIDEO' ? '视频' : '图文' }}问诊</div>
          </div>
          <el-tag :type="statusType[vo.order.status]" effect="dark">{{ statusName[vo.order.status] }}</el-tag>
        </div>
        <div class="text-sm ink-body line-clamp-2 mb-3">{{ vo.order.symptom }}</div>
        <div class="flex justify-end gap-2">
          <el-button v-if="vo.order.status === 'PENDING'" size="small" type="success" @click="accept(vo.order)">接诊</el-button>
          <el-button v-else-if="vo.order.status === 'ACCEPTED'" size="small" type="primary" @click="start(vo.order)">开始问诊</el-button>
          <el-button size="small" type="primary" plain @click="$router.push(`/consultation/room/${vo.order.id}`)">进入诊室</el-button>
          <el-button v-if="vo.order.status === 'IN_PROGRESS'" size="small" type="warning" @click="$router.push(`/doctor/prescription/${vo.order.id}`)">开处方</el-button>
        </div>
      </div>
      <el-empty v-if="!loading && !orders.length" description="暂无该状态订单" />
      <div class="flex justify-center mt-6">
        <el-pagination background layout="prev, pager, next" :total="total" :page-size="10" :current-page="page" @current-change="load" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { consultationApi } from '@/api'

const status = ref('PENDING')
const orders = ref([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)

const statusName = { PENDING: '待接诊', ACCEPTED: '已接诊', IN_PROGRESS: '问诊中', COMPLETED: '已完成', CANCELLED: '已取消' }
const statusType = { PENDING: 'warning', ACCEPTED: 'info', IN_PROGRESS: 'primary', COMPLETED: 'success', CANCELLED: 'info' }

async function load(p) {
  loading.value = true
  page.value = p || 1
  try {
    const res = await consultationApi.doctorOrders({ status: status.value, page: page.value, size: 10 })
    orders.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

async function accept(o) {
  await consultationApi.accept(o.id)
  ElMessage.success('已接诊')
  load(1)
}
async function start(o) {
  await consultationApi.startSession(o.id)
  ElMessage.success('问诊开始')
  load(1)
}

onMounted(() => load(1))
</script>
