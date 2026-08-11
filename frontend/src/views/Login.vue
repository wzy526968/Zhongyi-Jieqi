<template>
  <AuthShell>
    <p class="eyebrow mb-3">二十四节气 · 中医养生</p>
    <h1 class="page-title mb-8">登录</h1>

    <el-form :model="form" @submit.prevent="onSubmit" size="large">
      <el-form-item>
        <el-input v-model="form.username" placeholder="用户名" :prefix-icon="User" />
      </el-form-item>
      <el-form-item>
        <el-input v-model="form.password" type="password" placeholder="密码" show-password :prefix-icon="Lock"
          @keyup.enter="onSubmit" />
      </el-form-item>
      <el-button type="primary" class="w-full" size="large" :loading="loading" @click="onSubmit">登录</el-button>
    </el-form>

    <div class="mt-5 text-center text-sm" style="color: var(--ink-soft)">
      还没有账号？<router-link to="/register" style="color: var(--theme-primary)">立即注册</router-link>
    </div>

    <div class="mt-8 well p-4 text-xs leading-relaxed" style="color: var(--ink-soft)">
      <div class="font-semibold mb-1" style="color: var(--ink)">演示账号（密码均为 123456）</div>
      <div>admin — 管理员 &nbsp;|&nbsp; doctor1 — 医生 &nbsp;|&nbsp; user1 — 普通用户</div>
    </div>
  </AuthShell>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import AuthShell from '@/components/AuthShell.vue'

const router = useRouter()
const route = useRoute()
const user = useUserStore()
const form = ref({ username: 'user1', password: '123456' })
const loading = ref(false)

async function onSubmit() {
  if (!form.value.username || !form.value.password) return ElMessage.warning('请输入用户名和密码')
  loading.value = true
  try {
    await user.login(form.value.username, form.value.password)
    ElMessage.success('登录成功')
    router.push(route.query.redirect || '/')
  } finally {
    loading.value = false
  }
}
</script>
