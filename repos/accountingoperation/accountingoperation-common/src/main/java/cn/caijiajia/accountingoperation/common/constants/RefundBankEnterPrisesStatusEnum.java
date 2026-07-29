package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 银企退款状态
 */
@Getter
@AllArgsConstructor
public enum RefundBankEnterPrisesStatusEnum {

    INIT( "初始状态"),
    PROCESSING( "处理中"),
    APPROVING("审核中状态"),
    REJECTED("工单踢退状态"),
    EXPIRED("工单过期状态"),
    EXCEPTION("工单操作异常状态"),
    PAYMENT_PROCESSING("payment退款中"),
    SUCCESS("退款成功"),
    FAIL("退款失败"),
    ;

    private String desc;
}
