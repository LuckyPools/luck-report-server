package com.luck.report.web.utils;

import org.dom4j.Attribute;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.XMLWriter;

import java.io.StringWriter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.luck.report.core.exception.ReportBizException;
import com.luck.report.web.locale.ReportI18n;

/**
 * 导入时规范化查询表单：剥离废弃属性并补齐缺失默认值
 */
public final class SearchFormImportUtils {

    private SearchFormImportUtils() {
    }

    /**
     * 导入时剥离的废弃属性（全局）
     */
    private static final Set<String> OBSOLETE_ATTRS = new HashSet<>(Arrays.asList(
            "prepend", "append", "prefixIcon", "suffixIcon",
            "maxlength", "showWordLimit",
            "controlsPosition", "stepStrictly", "precision",
            "activeColor", "inactiveColor", "activeText", "inactiveText",
            "start-placeholder", "end-placeholder", "range-separator",
            "showTip", "filterable", "icon", "readonly"
    ));

    /**
     * checkbox-group 额外剥离（radio 仍保留 optionType / size）
     */
    private static final Set<String> CHECKBOX_OBSOLETE_ATTRS = new HashSet<>(Arrays.asList(
            "optionType", "size"
    ));

    /**
     * button 额外剥离 size
     */
    private static final Set<String> BUTTON_OBSOLETE_ATTRS = new HashSet<>(Arrays.asList(
            "size"
    ));

    private static final Map<String, String> FORM_DEFAULTS = mapOf(
            "disabled", "false",
            "formBtns", "true"
    );

    private static final Map<String, Map<String, String>> ELEMENT_DEFAULTS = new HashMap<>();

    static {
        ELEMENT_DEFAULTS.put("input", mapOf(
                "clearable", "true",
                "disabled", "false",
                "required", "true",
                "changeTag", "true"
        ));
        ELEMENT_DEFAULTS.put("input-number", mapOf(
                "disabled", "false",
                "required", "true",
                "changeTag", "true"
        ));
        Map<String, String> optionLike = mapOf(
                "multiple", "false",
                "clearable", "true",
                "disabled", "false",
                "required", "true",
                "changeTag", "true"
        );
        ELEMENT_DEFAULTS.put("select", optionLike);
        ELEMENT_DEFAULTS.put("cascader", optionLike);
        Map<String, String> treeSelect = new HashMap<>(optionLike);
        treeSelect.put("treeDefaultExpandAll", "false");
        ELEMENT_DEFAULTS.put("tree-select", treeSelect);
        ELEMENT_DEFAULTS.put("switch", mapOf(
                "disabled", "false",
                "activeValue", "true",
                "inactiveValue", "false",
                "required", "true",
                "changeTag", "true"
        ));
        ELEMENT_DEFAULTS.put("date-picker", mapOf(
                "clearable", "true",
                "disabled", "false",
                "required", "true",
                "changeTag", "true"
        ));
        ELEMENT_DEFAULTS.put("radio-group", mapOf(
                "disabled", "false",
                "optionType", "default",
                "size", "small",
                "required", "true",
                "changeTag", "true"
        ));
        ELEMENT_DEFAULTS.put("checkbox-group", mapOf(
                "disabled", "false",
                "required", "true",
                "changeTag", "true",
                "defaultValue", "[]"
        ));
        ELEMENT_DEFAULTS.put("button", mapOf(
                "disabled", "false",
                "changeTag", "true"
        ));
    }

    /**
     * 规范化 form 树；无 form 则原样返回
     */
    public static String normalizeXmlContent(String xmlContent) {
        if (xmlContent == null || xmlContent.trim().isEmpty()) {
            return xmlContent;
        }
        try {
            Document doc = DocumentHelper.parseText(xmlContent);
            Element root = doc.getRootElement();
            if (root == null) {
                return xmlContent;
            }
            Element formElement = root.element("form");
            if (formElement == null) {
                return xmlContent;
            }
            stripObsoleteAttributes(formElement);
            ensureAttributes(formElement, FORM_DEFAULTS);
            normalizeElementTree(formElement);
            return documentToString(doc);
        } catch (ReportBizException e) {
            throw e;
        } catch (Exception e) {
            throw new ReportBizException("error.transform.xmlFailed", ReportI18n.messageOf(e));
        }
    }

