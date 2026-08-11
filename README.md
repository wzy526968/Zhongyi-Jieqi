# 节气韵养 · 二十四节气 × 中医养生 × 实时天气

一个「节气 + 天气 + 体质」三维联动的中医养生 Web 全栈系统。应天顺时，顺时养生。

## 功能总览

| 模块 | 说明 |
|---|---|
| 节气文化馆 | 24 节气 + 72 三候物候时间轴、节气由来/诗词、三候温度曲线（ECharts）、2024–2099 节气历 |
| 实时天气 | 和风天气接口（Mock 兜底）、37+ 城市、气象预警与中医防病建议 |
| 三维养生 | 节气 × 天气 × 体质三维匹配引擎，穿衣/食疗/穴位/起居/导引/出行六维建议 |
| 体质自测 | 九种体质（平和/气虚/阳虚/阴虚/痰湿/湿热/血瘀/气郁/特禀）转化分测评 + 雷达图 |
| 知识库 | 81 味中药材（性味归经/功效/禁忌）、24 道节气药膳，拼音/首字母/汉字混合检索 |
| 在线问诊 | 图文问诊 + WebSocket 实时聊天，自动附带「节气+天气+体质」预诊快照 |
| 电子处方 | 医生开方，**十八反十九畏**实时校验（半夏+附子等预警）、一键引用节气药膳 |
| 医生社区 | 医生专属医案交流（RBAC 三层隔离，普通用户 403） |
| 五行打卡 | 金木水火土打卡地图、养生数据统计、处方历史 |
| 后台管理 | 医生审核、知识库 CRUD、养生规则配置器、节气维护、系统配置 |

## 技术栈

- **后端**：Spring Boot 3.3.5（Java 17 target）、MyBatis-Plus、Spring Security + JWT、WebSocket(STOMP)、spring-data-redis、springdoc-openapi、pinyin4j
- **数据库**：MySQL 8（Docker）+ Redis 7（Docker）
- **前端**：Vue 3 + Vite + Element Plus + TailwindCSS + Pinia + ECharts
- **算法**：太阳视黄经法（Meeus）生成节气历、十八反十九畏组规则引擎、三维推荐分级回退匹配

## 快速启动

### 1. 基础设施（MySQL + Redis）

```bash
docker compose up -d
```

### 2. 后端（:8080）

```bash
cd backend
mvn spring-boot:run
```

启动自动初始化：建表、写入种子数据（节气/三候/城市/药材/药膳/规则/体质题目）、生成 2024–2099 节气历、创建演示账号。

### 3. 前端（:5173）

```bash
cd frontend
npm install
npm run dev
```

打开 http://localhost:5173

### 演示账号（密码均为 `123456`）

| 账号 | 角色 |
|---|---|
| `admin` | 管理员（后台管理） |
| `doctor1` | 认证医生（医生工作台 / 医生社区 / 开方） |
| `user1` | 普通用户（体质自测 / 问诊 / 打卡） |

## 端到端体验路径

1. 登录 `user1` → 首页查看当前节气「大暑」+ 北京天气 + 三维推荐
2. 节气文化馆 → 三候时间轴 + 温度曲线；体质自测 → 气虚质雷达图
3. 药材库输入 `baizhu` / `白术` / `bz` 都能搜到白术；药膳库按节气筛选
4. 在线问诊 → 选医生 → 预诊快照自动生成 → 医生接诊 → WebSocket 实时聊天 → 开方
5. 开方页添加「半夏 + 附子」→ **十八反预警弹窗** → 确认后开方成功，可引用药膳食谱
6. 普通用户访问 `/community` 被拦截（403）；医生可发帖评论
7. 个人中心五行打卡；`admin` 登录后台：医生审核 / 规则配置器 / 知识库维护

## 目录结构

```
节气with中医/
├── docker-compose.yml            # MySQL8(3307) + Redis7
├── docs/
│   ├── architecture.puml         # PlantUML 架构图
│   └── database-design.md        # 数据库设计文档
├── backend/
│   └── src/main/
│       ├── java/com/jieqi/yangyang/
│       │   ├── common/           # Result / 全局异常 / 分页 / 工具
│       │   ├── config/           # Security / Redis / WebSocket / OpenAPI
│       │   ├── security/         # JWT / RBAC
│       │   └── module/           # auth / solarterm / weather / recommend /
│       │                         # constitution / knowledge / consultation /
│       │                         # prescription / community / usercenter / admin
│       └── resources/
│           ├── application.yml
│           └── db/               # schema.sql + 5 个种子数据文件
└── frontend/
    ├── vite.config.js            # /api 代理到 8080，/ws 代理 WebSocket
    └── src/
        ├── theme/                # 24 节气色板 + 体质/四性/五行色映射
        ├── api/                  # axios 封装 + 模块 API
        ├── components/           # AuthShell 等共享组件
        ├── layouts/              # 主布局（导航 + 主题注入）
        ├── views/                # 全部页面
        └── stores/               # Pinia（user）
```

## 核心设计

### 三维推荐引擎

```
节气 × 天气 × 体质 快照
      ↓
SELECT tcm_recommend_rule
WHERE enabled AND (term_id 匹配 OR 通用) AND (constitution 匹配 OR 通用)
      ↓
天气条件 JSON 过滤（温度/湿度/风/AQI/UV）
      ↓
按 priority 排序 → 六维建议分组
      ↓
空组回退：term → constitution → 通用规则
```

### 十八反十九畏校验

- 药材挂 `conflict_groups`（如 `G_FUZI`），`tcm_conflict_rule` 存配对（`G_FUZI + G_BANXIA`）
- 开方时处方内两两校验 → 命中返回冲突明细 → 前端弹窗 → 医生确认后记录进 `conflict_warnings`
- 规则全数据驱动，后台可增删，无需穷举两两组合

### RBAC 三层隔离（医生社区）

1. `SecurityFilterChain` 路径规则 `/api/community/**` → `hasRole('DOCTOR')`
2. 控制器类级 `@PreAuthorize("hasRole('DOCTOR')")`
3. Service 层 `SecurityUtils.hasRole()` 再校验

### 拼音混合检索

药材冗余 `pinyin` / `initials` 列（pinyin4j 入库时计算），`name LIKE / pinyin LIKE / initials LIKE / aliases LIKE` 四路模糊匹配，无 ES 也能流畅搜索。

### 节气历

太阳视黄经（Meeus 简化算法）二分法求交节时刻，生成 2024–2099 年精确日期表，当前节气查询走 Redis 缓存（24h）。节气序列从立春（黄经 315°）起算，处理了跨年（小寒/大寒落在次年 1 月）的单调性边界。

## 常见问题

- **端口冲突**：本地 MySQL 占 3306 时，Docker 已映射到 **3307**；如需改回改 `docker-compose.yml` 和 `application.yml`
- **天气显示为模拟数据**：后台系统配置填入和风天气 Key 后自动切换真实天气，无 Key 时自动用模拟数据（无需手动切 provider）
- **和风提示 403 Security Restriction**：Key 和 Host 正确但仍被拒，说明和风控制台的安全设置（IP 白名单）没放行你的服务器公网 IP，到控制台项目设置里加入即可
- **IDE 报 Lombok 找不到符号**：Lombok 缓存问题，`mvn -q compile` 通过即为正常

## 免责声明

本系统数据仅供中医养生参考，不构成医疗诊断与治疗建议。用药请遵医嘱。
