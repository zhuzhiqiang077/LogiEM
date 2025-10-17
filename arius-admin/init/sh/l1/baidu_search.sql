-- =============================================
-- 百度搜索功能数据库初始化脚本
-- 创建时间: 2025-10-17
-- 说明: 包含搜索历史、热门搜索统计、搜索索引配置三张表
-- =============================================

-- 1. 搜索历史表
DROP TABLE IF EXISTS `search_history`;
CREATE TABLE `search_history` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_name` VARCHAR(128) NOT NULL COMMENT '用户名',
  `keyword` VARCHAR(256) NOT NULL COMMENT '搜索关键词',
  `resource_types` VARCHAR(512) DEFAULT NULL COMMENT '资源类型过滤(JSON数组)',
  `result_count` INT DEFAULT 0 COMMENT '搜索结果数量',
  `search_time` BIGINT NOT NULL COMMENT '搜索时间戳',
  `app_id` INT NOT NULL COMMENT '应用ID',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_time` (`user_name`, `search_time` DESC) USING BTREE COMMENT '用户搜索时间索引',
  KEY `idx_keyword` (`keyword`) USING BTREE COMMENT '关键词索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='搜索历史表';

-- 2. 热门搜索统计表
DROP TABLE IF EXISTS `hot_search_statistics`;
CREATE TABLE `hot_search_statistics` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `keyword` VARCHAR(256) NOT NULL COMMENT '搜索关键词',
  `search_count` INT DEFAULT 0 COMMENT '搜索次数',
  `last_search_time` BIGINT NOT NULL COMMENT '最后搜索时间',
  `trend_score` DECIMAL(10,2) DEFAULT 0.00 COMMENT '趋势分数',
  `stat_date` DATE NOT NULL COMMENT '统计日期',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_keyword_date` (`keyword`, `stat_date`) USING BTREE COMMENT '关键词日期唯一索引',
  KEY `idx_count` (`search_count` DESC) USING BTREE COMMENT '搜索次数索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='热门搜索统计表';

-- 3. 搜索索引配置表
DROP TABLE IF EXISTS `search_index_config`;
CREATE TABLE `search_index_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `resource_type` VARCHAR(64) NOT NULL COMMENT '资源类型(cluster/template/index/app)',
  `resource_id` VARCHAR(256) NOT NULL COMMENT '资源ID',
  `title` VARCHAR(512) NOT NULL COMMENT '标题',
  `description` TEXT COMMENT '描述',
  `searchable_content` TEXT NOT NULL COMMENT '可搜索内容',
  `tags` VARCHAR(1024) DEFAULT NULL COMMENT '标签(JSON数组)',
  `weight` INT DEFAULT 0 COMMENT '权重(影响排序)',
  `status` TINYINT DEFAULT 1 COMMENT '状态(1:启用 0:禁用)',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_resource` (`resource_type`, `resource_id`) USING BTREE COMMENT '资源唯一索引',
  FULLTEXT KEY `ft_content` (`title`, `searchable_content`) WITH PARSER ngram COMMENT '全文索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='搜索索引配置表';

-- 初始化说明
-- 1. search_history: 用于存储用户搜索历史,支持按用户和时间快速查询
-- 2. hot_search_statistics: 用于统计热门搜索关键词,支持趋势分析
-- 3. search_index_config: 用于存储可搜索资源的索引信息,支持全文搜索

-- 验证脚本
-- SHOW CREATE TABLE search_history;
-- SHOW CREATE TABLE hot_search_statistics;
-- SHOW CREATE TABLE search_index_config;
