# 宋韵 · 新中式前端升级说明

> 交付目录：`Project_SongYun_Upgrade`（本目录）
> 升级方式：从原项目复制干净底稿后改造，仅动 `frontend`，后端 API 约定不变。
> 视觉来源：真实公有领域宋画/汝窑瓷/丝织素材，**不使用自绘 SVG 装饰线稿冒充宋韵**。

## 一、升级总览

原项目已有一层朴素纸感主题，但导航偏常规后台、组件系统感重、图表仍是默认折线/雷达、缺乏真实视觉资产。
本版升级以「宋瓷色 + 真实宋画 + 手卷交互」为内核，全站统一设计令牌，节制度饰、保留留白与呼吸感。

## 二、设计令牌（Design Token）

全部收敛在 `frontend/src/style.css` 的 `:root`：

| 令牌 | 取值 | 用途 |
| --- | --- | --- |
| `--song-celadon` / `-deep` | `#a8c9bd` / `#6f968a` | 主色（汝窑青瓷） |
| `--song-moon` / `-paper` | `#f4efe4` / `#fbf7ec` | 月白 / 宣纸 |
| `--song-silk` | `#d8c7a8` | 绢色 |
| `--song-ink` / `-soft` | `#29241d` / `#746a5d` | 墨分五色 |
| `--song-cinnabar` | `#a84235` | 朱砂点缀 |
| `--song-ease` | `cubic-bezier(.25,.46,.45,.94)` | 毛笔提按缓动 |
| `--song-shadow` | 大模糊墨韵投影 | 替代生硬阴影 |

另有 `@property --ink-wash` 供墨晕渐变过渡插值。

## 三、真实视觉资产

下载自 Wikimedia Commons（公有领域/CC0），已用 `cwebp` 压成 WebP，总计约 1.2MB：

| 资产 | 用途 |
| --- | --- |
| `songyun/silk-texture.webp` | 全局绢布底纹（`body::before`） |
| `songyun/qingming-scroll.webp` | 卷轴底缘淡印（`song-scroll-band::after`） |
| `songyun/song-landscape.webp` | 首页首屏主视觉 |
| `songyun/song-palace.webp` | 首页「宋画入境」卡 |
| `songyun/ru-ware.webp` | 汝窑天青釉色参考 |

大体积原图（如 18MB 清明长卷）已转 WebP 并删除，页面不加载大图。

## 四、改动文件

| 文件 | 升级内容 |
| --- | --- |
| `frontend/src/style.css` | 全量重建：宋瓷色令牌、绢布/宣纸纹理、水墨涟漪、朱砂印、信笺横线、墨晕加载「墨」字、Element Plus 覆写 |
| `frontend/src/layouts/MainLayout.vue` | 顶部水墨卷轴导航（`song-scroll-band`）、激活项朱砂小印、移动端「手卷」横滑导航、鼠标暖光跟随 |
| `frontend/src/views/Home.vue` | 真实宋画首屏主视觉 + 画布取色驱动文字明暗/遮罩色相、册页式卡片、三候纸带 |
| `frontend/src/views/Culture.vue` | 二十四节气签切换（`song-nav-item` + 印章字）、溪流温度线（朱砂/青瓷水墨渐变）、由来/诗词/漫谈长卷阅读 |
| `frontend/src/views/Recommend.vue` | 信笺横线筛选栏、装裱册页分组、朱批（「批」印）预警与提示 |
| `frontend/src/views/Constitution.vue` | 信笺式选项点击态 + 墨晕涟漪、花信风圆盘分色雷达图 |
| `frontend/src/views/admin/AdminLayout.vue` | 后台侧边导航去常规后台样式 → `song-nav-item` 卷轴式导航（激活朱砂印、悬停墨晕） |
| `frontend/src/views/admin/sections/Overview.vue` | 统计卡 `black/[0.03] rounded-xl` → `well + card-hover + gradient-text`（宣纸底 + 描金数字） |
| `frontend/src/views/admin/sections/TermManage.vue` | 节气签按钮旧式高亮 → `song-nav-item` 印章式签（激活朱砂印） |
| `frontend/src/views/admin/sections/DoctorReview.vue`、`HerbManage.vue`、`RecipeManage.vue`、`RuleManage.vue`、`ConfigManage.vue` | 表格/表单页旧式灰阶类（`text-gray-400/500`、`rounded-2xl`）→ 宋韵 `glass`/`ink-muted` |

## 五、交互细节

- **导航激活态**：朱砂小方印（`song-nav-item.is-active::after`），悬停径向墨晕渐显。
- **按钮**：点击水墨涟漪（`inkRipple`），悬停微晕散开，印章式切角。
- **图表**：Culture 温度线去默认折线样式，改为溪流式渐变填色；Constitution 雷达去默认多边形，改为圆盘花信风分色。
- **加载**：Element Plus 转圈替换为「墨」字印章落墨动画（`inkDrop`）。
- **光照跟随**：鼠标移动只写 CSS 变量（`--song-light-x/y`），不触发 Vue 重渲染。
- **可访问性**：保留 `prefers-reduced-motion` 降级，语义化标签与 ARIA 不变。

## 六、验证

- `npm install` 成功；`npm run build` 通过（`✓ built in ~5s`，仅有 ECharts/Element Plus 大 chunk 既有警告）。
- `npm run dev` 启动正常，`/`、`/src/views/Culture.vue`、`Recommend.vue`、`Constitution.vue` 均返回 `200`。
- 原项目无 ESLint/Stylelint 配置；补装 lint 依赖时 npm 网络卡顿已中止，未写入半成品配置（诚实标注）。
- `npm audit` 提示既有依赖 3 个漏洞，未使用 `--force` 做破坏性版本跳跃。
- **真实浏览器走查（headless Chrome via CDP）**：登录 → 首页 → 节气文化 → 体质自测 → 三维养生 → 后台各页，全部页面零 console 报错；后台统计卡、节气签、药材表格（10 行）均正常渲染。
- **样式探针（computed style）**：全局 `Noto Serif SC`（思源宋体）生效；Culture 页 25 枚节气印；后台激活导航为朱砂色；统计数字 `gradient-text` 描金线性渐变 + `background-clip:text` 生效；`well` 卡为暖纸半透明底；body 暖黄光径向渐变生效。
- **CORS 关键修复**：dev 前端端口为 `5178` 时，后端 `app.cors.allowed-origins` 白名单必须显式包含该源；`*` 与 `allowCredentials(true)` 在 Spring 6.1 会直接抛异常，禁用。当前白名单含 `5173/5177/5178` 的 `localhost` 与 `127.0.0.1` 两套（两个项目副本 `application.yml` 均已同步）。

## 七、已知取舍

- 后端未启动时，私有路由会先进登录页，属正常路由行为；视觉巡检以源码与构建产物为准。
- 首页主视觉优先使用真实宋画资产，节气季节照片保留作兜底，保证无后端数据时也有稳定宋韵首屏。
