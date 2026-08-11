<template>
  <div class="glass p-6">
    <div class="flex items-center justify-between mb-4">
      <h2 class="section-title hairline !mb-0">药材管理</h2>
      <div class="flex gap-2">
        <el-input v-model="keyword" placeholder="搜索…" size="small" style="width: 200px" clearable @keyup.enter="load(1)" />
        <el-button size="small" type="primary" @click="edit(null)">+ 新增</el-button>
      </div>
    </div>
    <div v-loading="loading">
      <el-table :data="records" stripe>
        <el-table-column prop="name" label="名称" width="90" />
        <el-table-column prop="pinyin" label="拼音" width="110" />
        <el-table-column prop="property" label="性" width="50" />
        <el-table-column prop="flavor" label="味" width="60" />
        <el-table-column prop="efficacy" label="功效" min-width="200" show-overflow-tooltip />
        <el-table-column label="药食同源" width="90">
          <template #default="{ row }">
            <el-tag v-if="row.edible === 1" size="small" type="success">是</el-tag>
            <span v-else class="ink-muted text-xs">否</span>
          </template>
        </el-table-column>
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

    <el-dialog v-model="dialog" :title="form.id ? '编辑药材' : '新增药材'" width="640px">
      <el-form :model="form" label-width="80px" label-position="left">
        <div class="grid grid-cols-2 gap-x-4">
          <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
          <el-form-item label="别名"><el-input v-model="form.aliases" /></el-form-item>
          <el-form-item label="四性"><el-select v-model="form.property" style="width: 100%">
            <el-option v-for="p in ['寒', '热', '温', '凉', '平']" :key="p" :label="`${p}性`" :value="p" />
          </el-select></el-form-item>
          <el-form-item label="五味"><el-input v-model="form.flavor" /></el-form-item>
          <el-form-item label="归经"><el-input v-model="form.meridian" /></el-form-item>
          <el-form-item label="药食同源">
            <el-switch v-model="form.edible" :active-value="1" :inactive-value="0" />
          </el-form-item>
        </div>
        <el-form-item label="功效"><el-input v-model="form.efficacy" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="主治"><el-input v-model="form.indications" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="禁忌"><el-input v-model="form.contraindication" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="冲突组"><el-input v-model="form.conflictGroups" placeholder="如：G_GANCAO,G_FUZI（逗号分隔）" /></el-form-item>
        <el-form-item label="出处"><el-input v-model="form.source" /></el-form-item>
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
    const res = await adminApi.herbs({ keyword: keyword.value, page: page.value, size: 10 })
    records.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function edit(row) {
  form.value = row ? { ...row } : { name: '', aliases: '', property: '平', flavor: '', meridian: '', edible: 0, efficacy: '', indications: '', contraindication: '', conflictGroups: '', source: '' }
  dialog.value = true
}

async function save() {
  if (form.value.id) await adminApi.updateHerb(form.value)
  else await adminApi.createHerb(form.value)
  dialog.value = false
  ElMessage.success('已保存')
  load(page.value)
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除药材「${row.name}」？`, '提示')
  await adminApi.deleteHerb(row.id)
  ElMessage.success('已删除')
  load(page.value)
}

onMounted(() => load(1))
</script>
