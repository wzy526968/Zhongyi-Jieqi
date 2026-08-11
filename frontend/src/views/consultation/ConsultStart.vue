<template>
  <div class="page animate-fade-in">
    <header class="page-head">
      <p class="eyebrow mb-3">问诊 · 开启</p>
      <h1 class="page-title">在线问诊</h1>
      <p class="mt-3 text-sm" style="color: var(--ink-soft)">问诊时将自动携带「节气 + 天气 + 体质」预诊快照，帮助医生更好地了解你</p>
    </header>

    <!-- 预诊快照 -->
    <section class="glass p-6 mb-5">
      <h3 class="section-title">预诊快照</h3>
      <div v-if="snapshot" class="grid grid-cols-3 gap-3 text-center">
        <div class="well p-4">
          <div class="term-seal term-seal--lg mx-auto mb-2" :style="{ color: snapshot.termColor }">{{ snapshot.termChar }}</div>
          <div class="text-xs" style="color: var(--ink-soft)">当前节气</div>
          <div class="text-sm font-semibold mt-0.5">{{ snapshot.termName }}</div>
        </div>
        <div class="well p-4">
          <div class="w-10 h-10 rounded-lg mx-auto mb-2 flex items-center justify-center text-white font-title" :style="{ background: 'var(--theme-secondary)' }">
            <el-icon :size="20"><component :is="snapshot.weatherIcon" /></el-icon>
          </div>
          <div class="text-xs" style="color: var(--ink-soft)">当地天气</div>
          <div class="text-sm font-semibold mt-0.5">{{ snapshot.cityName }} {{ Math.round(snapshot.temp) }}°C</div>
        </div>
        <div class="well p-4">
          <div class="w-10 h-10 rounded-lg mx-auto mb-2 flex items-center justify-center text-white font-title" :style="{ background: snapshot.constitutionColor }">质</div>
          <div class="text-xs" style="color: var(--ink-soft)">自测体质</div>
          <div class="text-sm font-semibold mt-0.5">{{ snapshot.constitutionName || '未测' }}</div>
        </div>
      </div>
      <el-empty v-else :image-size="60" description="正在获取预诊快照…" />
    </section>

    <section class="glass p-6 mb-5">
      <el-form label-position="top" :model="form">
        <el-form-item label="选择医生">
          <el-select v-model="form.doctorId" filterable placeholder="请选择医生" style="width: 100%" size="large">
            <el-option v-for="d in doctors" :key="d.userId" :value="d.userId"
              :label="`${d.realName}（${d.title} · ${d.hospital}）`">
              <div class="flex justify-between">
                <span>{{ d.realName }} <span class="ink-muted text-xs">{{ d.title }}</span></span>
                <span class="text-xs ink-muted">{{ d.hospital }}</span>
              </div>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="问诊方式">
          <el-radio-group v-model="form.type">
            <el-radio-button value="TEXT">图文问诊</el-radio-button>
            <el-radio-button value="VIDEO" disabled>视频问诊（即将上线）</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="症状描述">
          <el-input v-model="form.symptom" type="textarea" :rows="5" maxlength="500" show-word-limit
            placeholder="请详细描述你的症状、持续时间、已采取的措施等…" />
        </el-form-item>
        <el-button type="primary" size="large" class="w-full" :loading="submitting" @click="submit">发起问诊</el-button>
      </el-form>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Sunny, PartlyCloudy, Cloudy, Drizzling, Pouring, Lightning } from '@element-plus/icons-vue'
import { consultationApi, authApi, solarApi, weatherApi, constitutionApi } from '@/api'
import { TERM_THEMES, CONSTITUTION_COLORS, termCharOf } from '@/theme'

const route = useRoute()
const router = useRouter()
const doctors = ref([])
const snapshot = ref(null)
const submitting = ref(false)
const form = ref({ doctorId: route.query.doctorId || null, type: 'TEXT', symptom: '' })

function weatherIcon(text) {
  const t = text || ''
  if (/雷/.test(t)) return Lightning
  if (/大雨|暴雨/.test(t)) return Pouring
  if (/雨/.test(t)) return Drizzling
  if (/雪/.test(t)) return null
  if (/雾|霾/.test(t)) return null
  if (/云|阴/.test(t)) return Cloudy
  if (/晴/.test(t)) return Sunny
  return PartlyCloudy
}

async function loadSnapshot() {
  try {
    const term = await solarApi.current()
    const cityCode = localStorage.getItem('jq_city') || '101010100'
    const weather = await weatherApi.now(cityCode)
    const constitution = await constitutionApi.my().catch(() => null)
    const key = term.term.termKey
    snapshot.value = {
      termName: term.term.name,
      termChar: termCharOf(key),
      termColor: TERM_THEMES[key]?.primary || 'var(--theme-primary)',
      cityName: weather.cityName,
      temp: weather.temp,
      weatherText: weather.text,
      weatherIcon: weatherIcon(weather.text) || Sunny,
      constitutionName: constitution?.constitutionName || '',
      constitutionColor: CONSTITUTION_COLORS[constitution?.constitutionType] || '#9aa08a'
    }
  } catch (e) { /* 忽略 */ }
}

async function submit() {
  if (!form.value.doctorId) return ElMessage.warning('请选择医生')
  if (!form.value.symptom.trim()) return ElMessage.warning('请填写症状描述')
  submitting.value = true
  try {
    const res = await consultationApi.start(form.value)
    ElMessage.success('问诊发起成功')
    router.push(`/consultation/room/${res.id}`)
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  doctors.value = await authApi.doctors()
  loadSnapshot()
})
</script>
