import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const request = axios.create({ baseURL: '/api', timeout: 15000 })

request.interceptors.request.use(config => {
  const token = localStorage.getItem('jq_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

request.interceptors.response.use(
  res => {
    const body = res.data
    if (body && body.code !== undefined && body.code !== 200) {
      if (body.code === 401) {
        const store = useUserStore()
        store.logout()
        ElMessage.warning('登录已过期，请重新登录')
        window.location.href = '/login'
        return Promise.reject(new Error(body.msg || '未登录'))
      }
      ElMessage.error(body.msg || '请求失败')
      return Promise.reject(new Error(body.msg))
    }
    return body
  },
  err => {
    const status = err.response?.status
    const msg = err.response?.data?.msg
    if (status === 403) {
      ElMessage.error('权限不足，该操作仅限医生/管理员')
    } else if (status === 401) {
      const store = useUserStore()
      store.logout()
      window.location.href = '/login'
    } else {
      ElMessage.error(msg || '网络异常')
    }
    return Promise.reject(err)
  }
)

// 快捷取 data
request.data = async (...args) => (await request(...args)).data

export default request
