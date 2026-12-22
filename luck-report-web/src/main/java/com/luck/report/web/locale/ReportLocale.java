package com.luck.report.web.locale;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 报表模块语言定义
 */
public final class ReportLocale {

    public static final ReportLocale ZH = new ReportLocale("zh");
    public static final ReportLocale EN = new ReportLocale("en");
    public static final ReportLocale DEFAULT = ZH;

    private final String code;

    private static final Map<String, ReportLocale> REGISTRY = new ConcurrentHashMap<>();

    static {
        REGISTRY.put("zh", ZH);
        REGISTRY.put("cn", ZH);
        REGISTRY.put("en", EN);
    }

    private ReportLocale(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    /**
     * 注册自定义语言，已存在则返回原实例
     */
    public static ReportLocale register(String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("locale code cannot be null or empty");
        }
        String normalized = code.trim().toLowerCase(Locale.ROOT);
        return REGISTRY.computeIfAbsent(normalized, ReportLocale::new);
    }

    /**
     * 兼容 zh / zh_CN / zh-CN / ja-JP 等写法，无法识别返回 null
     */
    public static ReportLocale of(String value) {
        if (value == null) {
            return null;
        }
        String raw = value.trim().toLowerCase(Locale.ROOT);
        if (raw.isEmpty()) {
            return null;
        }
        ReportLocale exact = REGISTRY.get(raw);
        if (exact != null) {
            return exact;
        }
        String prefix = raw.split("[_-]")[0];
        return REGISTRY.get(prefix);
    }

    /**
     * 所有已注册语言（内置 + 自定义）
     */
    public static Collection<ReportLocale> values() {
        return new LinkedHashSet<>(REGISTRY.values());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ReportLocale)) {
            return false;
        }
        return code.equals(((ReportLocale) o).code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return code;
    }
}
