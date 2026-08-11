# 节气韵养 · 数据库设计文档

MySQL 8.0 / utf8mb4_unicode_ci / InnoDB，全部业务表含 `create_time` / `update_time` / `deleted`（逻辑删除），主键统一 `BIGINT AUTO_INCREMENT`。DDL 见 [schema.sql](../backend/src/main/resources/db/schema.sql)。

## 表关系总览

```
sys_user 1──1 doctor_profile          用户 ⇄ 医生资质
sys_user 1──N user_constitution       用户多次自测
sys_user 1──N consultation_order ──1──N consultation_message
consultation_order 1──1 prescriptions ──1──N prescription_item
prescriptions N──N tcm_diet_recipe(经 rel_prescription_recipe)
solar_term 1──N solar_term_pentad     一节气三候
solar_term 1──N solar_term_calendar   2024–2099 年历
solar_term N──N tcm_diet_recipe(经 rel_recipe_solar_term)
tcm_diet_recipe N──N tcm_herb(经 rel_recipe_herb)
tcm_herb.conflict_groups ── tcm_conflict_rule  组配对禁忌
doctor_community_post 1──N doctor_community_comment
sys_user 1──N user_check_in           五行打卡
```

## 1. 用户与认证

### sys_user — 用户基础表
| 字段 | 类型 | 说明 |
|---|---|---|
| username | VARCHAR(50) UNIQUE | 登录名 |
| password | VARCHAR(100) | BCrypt 加密 |
| nickname | VARCHAR(30) | 昵称 |
| phone / avatar | VARCHAR | 联系方式 / 头像 |
| role | VARCHAR(20) | **USER / DOCTOR / ADMIN** |
| status | TINYINT | 1 正常 0 禁用 |

### doctor_profile — 医生资质（注册/申请时填）
| 字段 | 类型 | 说明 |
|---|---|---|
| user_id | BIGINT UNIQUE | 关联 sys_user |
| real_name / title / hospital / dept | VARCHAR | 姓名 / 职称 / 医院 / 科室 |
| specialty | VARCHAR(200) | 擅长 |
| certificate_url | VARCHAR(255) | 资质证书 |
| review_status | VARCHAR(20) | **PENDING / APPROVED / REJECTED** |
| review_remark | VARCHAR(255) | 审核备注 |

**审核流程**：注册申请 → `PENDING` → 管理员审核 APPROVED → `sys_user.role` 升级为 DOCTOR → 才可访问社区/开方。

## 2. 节气文化

### solar_term — 24 节气
`term_key`(lichun…) UNIQUE，`order_no` 1-24 UNIQUE，`theme_colors` JSON `{primary,secondary,gradient,particle}`，`icon_name` 供前端图标映射。

### solar_term_pentad — 72 三候
`uk(term_id, seq)`，每节气 3 条：候名（如"东风解冻"）+ 物候描述 + 与气候的关联。

### solar_term_calendar — 百年节气历
`uk(year, term_id)`，`start_date` 为交节日，`end_date` 为下节日前一天。由太阳视黄经算法（Meeus）预生成 **2024–2099**，当前节气查询走 Redis 缓存。

## 3. 城市与配置

### sys_city
和风 LocationID 作 `city_code`（UNIQUE），存 `name` / `pinyin` / `province`，共 49 城。

### sys_config
键值对，存和风天气 Key、`weather.provider`(mock/qweather) 等系统开关，后台可改。

## 4. 体质自测

### constitution_question
`q_type` 指向九种体质维度，每题为 A/B 二选一计分（标准 54 题）。

### user_constitution
`constitution_type` 九种（PINGHE/QIXU/YANGXU/YINXU/TANSHI/SHIRE/XUEYU/QIYU/TEBING），`scores` JSON 存九维得分，`summary` 结果摘要。用于三维推荐的体质维度。

## 5. 药材与药膳知识库

### tcm_herb — 中药材
| 字段 | 说明 |
|---|---|
| pinyin / initials | 拼音全拼 / 首字母，入库时 pinyin4j 冗余计算，支撑四路 LIKE 检索 |
| aliases | 别名 |
| property / flavor / meridian | 四气（寒热温凉平）/ 五味 / 归经 |
| efficacy / indications / contraindication | 功效 / 主治 / 禁忌 |
| edible | 是否药食同源 |
| **conflict_groups** | 禁忌组编码 CSV（如 `G_BANXIA,G_FUZI`），十八反十九畏的接入点 |

