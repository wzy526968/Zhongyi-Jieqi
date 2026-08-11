<template>
  <div class="max-w-5xl mx-auto animate-fade-in">
    <section class="glass p-6 mb-5">
      <el-page-header @back="$router.back()">
        <template #content><span class="font-bold text-lg">开具电子处方</span></template>
      </el-page-header>

      <!-- 预诊快照 -->
      <div v-if="pre" class="mt-4 text-sm well rounded-xl p-3 space-y-1" style="color:#5a5244">
        <div>节气：{{ pre.term?.name }} ｜ 天气：{{ pre.weather?.city }} {{ pre.weather?.text }} {{ Math.round(pre.weather?.temp) }}°C ｜ 体质：{{ pre.constitution?.type ? consName(pre.constitution.type) : '未测' }}</div>
      </div>
    </section>

    <section class="glass p-6 mb-5">
      <div class="grid md:grid-cols-2 gap-4 mb-4">
        <el-form-item label="处方类型">
          <el-radio-group v-model="form.type">
            <el-radio-button value="TCM">中药方</el-radio-button>
            <el-radio-button value="DIET">药膳方</el-radio-button>
            <el-radio-button value="WELLNESS">调理方</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="处方标题">
          <el-input v-model="form.title" placeholder="如：小柴胡加减方" />
        </el-form-item>
      </div>
      <el-form-item label="辨证诊断">
        <el-input v-model="form.diagnosis" type="textarea" :rows="2" placeholder="中医辨证诊断…" />
      </el-form-item>
    </section>

    <!-- 药材选择（中药方） -->
    <section v-if="form.type === 'TCM'" class="glass p-6 mb-5">
      <h3 class="section-title">组方药材</h3>
      <div class="flex gap-2 mb-4">
        <el-input v-model="herbKeyword" placeholder="搜索药材（汉字/拼音）…" clearable :prefix-icon="Search" style="flex: 1" @keyup.enter="searchHerbs" />
        <el-button :icon="Search" @click="searchHerbs">搜索</el-button>
      </div>
      <div class="flex flex-wrap gap-2 mb-4">
        <el-tag v-for="h in herbOptions" :key="h.id" class="cursor-pointer" :effect="selectedHerbs.some(x => x.herbId === h.id) ? 'dark' : 'plain'"
          @click="toggleHerb(h)">
          {{ h.name }} <span class="text-xs opacity-70">{{ h.property }}性</span>
        </el-tag>
      </div>

      <div class="space-y-2">
        <div v-for="item in form.items" :key="item.herbId" class="flex items-center gap-2 well p-2">
          <span class="font-medium w-16">{{ item.name }}</span>
          <el-input-number v-model="item.dosage" :min="1" :max="100" size="small" />
          <el-select v-model="item.unit" size="small" style="width: 70px">
            <el-option v-for="u in ['g', '片', '克', 'ml']" :key="u" :label="u" :value="u" />
          </el-select>
          <el-input v-model="item.note" size="small" placeholder="备注（如：后下/先煎）" style="flex: 1" />
          <el-button size="small" text type="danger" :icon="Close" @click="removeHerb(item.herbId)" />
        </div>
      </div>

      <!-- 禁忌预警 -->
      <div v-if="conflicts.length" class="mt-4 rounded-xl border border-red-200 bg-red-50 p-4">
        <div class="flex items-center gap-2 font-semibold text-red-600 mb-2"><el-icon :size="16"><WarningFilled /></el-icon>十八反 / 十九畏 冲突警告</div>
        <div v-for="(c, i) in conflicts" :key="i" class="text-sm text-red-700 mb-1">{{ c.herbA }} + {{ c.herbB }}：{{ c.description }}</div>
        <el-checkbox v-model="confirmConflict">我已确认，了解风险并坚持此方（将记录到病历）</el-checkbox>
      </div>
    </section>

    <!-- 药膳引用 -->
    <section class="glass p-6 mb-5">
      <h3 class="section-title">引用节气药膳</h3>
      <div class="flex gap-2 mb-3">
        <el-input v-model="recipeKeyword" placeholder="搜索药膳…" clearable style="flex: 1" @keyup.enter="searchRecipes" />
        <el-button @click="searchRecipes">搜索</el-button>
      </div>
      <div class="flex flex-wrap gap-2">
        <el-tag v-for="r in recipeOptions" :key="r.id" :effect="form.recipeIds.includes(r.id) ? 'success' : 'plain'" class="cursor-pointer" @click="toggleRecipe(r.id)">
          {{ r.name }}
        </el-tag>
      </div>
    </section>

    <section class="glass p-6 mb-5">
      <el-form-item label="煎服方法">
        <el-input v-model="form.decoctionMethod" type="textarea" :rows="2" placeholder="如：水煎服，一日一剂，早晚各一次…" />
      </el-form-item>
      <el-form-item label="医嘱与调护">
        <el-input v-model="form.guidance" type="textarea" :rows="3" placeholder="饮食起居、情志调护等医嘱…" />
      </el-form-item>
    </section>

    <div class="flex justify-center gap-3 pb-4">
      <el-button size="large" plain @click="$router.back()">取消</el-button>
      <el-button size="large" type="primary" :loading="submitting" @click="submit">保存处方并完成问诊</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Close, WarningFilled } from '@element-plus/icons-vue'
