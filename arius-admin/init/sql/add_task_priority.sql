-- 为work_task表添加priority字段
-- 用于支持任务优先级功能

ALTER TABLE work_task ADD COLUMN priority INT DEFAULT 2 COMMENT '任务优先级: 1-高, 2-中, 3-低';

-- 为已存在的任务设置默认中优先级
UPDATE work_task SET priority = 2 WHERE priority IS NULL;

-- 添加索引以提升按优先级查询的性能
CREATE INDEX idx_priority ON work_task(priority);

-- 添加复合索引，支持按优先级和状态查询
CREATE INDEX idx_priority_status ON work_task(priority, status);
