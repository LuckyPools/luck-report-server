package com.luck.report.web.locale;

/**
 * 多语言扩展接口，宿主项目声明为 Spring Bean 即可被自动发现。
 */
public interface ReportLocaleConfigurer {

    void configure(ReportLocaleRegistrar registrar);
}
