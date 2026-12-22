package com.luck.report.web.locale;

import java.util.Map;

/**
 * 多语言注册器，在 ReportLocaleConfigurer 中使用。
 */
public final class ReportLocaleRegistrar {

    public ReportLocaleRegistrar() {
    }

    /**
     * 注册新语言并自动加载对应的 properties 文件
     */
    public ReportLocale register(String code) {
        return ReportI18n.registerLocale(code);
    }

    /**
     * 注册或覆盖指定语言的文案
     */
    public void registerMessages(ReportLocale locale, Map<String, String> messages) {
        ReportI18n.register(locale, messages);
    }
}
