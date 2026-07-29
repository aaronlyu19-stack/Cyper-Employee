package cn.caijiajia.accountingoperation.common.constants;

/**
 * 挂账退款工单:退款分类
 */
public enum RefundClazzEnum {

    REFUND_NORMAL("正常退款"),
    REFUND_EXC("异常退款");

    private String desc;

    RefundClazzEnum(String desc) {
        this.desc = desc;
    }
}