    private static void normalizeElementTree(Element parent) {
        @SuppressWarnings("unchecked")
        List<Element> children = parent.elements();
        for (Element child : children) {
            stripObsoleteAttributes(child);
            Map<String, String> defaults = ELEMENT_DEFAULTS.get(child.getName());
            if (defaults != null) {
                ensureAttributes(child, defaults);
            }
            normalizeArrayDefaultValue(child);
            normalizeSwitchValues(child);
            normalizeElementTree(child);
        }
    }

    /**
     * 补齐 switch 空的开启/关闭值，并去掉无效空 defaultValue
     */
    private static void normalizeSwitchValues(Element element) {
        if (!"switch".equals(element.getName())) {
            return;
        }
        ensureSwitchStringAttr(element, "activeValue", "true");
        ensureSwitchStringAttr(element, "inactiveValue", "false");
        Attribute defaultValueAttr = element.attribute("defaultValue");
        if (defaultValueAttr != null) {
            String value = defaultValueAttr.getValue();
            if (value == null || value.trim().isEmpty() || "null".equals(value)) {
                element.remove(defaultValueAttr);
            }
        }
    }

    private static void ensureSwitchStringAttr(Element element, String name, String defaultValue) {
        Attribute attr = element.attribute(name);
        String value = attr == null ? null : attr.getValue();
        if (value == null || value.trim().isEmpty() || "null".equals(value)) {
            if (attr != null) {
                element.remove(attr);
            }
            element.addAttribute(name, defaultValue);
        }
    }

    private static void normalizeArrayDefaultValue(Element element) {
        String name = element.getName();
        boolean arrayValued = "checkbox-group".equals(name)
                || (("select".equals(name) || "tree-select".equals(name) || "cascader".equals(name))
                && "true".equalsIgnoreCase(attr(element, "multiple")));
        if (!arrayValued) {
            return;
        }
        Attribute defaultValueAttr = element.attribute("defaultValue");
        String value = defaultValueAttr == null ? null : defaultValueAttr.getValue();
        if (value == null || value.trim().isEmpty() || "null".equals(value)) {
            if (defaultValueAttr != null) {
                element.remove(defaultValueAttr);
            }
            element.addAttribute("defaultValue", "[]");
        }
    }

    private static String attr(Element element, String name) {
        Attribute attribute = element.attribute(name);
        return attribute == null ? null : attribute.getValue();
    }

    private static void stripObsoleteAttributes(Element element) {
        for (String name : OBSOLETE_ATTRS) {
            removeAttr(element, name);
        }
        String tagName = element.getName();
        if ("checkbox-group".equals(tagName)) {
            for (String name : CHECKBOX_OBSOLETE_ATTRS) {
                removeAttr(element, name);
            }
        }
        if ("button".equals(tagName)) {
            for (String name : BUTTON_OBSOLETE_ATTRS) {
                removeAttr(element, name);
            }
        }
    }

    private static void removeAttr(Element element, String name) {
        Attribute attr = element.attribute(name);
        if (attr != null) {
            element.remove(attr);
        }
    }

    private static void ensureAttributes(Element element, Map<String, String> defaults) {
        for (Map.Entry<String, String> entry : defaults.entrySet()) {
            if (element.attribute(entry.getKey()) == null) {
                element.addAttribute(entry.getKey(), entry.getValue());
            }
        }
    }

    private static String documentToString(Document doc) throws Exception {
        OutputFormat format = OutputFormat.createPrettyPrint();
        format.setEncoding("UTF-8");
        StringWriter sw = new StringWriter();
        XMLWriter xmlWriter = new XMLWriter(sw, format);
        xmlWriter.write(doc);
        xmlWriter.close();
        return sw.toString();
    }

    private static Map<String, String> mapOf(String... kv) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            map.put(kv[i], kv[i + 1]);
        }
        return map;
    }
}
