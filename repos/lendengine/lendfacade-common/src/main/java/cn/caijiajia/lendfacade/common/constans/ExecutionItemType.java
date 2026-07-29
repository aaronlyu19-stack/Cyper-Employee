package cn.caijiajia.lendfacade.common.constans;

import java.util.Optional;

/**
 * @author zengxiaojie
 */
public enum ExecutionItemType {
    FORCE(1, "强制"),
    COMMON(2, "非强制"),
    BUSINESS(3, "业务策略"),
    ;


    private Integer type;
    private String desc;

    public Integer getType() {
        return type;
    }

    ExecutionItemType(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public static ExecutionItemType fromName(String name) {
        for (ExecutionItemType executionItemType : ExecutionItemType.values()) {
            if (executionItemType.name().equals(name)) {
                return executionItemType;
            }
        }
        return null;
    }

    public static Integer getType(String name) {
        return Optional.ofNullable(fromName(name))
                .map(ExecutionItemType::getType)
                .orElse(0);
    }
}
