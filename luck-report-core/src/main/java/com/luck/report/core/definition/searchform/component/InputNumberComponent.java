package com.luck.report.core.definition.searchform.component;

import com.luck.report.core.definition.searchform.RenderContext;

public class InputNumberComponent extends BaseInputComponent {
    private static final long serialVersionUID = 1L;
    private boolean disabled;
    private String defaultValue;
    private Double min;
    private Double max;

    /**
     * 默认无参构造器
     */
    public InputNumberComponent() {}

    @Override
    public String initJs(RenderContext context) {
        return "";
    }

    public Double getMin() {
        return min;
    }

    public void setMin(Double min) {
        this.min = min;
    }

    public Double getMax() {
        return max;
    }

    public void setMax(Double max) {
        this.max = max;
    }

    public boolean getDisabled() {
        return disabled;
    }

    public void setDisabled(Boolean disabled) {
        this.disabled = disabled;
    }

    public String getDefaultValue() {
        return defaultValue;
    }

    public void setDefaultValue(String defaultValue) {
        this.defaultValue = defaultValue;
    }
}
