-- ============================================================
-- 四川高考志愿填报指导系统 - 数据库 Schema
-- MySQL 8+ / 兼容 9.x
-- ============================================================

CREATE DATABASE IF NOT EXISTS gaokao DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gaokao;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`    VARCHAR(64)  NOT NULL COMMENT '用户名',
    `password`    VARCHAR(128) NOT NULL COMMENT 'BCrypt密码',
    `nickname`    VARCHAR(64)  DEFAULT NULL COMMENT '昵称',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `role`        VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT '角色: ADMIN/USER',
    `province`    VARCHAR(32)  DEFAULT NULL COMMENT '省份',
    `subject_type` VARCHAR(16) DEFAULT NULL COMMENT '科类: 物理/历史',
    `score`       INT UNSIGNED DEFAULT NULL COMMENT '高考分数',
    `deleted`     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB COMMENT='用户';

-- 学校表
CREATE TABLE IF NOT EXISTS `school` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '学校ID',
    `name`        VARCHAR(64)  NOT NULL COMMENT '学校名称',
    `province`    VARCHAR(32)  DEFAULT NULL COMMENT '所在省份',
    `city`        VARCHAR(32)  DEFAULT NULL COMMENT '所在城市',
    `level`       VARCHAR(32)  DEFAULT NULL COMMENT '办学层次: 985/211/双一流/普通',
    `type`        VARCHAR(32)  DEFAULT NULL COMMENT '类型: 综合/理工/师范...',
    `is_985`      TINYINT      NOT NULL DEFAULT 0 COMMENT '是否985',
    `is_211`      TINYINT      NOT NULL DEFAULT 0 COMMENT '是否211',
    `is_shuangyiliu` TINYINT   NOT NULL DEFAULT 0 COMMENT '是否双一流',
    `introduction` TEXT        COMMENT '学校简介',
    `cover_url`   VARCHAR(255) DEFAULT NULL COMMENT '封面图',
    `official_url` VARCHAR(255) DEFAULT NULL COMMENT '官网',
    `deleted`     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_school_province` (`province`),
    KEY `idx_school_level` (`level`)
) ENGINE=InnoDB COMMENT='学校';

-- 专业表
CREATE TABLE IF NOT EXISTS `major` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '专业ID',
    `name`        VARCHAR(64)  NOT NULL COMMENT '专业名称',
    `code`        VARCHAR(16)  DEFAULT NULL COMMENT '专业代码',
    `category`    VARCHAR(32)  DEFAULT NULL COMMENT '门类',
    `subject_requirement` VARCHAR(32) DEFAULT NULL COMMENT '选科要求',
    `description` TEXT         COMMENT '专业介绍',
    `deleted`     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_major_category` (`category`)
) ENGINE=InnoDB COMMENT='专业';

-- 学校-专业关联表（含招生计划与学费）
CREATE TABLE IF NOT EXISTS `school_major` (
    `id`           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `school_id`    BIGINT UNSIGNED NOT NULL COMMENT '学校ID',
    `major_id`     BIGINT UNSIGNED NOT NULL COMMENT '专业ID',
    `plan_count`   INT UNSIGNED DEFAULT NULL COMMENT '招生计划数',
    `tuition`      INT UNSIGNED DEFAULT NULL COMMENT '学费(元/年)',
    `deleted`      TINYINT NOT NULL DEFAULT 0,
    `create_time`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_school_major` (`school_id`, `major_id`),
    KEY `idx_sm_major` (`major_id`)
) ENGINE=InnoDB COMMENT='学校专业';

