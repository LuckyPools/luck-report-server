-- =============================================================================
-- Luck Report 增量升级脚本
-- 版本：v2.0.11-2026122301
-- 数据库类型：PostgreSQL
-- 适用：已按 luck_report.sql 初始化的存量环境（新装环境直接执行最新 luck_report.sql 即可）
-- 变更：luck_report_datasource 增加 driver_class_name 列，支持 custom 自定义数据源类型（驱动类名由用户提供）
-- =============================================================================

ALTER TABLE luck_report_datasource ADD COLUMN IF NOT EXISTS driver_class_name VARCHAR(255);

COMMENT ON COLUMN luck_report_datasource.driver_class_name IS 'JDBC驱动类名';
