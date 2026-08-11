import request from './request'

/** 获取响应体 data */
const get = async (url, params) => (await request.get(url, { params })).data
const post = async (url, data) => (await request.post(url, data)).data
const put = async (url, data) => (await request.put(url, data)).data
const del = async (url, params) => (await request.delete(url, { params })).data

export const authApi = {
  login: data => post('/auth/login', data),
  register: data => post('/auth/register', data),
  me: () => get('/auth/me'),
  doctors: () => get('/doctors')
}

export const solarApi = {
  list: () => get('/solar-term/list'),
  detail: id => get(`/solar-term/${id}`),
  current: date => get('/solar-term/current', date ? { date } : undefined),
  calendar: year => get('/solar-term/calendar', { year })
}

export const weatherApi = {
  now: (cityCode, date) => get('/weather', { cityCode, ...(date ? { date } : {}) }),
  forecast: cityCode => get('/weather/forecast', { cityCode }),
  cities: keyword => get('/weather/cities', { keyword })
}

export const recommendApi = {
  recommend: params => get('/recommend', params)
}

export const constitutionApi = {
  questions: () => get('/constitution/questions'),
  test: data => post('/constitution/test', data),
  my: () => get('/constitution/my')
}

export const knowledgeApi = {
  herbs: params => get('/knowledge/herbs', params),
  herb: id => get(`/knowledge/herbs/${id}`),
  herbRecipes: id => get(`/knowledge/herbs/${id}/recipes`),
  recipes: params => get('/knowledge/recipes', params),
  recipe: id => get(`/knowledge/recipes/${id}`),
  checkConflict: herbIds => post('/knowledge/check-conflict', { herbIds })
}

export const consultationApi = {
  start: data => post('/consultation/start', data),
  my: params => get('/consultation/my', params),
  doctorOrders: params => get('/consultation/doctor/orders', params),
  accept: id => post(`/consultation/${id}/accept`),
  startSession: id => post(`/consultation/${id}/start`),
  complete: id => post(`/consultation/${id}/complete`),
  cancel: id => post(`/consultation/${id}/cancel`),
  messages: (id, params) => get(`/consultation/${id}/messages`, params),
  sendMessage: (id, data) => post(`/consultation/${id}/messages`, data),
  preConsult: id => get(`/consultation/${id}/pre-consult`)
}

export const prescriptionApi = {
  create: data => post('/prescription/create', data),
  detail: id => get(`/prescription/${id}`),
  mine: params => get('/prescription/mine', params),
  byOrder: orderId => get(`/prescription/by-order/${orderId}`)
}

export const communityApi = {
  posts: params => get('/community/posts', params),
  post: id => get(`/community/posts/${id}`),
  createPost: data => post('/community/posts', data),
  comment: (id, data) => post(`/community/posts/${id}/comments`, data),
  deletePost: id => del(`/community/posts/${id}`)
}

export const userApi = {
  profile: () => get('/user/profile'),
  updateProfile: data => put('/user/profile', data),
  checkin: data => post('/user/checkin', data),
  checkinMonth: params => get('/user/checkin/month', params),
  checkinStats: () => get('/user/checkin/stats'),
  constitutions: () => get('/user/constitutions'),
  prescriptions: params => get('/user/prescriptions', params),
  registerDoctor: data => post('/user/register-doctor', data),
  doctorStatus: () => get('/user/doctor-status')
}

export const adminApi = {
  pendingDoctors: () => get('/admin/doctors/pending'),
  doctors: params => get('/admin/doctors', params),
  reviewDoctor: (id, approve, remark) => post(`/admin/doctors/${id}/review`, null, { params: { approve, remark } }),
  stats: () => get('/admin/stats/overview'),
  herbs: params => get('/admin/herbs', params),
  createHerb: data => post('/admin/herbs', data),
  updateHerb: data => put('/admin/herbs', data),
  deleteHerb: id => del(`/admin/herbs/${id}`),
  recipes: params => get('/admin/recipes', params),
  createRecipe: data => post('/admin/recipes', data),
  updateRecipe: data => put('/admin/recipes', data),
  deleteRecipe: id => del(`/admin/recipes/${id}`),
  rules: params => get('/admin/rules', params),
  createRule: data => post('/admin/rules', data),
  updateRule: data => put('/admin/rules', data),
  deleteRule: id => del(`/admin/rules/${id}`),
  toggleRule: id => post(`/admin/rules/${id}/toggle`),
  terms: () => get('/admin/terms'),
  updateTerm: (id, data) => put(`/admin/terms/${id}`, data),
  configs: () => get('/admin/configs'),
  updateConfigs: data => put('/admin/configs', data),
  cities: params => get('/admin/cities', params)
}
