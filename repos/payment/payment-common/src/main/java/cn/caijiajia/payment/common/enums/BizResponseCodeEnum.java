package cn.caijiajia.payment.common.enums;

import lombok.Getter;

/**
 * controller返回业务处理结果code及message
 *  系统错误码制定规范参考：http://wiki.caijj.net/pages/viewpage.action?pageId=121200514
 * @date 2021-09-30 13:57
 */
@Getter
public enum BizResponseCodeEnum {

    BIZ_SUCCESS("106000000", "成功"),
    UNKNOWN_RESULT("106000001", "未知状态"),
    NOT_UNKNOWN_TRADE_CAN_NOT_CLOSE("106020001", "非处理中交易无法关单"),
    PAY_CHANNEL_CLOSE_TRADE_FAILED("106030002", "支付渠道关单失败"),
    PAY_CHANNEL_TRADE_RESULT_NOT_FINAL("106020006", "支付渠道交易结果非终态"),
    TRADE_RESULT_FINAL("106020007", "支付结果已终态"),
    UPDATE_DATA_FAILED("106020008", "交易结果更新失败"),
    BIND_CARD_TYPE_ALL_NOT_SUPPORT("106020002", "没有可支持的绑卡类型"),
    MERCH_ID_NOT_FOUND("106020003", "没有可用的商户号"),
    VALIDATION_CHANNEL_NOT_FOUND("106020004", "没有可用的签约验卡渠道"),
    THIRD_PARTY_CHANNEL_NOT_FOUND("106020005", "没有可用的支付渠道"),
    PAY_GW_NOT_RESPONSE("106030000", "支付网关未响应内容"),
    NOT_FOUND_TRANS_LOG("106010000", "交易记录不存在"),
    INNER_OTHERS_ERROR("106010001", "内部其他错误"),
    BIND_CARD_TIME_OUT_ERROR("106030001", "绑卡超时，直接置为失败"),
    ;

    private String code;

    private String message;

    BizResponseCodeEnum(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
