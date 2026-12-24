-- =============================================================================
-- Luck Report 增量升级脚本
-- 版本：v2.0.12-2026122401
-- 数据库类型：PostgreSQL
-- 适用：已按 luck_report.sql 初始化的存量环境（新装环境直接执行最新 luck_report.sql 即可）
-- 变更：luck_report_datasource 增加 connect_mode 列（连接方式：host、url）
-- =============================================================================

ALTER TABLE luck_report_datasource ADD COLUMN IF NOT EXISTS connect_mode VARCHAR(10);

COMMENT ON COLUMN luck_report_datasource.connect_mode IS '连接方式：host、url';