-- 历年分数线表
CREATE TABLE IF NOT EXISTS `score_line` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `school_id`   BIGINT UNSIGNED NOT NULL COMMENT '学校ID',
    `major_id`    BIGINT UNSIGNED DEFAULT NULL COMMENT '专业ID(可为空=院校线)',
    `year`        SMALLINT UNSIGNED NOT NULL COMMENT '年份',
    `province`    VARCHAR(32)  NOT NULL COMMENT '省份',
    `subject_type` VARCHAR(16) NOT NULL COMMENT '科类',
    `batch`       VARCHAR(32)  DEFAULT NULL COMMENT '批次: 本科一批/本科二批',
    `min_score`   INT UNSIGNED NOT NULL COMMENT '最低分',
    `min_rank`    INT UNSIGNED DEFAULT NULL COMMENT '最低位次',
    `avg_score`   INT UNSIGNED DEFAULT NULL COMMENT '平均分',
    `control_line` INT UNSIGNED DEFAULT NULL COMMENT '省控线',
    `deleted`     TINYINT NOT NULL DEFAULT 0,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_sl_school_year` (`school_id`, `year`),
    KEY `idx_sl_province` (`province`)
) ENGINE=InnoDB COMMENT='历年分数线';

-- 冲稳保推荐记录表
CREATE TABLE IF NOT EXISTS `recommendation` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `user_id`     BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `province`    VARCHAR(32)  NOT NULL,
    `subject_type` VARCHAR(16) NOT NULL,
    `score`       INT UNSIGNED NOT NULL COMMENT '用户分数',
    `rank`        INT UNSIGNED DEFAULT NULL COMMENT '用户位次',
    `strategy`    VARCHAR(16)  NOT NULL COMMENT '推荐策略: 冲稳保/位次法',
    `result_json` JSON         NOT NULL COMMENT '推荐结果(JSON)',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_rec_user` (`user_id`)
) ENGINE=InnoDB COMMENT='推荐记录';

-- 政策文档表(RAG)
CREATE TABLE IF NOT EXISTS `policy_doc` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `title`       VARCHAR(128) NOT NULL COMMENT '文档标题',
    `content`     LONGTEXT     NOT NULL COMMENT '文档内容',
    `source_url`  VARCHAR(255) DEFAULT NULL COMMENT '来源',
    `deleted`     TINYINT NOT NULL DEFAULT 0,
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='政策文档';

-- 默认管理员
INSERT INTO `user` (`username`, `password`, `nickname`, `role`)
VALUES ('admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '系统管理员', 'ADMIN')
ON DUPLICATE KEY UPDATE `username`=`username`;
-- 说明: 上面 admin 密码为 'admin123' 的 BCrypt 占位, 首次启动后建议修改

-- ============================================================
-- 四川新高考规则扩展（2025）
-- ============================================================

-- 院校专业组表（新高考投档单位）
CREATE TABLE IF NOT EXISTS `major_group` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `school_id`   BIGINT UNSIGNED NOT NULL COMMENT '学校ID',
    `group_no`    VARCHAR(16)  NOT NULL COMMENT '专业组编号，如 01/02',
    `name`        VARCHAR(64)  DEFAULT NULL COMMENT '专业组名称',
    `subject_req` VARCHAR(64)  NOT NULL COMMENT '选科要求，如 物理+化学',
    `plan_count`  INT UNSIGNED DEFAULT NULL COMMENT '计划数',
    `min_score`   INT UNSIGNED DEFAULT NULL COMMENT '2025最低分',
    `min_rank`    INT UNSIGNED DEFAULT NULL COMMENT '2025最低位次',
    `deleted`     TINYINT NOT NULL DEFAULT 0,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_mg_school` (`school_id`),
    UNIQUE KEY `uk_school_group` (`school_id`, `group_no`)
) ENGINE=InnoDB COMMENT='院校专业组';

-- 一分一段表（位次法基础）
CREATE TABLE IF NOT EXISTS `score_segment` (
    `id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `year`        SMALLINT UNSIGNED NOT NULL,
    `province`    VARCHAR(32)  NOT NULL DEFAULT '四川',
    `subject_type` VARCHAR(16) NOT NULL COMMENT '物理/历史',
    `score`       INT UNSIGNED NOT NULL COMMENT '分数',
    `cum_rank`    INT UNSIGNED NOT NULL COMMENT '该分数及以上累计人数(位次)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_ss_year_subject` (`year`, `subject_type`)
) ENGINE=InnoDB COMMENT='一分一段表';

-- 专业表增加选科要求字段（3+1+2 的 4 选 2）
