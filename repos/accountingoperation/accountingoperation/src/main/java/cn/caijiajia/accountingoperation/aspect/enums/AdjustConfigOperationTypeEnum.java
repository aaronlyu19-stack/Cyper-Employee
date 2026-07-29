package cn.caijiajia.accountingoperation.aspect.enums;

import lombok.Getter;

/**
 * 调账配置操作类型枚举
 * create by fuxiaofei
 * at 2021/9/10 1:48 下午
 */
@Getter
public enum AdjustConfigOperationTypeEnum {

    INSERT("新增"),
    UPDATE("编辑"),
    UPDATE_OR_CREATE("编辑或新增"),
    ENABLE("启用"),
    DISABLE("禁用"),
    ENABLE_OR_DISABLE("禁用"),
    ;

    AdjustConfigOperationTypeEnum(String des) {
        this.des = des;
    }

    /**
     * 描述
     */
    private String des;

}
