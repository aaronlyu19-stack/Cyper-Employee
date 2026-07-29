package cn.caijiajia.payment.service.paychannel.allinpay.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2019-03-27
 */
public enum AllInPayTransCode {
    /**
     * 通联交易码
     */
    MERCH_PAY("100014", "05", "单笔实时代付"),
    BATCH_MERCH_PAY("100002", "05", "批量代付"),
    ACCOUNT_QUERY("300000", "05", "账户信息查询"),
    ACCOUNT_WITHDRAW("300003", "05", "账户提现"),
    ACCOUNT_CHARGE("300006", "05", "账户充值"),

    CREDIT_CARD_REPAY_SUBMIT("100007", "05", "还款通-信用卡还款交易提交"),
    CREDIT_CARD_REPAY_RESULT("200008", "05", "还款通-信用卡还款交易结果查询"),
    ;

    @Getter
    private String code;

    @Getter
    private String version;

    @Getter
    private String msg;

    AllInPayTransCode(String code, String version, String msg) {
        this.code = code;
        this.version = version;
        this.msg = msg;
    }
}
