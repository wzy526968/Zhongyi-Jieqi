/**
 * 节气韵养 · 主题系统
 * 24 节气色板 + 天气明暗调和 + 四季粒子配置。
 * 运行时按「当前节气 + 当前天气」注入 :root CSS 变量，CSS transition 500ms 无缝切换。
 */

// 24 节气色板（春-青绿 / 夏-朱金 / 秋-琥珀 / 冬-玄雪）
// char: 节气印章字（四立取季节字、二分取「分」、二至取「至」、大小对字共用）
export const TERM_THEMES = {
  lichun:  { primary: '#7EB66B', secondary: '#C6E8B0', grad: 'linear-gradient(135deg,#7EB66B,#C6E8B0)', char: '春', particle: 'spring' },
  yushui:  { primary: '#6FA8C9', secondary: '#C7E2F0', grad: 'linear-gradient(135deg,#6FA8C9,#C7E2F0)', char: '雨', particle: 'spring' },
  jingzhe: { primary: '#8BC34A', secondary: '#DCEEC3', grad: 'linear-gradient(135deg,#8BC34A,#DCEEC3)', char: '惊', particle: 'spring' },
  chunfen: { primary: '#EDB8A0', secondary: '#F9E3D5', grad: 'linear-gradient(135deg,#EDB8A0,#F9E3D5)', char: '分', particle: 'spring' },
  qingming:{ primary: '#4E9E6E', secondary: '#BCE0C9', grad: 'linear-gradient(135deg,#4E9E6E,#BCE0C9)', char: '清', particle: 'spring' },
  guyu:    { primary: '#8FBC8F', secondary: '#D6EED6', grad: 'linear-gradient(135deg,#8FBC8F,#D6EED6)', char: '谷', particle: 'spring' },

  lixia:   { primary: '#E0603F', secondary: '#FBC9B8', grad: 'linear-gradient(135deg,#E0603F,#FBC9B8)', char: '夏', particle: 'summer' },
  xiaoman: { primary: '#D9A13B', secondary: '#F3DFAE', grad: 'linear-gradient(135deg,#D9A13B,#F3DFAE)', char: '满', particle: 'summer' },
  mangzhong:{ primary: '#7FAE4E', secondary: '#CFE4AC', grad: 'linear-gradient(135deg,#7FAE4E,#CFE4AC)', char: '芒', particle: 'summer' },
  xiazhi:  { primary: '#E87A90', secondary: '#F8CFD8', grad: 'linear-gradient(135deg,#E87A90,#F8CFD8)', char: '至', particle: 'summer' },
  xiaoshu: { primary: '#D9792E', secondary: '#F6C99B', grad: 'linear-gradient(135deg,#D9792E,#F6C99B)', char: '暑', particle: 'summer' },
  dashu:   { primary: '#C0392B', secondary: '#EFB7A8', grad: 'linear-gradient(135deg,#C0392B,#EFB7A8)', char: '暑', particle: 'summer' },

  liqiu:   { primary: '#D08C3A', secondary: '#F0D5A8', grad: 'linear-gradient(135deg,#D08C3A,#F0D5A8)', char: '秋', particle: 'autumn' },
  chushu:  { primary: '#E3A84C', secondary: '#F7E0BB', grad: 'linear-gradient(135deg,#E3A84C,#F7E0BB)', char: '暑', particle: 'autumn' },
  bailu:   { primary: '#9FA8C0', secondary: '#D9DEEC', grad: 'linear-gradient(135deg,#9FA8C0,#D9DEEC)', char: '露', particle: 'autumn' },
  qiufen:  { primary: '#C9A227', secondary: '#F0E1A6', grad: 'linear-gradient(135deg,#C9A227,#F0E1A6)', char: '分', particle: 'autumn' },
  hanlu:   { primary: '#A6702F', secondary: '#DCC5A2', grad: 'linear-gradient(135deg,#A6702F,#DCC5A2)', char: '露', particle: 'autumn' },
  shuangjiang:{ primary:'#8E7A5C', secondary:'#D8CDB8', grad: 'linear-gradient(135deg,#8E7A5C,#D8CDB8)', char: '霜', particle: 'autumn' },

  lidong:  { primary: '#4A6FA5', secondary: '#AEC5E5', grad: 'linear-gradient(135deg,#4A6FA5,#AEC5E5)', char: '冬', particle: 'winter' },
  xiaoxue: { primary: '#5A7EA6', secondary: '#C3D6EA', grad: 'linear-gradient(135deg,#5A7EA6,#C3D6EA)', char: '雪', particle: 'winter' },
  daxue:   { primary: '#7C93B8', secondary: '#D9E2F0', grad: 'linear-gradient(135deg,#7C93B8,#D9E2F0)', char: '雪', particle: 'winter' },
  dongzhi: { primary: '#5B5B7A', secondary: '#C9C9DE', grad: 'linear-gradient(135deg,#5B5B7A,#C9C9DE)', char: '至', particle: 'winter' },
  xiaohan: { primary: '#4B5A7C', secondary: '#B8C4DE', grad: 'linear-gradient(135deg,#4B5A7C,#B8C4DE)', char: '寒', particle: 'winter' },
  dahan:   { primary: '#3F5377', secondary: '#AFC1DE', grad: 'linear-gradient(135deg,#3F5377,#AFC1DE)', char: '寒', particle: 'winter' }
}

