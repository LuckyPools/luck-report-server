package com.luck.report.web.modules.report.controller.designer;

import com.luck.report.web.common.domain.vo.ResultVO;
import com.luck.report.web.common.utils.ResultVOUtils;
import com.luck.report.core.definition.dataset.Field;
import com.luck.report.core.exception.ReportBizException;
import com.luck.report.core.exception.ReportException;
import com.luck.report.infra.modules.servlet.provider.ApiRequest;
import com.luck.report.infra.modules.servlet.utils.HttpUtils;
import com.luck.report.web.locale.ReportI18n;
import com.luck.report.web.modules.report.domain.vo.dataset.DataResult;
import com.luck.report.web.modules.report.domain.vo.request.BuildDatabaseTablesRequest;
import com.luck.report.web.modules.report.domain.vo.request.BuildFieldsRequest;
import com.luck.report.web.modules.report.domain.vo.request.PreviewDataRequest;
import com.luck.report.web.modules.report.domain.vo.request.TestConnectionRequest;
import com.luck.report.web.modules.report.service.impl.DatasourceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 数据源控制器
 *
 * @author luck-report
 * @since 1.0.0
 */
@RestController("bean.dbController")
@RequestMapping("${luck-report.servletPrefix:}/datasource")
public class DatasourceController {

    private static final Logger log = LoggerFactory.getLogger(DatasourceController.class);

    @Autowired
    @Qualifier("bean.dbService")
    private DatasourceService datasourceService;

    /**
     * 加载内置数据源
     */
    @RequestMapping("/load_builtin_datasources")
    public ResultVO<List<String>> loadBuildinDatasources() {
        return ResultVO.success(datasourceService.loadBuildinDatasources());
    }

    /**
     * 加载Bean方法
     */
    @RequestMapping("/load_methods")
    public ResultVO<List<String>> loadMethods(@RequestParam("beanId") String beanId) {
        return ResultVO.success(datasourceService.loadMethods(beanId));
    }

    /**
     * 构建类字段
     */
    @RequestMapping("/build_class")
    public ResultVO<List<Field>> buildClass(@RequestParam("clazz") String clazz) {
        try {
            return ResultVO.success(datasourceService.buildClass(clazz));
        } catch (ReportException e) {
            log.error("构建类字段失败", e);
            return ResultVO.error(ReportI18n.messageOf(e));
        }
    }

    /**
     * 构建数据库表
     */
    @RequestMapping("/build_database_tables")
    public ResultVO<List<Map<String, String>>> buildDatabaseTables(BuildDatabaseTablesRequest req) {
        try {
            return ResultVO.success(datasourceService.buildDatabaseTables(req));
        } catch (ReportException e) {
            log.error("构建数据库表失败", e);
            return ResultVOUtils.error("error.datasource.tablesFailed", ReportI18n.messageOf(e));
        }
    }

    /**
     * 构建字段
     */
    @RequestMapping("/build_fields")
    public ResultVO<List<Field>> buildFields(BuildFieldsRequest req) {
        try {
            ApiRequest apiRequest = HttpUtils.getRequest();
            return ResultVO.success(datasourceService.buildFields(req, apiRequest));
        } catch (ReportException e) {
            log.error("构建字段失败", e);
            return ResultVOUtils.error("error.datasource.columnsFailed", ReportI18n.messageOf(e));
        }
    }

    /**
     * 预览数据
     */
    @RequestMapping("/preview_data")
    public ResultVO<DataResult> previewData(PreviewDataRequest req) {
        try {
            ApiRequest apiRequest = HttpUtils.getRequest();
            return ResultVO.success(datasourceService.previewData(req, apiRequest));
        } catch (ReportException | ReportBizException | SecurityException | IOException e) {
            log.error("预览数据失败", e);
            return ResultVO.error(ReportI18n.messageOf(e));
        }
    }

    /**
     * 测试数据库连接
     */
    @RequestMapping("/test_connection")
    public ResultVO<Map<String, Object>> testConnection(
            @RequestParam(value = "username", required = false) String username,
            @RequestParam(value = "password", required = false) String password,
            @RequestParam("driver") String driver,
            @RequestParam("url") String url) {
        try {
            TestConnectionRequest req = new TestConnectionRequest(username, password, driver, url);
            return ResultVO.success(datasourceService.testConnection(req));
        } catch (ReportBizException e) {
            log.error("设计器连接测试失败", e);
            return ResultVO.error(ReportI18n.messageOf(e));
        }
    }
}
