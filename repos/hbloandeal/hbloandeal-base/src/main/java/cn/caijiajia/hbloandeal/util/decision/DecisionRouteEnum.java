package cn.caijiajia.hbloandeal.util.decision;

public enum DecisionRouteEnum {
    CHILDREN("children", "子节点"),
    SORT_FLAG("sortFlag", "序号"),
    LEAF("leaf", "叶子节点"),
    VALUE("value", "节点值"),
    TYPE("type", "节点类型"),
    PROPERTIES("properties", "节点属性"),
    VALUE_PROCESS("valueProcess", "选择结果处理"),
    EXPRESSION("expression", "表达式"),;

    private String value;
    private String explain;

    DecisionRouteEnum(String value, String explain) {
        this.value = value;
        this.explain = explain;
    }

    public String getValue() {
        return value;
    }

    public String getExplain() {
        return explain;
    }
}
