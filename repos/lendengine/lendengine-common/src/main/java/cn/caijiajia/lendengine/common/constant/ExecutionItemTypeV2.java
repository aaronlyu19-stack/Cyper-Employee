package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;

/**
 * @author zengxiaojie
 */
public enum ExecutionItemTypeV2 {
    FORCE("强制"),
    COMMON("非强制"),
    BUSINESS("业务策略"),
    ;

    @Getter
    private String desc;

    ExecutionItemTypeV2(String desc) {
        this.desc = desc;
    }

}
