package com.luck.report.web.utils;
public class ReportUtils {

    /**
     * 新建报表的空白模板
     */
    private static final String DEFAULT_REPORT_TEMPLATE = "luck-report/template/template.ureport.xml";

    private static final String ClASS_REPORT_TEMPLATE = "classpath:" + DEFAULT_REPORT_TEMPLATE;

    public static String getDefaultTemplatePath(){
        return DEFAULT_REPORT_TEMPLATE;
    }

    public static String getClassTemplatePath(){
        return ClASS_REPORT_TEMPLATE;
    }
}
