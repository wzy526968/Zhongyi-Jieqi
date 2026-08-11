<template>
  <div class="glass p-6">
    <div class="flex items-center justify-between mb-4">
      <h2 class="section-title hairline !mb-0">药膳管理</h2>
      <div class="flex gap-2">
        <el-input v-model="keyword" placeholder="搜索…" size="small" style="width: 200px" clearable @keyup.enter="load(1)" />
        <el-button size="small" type="primary" @click="edit(null)">+ 新增</el-button>
      </div>
    </div>
    <div v-loading="loading">
      <el-table :data="records" stripe>
        <el-table-column prop="name" label="名称" min-width="160" />
        <el-table-column prop="mainIngredients" label="主要食材" min-width="220" show-overflow-tooltip />
        <el-table-column prop="suitableCrowd" label="适宜人群" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button size="small" text type="primary" @click="edit(row)">编辑</el-button>
            <el-button size="small" text type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="flex justify-center mt-4">
        <el-pagination background layout="prev, pager, next" :total="total" :page-size="10" :current-page="page" @current-change="load" />
      </div>
    </div>

    <el-dialog v-model="dialog" :title="form.id ? '编辑药膳' : '新增药膳'" width="640px">
      <el-form :model="form" label-width="80px" label-position="left">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="图片URL"><el-input v-model="form.images" placeholder="/recipes/25.jpg 或留空用季节图" /></el-form-item>
        <el-form-item label="主要食材"><el-input v-model="form.mainIngredients" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="烹饪步骤"><el-input v-model="form.cookingSteps" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="适宜人群"><el-input v-model="form.suitableCrowd" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="禁忌人群"><el-input v-model="form.tabooCrowd" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi } from '@/api'

const keyword = ref('')
const records = ref([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)
const dialog = ref(false)
const form = ref({})

async function load(p) {
  loading.value = true
  page.value = p || 1
  try {
    const res = await adminApi.recipes({ keyword: keyword.value, page: page.value, size: 10 })
    records.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function edit(row) {
  form.value = row ? { ...row } : { name: '', images: '', mainIngredients: '', cookingSteps: '', suitableCrowd: '', tabooCrowd: '' }
  dialog.value = true
}

async function save() {
  if (form.value.id) await adminApi.updateRecipe(form.value)
  else await adminApi.createRecipe(form.value)
  dialog.value = false
  ElMessage.success('已保存')
  load(page.value)
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除药膳「${row.name}」？`, '提示')
  await adminApi.deleteRecipe(row.id)
  ElMessage.success('已删除')
  load(page.value)
}

onMounted(() => load(1))
</script>