// 节气印章字表（按 TERM_KEY 查表；旁注节气名消歧，刻意允许重复）
export const TERM_KEY_CHARS = {
  lichun: '春', yushui: '雨', jingzhe: '惊', chunfen: '分', qingming: '清', guyu: '谷',
  lixia: '夏', xiaoman: '满', mangzhong: '芒', xiazhi: '至', xiaoshu: '暑', dashu: '暑',
  liqiu: '秋', chushu: '暑', bailu: '露', qiufen: '分', hanlu: '露', shuangjiang: '霜',
  lidong: '冬', xiaoxue: '雪', daxue: '雪', dongzhi: '至', xiaohan: '寒', dahan: '寒'
}
export const termCharOf = k => TERM_KEY_CHARS[k] || '节'

// 节气 key 别名映射（后端 term_key 统一小写英文）
export const TERM_KEY_ALIAS = {
  '立春': 'lichun', '雨水': 'yushui', '惊蛰': 'jingzhe', '春分': 'chunfen',
  '清明': 'qingming', '谷雨': 'guyu', '立夏': 'lixia', '小满': 'xiaoman',
  '芒种': 'mangzhong', '夏至': 'xiazhi', '小暑': 'xiaoshu', '大暑': 'dashu',
  '立秋': 'liqiu', '处暑': 'chushu', '白露': 'bailu', '秋分': 'qiufen',
  '寒露': 'hanlu', '霜降': 'shuangjiang', '立冬': 'lidong', '小雪': 'xiaoxue',
  '大雪': 'daxue', '冬至': 'dongzhi', '小寒': 'xiaohan', '大寒': 'dahan'
}

// 天气修正：按天气 text 关键词降饱和/暗化
const WEATHER_TUNING = {
  rain: { sat: 0.82, brightness: 0.92 },
  cloud: { sat: 0.9, brightness: 0.97 },
  snow: { sat: 0.95, brightness: 1.05 },
  fog: { sat: 0.75, brightness: 0.95 },
  sun: { sat: 1.08, brightness: 1.02 },
  night: { sat: 0.7, brightness: 0.75 }
}

function hexToRgb(hex) {
  const h = hex.replace('#', '')
  return [0, 2, 4].map(i => parseInt(h.slice(i, i + 2), 16))
}
function rgbToHex([r, g, b]) {
  return '#' + [r, g, b].map(v => Math.max(0, Math.min(255, Math.round(v))).toString(16).padStart(2, '0')).join('')
}
function tune(hex, { sat, brightness }) {
  const [r, g, b] = hexToRgb(hex)
  const gray = 0.2989 * r + 0.587 * g + 0.114 * b
  const nr = gray + (r - gray) * sat
  const ng = gray + (g - gray) * sat
  const nb = gray + (b - gray) * sat
  return rgbToHex([nr * brightness, ng * brightness, nb * brightness])
}

function classifyWeather(text, icon) {
  const t = (text || '') + (icon || '')
  if (/夜|night/i.test(t)) return 'night'
  if (/雨|rain/i.test(t)) return 'rain'
  if (/雪|snow/i.test(t)) return 'snow'
  if (/雾|霾|fog|haze/i.test(t)) return 'fog'
  if (/云|阴|cloud|overcast/i.test(t)) return 'cloud'
  return 'sun'
}

/** 计算最终主题色：节气色 × 天气修正 */
export function computeTheme(termName, weatherText, weatherIcon) {
  const key = TERM_KEY_ALIAS[termName] || 'chunfen'
  const base = TERM_THEMES[key] || TERM_THEMES.chunfen
  const tuning = WEATHER_TUNING[classifyWeather(weatherText, weatherIcon)] || {}
  const primary = tuning.sat ? tune(base.primary, tuning) : base.primary
  const secondary = tuning.sat ? tune(base.secondary, tuning) : base.secondary
  return {
    ...base,
    primary,
    secondary,
    grad: `linear-gradient(135deg, ${primary}, ${secondary})`
  }
}

/** 注入 :root CSS 变量（500ms 过渡由全局 CSS 控制） */
export function applyTheme(theme) {
  const root = document.documentElement
  root.style.setProperty('--theme-primary', theme.primary)
  root.style.setProperty('--theme-secondary', theme.secondary)
  root.style.setProperty('--theme-gradient', theme.grad)
}

export const DEFAULT_TERM = 'chunfen'

/** 季节单字（替代季节 emoji 渲染） */
export const SEASON_CHAR = { spring: '春', summer: '夏', autumn: '秋', winter: '冬' }

/** 药性四性色块（寒热温凉平） */
export const PROPERTY_COLORS = {
  '寒': '#7da3c9', '热': '#c96a4a', '温': '#c9a14a', '凉': '#7fb3a8', '平': '#9aa08a'
}

/** 九种体质色板 */
export const CONSTITUTION_COLORS = {
  PINGHE: '#9aa08a', QIXU: '#7da3c9', YANGXU: '#8aa8c8', YINXU: '#c9828a',
  TANSHI: '#9c7a4a', SHIRE: '#c9703a', XUEYU: '#7a4a5a', QIYU: '#6a7a9a', TEBING: '#8a8a8a'
}

/** 五行打卡色 */
export const ELEMENT_COLORS = {
  JIN: '#b9b4ab', MU: '#6a9a5a', SHUI: '#5a7a9a', HUO: '#c96a4a', TU: '#b99a5a'
}
