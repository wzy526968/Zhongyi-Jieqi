<template>
  <div class="page animate-fade-in">
    <header class="page-head flex items-end justify-between flex-wrap gap-4">
      <div>
        <p class="eyebrow mb-3">杏林 · 论道</p>
        <h1 class="page-title">医生社区</h1>
        <p class="mt-3 text-sm" style="color: var(--ink-soft)">医生专属交流空间 · 医案分享 / 经验交流</p>
      </div>
      <el-button type="primary" @click="dialog = true">发布病例</el-button>
    </header>

    <!-- 发帖 -->
    <el-dialog v-model="dialog" title="发布病例分享" width="600px">
      <el-form :model="postForm" label-position="top">
        <el-form-item label="标题">
          <el-input v-model="postForm.title" placeholder="如：立秋时节阴虚咳嗽的辨证思路" />
        </el-form-item>
        <el-form-item label="关联节气">
          <el-select v-model="postForm.termId" style="width: 100%">
            <el-option v-for="t in terms" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="病例描述">
          <el-input v-model="postForm.caseDesc" type="textarea" :rows="4" placeholder="患者情况、四诊资料…" />
        </el-form-item>
        <el-form-item label="治疗方案">
          <el-input v-model="postForm.treatment" type="textarea" :rows="3" placeholder="辨证论治思路、处方用药…" />
        </el-form-item>
        <el-form-item label="经验方">
          <el-input v-model="postForm.experiencePrescription" type="textarea" :rows="2" placeholder="总结的经验方（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitPost">发布</el-button>
      </template>
    </el-dialog>

    <!-- 帖子列表 -->
    <div v-loading="loading">
      <div class="flex gap-2 mb-5 flex-wrap">
        <el-select v-model="termId" clearable placeholder="按节气筛选" size="small" style="width: 150px" @change="load(1)">
          <el-option v-for="t in terms" :key="t.id" :label="t.name" :value="t.id" />
        </el-select>
      </div>
      <div v-for="vo in posts" :key="vo.post.id" class="glass p-5 mb-4 card-hover">
        <div class="flex items-center gap-3 mb-3">
          <el-avatar :size="36" :src="vo.authorAvatar">{{ (vo.authorName || '医').slice(0, 1) }}</el-avatar>
          <div class="flex-1">
            <div class="font-semibold text-sm">{{ vo.authorName }} <span class="font-normal" style="color: var(--ink-soft)">{{ vo.authorTitle }}</span></div>
            <div class="text-xs" style="color: var(--ink-soft)">{{ vo.post.createTime?.replace('T', ' ').slice(0, 16) }}</div>
          </div>
          <el-button v-if="vo.post.doctorId === user.info?.id" size="small" text type="danger" @click="remove(vo.post.id)">删除</el-button>
        </div>
        <div class="font-bold text-base mb-2 font-title">{{ vo.post.title }}</div>
        <div v-if="vo.post.caseDesc" class="text-sm leading-relaxed mb-2" style="color:#5a5244">
          <span class="text-xs" style="color: var(--ink-soft)">【病例】</span>{{ vo.post.caseDesc }}
        </div>
        <div v-if="vo.post.treatment" class="text-sm leading-relaxed mb-2" style="color:#5a5244">
          <span class="text-xs" style="color: var(--ink-soft)">【治法】</span>{{ vo.post.treatment }}
        </div>
        <div v-if="vo.post.experiencePrescription" class="text-sm well p-3 mt-2" style="color:#2d6a3f">
          经验方：{{ vo.post.experiencePrescription }}
        </div>
        <div class="mt-3 flex items-center justify-between text-xs" style="color: var(--ink-soft)">
          <span class="flex items-center gap-3">
            <span class="inline-flex items-center gap-1"><el-icon><View /></el-icon>{{ vo.post.viewCount }} 阅读</span>
            <span class="inline-flex items-center gap-1"><el-icon><ChatDotRound /></el-icon>{{ vo.post.commentCount }} 评论</span>
          </span>
          <el-button size="small" text @click="expand(vo)">查看讨论</el-button>
        </div>
        <div v-if="expandedId === vo.post.id" class="mt-3 border-t pt-3 space-y-3" style="border-color: var(--line)">
          <div v-for="c in vo.comments" :key="c.id" class="text-sm">
            <span class="font-semibold mr-2">医生</span>
            <span style="color:#5a5244">{{ c.content }}</span>
          </div>
          <div class="flex gap-2">
            <el-input v-model="commentDraft" size="small" placeholder="回复…" @keyup.enter="comment(vo)" />
            <el-button size="small" type="primary" @click="comment(vo)">回复</el-button>
          </div>
        </div>
      </div>
      <el-empty v-if="!loading && !posts.length" description="暂无帖子" />
      <div class="flex justify-center mt-8">
        <el-pagination background layout="prev, pager, next" :total="total" :page-size="10" :current-page="page" @current-change="load" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { View, ChatDotRound } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { communityApi, solarApi } from '@/api'

const user = useUserStore()
const terms = ref([])
const posts = ref([])
const total = ref(0)
const page = ref(1)
const termId = ref(null)
const loading = ref(false)
const dialog = ref(false)
const submitting = ref(false)
const expandedId = ref(null)
const commentDraft = ref('')
const postForm = ref({ title: '', termId: null, caseDesc: '', treatment: '', experiencePrescription: '' })

async function load(p) {
  loading.value = true
  page.value = p || 1
  try {
    const res = await communityApi.posts({ termId: termId.value, page: page.value, size: 10 })
    posts.value = res.records
    total.value = res.total
  } finally {
    loading.value = false
  }
}

async function submitPost() {
  if (!postForm.value.title.trim()) return ElMessage.warning('请填写标题')
  submitting.value = true
  try {
    await communityApi.createPost(postForm.value)
    dialog.value = false
    postForm.value = { title: '', termId: null, caseDesc: '', treatment: '', experiencePrescription: '' }
    ElMessage.success('发布成功')
    load(1)
  } finally {
    submitting.value = false
  }
}

async function expand(vo) {
  if (expandedId.value === vo.post.id) { expandedId.value = null; return }
  const detail = await communityApi.post(vo.post.id)
  vo.comments = detail.comments || []
  vo.post = { ...vo.post, ...detail.post }
  expandedId.value = vo.post.id
}

async function comment(vo) {
  if (!commentDraft.value.trim()) return
  await communityApi.comment(vo.post.id, { content: commentDraft.value })
  commentDraft.value = ''
  ElMessage.success('已回复')
  const detail = await communityApi.post(vo.post.id)
  vo.comments = detail.comments || []
}

async function remove(id) {
  await communityApi.deletePost(id)
  ElMessage.success('已删除')
  load(page.value)
}

onMounted(async () => {
  terms.value = await solarApi.list()
  await load(1)
})
</script>
