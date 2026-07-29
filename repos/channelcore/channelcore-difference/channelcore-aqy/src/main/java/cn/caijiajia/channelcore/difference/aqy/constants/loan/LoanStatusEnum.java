package cn.caijiajia.channelcore.difference.aqy.constants.loan;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 订单状态查询-状态转化
 *
 * @author wangtaotao
 */
@Getter
@AllArgsConstructor
public enum LoanStatusEnum {

    /**
     * 审批状态
     */
    AUDITING("审批中"),
    AUDITED("审批通过"),
    REJECTED("审批不通过"),

    /**
     * 贷中
     */
    CREATED("放款处理中"),
    LOAN_FAILED("放款失败"),
    LOAN_SUCCESS("放款成功"),

    /**
     * 贷后
     */
    EXCEED("逾期"),
    LENDING("还款中"),
    PAY_OFF("贷款结清"),
    CLOSE("订单关闭"),
    ;

    private final String desc;
}
