import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import MainLayout from '@/layouts/MainLayout.vue'

const routes = [
  { path: '/login', component: () => import('@/views/Login.vue'), meta: { public: true } },
  { path: '/register', component: () => import('@/views/Register.vue'), meta: { public: true } },
  {
    path: '/',
    component: MainLayout,
    children: [
      { path: '', name: 'home', component: () => import('@/views/Home.vue') },
      { path: 'culture', name: 'culture', component: () => import('@/views/Culture.vue') },
      { path: 'constitution', name: 'constitution', component: () => import('@/views/Constitution.vue') },
      { path: 'recommend', name: 'recommend', component: () => import('@/views/Recommend.vue') },
      { path: 'knowledge/herbs', name: 'herbs', component: () => import('@/views/knowledge/HerbList.vue') },
      { path: 'knowledge/herbs/:id', name: 'herbDetail', component: () => import('@/views/knowledge/HerbDetail.vue') },
      { path: 'knowledge/recipes', name: 'recipes', component: () => import('@/views/knowledge/RecipeList.vue') },
      { path: 'knowledge/recipes/:id', name: 'recipeDetail', component: () => import('@/views/knowledge/RecipeDetail.vue') },
      { path: 'doctors', name: 'doctors', component: () => import('@/views/Doctors.vue') },

      { path: 'consultation/start', name: 'consultStart', component: () => import('@/views/consultation/ConsultStart.vue') },
      { path: 'consultation/list', name: 'consultList', component: () => import('@/views/consultation/ConsultList.vue') },
      { path: 'consultation/room/:id', name: 'consultRoom', component: () => import('@/views/consultation/ConsultRoom.vue') },
      { path: 'doctor/orders', name: 'doctorOrders', component: () => import('@/views/doctor/DoctorOrders.vue'), meta: { roles: ['DOCTOR', 'ADMIN'] } },
      { path: 'doctor/prescription/:orderId', name: 'doctorPrescription', component: () => import('@/views/doctor/Prescription.vue'), meta: { roles: ['DOCTOR', 'ADMIN'] } },

      { path: 'community', name: 'community', component: () => import('@/views/Community.vue'), meta: { roles: ['DOCTOR'] } },
      { path: 'profile', name: 'profile', component: () => import('@/views/Profile.vue') },

      { path: 'admin', name: 'adminHome', component: () => import('@/views/admin/AdminLayout.vue'), meta: { roles: ['ADMIN'] } },
      { path: 'admin/:section', component: () => import('@/views/admin/AdminLayout.vue'), meta: { roles: ['ADMIN'] } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to) => {
  const store = useUserStore()
  if (to.meta.public) return true
  if (!store.isLogin) return { path: '/login', query: { redirect: to.fullPath } }
  if (to.meta.roles && !to.meta.roles.includes(store.role)) {
    return { path: '/' }
  }
  return true
})

export default router
