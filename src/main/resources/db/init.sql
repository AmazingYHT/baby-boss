-- BabyBoss 取名系统数据库初始化脚本
-- 数据库: baby_boss

-- 1. 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id`              VARCHAR(36) PRIMARY KEY COMMENT '用户ID',
    `username`        VARCHAR(50) UNIQUE COMMENT '用户名',
    `phone`           VARCHAR(20) UNIQUE COMMENT '手机号',
    `nickname`        VARCHAR(50) COMMENT '昵称',
    `password`        VARCHAR(100) COMMENT '密码(预留)',
    `status`          TINYINT DEFAULT 1 COMMENT '状态:1正常,0禁用',
    `last_login_time` DATETIME COMMENT '最后登录时间',
    `login_count`     INT DEFAULT 0 COMMENT '登录次数',
    `create_time`     DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 取名会话表（每次取名生成多个名字，合并为一条会话记录）
CREATE TABLE IF NOT EXISTS `naming_session` (
    `id`              VARCHAR(36) PRIMARY KEY COMMENT '会话ID',
    `user_id`         VARCHAR(36) NOT NULL COMMENT '用户ID',
    `surname`         VARCHAR(20) COMMENT '姓氏',
    `gender`          VARCHAR(10) COMMENT '性别:男/女',
    `birth_date`      DATETIME COMMENT '出生日期时间',
    `name_source`     VARCHAR(20) COMMENT '取名方式:wuxing/ai/surname/popular',
    `name_count`      INT DEFAULT 0 COMMENT '生成的名字数量',
    `create_time`     DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `expire_time`     DATETIME COMMENT '过期时间(3个月后)',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='取名会话表';

-- 3. 取名记录表
CREATE TABLE IF NOT EXISTS `naming_record` (
    `id`              VARCHAR(36) PRIMARY KEY COMMENT '记录ID',
    `session_id`      VARCHAR(36) COMMENT '会话ID(关联naming_session)',
    `user_id`         VARCHAR(36) NOT NULL COMMENT '用户ID',
    `child_name`      VARCHAR(50) COMMENT '生成的名字',
    `gender`          VARCHAR(10) COMMENT '性别:男/女',
    `birth_date`      DATETIME COMMENT '出生日期时间',
    `birth_calendar`  VARCHAR(50) COMMENT '农历日期',
    `bazi`            VARCHAR(100) COMMENT '八字(年月日时干支)',
    `wuxing_result`   VARCHAR(200) COMMENT '五行分析结果',
    `wuxing_lack`     VARCHAR(50) COMMENT '缺少的五行',
    `name_source`     VARCHAR(100) COMMENT '取名方式:wuxing/surname/popular/ai',
    `name_meaning`    TEXT COMMENT '名字寓意解读',
    `name_char_details` TEXT COMMENT '名字各字五行详情(JSON)',
    `name_wuxing_supplement` TEXT COMMENT '五行分析/姓氏来历说明',
    `surname_wuxing`  VARCHAR(10) COMMENT '姓氏五行属性',
    `score`           INT COMMENT '名字评分(1-100)',
    `is_favorited`    TINYINT DEFAULT 0 COMMENT '是否已收藏:0=未收藏,1=已收藏',
    `create_time`     DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `expire_time`     DATETIME COMMENT '过期时间(3个月后)',
    INDEX `idx_session_id` (`session_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='取名记录表';

-- 3. 流行字库表（网络上流行的取名用字）
CREATE TABLE IF NOT EXISTS `popular_char` (
    `id`              VARCHAR(36) PRIMARY KEY,
    `char_name`       VARCHAR(10) NOT NULL COMMENT '汉字',
    `pinyin`          VARCHAR(50) COMMENT '拼音',
    `meaning`         VARCHAR(500) COMMENT '字义',
    `gender`          VARCHAR(10) COMMENT '适用性别:男/女/通用',
    `popularity`      INT DEFAULT 0 COMMENT '流行度',
    `year`            INT COMMENT '流行年份',
    `create_time`     DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_char` (`char_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='流行字库表';

-- 3b. 五行取名词库表（按五行分类的取名好字，专供五行取名使用）
CREATE TABLE IF NOT EXISTS `wuxing_char` (
    `id`              VARCHAR(36) PRIMARY KEY,
    `char_name`       VARCHAR(10) NOT NULL COMMENT '汉字',
    `pinyin`          VARCHAR(50) COMMENT '拼音',
    `wuxing`          VARCHAR(10) NOT NULL COMMENT '五行属性:金/木/水/火/土',
    `meaning`         VARCHAR(500) COMMENT '字义和寓意',
    `gender`          VARCHAR(10) COMMENT '适用性别:男/女/通用',
    `popularity`      INT DEFAULT 0 COMMENT '取名推荐度(越高越推荐)',
    `create_time`     DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_char` (`char_name`),
    INDEX `idx_wuxing` (`wuxing`),
    INDEX `idx_gender` (`gender`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='五行取名词库表';

-- 4. 姓氏名字库表
CREATE TABLE IF NOT EXISTS `surname_name` (
    `id`              VARCHAR(36) PRIMARY KEY,
    `surname`         VARCHAR(20) NOT NULL COMMENT '姓氏',
    `name_char`       VARCHAR(10) NOT NULL COMMENT '名字用字',
    `pinyin`          VARCHAR(50) COMMENT '拼音',
    `wuxing`          VARCHAR(10) COMMENT '五行属性',
    `meaning`         VARCHAR(500) COMMENT '寓意',
    `gender`          VARCHAR(10) COMMENT '适用性别:男/女/通用',
    `create_time`     DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_surname` (`surname`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='姓氏名字库表';

-- 5. 姓氏五行表
CREATE TABLE IF NOT EXISTS `surname_wuxing` (
    `id`              VARCHAR(36) PRIMARY KEY,
    `surname`         VARCHAR(20) NOT NULL COMMENT '姓氏',
    `wuxing`          VARCHAR(10) NOT NULL COMMENT '五行属性:金/木/水/火/土',
    `create_time`     DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_surname` (`surname`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='姓氏五行表';

-- 6. 姓氏来历表
CREATE TABLE IF NOT EXISTS `surname_origin` (
    `id`              VARCHAR(36) PRIMARY KEY,
    `surname`         VARCHAR(20) NOT NULL COMMENT '姓氏',
    `pinyin`          VARCHAR(50) COMMENT '拼音',
    `stroke_count`    INT COMMENT '笔画数',
    `origin`          VARCHAR(1000) COMMENT '姓氏来历',
    `meaning`         VARCHAR(500) COMMENT '姓氏含义',
    `create_time`     DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_surname` (`surname`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='姓氏来历表';
