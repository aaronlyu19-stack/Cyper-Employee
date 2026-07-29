package cn.caijiajia.feecalculator.common.constant;

/**
 * @author zhangxin
 * @date 2020-12-11 15:35
 */
public enum  PlanStatusEnum {

    LENDING("未结清"),
    PAY_OFF("结清,非一次性结清"),
    ONCE_PAY_OFF("一次性结清")

    ;

    PlanStatusEnum(String desc) {}
    private String desc;
}
