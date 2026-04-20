-- ============================================================
-- BabyBoss 数据库增量升级脚本
-- 适用于已有旧数据库的环境，合并执行所有历史变更
-- 执行顺序：先 init.sql（建表），再 init_data.sql（基础数据），
--           再本脚本（增量变更），最后 extend 脚本（扩展数据）
-- ============================================================

-- ============================================================
-- V1. naming_record 表新增字段（取名详情展示）
-- ============================================================
ALTER TABLE `naming_record` MODIFY COLUMN `name_source` VARCHAR(100) COMMENT '取名方式:wuxing/surname/popular/ai';
ALTER TABLE `naming_record` ADD COLUMN IF NOT EXISTS `name_char_details` TEXT COMMENT '名字各字五行详情(JSON)' AFTER `name_meaning`;
ALTER TABLE `naming_record` ADD COLUMN IF NOT EXISTS `name_wuxing_supplement` TEXT COMMENT '五行分析/姓氏来历说明' AFTER `name_char_details`;
ALTER TABLE `naming_record` ADD COLUMN IF NOT EXISTS `surname_wuxing` VARCHAR(10) COMMENT '姓氏五行属性' AFTER `name_wuxing_supplement`;

-- ============================================================
-- V2. 新建 surname_origin 表（姓氏来历，从 surname_wuxing 解耦）
-- ============================================================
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

-- ============================================================
-- V3. 清理 surname_wuxing 表中可能残留的 origin/meaning 列
-- （如果之前误加过，则删除）
-- ============================================================
-- 注意：以下语句在列不存在时会报错，可忽略错误继续执行
-- ALTER TABLE `surname_wuxing` DROP COLUMN IF EXISTS `origin`;
-- ALTER TABLE `surname_wuxing` DROP COLUMN IF EXISTS `meaning`;
-- ALTER TABLE `surname_wuxing` DROP COLUMN IF EXISTS `pinyin`;
-- ALTER TABLE `surname_wuxing` DROP COLUMN IF EXISTS `stroke_count`;
