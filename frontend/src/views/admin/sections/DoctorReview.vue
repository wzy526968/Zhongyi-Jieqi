<template>
  <div class="glass p-6">
    <div class="flex items-center justify-between mb-4">
      <h2 class="section-title hairline !mb-0">医生审核</h2>
      <el-radio-group v-model="filter" size="small" @change="load(1)">
        <el-radio-button label="PENDING">待审核</el-radio-button>
        <el-radio-button label="APPROVED">已通过</el-radio-button>
        <el-radio-button label="REJECTED">已拒绝</el-radio-button>
      </el-radio-group>
    </div>
    <div v-loading="loading">
      <el-table :data="records" stripe>
        <el-table-column label="医生" min-width="120">
          <template #default="{ row }">
            <div class="font-semibold">{{ row.profile.realName }}</div>
            <div class="text-xs ink-muted">{{ row.user.nickname }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="profile.title" label="职称" width="110" />
        <el-table-column prop="profile.hospital" label="医院" min-width="130" />
        <el-table-column prop="profile.dept" label="科室" width="90" />
        <el-table-column prop="profile.specialty" label="擅长" min-width="180" show-overflow-tooltip />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <template v-if="row.profile.reviewStatus === 'PENDING'">
              <el-button size="small" type="success" @click="review(row, true)">通过</el-button>
              <el-button size="small" type="danger" @click="reject(row)">拒绝</el-button>
            </template>
            <span v-else class="text-xs ink-muted">{{ row.profile.reviewRemark || (row.profile.reviewStatus === 'APPROVED' ? '已通过' : '已拒绝') }}</span>
          </template>
        </el-table-column>
      </el-table>
      <div class="flex justify-center mt-4">
        <el-pagination background layout="prev, pager, next" :total="total" :page-size="10" :current-page="page" @current-change="load" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '@/api'

const filter = ref('PENDING')
const records = ref([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)

async function load(p) {
  loading.value = true
  page.value = p || 1
  try {
    const res = await adminApi.doctors({ status: filter.value, page: page.value, size: 10 })
    records.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

async function review(row, approve) {
  await adminApi.reviewDoctor(row.profile.id, approve, '')
  ElMessage.success('审核通过')
  load(page.value)
}

async function reject(row) {
  const { value } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝申请')
  await adminApi.reviewDoctor(row.profile.id, false, value || '')
  ElMessage.success('已拒绝')
  load(page.value)
}

onMounted(() => load(1))
</script>
