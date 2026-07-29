package cn.caijiajia.repayengine.common.enums;

import lombok.Getter;

/**
 * @description: 分期成分
 * @author: wuqingwu
 * @create: 2022/06/27 14:42
 */
@Getter
public enum ComponentInfoEnum {

    PRINCIPAL("本金", 0,null),
    FEE("手续费", 0,null),
    WARRANTY_FEE("担保费", 0,null),
    LATE_FEE("滞纳金", 0,null),
    INTEREST("罚息", 0,null),
    MERCHANT_FEE("服务费", 0,null),
    EARLY_SETTLE_FEE("提前结清手续费",0,null),
    AMOUNT("总额", 0,null),
    COMPOUND_INTEREST("复利", 0,null),
    WARRANTY_FEE_IN("24以内担保费", 1,WARRANTY_FEE),
    WARRANTY_FEE_OUT("超24担保费", 1,WARRANTY_FEE),

    FUND_DEDUCT("资方扣款", 0,null),
    PAYMENT_DEDUCT("数禾扣款", 0,null),
    ;

    private String desc;
    private Integer level;
    private ComponentInfoEnum parentEnum;

    ComponentInfoEnum(String desc,Integer level,ComponentInfoEnum parentEnum){
        this.desc = desc;
        this.level = level;
        this.parentEnum = parentEnum;
    }
}
