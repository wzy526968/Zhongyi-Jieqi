<template>
  <div class="flex gap-5 animate-fade-in">
    <aside class="glass p-4 w-52 shrink-0 h-fit sticky top-20">
      <div class="font-title font-semibold text-sm mb-3 px-2 tracking-widest">后台管理</div>
      <nav class="space-y-1">
        <router-link v-for="m in menus" :key="m.path" :to="m.path"
          class="song-nav-item flex items-center gap-2 px-3 py-2 text-sm transition-colors"
          :class="active === m.key ? 'is-active font-semibold' : 'text-[var(--ink-soft)] hover:text-[var(--ink)]'">
          <el-icon :size="16"><component :is="m.icon" /></el-icon><span class="relative z-10">{{ m.label }}</span>
        </router-link>
      </nav>
    </aside>
    <div class="flex-1 min-w-0">
      <component :is="current" />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import Overview from './sections/Overview.vue'
import DoctorReview from './sections/DoctorReview.vue'
import HerbManage from './sections/HerbManage.vue'
import RecipeManage from './sections/RecipeManage.vue'
import RuleManage from './sections/RuleManage.vue'
import TermManage from './sections/TermManage.vue'
import ConfigManage from './sections/ConfigManage.vue'

const route = useRoute()

const menus = [
  { key: 'overview', icon: 'DataAnalysis', label: '数据总览', path: '/admin/overview' },
  { key: 'doctors', icon: 'UserFilled', label: '医生审核', path: '/admin/doctors' },
  { key: 'herbs', icon: 'Collection', label: '药材管理', path: '/admin/herbs' },
  { key: 'recipes', icon: 'Bowl', label: '药膳管理', path: '/admin/recipes' },
  { key: 'rules', icon: 'SetUp', label: '规则配置', path: '/admin/rules' },
  { key: 'terms', icon: 'Calendar', label: '节气维护', path: '/admin/terms' },
  { key: 'configs', icon: 'Tools', label: '系统配置', path: '/admin/configs' }
]

const active = computed(() => route.params.section || 'overview')
const current = computed(() => {
  const map = {
    overview: Overview,
    doctors: DoctorReview,
    herbs: HerbManage,
    recipes: RecipeManage,
    rules: RuleManage,
    terms: TermManage,
    configs: ConfigManage
  }
  return map[active.value] || Overview
})
</script>
