<template>
  <div class="max-w-5xl mx-auto animate-fade-in">
    <section class="glass p-6 mb-5">
      <div class="flex items-center gap-4 flex-wrap">
        <el-avatar :size="64" :src="userInfo?.avatar">{{ (userInfo?.nickname || '我').slice(0, 1) }}</el-avatar>
        <div class="flex-1">
          <div class="text-xl font-bold flex items-center gap-2 font-title">
            {{ userInfo?.nickname }}
            <el-tag v-if="user.isAdmin" size="small" type="danger">管理员</el-tag>
            <el-tag v-else-if="user.isDoctor" size="small" type="success">认证医生</el-tag>
            <el-tag v-else size="small">普通用户</el-tag>
          </div>
          <div class="text-sm mt-1" style="color: var(--ink-soft)">{{ userInfo?.username }} <template v-if="userInfo?.phone">· {{ userInfo.phone }}</template></div>
        </div>
        <el-button plain @click="editDialog = true">编辑资料</el-button>
        <el-button v-if="!user.isDoctor" plain type="primary" @click="doctorDialog = true">申请成为医生</el-button>
      </div>
    </section>

    <!-- 五行打卡 -->
    <section class="glass p-6 mb-5">
      <div class="flex items-center justify-between mb-4 flex-wrap gap-3">
        <h3 class="section-title mb-0">五行打卡</h3>
        <div class="flex gap-2 flex-wrap items-center">
          <span class="text-xs" style="color: var(--ink-soft)">累计 {{ stats?.totalDays || 0 }} 天 · 已打 {{ checkins.length }} 次</span>
          <el-select v-model="checkinForm.element" style="width: 110px" size="small">
            <el-option v-for="(v, k) in elements" :key="k" :label="k" :value="k" />
          </el-select>
          <el-input v-model="checkinForm.note" placeholder="打卡寄语…" size="small" style="width: 200px" @keyup.enter="doCheckin" />
          <el-button type="primary" size="small" @click="doCheckin">打卡</el-button>
          <el-button size="small" plain @click="generatePoster">生成海报</el-button>
        </div>
      </div>
      <div class="grid grid-cols-7 gap-2">
        <div v-for="(day, i) in monthGrid" :key="i" class="aspect-square rounded-lg flex items-center justify-center text-sm"
          :class="day ? 'text-white shadow' : 'well'"
          :style="day ? { background: elementColor[day.element] } : {}">
          <span v-if="day" class="text-center leading-tight">
            {{ day.day }}<br /><span class="text-[10px] opacity-90">{{ day.element }}</span>
          </span>
        </div>
      </div>
    </section>

    <!-- 处方记录 -->
    <section class="glass p-6 mb-5">
      <h3 class="section-title">我的处方</h3>
      <div v-loading="presLoading">
        <div v-for="p in prescriptions" :key="p.id" class="well p-4 mb-3">
          <div class="flex items-center justify-between mb-2">
            <span class="font-semibold">{{ p.title }}</span>
            <div class="flex gap-2">
              <el-tag size="small">{{ typeNames[p.type] }}</el-tag>
            </div>
          </div>
          <div class="text-sm" style="color:#5a5244">诊断：{{ p.diagnosis }}</div>
          <div class="text-xs mt-1" style="color: var(--ink-soft)">{{ p.createdAt?.replace('T', ' ').slice(0, 16) }}</div>
        </div>
        <el-empty v-if="!presLoading && !prescriptions.length" :image-size="60" description="暂无处方" />
      </div>
    </section>

    <!-- 编辑资料 -->
    <el-dialog v-model="editDialog" title="编辑资料" width="400px">
      <el-form label-position="top">
        <el-form-item label="昵称"><el-input v-model="editForm.nickname" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="editForm.phone" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialog = false">取消</el-button>
        <el-button type="primary" @click="saveProfile">保存</el-button>
      </template>
    </el-dialog>

    <!-- 申请医生 -->
    <el-dialog v-model="doctorDialog" title="申请成为认证医生" width="500px">
      <el-form :model="doctorForm" label-position="top">
        <el-form-item label="真实姓名"><el-input v-model="doctorForm.realName" /></el-form-item>
        <el-form-item label="职称"><el-input v-model="doctorForm.title" placeholder="如：副主任医师" /></el-form-item>
        <el-form-item label="医院"><el-input v-model="doctorForm.hospital" /></el-form-item>
        <el-form-item label="科室"><el-input v-model="doctorForm.dept" /></el-form-item>
        <el-form-item label="擅长方向"><el-input v-model="doctorForm.specialty" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="doctorDialog = false">取消</el-button>
        <el-button type="primary" @click="submitDoctor">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { userApi, prescriptionApi, solarApi } from '@/api'
