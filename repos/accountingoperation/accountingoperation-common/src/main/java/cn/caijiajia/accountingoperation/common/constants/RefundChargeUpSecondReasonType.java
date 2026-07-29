package cn.caijiajia.accountingoperation.common.constants;


import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum RefundChargeUpSecondReasonType {
    REFUND_NORMAL_OVER_FLOW("正常退款—溢缴款退款","还呗客户退款"),
    REFUND_NORMAL_LIGHT_ASSET("正常退款—轻资产还款退款","还呗客户退款"),
    REFUND_ABNORMAL_ONLINE("异常退款—线上扣款异常退款","还呗客户退款"),
    REFUND_ABNORMAL_VIP("异常退款—会员退款","还呗客户退款"),
    REFUND_ABNORMAL_RIGHTS("异常退款—权益卡退款","还呗客户退款"),
    REFUND_ABNORMAL_USER_CLOSED("异常退款—已注销用户溢缴款退款","还呗客户退款"),
    REFUND_ABNORMAL_OTHER("异常退款—其他","还呗客户退款"),
    REFUND_ABNORMAL_ONLINE_INCREMENT("增值业务异常退款—线上扣款异常退款","还呗客户退款"),
    REFUND_NORMAL_OTHER_PAY("他人转账退款","还呗客户退款"),

    REFUND_COMPENSATION_EARLY("补偿退款—客诉/提前结清","还呗补偿退款"),
    REFUND_COMPENSATION_OTHER("补偿退款—客诉/其他","还呗补偿退款"),
    REFUND_COMPENSATION_TESTER("补偿退款—员工测试退款","还呗补偿退款"),
    REFUND_TICKET_REBATE("提前结清返现重汇-提前结清返现退款","还款特惠返现"),

    REFUND_COMPENSATION_IRR_EARLY("补偿退款-非客诉/提前结清","还呗补偿退款"),
    REFUND_COMPENSATION_WARRANTY("补偿退款-客诉/担保费","还呗补偿退款"),
    REFUND_COMPENSATION_HIGH_INTEREST("补偿退款-客诉/息费高","还呗补偿退款"),
    REFUND_COMPENSATION_FUND_ACCOUNT_RULE_LIMIT("补偿退款-客诉/资方账务规则限制","还呗补偿退款"),
    REFUND_COMPENSATION_SHUSANG_DIRECT_SELL("补偿退款-客诉/数桑直销","还呗补偿退款"),
    REFUND_COMPENSATION_MARKET("补偿退款-客诉/营销相关","还呗补偿退款"),
    REFUND_COMPENSATION_Z_FRAUD("补偿退款-Z标被诈骗客户","还呗补偿退款"),
    REFUND_COMPENSATION_LATE_FEE("补偿退款-逾期费用退款","还呗补偿退款"),
    REFUND_COMPENSATION_INTEREST("补偿退款-逾期已还利息退款","还呗补偿退款"),
    REFUND_COMPENSATION_SYS_ERR("补偿退款-系统异常","还呗补偿退款"),

    REFUND_COMPENSATION_U_CONSULT("补偿退款-非客诉/未逾期协商还款","还呗补偿退款"),

    MANUAL_RECOUP_REFUND_REBATE("优惠返现重汇-优惠返现退款","优惠返现重汇"),

    ;

    private String desc;
    private String payRemark;
}
