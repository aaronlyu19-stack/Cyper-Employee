package cn.caijiajia.payment.common.enums;

import lombok.Getter;

/**
 * event handler类型
 *
 * @date 2021-09-15 19:24
 */
@Getter
public enum EventHandlerTypeEnum {

    ALIPAY_APP_SYNC_RESULT("支付宝app支付同步交易结果"),
    USER_PAY_SDK_RESULT("SDK代收交易结果同步"),
    YEEPAY_BATCH_SILENT_SIGN("易宝批量签约并绑卡"),
    SIGN_CONTRACT_SYNC_RESULT("支付宝协议签约结果同步"),
    QUERY_ACCOUNT_TRANS_INFO("账户交易信息同步"),
    QUERY_ACCOUNT_ELECTRONIC_BILL_INFO("账户交易回执单信息同步"),
    QUERY_ACCOUNT_BALANCE_INFO("账户余额信息同步"),
    ADD_RE_CONTRACTING_TAG("协议签约信息重新签约打标"),
    HIS_SUCCESS_SIGN_CONTRACT_INVALID("历史成功签约协议信息更新为失败状态"),
    ;

    EventHandlerTypeEnum(String desc) {
        this.desc = desc;
    }

    private String desc;
}
