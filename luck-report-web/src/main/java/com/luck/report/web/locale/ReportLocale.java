package com.luck.report.web.locale;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 报表模块语言定义
 */
public final class ReportLocale {

    public static final ReportLocale ZH = new ReportLocale("zh");
    public static final ReportLocale EN = new ReportLocale("en");
    public static final ReportLocale DEFAULT = ZH;

    private final String code;

    private static final Map<String, ReportLocale> REGISTRY = new LinkedHashMap<>();

    static {
        REGISTRY.put("zh", ZH);
        REGISTRY.put("en", EN);
    }

    private ReportLocale(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    /**
     * 注册语言，已存在则返回原实例
     */
    public static synchronized ReportLocale register(String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("locale code cannot be null or empty");
        }
        String normalized = code.trim().toLowerCase(Locale.ROOT);
        ReportLocale existing = REGISTRY.get(normalized);
        if (existing != null) {
            return existing;
        }
        ReportLocale created = new ReportLocale(normalized);
        REGISTRY.put(normalized, created);
        return created;
    }

    /**
     * 按语言码解析，无法识别返回 null
     */
    public static synchronized ReportLocale of(String value) {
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
     * 已注册语言列表（注册顺序）
     */
    public static synchronized Collection<ReportLocale> values() {
        return Collections.unmodifiableList(new ArrayList<>(REGISTRY.values()));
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
