package com.luck.report.web.modules.datasource.handler.impl;

import com.luck.report.core.exception.ReportBizException;
import com.luck.report.web.modules.datasource.domain.entity.ReportDatasource;
import com.luck.report.web.modules.datasource.domain.enums.ReportDatasourceTypeEnum;
import com.luck.report.web.modules.datasource.handler.DatasourceTypeHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 自定义数据源类型处理器：驱动类名与完整JDBC URL均由用户提供（如 DB2 等未内置的类型）
 *
 * @author luck
 */
@Component("bean.customDatasourceTypeHandler")
public class CustomDatasourceTypeHandler implements DatasourceTypeHandler {

    @Override
    public String typeName() {
        return ReportDatasourceTypeEnum.CUSTOM.getTypeName();
    }

    @Override
    public String buildConnectionUrl(ReportDatasource datasource) {
        if (!StringUtils.hasText(datasource.getConnectionUrl())) {
            throw new ReportBizException("error.datasource.customUrlRequired");
        }
        return datasource.getConnectionUrl();
    }
}