import { TERM_THEMES, ELEMENT_COLORS } from '@/theme'

const user = useUserStore()
const userInfo = ref(null)
const elements = { 金: '金', 木: '木', 水: '水', 火: '火', 土: '土' }
const elementColor = { 金: ELEMENT_COLORS.JIN, 木: ELEMENT_COLORS.MU, 水: ELEMENT_COLORS.SHUI, 火: ELEMENT_COLORS.HUO, 土: ELEMENT_COLORS.TU }
const typeNames = { TCM: '中药方', DIET: '药膳方', WELLNESS: '调理方' }
const checkinForm = ref({ element: '木', note: '' })
const checkins = ref([])
const stats = ref(null)
const prescriptions = ref([])
const presLoading = ref(false)
const editDialog = ref(false)
const doctorDialog = ref(false)
const editForm = ref({ nickname: '', phone: '' })
const doctorForm = ref({ realName: '', title: '', hospital: '', dept: '', specialty: '' })

const monthGrid = computed(() => {
  const now = new Date()
  const days = new Date(now.getFullYear(), now.getMonth() + 1, 0).getDate()
  const first = new Date(now.getFullYear(), now.getMonth(), 1).getDay()
  const map = {}
  for (const c of checkins.value) map[Number(String(c.checkDate).slice(-2))] = c
  const grid = []
  for (let i = 0; i < first; i++) grid.push(null)
  for (let d = 1; d <= days; d++) {
    grid.push(map[d] || null)
  }
  return grid.map(cell => {
    if (!cell) return null
    return { day: Number(String(cell.checkDate).slice(-2)), element: cell.element }
  })
})

async function loadAll() {
  const pv = await userApi.profile()
  userInfo.value = pv.user
  const now = new Date()
  const res = await userApi.checkinMonth({ year: now.getFullYear(), month: now.getMonth() + 1 })
  checkins.value = res || []
  stats.value = await userApi.checkinStats()
  const pres = await prescriptionApi.mine({ size: 10 })
  prescriptions.value = pres.records
}

async function doCheckin() {
  try {
    await userApi.checkin(checkinForm.value)
    ElMessage.success('打卡成功')
    await loadAll()
  } catch (e) { /* 提示已由拦截器处理 */ }
}

async function saveProfile() {
  await userApi.updateProfile(editForm.value)
  editDialog.value = false
  ElMessage.success('已保存')
  await loadAll()
}

async function submitDoctor() {
  await userApi.registerDoctor(doctorForm.value)
  doctorDialog.value = false
  ElMessage.success('申请已提交，等待审核')
}

