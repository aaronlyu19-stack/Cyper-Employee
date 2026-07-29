package cn.caijiajia.accountingoperation.aspect.enums;

import lombok.Getter;

/**
 * 调账配置操作模块枚举
 * create by fuxiaofei
 * at 2021/9/10 1:46 下午
 */
@Getter
public enum AdjustConfigOperationModuleEnum {

    REASON("调账原因"),
    GROUP("调账分类"),
    RULE("调账配置");

    AdjustConfigOperationModuleEnum(String des) {
        this.des = des;
    }

    /**
     * 描述
     */
    private String des;

}
