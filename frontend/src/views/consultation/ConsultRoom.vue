<template>
  <div class="max-w-4xl mx-auto animate-fade-in">
    <section class="glass p-5 mb-4 flex items-center gap-3">
      <el-avatar :size="40" :src="peerAvatar">{{ (peerName || '?').slice(0, 1) }}</el-avatar>
      <div class="flex-1">
        <div class="font-semibold">{{ peerName }}</div>
        <div class="text-xs ink-muted">{{ order?.orderNo }}</div>
      </div>
      <el-tag :type="statusType[order?.status]" effect="dark">{{ statusName[order?.status] }}</el-tag>
      <template v-if="user.isDoctor">
        <el-button v-if="order?.status === 'PENDING'" size="small" type="success" @click="doAction('accept')">接诊</el-button>
        <el-button v-if="order?.status === 'ACCEPTED'" size="small" type="primary" @click="doAction('start')">开始问诊</el-button>
      </template>
      <el-button v-if="order?.status === 'IN_PROGRESS'" size="small" type="success" @click="doAction('complete')">完成问诊</el-button>
      <el-button v-if="order?.status === 'IN_PROGRESS'" size="small" type="warning" plain
        @click="$router.push(`/doctor/prescription/${order.id}`)">开处方</el-button>
    </section>

    <section class="glass p-5 mb-4">
      <h3 class="section-title mb-2">预诊快照</h3>
      <div v-if="pre" class="text-sm well rounded-xl p-3 space-y-1" style="color:#5a5244">
        <div>节气：{{ pre.term?.name }} ｜ 天气：{{ pre.weather?.city }} {{ pre.weather?.text }} {{ Math.round(pre.weather?.temp) }}°C 湿度 {{ pre.weather?.humidity }}%</div>
        <div v-if="pre.constitution">体质：{{ consName(pre.constitution.type) }}</div>
        <div>主诉：{{ order?.symptom }}</div>
      </div>
    </section>

    <!-- 消息区 -->
    <section class="glass flex flex-col" style="height: 60vh">
      <div ref="msgBox" class="flex-1 overflow-y-auto p-4 space-y-3">
        <div v-for="m in messages" :key="m.id" class="flex" :class="m.senderId === user.info?.id ? 'justify-end' : 'justify-start'">
          <div class="max-w-[75%]">
            <div class="text-xs ink-muted mb-1 px-1">{{ m.senderId === user.info?.id ? '我' : peerName }} · {{ m.createTime?.slice(5, 16).replace('T', ' ') }}</div>
            <div class="px-4 py-2.5 rounded-lg text-sm leading-relaxed" :class="m.senderId === user.info?.id ? 'text-white rounded-br-sm' : 'well rounded-bl-sm'"
              :style="m.senderId === user.info?.id ? { background: 'var(--theme-primary)' } : {}">
              {{ m.content }}
            </div>
          </div>
        </div>
      </div>
      <div class="p-4 border-t border-[var(--line)] flex gap-3 items-end">
        <el-input v-model="draft" type="textarea" :rows="2" resize="none" placeholder="输入消息…" @keyup.enter.exact.prevent="send" />
        <el-button type="primary" :loading="sending" @click="send">发送</el-button>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { consultationApi } from '@/api'

const route = useRoute()
const router = useRouter()
const user = useUserStore()
const orderId = route.params.id

const order = ref(null)
const peerName = ref('')
const peerAvatar = ref('')
const pre = ref(null)
const messages = ref([])
const draft = ref('')
const sending = ref(false)
const msgBox = ref(null)
let ws = null
let heartbeat

const statusName = { PENDING: '待接诊', ACCEPTED: '已接诊', IN_PROGRESS: '问诊中', COMPLETED: '已完成', CANCELLED: '已取消' }
const statusType = { PENDING: 'warning', ACCEPTED: 'info', IN_PROGRESS: 'primary', COMPLETED: 'success', CANCELLED: 'info' }
const consNames = { PINGHE: '平和质', QIXU: '气虚质', YANGXU: '阳虚质', YINXU: '阴虚质', TANSHI: '痰湿质', SHIRE: '湿热质', XUEYU: '血瘀质', QIYU: '气郁质', TEBING: '特禀质' }
const consName = t => consNames[t] || t

function connectWS() {
  const proto = location.protocol === 'https:' ? 'wss' : 'ws'
  ws = new WebSocket(`${proto}://${location.host}/ws?token=${user.token}`)
  ws.onmessage = (e) => {
    try {
      const data = JSON.parse(e.data)
      if (data.type === 'message') {
        messages.value.push(data.payload)
        scrollBottom()
      } else if (data.type === 'status') {
        order.value.status = data.payload.status
      }
    } catch { /* 忽略非 JSON */ }
  }
  ws.onclose = () => { /* 断线由心跳重连 */ }
}

function heartbeatFn() {
  if (ws && ws.readyState === WebSocket.OPEN) ws.send(JSON.stringify({ type: 'ping' }))
}

async function load() {
  const res = await consultationApi.my({ size: 50 })
  const vo = res.records.find(o => String(o.order.id) === String(orderId))
  if (vo) {
    order.value = vo.order
    peerName.value = vo.peerName
    peerAvatar.value = vo.peerAvatar
  }
  const msgs = await consultationApi.messages(orderId)
  messages.value = msgs.records || msgs || []
  pre.value = await consultationApi.preConsult(orderId).catch(() => null)
  scrollBottom()
}

async function send() {
  const content = draft.value.trim()
  if (!content) return
  sending.value = true
  try {
    await consultationApi.sendMessage(orderId, { msgType: 'TEXT', content })
    draft.value = ''
  } finally {
    sending.value = false
  }
}

async function doAction(type) {
  const actions = {
    accept: consultationApi.accept,
    start: consultationApi.startSession,
    complete: consultationApi.complete
  }
  await actions[type](orderId)
  ElMessage.success('操作成功')
  await load()
}

function scrollBottom() {
  nextTick(() => { msgBox.value?.scrollTo({ top: msgBox.value.scrollHeight }) })
}

onMounted(async () => {
  await load()
  connectWS()
  heartbeat = setInterval(heartbeatFn, 25000)
})

onBeforeUnmount(() => {
  clearInterval(heartbeat)
  ws?.close()
})
</script>