// 原生 Canvas 绘制五行打卡海报并下载（不引入第三方库）
async function generatePoster() {
  if (!checkins.value.length) return ElMessage.warning('本月还没有打卡记录，先打个卡吧')
  const term = await solarApi.current()
  const theme = TERM_THEMES[term?.termKey] || { primary: '#10B981', secondary: '#F59E0B' }

  const c = document.createElement('canvas')
  c.width = 900
  c.height = 1240
  const ctx = c.getContext('2d')
  const font = '"Noto Serif SC","PingFang SC",serif'

  // 渐变背景 + 装饰圆
  const g = ctx.createLinearGradient(0, 0, 0, c.height)
  g.addColorStop(0, theme.primary)
  g.addColorStop(1, theme.secondary)
  ctx.fillStyle = g
  ctx.fillRect(0, 0, c.width, c.height)
  ctx.globalAlpha = 0.12
  ctx.fillStyle = '#fff'
  ctx.beginPath()
  ctx.arc(c.width - 120, 180, 160, 0, Math.PI * 2)
  ctx.fill()
  ctx.beginPath()
  ctx.arc(80, c.height - 120, 120, 0, Math.PI * 2)
  ctx.fill()
  ctx.globalAlpha = 1

  const now = new Date()
  const dateStr = `${now.getFullYear()}年${now.getMonth() + 1}月`
  const dayCount = checkins.value.length

  // 标题区
  ctx.textAlign = 'center'
  ctx.fillStyle = 'rgba(255,255,255,0.95)'
  ctx.font = `bold 44px ${font}`
  ctx.fillText('节气韵养 · 五行打卡', c.width / 2, 100)
  ctx.font = `26px ${font}`
  ctx.fillStyle = 'rgba(255,255,255,0.85)'
  ctx.fillText(`${term?.name || ''} · ${dateStr}`, c.width / 2, 152)
  ctx.font = `bold 36px ${font}`
  ctx.fillText(userInfo.value?.nickname || '养生人', c.width / 2, 220)

  // 统计卡片
  const cardY = 260
  ctx.fillStyle = 'rgba(255,255,255,0.18)'
  ctx.beginPath()
  ctx.roundRect(70, cardY, 360, 120, 18)
  ctx.fill()
  ctx.beginPath()
  ctx.roundRect(470, cardY, 360, 120, 18)
  ctx.fill()
  ctx.font = `bold 44px ${font}`
  ctx.fillStyle = '#fff'
  ctx.fillText(String(dayCount), 250, cardY + 70)
  ctx.fillText(String(stats.value?.totalDays || 0), 650, cardY + 70)
  ctx.font = `22px ${font}`
  ctx.fillStyle = 'rgba(255,255,255,0.85)'
  ctx.fillText('本月打卡 · 天', 250, cardY + 106)
  ctx.fillText('累计打卡 · 天', 650, cardY + 106)

  // 五行分布
  const count = { 金: 0, 木: 0, 水: 0, 火: 0, 土: 0 }
  checkins.value.forEach(cx => { if (count[cx.element] != null) count[cx.element]++ })
  ctx.font = `26px ${font}`
  ctx.fillStyle = 'rgba(255,255,255,0.9)'
  let xs = 180
  for (const [k, v] of Object.entries(count)) {
    ctx.fillText(`${elements[k]} ${k} ×${v}`, xs, cardY + 170)
    xs += 140
  }

  // 当月打卡日历格
  const daysInMonth = new Date(now.getFullYear(), now.getMonth() + 1, 0).getDate()
  const firstWeek = new Date(now.getFullYear(), now.getMonth(), 1).getDay()
  const map = {}
  checkins.value.forEach(cx => { map[Number(String(cx.checkDate).slice(-2))] = cx.element })
  const cell = 92, gap = 16, startX = 66, startY = cardY + 240
  const weeks = Math.ceil((firstWeek + daysInMonth) / 7)
  for (let w = 0; w < weeks; w++) {
    for (let d = 0; d < 7; d++) {
      const day = w * 7 + d - firstWeek + 1
      const x = startX + d * (cell + gap)
      const y = startY + w * (cell + gap)
      if (day < 1 || day > daysInMonth) continue
      ctx.fillStyle = map[day] ? elementColor[map[day]] : 'rgba(255,255,255,0.22)'
      ctx.beginPath()
      ctx.roundRect(x, y, cell, cell, 12)
      ctx.fill()
      ctx.fillStyle = map[day] ? '#fff' : 'rgba(255,255,255,0.7)'
      ctx.font = `22px ${font}`
      ctx.fillText(String(day), x + cell / 2, y + cell / 2 + 8)
    }
  }

  // 底部落款
  ctx.font = `22px ${font}`
  ctx.fillStyle = 'rgba(255,255,255,0.75)'
  ctx.fillText('应天顺时 · 顺时养生', c.width / 2, startY + weeks * (cell + gap) + 30)

  const a = document.createElement('a')
  a.href = c.toDataURL('image/png')
  a.download = `五行打卡-${userInfo.value?.nickname || '我'}.png`
  a.click()
}

onMounted(async () => {
  await loadAll()
  editForm.value = { nickname: userInfo.value?.nickname || '', phone: userInfo.value?.phone || '' }
})
</script>