### tcm_diet_recipe — 节气药膳
主料 / 烹饪步骤 / 适宜禁忌人群 / `ref_count` 被引用计数。

### rel_recipe_herb / rel_recipe_solar_term
药膳 ⇄ 药材、药膳 ⇄ 节气的多对多关联。

### tcm_conflict_rule — 十八反十九畏配对表
| 字段 | 说明 |
|---|---|
| group_a / group_b | 禁忌组对（UNIQUE 防重复） |
| rule_type | **SHIBAFAN / SHIJIUWEI** |
| description / source | 描述 / 出处 |

**校验逻辑**：开方时对处方内任两味药，取二者 `conflict_groups`，若存在 `group_a∈h1 ∧ group_b∈h2`（或反向）的配对 → 命中禁忌。组 + 配对两表，避免了穷举两两组合。

## 6. 三维推荐规则

### tcm_recommend_rule
| 字段 | 说明 |
|---|---|
| term_id | 节气（NULL=通用） |
| constitution | 体质（NULL=通用） |
| **weather_condition** | JSON `{temp_min,temp_max,humidity,wind_level,aqi,uv}`，null 项不限 |
| advice_type | **CLOTHING/DIET/ACUPOINT/ROUTINE/EXERCISE/TRAVEL** 六维 |
| priority | 优先级 |
| **content** | JSON `{title, items[], tip}` |
| enabled | 开关 |

**匹配**：`enabled=1 ∧ (term 匹配 ∨ 通用) ∧ (体质匹配 ∨ 通用)` → 天气区间过滤 → priority 排序 → 六维分组 → 空组逐级回退。全数据驱动，后台规则配置器可增删改。

## 7. 在线问诊

### consultation_order
| 字段 | 说明 |
|---|---|
| order_no | 问诊单号 UNIQUE |
| patient_id / doctor_id | 患者 / 医生 |
| type | TEXT / VIDEO |
| status | **PENDING→ACCEPTED→IN_PROGRESS→COMPLETED** / CANCELLED |
| symptom | 症状描述 |
| **pre_consult** | 预诊快照 JSON `{term, weather, constitution}`，发起问诊时自动捕获 |

### consultation_message
`order_id` + `sender_id` + `msg_type`(TEXT/IMAGE) + `content`。通过 STOMP `/topic/consultation/{orderId}` 实时推送，消息落库。

## 8. 电子处方

### prescriptions
| 字段 | 说明 |
|---|---|
| type | TCM 中药方 / DIET 药膳方 / WELLNESS 调理方 |
| diagnosis / guidance / decoction_method | 辨证诊断 / 医嘱 / 煎服法 |
| term_taboos | 节气禁忌 |
| **conflict_warnings** | 已确认的用药禁忌 JSON，医生二次确认后记录 |
| status | ISSUED / ARCHIVED |

### prescription_item
`herb_id`(可 NULL=自定义) + `herb_name` 冗余 + `dosage` + `unit` + `note`(先煎/后下)。

### rel_prescription_recipe
处方一键引用药膳食谱，随医嘱展示。

## 9. 医生社区（仅 DOCTOR）

### doctor_community_post
`doctor_id` + `title` + `term_id`(关联节气) + 脱敏病案 `case_desc` + 辨证施治 `treatment` + `experience_prescription` 经验方 + `view_count` / `comment_count`。

### doctor_community_comment
`post_id` + `doctor_id` + `content`，按帖子时间索引。

**RBAC**：路径规则 + `@PreAuthorize` + Service 校验三层隔离。

## 10. 打卡与个人中心

### user_check_in
`uk(user_id, check_date)` 每人每天一条，`element` 五行（木火土金水）+ `emotion` 心情 + `note` 备注，形成打卡地图。

## 设计要点

1. **拼音检索**：冗余 `pinyin`/`initials` 列（写入时计算），`name / pinyin / initials / aliases` 四路 `LIKE`，无 ES 依赖。
2. **禁忌规则可配置**：组编码 + 配对表两段式，后台可直接维护，不需穷举组合。
3. **推荐全数据驱动**：`tcm_recommend_rule` 即规则本身，改一条立即影响推荐引擎。
4. **预诊快照**：`pre_consult` 在问诊创建时固化节气+天气+体质，即使后续变化也能还原问诊背景。
5. **种子数据规模**：24 节气 / 72 三候 / 1824 条日历 / 49 城 / 54 题 / 81 药材 / 24 药膳 / 21 冲突组 / 77 推荐规则。
