package com.luck.report.web.modules.datasource.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 数据源视图对象
 *
 * @author luck
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportDatasourceVO {

    /**
     * 主键ID
     */
    private String id;

    /**
     * 数据源名称
     */
    private String name;

    /**
     * 数据源类型
     */
    private String type;

    /**
     * 主机地址
     */
    private String host;

    /**
     * 端口号
     */
    private Integer port;

    /**
     * 数据库名
     */
    private String databaseName;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码（仅写入时使用，toVO 不设置此字段）
     */
    private String password;

    /**
     * 完整JDBC连接URL
     */
    private String connectionUrl;

    /**
     * JDBC驱动类名
     */
    private String driverClassName;

    /**
     * 连接方式：host-主机拼装URL，url-直接使用完整URL
     */
    private String connectMode;

    /**
     * 是否启用
     */
    private Boolean enabled;

    /**
     * 连接测试状态：success/failed/unknown
     */
    private String testStatus;

    /**
     * 描述
     */
    private String description;

    /**
     * 已初始化的表名列表（JSON格式存储）
     */
    private String initializedTables;

    /**
     * 创建人ID
     */
    private String createBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
