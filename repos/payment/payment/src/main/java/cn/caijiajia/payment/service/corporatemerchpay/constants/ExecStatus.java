package cn.caijiajia.payment.service.corporatemerchpay.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2019-03-27
 */
public enum ExecStatus {
    /**
     * ExecStatus
     */
    INIT("初始"),
    MERCH_PAY_PROCESSING("代付处理中"),
    MERCH_PAY_SUCCESS("代付成功"),
    MERCH_PAY_FAILURE("代付失败"),
    WITHDRAW_PROCESSING("提现处理中"),
    WITHDRAW_SUCCESS("提现成功"),
    WITHDRAW_FAILURE("提现失败"),
    ;

    @Getter
    private String caption;

    ExecStatus(String caption) {
        this.caption = caption;
    }
}
