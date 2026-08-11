<template>
  <div class="min-h-screen relative" @pointermove="paintLight">
    <header class="song-scroll-band sticky top-0 z-40">
      <div class="max-w-7xl mx-auto px-4 flex items-center justify-between h-20">
        <router-link to="/" class="flex items-center gap-3 group">
          <span class="term-seal term-seal--lg transition-transform group-hover:rotate-0 group-hover:scale-105"
            :style="{ color: 'var(--song-cinnabar)' }">{{ seasonChar }}</span>
          <div>
            <div class="font-title text-xl leading-tight" style="color: var(--ink)">节气韵养</div>
            <div class="text-[11px] leading-none tracking-[.28em]" style="color: var(--ink-soft)">应天顺时 · 以养其生</div>
          </div>
        </router-link>

        <nav class="hidden md:flex items-center gap-1 text-sm">
          <router-link v-for="item in navItems" :key="item.path" :to="item.path"
            class="song-nav-item px-3 py-2 tracking-[.18em] relative transition-colors"
            :class="isActive(item.path)
              ? 'is-active font-semibold'
              : 'text-[var(--ink-soft)] hover:text-[var(--ink)]'">
            <span class="relative z-10">{{ item.label }}</span>
          </router-link>
        </nav>

        <div class="flex items-center gap-3">
          <el-dropdown v-if="user.isLogin" @command="onCommand">
            <span class="flex items-center gap-2 cursor-pointer">
              <el-avatar :size="32" :src="user.info?.avatar">{{ (user.info?.nickname || '我').slice(0, 1) }}</el-avatar>
              <span class="text-sm hidden sm:inline">{{ user.info?.nickname }}</span>
              <el-tag v-if="user.isAdmin" size="small" type="danger">管理员</el-tag>
              <el-tag v-else-if="user.isDoctor" size="small" type="success">医生</el-tag>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item v-if="user.isAdmin" command="admin">后台管理</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <template v-else>
            <el-button type="primary" plain size="small" class="song-button" @click="$router.push('/login')">登录</el-button>
          </template>
        </div>
      </div>
      <nav class="md:hidden mobile-handscroll px-3 pb-3">
        <router-link v-for="item in navItems" :key="item.path" :to="item.path"
          class="song-nav-item px-3 py-2 text-sm text-center tracking-[.18em]"
          :class="isActive(item.path) ? 'is-active font-semibold' : 'text-[var(--ink-soft)]'">
          <span class="relative z-10">{{ item.label }}</span>
        </router-link>
      </nav>
    </header>

    <main class="relative z-10 max-w-7xl mx-auto px-4 py-6 pb-16">
      <router-view />
    </main>

    <footer class="relative z-10 text-center text-xs pb-8 space-y-2" style="color: var(--ink-soft)">
      <div class="inline-flex items-center gap-3">
        <span class="seal px-2 py-0.5 text-[10px]">节气韵养</span>
        <span>应天顺时 · 以养其生</span>
        <span class="seal px-2 py-0.5 text-[10px]">{{ currentTerm }}</span>
      </div>
      <div>数据仅供养生参考，不构成医疗诊断</div>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { solarApi, weatherApi } from '@/api'
import { computeTheme, applyTheme, SEASON_CHAR } from '@/theme'

const route = useRoute()
const router = useRouter()
const user = useUserStore()

const season = ref('spring')
const seasonChar = computed(() => SEASON_CHAR[season.value] || '春')
const currentTerm = ref('今')

const navItems = computed(() => {
  const items = [
    { path: '/', label: '首页' },
    { path: '/culture', label: '节气文化' },
    { path: '/recommend', label: '三维养生' },
    { path: '/constitution', label: '体质自测' },
    { path: '/knowledge/recipes', label: '节气药膳' },
    { path: '/knowledge/herbs', label: '药材库' },
    { path: '/consultation/start', label: '在线问诊' }
  ]
  if (user.isDoctor || user.isAdmin) items.push({ path: '/doctor/orders', label: '医生工作台' })
  if (user.isDoctor) items.push({ path: '/community', label: '医生社区' })
  return items
})

function isActive(path) {
  if (path === '/') return route.path === '/'
  return route.path.startsWith(path)
}

async function initTheme() {
  try {
    const current = await solarApi.current()
    const term = current.term
    season.value = term.season.toLowerCase()
    currentTerm.value = term.name
    let weather = null
    try {
      const cityCode = localStorage.getItem('jq_city') || '101010100'
      weather = await weatherApi.now(cityCode)
    } catch (e) { /* 无天气时仅用节气主题 */ }
    applyTheme(computeTheme(term.name, weather?.text, weather?.icon))
  } catch (e) {
    applyTheme(computeTheme('春分', '', ''))
  }
}

function onCommand(cmd) {
  if (cmd === 'logout') {
    user.logout()
    router.push('/login')
  } else if (cmd === 'profile') router.push('/profile')
  else if (cmd === 'admin') router.push('/admin')
}

function paintLight(e) {
  document.documentElement.style.setProperty('--song-light-x', `${Math.round(e.clientX / window.innerWidth * 100)}%`)
  document.documentElement.style.setProperty('--song-light-y', `${Math.round(e.clientY / window.innerHeight * 100)}%`)
}

onMounted(initTheme)
</script>
