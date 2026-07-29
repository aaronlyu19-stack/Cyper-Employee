package cn.caijiajia.payment.bo.cmbcpay;

import lombok.Getter;

public enum PayResultCodeEnum {
    BANK_PAY_FAILED("失败","F", "银行支付失败"),
    BANK_PAY_RETURN_TICKET("退票", "B", "银行支付被退票"),
    ENTERPRISE_APPROVAL_VETO("否决", "R", "企业审批被否决"),
    ENTERPRISE_APPROVAL_OVERDUE("过期", "D", "企业过期不审批"),
    ENTERPRISE_REVOKE("撤销", "C", "企业撤销"),
    BUSINESS_PAY("商户撤销订单", "M", "商务支付"),
    DEBTOR_REFUSE("拒绝", "V", "委托贷款被借款方拒绝"),
    BNAK_SETTLE_ACCOUNTS("银行挂账", "U", "银行挂账"),
    REFUND("退款", "T", "退款"),
    ;

    PayResultCodeEnum(String desc, String code, String msg) {
        this.desc = desc;
        this.code = code;
        this.msg = msg;
    }

    @Getter
    private String desc;

    @Getter
    private String code;

    @Getter
    private String msg;
}