import { knowledgeApi, prescriptionApi, consultationApi } from '@/api'

const route = useRoute()
const router = useRouter()
const orderId = route.params.orderId
const submitting = ref(false)

const consNames = { PINGHE: '平和质', QIXU: '气虚质', YANGXU: '阳虚质', YINXU: '阴虚质', TANSHI: '痰湿质', SHIRE: '湿热质', XUEYU: '血瘀质', QIYU: '气郁质', TEBING: '特禀质' }
const consName = t => consNames[t] || t

const pre = ref(null)
const form = ref({ orderId: +orderId, type: 'TCM', title: '', diagnosis: '', guidance: '', decoctionMethod: '', items: [], recipeIds: [], confirmConflictIds: [] })

const herbKeyword = ref('')
const herbOptions = ref([])
const recipeKeyword = ref('')
const recipeOptions = ref([])
const conflicts = ref([])
const confirmConflict = ref(false)

const selectedHerbs = computed(() => form.value.items)

async function searchHerbs() {
  const res = await knowledgeApi.herbs({ keyword: herbKeyword.value, size: 30 })
  herbOptions.value = res.records
}
async function searchRecipes() {
  const res = await knowledgeApi.recipes({ keyword: recipeKeyword.value, size: 20 })
  recipeOptions.value = res.records
}

function toggleHerb(h) {
  const idx = form.value.items.findIndex(x => x.herbId === h.id)
  if (idx >= 0) form.value.items.splice(idx, 1)
  else form.value.items.push({ herbId: h.id, name: h.name, dosage: 9, unit: 'g', note: '' })
  checkConflict()
}
function removeHerb(herbId) {
  form.value.items = form.value.items.filter(x => x.herbId !== herbId)
  checkConflict()
}
function toggleRecipe(id) {
  const idx = form.value.recipeIds.indexOf(id)
  if (idx >= 0) form.value.recipeIds.splice(idx, 1)
  else form.value.recipeIds.push(id)
}

async function checkConflict() {
  const ids = form.value.items.map(x => x.herbId)
  if (ids.length < 2) { conflicts.value = []; return }
  conflicts.value = await knowledgeApi.checkConflict(ids)
}

async function submit() {
  if (!form.value.title.trim()) return ElMessage.warning('请填写处方标题')
  if (form.value.type === 'TCM' && !form.value.items.length) return ElMessage.warning('请至少选择一味药材')
  if (conflicts.value.length && !confirmConflict.value) {
    return ElMessage.warning('存在用药冲突，请勾选确认或调整组方')
  }
  submitting.value = true
  try {
    await prescriptionApi.create({
      ...form.value,
      confirmConflictIds: confirmConflict.value ? conflicts.value.map((_, i) => i) : []
    })
    ElMessage.success('处方已保存，问诊已完成')
    router.push('/doctor/orders')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  pre.value = await consultationApi.preConsult(orderId)
  await searchHerbs()
  await searchRecipes()
})
</script>
