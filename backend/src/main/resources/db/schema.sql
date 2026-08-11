-- ============================================================
-- 节气韵养 · 数据库结构（MySQL 8.0 / utf8mb4）
-- 说明：应用通过 Spring Boot sql.init 在启动时执行本文件
-- 引擎统一 InnoDB，所有表含 create_time / update_time / deleted
-- ============================================================

-- ---------- 1. 用户与医生 ----------

CREATE TABLE IF NOT EXISTS sys_user (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username     VARCHAR(50)  NOT NULL COMMENT '用户名',
    password     VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码',
    nickname     VARCHAR(30)  DEFAULT NULL COMMENT '昵称',
    phone        VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    avatar       VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    role         VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT '角色: USER/DOCTOR/ADMIN',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1正常 0禁用',
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted      TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0未删 1已删',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    KEY idx_role (role),
    KEY idx_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='用户基础表';

CREATE TABLE IF NOT EXISTS doctor_profile (
    id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id          BIGINT       NOT NULL COMMENT '用户ID',
    real_name        VARCHAR(30)  NOT NULL COMMENT '真实姓名',
    title            VARCHAR(30)  NOT NULL COMMENT '职称(主任医师/副主任医师等)',
    hospital         VARCHAR(100) NOT NULL COMMENT '所在医院',
    dept             VARCHAR(50)  DEFAULT NULL COMMENT '科室',
    specialty        VARCHAR(200) NOT NULL COMMENT '擅长领域',
    certificate_url  VARCHAR(255) DEFAULT NULL COMMENT '资质证书URL',
    review_status    VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '审核状态: PENDING/APPROVED/REJECTED',
    review_remark    VARCHAR(255) DEFAULT NULL COMMENT '审核备注',
    create_time      DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted          TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_id (user_id),
    KEY idx_review_status (review_status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='医生信息扩展表';

-- ---------- 2. 节气文化 ----------

CREATE TABLE IF NOT EXISTS solar_term (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    term_key      VARCHAR(30)  NOT NULL COMMENT '英文键(lichun等)',
    name          VARCHAR(10)  NOT NULL COMMENT '节气名称',
    order_no      INT          NOT NULL COMMENT '节气序号 1-24',
    season        VARCHAR(10)  NOT NULL COMMENT '所属季节',
    month_span    VARCHAR(20)  DEFAULT NULL COMMENT '公历月份区间',
    intro         TEXT         DEFAULT NULL COMMENT '节气渊源/简介',
    origin        TEXT         DEFAULT NULL COMMENT '名称由来',
    poem          TEXT         DEFAULT NULL COMMENT '经典诗词',
    custom        TEXT         DEFAULT NULL COMMENT '传统习俗',
    history       TEXT         DEFAULT NULL COMMENT '历史文化：渊源/祭祀演变/得名传说/文学意象',
    custom_detail TEXT         DEFAULT NULL COMMENT '民俗活动详情（换行分隔条目）',
    health_tips   TEXT         DEFAULT NULL COMMENT '顺时养生要义（起居/饮食/情志运动）',
    theme_colors  JSON         DEFAULT NULL COMMENT '主题色板{primary,secondary,gradient,particle}',
    icon_name     VARCHAR(50)  DEFAULT NULL COMMENT '图标标识',
    create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted       TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_term_key (term_key),
    UNIQUE KEY uk_order (order_no)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='二十四节气文化表';

CREATE TABLE IF NOT EXISTS solar_term_pentad (
    id               BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    term_id          BIGINT      NOT NULL COMMENT '节气ID',
    seq              TINYINT     NOT NULL COMMENT '候序号 1/2/3',
    name             VARCHAR(20) NOT NULL COMMENT '候名(如东风解冻)',
    description      VARCHAR(200) DEFAULT NULL COMMENT '候候象描述',
    climate_relation VARCHAR(200) DEFAULT NULL COMMENT '与气候的关联说明',
    create_time      DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time      DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted          TINYINT     NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_term_seq (term_id, seq)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='三候物候表';

CREATE TABLE IF NOT EXISTS solar_term_calendar (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    term_id     BIGINT      NOT NULL COMMENT '节气ID',
    year        INT         NOT NULL COMMENT '年份',
    start_date  DATE        NOT NULL COMMENT '起始日期(交节日期)',
    end_date    DATE        NOT NULL COMMENT '结束日期',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT     NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_year_term (year, term_id),
    KEY idx_start_date (start_date)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='百年节气历日历表';

-- ---------- 3. 城市与配置 ----------

CREATE TABLE IF NOT EXISTS sys_city (
    id         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    city_code  VARCHAR(20) NOT NULL COMMENT '城市代码(和风LocationID或自定)',
    name       VARCHAR(30) NOT NULL COMMENT '城市名称',
    pinyin     VARCHAR(60) DEFAULT NULL COMMENT '城市拼音',
    province   VARCHAR(30) DEFAULT NULL COMMENT '省份',
    create_time DATETIME   DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME   DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted    TINYINT     NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_city_code (city_code),
    KEY idx_name (name),
    KEY idx_pinyin (pinyin)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='城市表';

CREATE TABLE IF NOT EXISTS sys_config (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    config_key   VARCHAR(100) NOT NULL COMMENT '配置键',
    config_value VARCHAR(500) DEFAULT NULL COMMENT '配置值',
    remark       VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted      TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_config_key (config_key)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='系统配置表';

-- ---------- 4. 体质自测 ----------

CREATE TABLE IF NOT EXISTS user_constitution (
    id                BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id           BIGINT      NOT NULL COMMENT '用户ID',
    test_date         DATE        NOT NULL COMMENT '测试日期',
    constitution_type VARCHAR(20) NOT NULL COMMENT '体质类型(PINGHE/QIXU/YANGXU/YINXU/TANSHI/SHIRE/XUEYU/QIYU/TEBING)',
    scores            JSON        DEFAULT NULL COMMENT '九种体质得分{type:score}',
    summary           VARCHAR(500) DEFAULT NULL COMMENT '结果摘要',
    create_time       DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time       DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted           TINYINT     NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_user_date (user_id, test_date)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='用户体质表';

CREATE TABLE IF NOT EXISTS constitution_question (
    id        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    q_type    VARCHAR(20)  NOT NULL COMMENT '所属体质维度',
    question  VARCHAR(300) NOT NULL COMMENT '题干',
    option_a  VARCHAR(100) DEFAULT NULL COMMENT '选项A',
    score_a   INT          DEFAULT NULL COMMENT '选项A得分',
    option_b  VARCHAR(100) DEFAULT NULL COMMENT '选项B',
    score_b   INT          DEFAULT NULL COMMENT '选项B得分',
    create_time DATETIME   DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME   DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted   TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_q_type (q_type)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='体质自测题目表';

-- ---------- 5. 中药材与药膳知识库 ----------

CREATE TABLE IF NOT EXISTS tcm_herb (
    id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name             VARCHAR(50)  NOT NULL COMMENT '药材名',
    pinyin           VARCHAR(100) DEFAULT NULL COMMENT '全拼(检索冗余)',
    initials         VARCHAR(50)  DEFAULT NULL COMMENT '首字母缩写(检索冗余)',
    aliases          VARCHAR(200) DEFAULT NULL COMMENT '别名(逗号分隔)',
    property         VARCHAR(10)  DEFAULT NULL COMMENT '药性: 寒/热/温/凉/平',
    flavor           VARCHAR(50)  DEFAULT NULL COMMENT '五味: 酸苦甘辛咸淡',
    meridian         VARCHAR(100) DEFAULT NULL COMMENT '归经: 肝、肺、脾…',
    efficacy         VARCHAR(300) DEFAULT NULL COMMENT '功效',
    indications      VARCHAR(500) DEFAULT NULL COMMENT '主治',
    contraindication VARCHAR(300) DEFAULT NULL COMMENT '用药禁忌',
    edible           TINYINT      NOT NULL DEFAULT 0 COMMENT '是否药食同源 1是 0否',
    conflict_groups  VARCHAR(200) DEFAULT NULL COMMENT '禁忌组编码CSV(如G_BANXIA,G_FUZI)',
    source           VARCHAR(50)  DEFAULT NULL COMMENT '出处',
    category         VARCHAR(30)  DEFAULT NULL COMMENT '功效类别: 补气/补血/活血/清热…',
    modern_research  VARCHAR(500) DEFAULT NULL COMMENT '现代研究',
    usage_dosage     VARCHAR(300) DEFAULT NULL COMMENT '用法用量',
    dietary_taboos   VARCHAR(300) DEFAULT NULL COMMENT '饮食忌口(与食材/饮品禁忌)',
    dietary_pairing  VARCHAR(300) DEFAULT NULL COMMENT '药膳搭配',
    cultural_story   TEXT         DEFAULT NULL COMMENT '历史文化典故(完整故事)',
    safety_tips      VARCHAR(500) DEFAULT NULL COMMENT '安全提示',
    edible_note      VARCHAR(300) DEFAULT NULL COMMENT '药食同源补充说明(非目录/慎用人群)',
    favorites_count  INT          NOT NULL DEFAULT 0 COMMENT '收藏量',
    create_time      DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted          TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_name (name),
    KEY idx_pinyin (pinyin),
    KEY idx_initials (initials),
    KEY idx_edible (edible)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='中药材知识库表';

CREATE TABLE IF NOT EXISTS tcm_diet_recipe (
    id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name             VARCHAR(100) NOT NULL COMMENT '药膳名',
    main_ingredients VARCHAR(500) DEFAULT NULL COMMENT '主料(逗号分隔)',
    cooking_steps    TEXT         DEFAULT NULL COMMENT '烹饪步骤',
    suitable_crowd   VARCHAR(300) DEFAULT NULL COMMENT '适宜人群',
    taboo_crowd      VARCHAR(300) DEFAULT NULL COMMENT '禁忌人群',
    images           VARCHAR(255) DEFAULT NULL COMMENT '图片URL',
    ref_count        INT          NOT NULL DEFAULT 0 COMMENT '被引用次数',
    create_time      DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted          TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='节气药膳食谱表';

CREATE TABLE IF NOT EXISTS rel_recipe_herb (
    id          BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    recipe_id   BIGINT NOT NULL COMMENT '药膳ID',
    herb_id     BIGINT NOT NULL COMMENT '药材ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_recipe_herb (recipe_id, herb_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='药膳药材关联表';

CREATE TABLE IF NOT EXISTS rel_recipe_solar_term (
    id          BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    recipe_id   BIGINT NOT NULL COMMENT '药膳ID',
    term_id     BIGINT NOT NULL COMMENT '节气ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_recipe_term (recipe_id, term_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='药膳节气体质匹配表';

CREATE TABLE IF NOT EXISTS tcm_conflict_rule (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    group_a     VARCHAR(50) NOT NULL COMMENT '禁忌组A',
    group_b     VARCHAR(50) NOT NULL COMMENT '禁忌组B',
    rule_type   VARCHAR(20) NOT NULL COMMENT '规则类型: SHIBAFAN/SHIJIUWEI',
    description VARCHAR(300) DEFAULT NULL COMMENT '规则描述',
    source      VARCHAR(50)  DEFAULT NULL COMMENT '出处',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT     NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_group_pair (group_a, group_b)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='十八反十九畏禁忌规则表';

-- ---------- 6. 三维养生推荐规则 ----------

CREATE TABLE IF NOT EXISTS tcm_recommend_rule (
    id                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    term_id           BIGINT       DEFAULT NULL COMMENT '节气ID(NULL=通用)',
    constitution      VARCHAR(20)  DEFAULT NULL COMMENT '体质(NULL=通用)',
    weather_condition JSON         DEFAULT NULL COMMENT '天气条件{temp_min,temp_max,humidity,wind_level,aqi,uv}(null项不限)',
    advice_type       VARCHAR(20)  NOT NULL COMMENT '建议类型: CLOTHING/DIET/ACUPOINT/ROUTINE/EXERCISE/TRAVEL',
    priority          INT          NOT NULL DEFAULT 0 COMMENT '优先级(高者优先)',
    content           JSON         NOT NULL COMMENT '建议内容{title,items[],tip}',
    enabled           TINYINT      NOT NULL DEFAULT 1 COMMENT '是否启用',
    create_time       DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time       DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted           TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_match (term_id, constitution, advice_type),
    KEY idx_enabled (enabled)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='三维养生匹配规则表';

-- ---------- 7. 在线问诊 ----------

CREATE TABLE IF NOT EXISTS consultation_order (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_no    VARCHAR(30)  NOT NULL COMMENT '问诊单号',
    patient_id  BIGINT       NOT NULL COMMENT '患者用户ID',
    doctor_id   BIGINT       NOT NULL COMMENT '医生用户ID',
    type        VARCHAR(20)  NOT NULL DEFAULT 'TEXT' COMMENT '问诊类型: TEXT/VIDEO',
    status      VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING/ACCEPTED/IN_PROGRESS/COMPLETED/CANCELLED',
    symptom     VARCHAR(500) DEFAULT NULL COMMENT '患者症状描述',
    pre_consult JSON         DEFAULT NULL COMMENT '预诊病历快照{term,weather,constitution}',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    start_time  DATETIME     DEFAULT NULL COMMENT '开始问诊时间',
    end_time    DATETIME     DEFAULT NULL COMMENT '结束时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_patient (patient_id),
    KEY idx_doctor_status (doctor_id, status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='在线问诊订单表';

CREATE TABLE IF NOT EXISTS consultation_message (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_id    BIGINT       NOT NULL COMMENT '问诊单ID',
    sender_id   BIGINT       NOT NULL COMMENT '发送者用户ID',
    msg_type    VARCHAR(20)  NOT NULL DEFAULT 'TEXT' COMMENT '消息类型: TEXT/IMAGE',
    content     VARCHAR(2000) DEFAULT NULL COMMENT '消息内容',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_order (order_id, create_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='问诊消息表';

-- ---------- 8. 电子处方 ----------

CREATE TABLE IF NOT EXISTS prescriptions (
    id                 BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_no           VARCHAR(30)  NOT NULL COMMENT '处方单号',
    order_id           BIGINT       NOT NULL COMMENT '问诊单ID',
    doctor_id          BIGINT       NOT NULL COMMENT '医生用户ID',
    patient_id         BIGINT       NOT NULL COMMENT '患者用户ID',
    type               VARCHAR(20)  NOT NULL COMMENT '处方类型: TCM/DIET/WELLNESS',
    title              VARCHAR(100) DEFAULT NULL COMMENT '处方标题',
    diagnosis          VARCHAR(500) DEFAULT NULL COMMENT '辨证诊断',
    guidance           TEXT         DEFAULT NULL COMMENT '医嘱调理建议',
    decoction_method   VARCHAR(300) DEFAULT NULL COMMENT '煎服法',
    term_taboos        VARCHAR(300) DEFAULT NULL COMMENT '节气禁忌',
    conflict_warnings  JSON         DEFAULT NULL COMMENT '已确认的用药禁忌{herbA,herbB,description}',
    status             VARCHAR(20)  NOT NULL DEFAULT 'ISSUED' COMMENT '状态: ISSUED/ARCHIVED',
    created_at         DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '开具时间',
    create_time        DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time        DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted            TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_order_id (order_id),
    KEY idx_patient (patient_id),
    KEY idx_doctor (doctor_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='电子处方表';

CREATE TABLE IF NOT EXISTS prescription_item (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    prescription_id BIGINT       NOT NULL COMMENT '处方ID',
    herb_id         BIGINT       DEFAULT NULL COMMENT '药材ID(NULL=自定义',
    herb_name       VARCHAR(50)  NOT NULL COMMENT '药材名(冗余)',
    dosage          VARCHAR(20)  DEFAULT NULL COMMENT '剂量',
    unit            VARCHAR(20)  DEFAULT 'g' COMMENT '单位',
    note            VARCHAR(200) DEFAULT NULL COMMENT '备注(如先煎/后下)',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_prescription (prescription_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='处方条目表';

CREATE TABLE IF NOT EXISTS rel_prescription_recipe (
    id              BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    prescription_id BIGINT NOT NULL COMMENT '处方ID',
    recipe_id       BIGINT NOT NULL COMMENT '药膳ID',
    create_time     DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_prescription_recipe (prescription_id, recipe_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='处方药膳引用表';

-- ---------- 9. 医生社区 ----------

CREATE TABLE IF NOT EXISTS doctor_community_post (
    id                      BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    doctor_id               BIGINT       NOT NULL COMMENT '医生用户ID',
    title                   VARCHAR(200) NOT NULL COMMENT '帖子标题',
    term_id                 BIGINT       DEFAULT NULL COMMENT '关联节气ID',
    case_desc               TEXT         DEFAULT NULL COMMENT '病案描述(脱敏)',
    treatment               TEXT         DEFAULT NULL COMMENT '辨证施治过程',
    experience_prescription TEXT         DEFAULT NULL COMMENT '经验方',
    status                  TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1正常 0隐藏',
    view_count              INT          NOT NULL DEFAULT 0 COMMENT '浏览量',
    comment_count           INT          NOT NULL DEFAULT 0 COMMENT '评论数',
    create_time             DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time             DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted                 TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_doctor (doctor_id),
    KEY idx_term (term_id),
    KEY idx_create_time (create_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='医生社区帖子表';

CREATE TABLE IF NOT EXISTS doctor_community_comment (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    post_id     BIGINT       NOT NULL COMMENT '帖子ID',
    doctor_id   BIGINT       NOT NULL COMMENT '评论医生用户ID',
    content     VARCHAR(1000) NOT NULL COMMENT '评论内容',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_post (post_id, create_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='医生社区评论表';

-- ---------- 10. 打卡与个人中心 ----------

CREATE TABLE IF NOT EXISTS user_check_in (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT      NOT NULL COMMENT '用户ID',
    check_date  DATE        NOT NULL COMMENT '打卡日期',
    element     VARCHAR(10) DEFAULT NULL COMMENT '五行(木/火/土/金/水)',
    emotion     VARCHAR(30) DEFAULT NULL COMMENT '心情',
    note        VARCHAR(200) DEFAULT NULL COMMENT '打卡备注',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT     NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_date (user_id, check_date)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT ='用户五行打卡表';
