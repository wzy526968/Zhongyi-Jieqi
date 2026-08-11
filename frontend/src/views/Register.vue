<template>
  <AuthShell>
    <p class="eyebrow mb-3">二十四节气 · 中医养生</p>
    <h1 class="page-title mb-8">注册账号</h1>

    <el-form :model="form" size="large">
      <el-form-item>
        <el-input v-model="form.username" placeholder="用户名" :prefix-icon="User" />
      </el-form-item>
      <el-form-item>
        <el-input v-model="form.nickname" placeholder="昵称" :prefix-icon="Postcard" />
      </el-form-item>
      <el-form-item>
        <el-input v-model="form.password" type="password" placeholder="密码" show-password :prefix-icon="Lock" />
      </el-form-item>
      <el-form-item>
        <el-input v-model="form.phone" placeholder="手机号" :prefix-icon="Iphone" />
      </el-form-item>
      <el-button type="primary" class="w-full" size="large" :loading="loading" @click="onSubmit">注册</el-button>
    </el-form>

    <div class="mt-5 text-center text-sm" style="color: var(--ink-soft)">
      已有账号？<router-link to="/login" style="color: var(--theme-primary)">去登录</router-link>
    </div>
  </AuthShell>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock, Postcard, Iphone } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { authApi } from '@/api'
import { useUserStore } from '@/stores/user'
import AuthShell from '@/components/AuthShell.vue'

const router = useRouter()
const user = useUserStore()
const form = ref({ username: '', nickname: '', password: '', phone: '' })
const loading = ref(false)

async function onSubmit() {
  if (!form.value.username || !form.value.password) return ElMessage.warning('用户名和密码必填')
  loading.value = true
  try {
    const data = await authApi.register(form.value)
    user.setLogin(data.token, data.user)
    ElMessage.success('注册成功')
    router.push('/')
  } finally {
    loading.value = false
  }
}
</script>
