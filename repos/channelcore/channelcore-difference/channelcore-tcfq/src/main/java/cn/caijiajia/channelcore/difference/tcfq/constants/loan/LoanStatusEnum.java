package cn.caijiajia.channelcore.difference.tcfq.constants.loan;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 订单状态查询-状态转化
 */
@Getter
@AllArgsConstructor
public enum LoanStatusEnum {

    AUDITING("审批中"),
    AUDIT_PASS("审批通过"),
    AUDIT_REJECT("审批不通过"),

    CREATED("放款处理中"),
    LOAN_FAILED("放款失败"),
    LOAN_SUCCESS("放款成功"),

    EXCEED("逾期"),
    LENDING( "还款中"),
    PAY_OFF( "贷款结清"),
    CLOSE( "订单关闭"),
            ;
    private String desc;
}
