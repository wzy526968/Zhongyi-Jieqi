<template>
  <div class="glass p-6">
    <div class="flex items-center justify-between mb-4">
      <h2 class="section-title hairline !mb-0">养生规则配置器</h2>
      <el-button size="small" type="primary" @click="edit(null)">+ 新增规则</el-button>
    </div>
    <div v-loading="loading">
      <el-table :data="records" stripe size="small">
        <el-table-column prop="id" label="ID" width="55" />
        <el-table-column label="节气" width="80">
          <template #default="{ row }"><span>{{ termName(row.termId) }}</span></template>
        </el-table-column>
        <el-table-column label="体质" width="80">
          <template #default="{ row }"><span>{{ consName(row.constitution) }}</span></template>
        </el-table-column>
        <el-table-column label="类型" width="90">
          <template #default="{ row }">{{ adviceNames[row.adviceType] }}</template>
        </el-table-column>
        <el-table-column prop="priority" label="权重" width="60" />
        <el-table-column label="天气条件" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ weatherText(row.weatherCondition) }}</template>
        </el-table-column>
        <el-table-column label="标题" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">{{ contentTitle(row.content) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="70">
          <template #default="{ row }">
            <el-switch v-model="row.enabled" :active-value="1" :inactive-value="0" size="small" @change="toggle(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="110" fixed="right">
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

    <el-dialog v-model="dialog" title="规则编辑" width="640px">
      <el-form :model="form" label-width="90px" label-position="left">
        <div class="grid grid-cols-3 gap-x-3">
          <el-form-item label="节气">
            <el-select v-model="form.termId" clearable placeholder="通用" style="width: 100%">
              <el-option v-for="t in terms" :key="t.id" :label="t.name" :value="t.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="体质">
            <el-select v-model="form.constitution" clearable placeholder="通用" style="width: 100%">
              <el-option v-for="(n, k) in types" :key="k" :label="n" :value="k" />
            </el-select>
          </el-form-item>
          <el-form-item label="建议类型">
            <el-select v-model="form.adviceType" style="width: 100%">
              <el-option v-for="(n, k) in adviceNames" :key="k" :label="n" :value="k" />
            </el-select>
          </el-form-item>
        </div>
        <div class="grid grid-cols-2 gap-x-3">
          <el-form-item label="权重"><el-input-number v-model="form.priority" :min="1" :max="100" style="width: 100%" /></el-form-item>
          <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        </div>
        <el-form-item label="天气条件">
          <el-input v-model="weatherStr" type="textarea" :rows="3" placeholder='JSON，如 {"tempMin":-5,"tempMax":10,"humidityMax":60}，null/空表示不限。字段：tempMin/tempMax/humidityMin/humidityMax/windLevelMax/aqiMax/uvMax' />
        </el-form-item>
        <el-form-item label="建议条目">
          <el-input v-model="itemsStr" type="textarea" :rows="4" placeholder="每行一条建议，如：&#10;穿羽绒服保暖&#10;晨起喝姜枣茶" />
        </el-form-item>
        <el-form-item label="温馨提示">
          <el-input v-model="form.tip" />
        </el-form-item>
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
import { adminApi, solarApi } from '@/api'

const terms = ref([])
const records = ref([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)
const dialog = ref(false)
const form = ref({})
const weatherStr = ref('')
const itemsStr = ref('')

const types = { PINGHE: '平和质', QIXU: '气虚质', YANGXU: '阳虚质', YINXU: '阴虚质', TANSHI: '痰湿质', SHIRE: '湿热质', XUEYU: '血瘀质', QIYU: '气郁质', TEBING: '特禀质' }
const adviceNames = { CLOTHING: '穿衣指南', DIET: '食疗药膳', ACUPOINT: '重点穴位', ROUTINE: '起居注意', EXERCISE: '导引运动', TRAVEL: '出行参考' }

const termName = id => terms.value.find(t => t.id === id)?.name || '通用'
const consName = c => c ? (types[c] || c) : '通用'

function weatherText(json) {
  try {
    const w = typeof json === 'string' ? JSON.parse(json) : json
    if (!w || !Object.keys(w).length) return '不限'
    return Object.entries(w).map(([k, v]) => `${k}=${v}`).join(' ')
  } catch { return '不限' }
}

async function load(p) {
  loading.value = true
  page.value = p || 1
  try {
    const res = await adminApi.rules({ page: page.value, size: 10 })
    records.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function parseContent(c) {
  try {
    const obj = typeof c === 'string' ? JSON.parse(c) : c
    return { title: obj?.title || '', items: Array.isArray(obj?.items) ? obj.items : [], tip: obj?.tip || '' }
  } catch { return { title: '', items: [], tip: '' } }
}

function contentTitle(c) {
  return parseContent(c).title || '养生建议'
}

function edit(row) {
  if (row) {
    form.value = { ...row }
    weatherStr.value = typeof row.weatherCondition === 'string' ? row.weatherCondition : JSON.stringify(row.weatherCondition || {})
    const parsed = parseContent(row.content)
    form.value.title = parsed.title
    form.value.tip = parsed.tip
    itemsStr.value = parsed.items.join('\n')
    form.value.enabled = row.enabled ?? 1
  } else {
    form.value = { termId: null, constitution: null, adviceType: 'DIET', priority: 50, title: '', tip: '', enabled: 1 }
    weatherStr.value = ''
    itemsStr.value = ''
  }
  dialog.value = true
}

async function save() {
  let weather, items
  try {
    weather = weatherStr.value.trim() ? JSON.parse(weatherStr.value) : null
  } catch { return ElMessage.warning('天气条件必须是合法 JSON') }
  items = itemsStr.value.split('\n').map(s => s.trim()).filter(Boolean)
  if (!form.value.title || !items.length) return ElMessage.warning('请填写标题和建议条目')
  // 后端存 JSON 字符串字段；content 结构 {title, items, tip}
  const { title, tip, ...rest } = form.value
  const payload = { ...rest, weatherCondition: weather ? JSON.stringify(weather) : null, content: JSON.stringify({ title, items, tip }) }
  if (payload.id) await adminApi.updateRule(payload)
  else await adminApi.createRule(payload)
  dialog.value = false
  ElMessage.success('已保存')
  load(page.value)
}

async function toggle(row) {
  await adminApi.toggleRule(row.id)
  ElMessage.success(row.enabled ? '已启用' : '已停用')
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除规则 #${row.id}？`, '提示')
  await adminApi.deleteRule(row.id)
  ElMessage.success('已删除')
  load(page.value)
}

onMounted(async () => {
  terms.value = await solarApi.list()
  await load(1)
})
</script>
