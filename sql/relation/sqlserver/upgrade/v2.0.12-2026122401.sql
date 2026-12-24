-- =============================================================================
-- Luck Report 增量升级脚本
-- 版本：v2.0.12-2026122401
-- 数据库类型：SQL Server
-- 适用：已按 luck_report.sql 初始化的存量环境（新装环境直接执行最新 luck_report.sql 即可）
-- 变更：luck_report_datasource 增加 connect_mode 列（连接方式：host、url）
-- =============================================================================

IF COL_LENGTH('luck_report_datasource', 'connect_mode') IS NULL
BEGIN
    ALTER TABLE luck_report_datasource ADD connect_mode NVARCHAR(10);
END
GO

EXEC sp_addextendedproperty 'MS_Description', N'连接方式：host、url',
    'SCHEMA', 'dbo', 'TABLE', 'luck_report_datasource', 'COLUMN', 'connect_mode';
GO
