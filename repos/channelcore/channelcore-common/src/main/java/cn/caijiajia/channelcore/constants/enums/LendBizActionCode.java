package cn.caijiajia.channelcore.constants.enums;

import cn.caijiajia.bizevent.enums.TrackingEventCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 借款流程埋点biz_action_code
 * @author wuxiaoxing
 * @date 2024/12/11 16:08
 */
@Getter
@AllArgsConstructor
public enum LendBizActionCode {
    TRADE_APILEND_FRONT_CHECK("trade_apiLend_front_check", TrackingEventCode.TRADE_SERVER_FRONT_CHECK,"动前查询"),
    //试算
    TRADE_APILEND_TRIAL("trade_apiLend_trial", TrackingEventCode.TRADE_SERVER_TRIAL,"借款试算"),
    TRADE_APILEND_TRIAL_CHECK("trade_apiLend_trial_check", TrackingEventCode.TRADE_SERVER_TRIAL_CHECK,"借款试算校验"),
    TRADE_APILEND_TRIAL_ROUTE("trade_apiLend_trial_route", TrackingEventCode.TRADE_SERVER_TRIAL_ROUTE,"借款试算路由"),
    TRADE_APILEND_TRIAL_REPAYPLAN("trade_apiLend_trial_repayPlan", TrackingEventCode.TRADE_SERVER_TRIAL_REPAYPLAN,"还款计划试算"),

    //绑卡
    TRADE_APILEND_CARD("trade_apiLend_card", TrackingEventCode.TRADE_SERVER_CARD,"绑卡"),
    TRADE_APILEND_CARD_BIND("trade_apiLend_card_bind", TrackingEventCode.TRADE_SERVER_CARD_BIND,"绑卡发码"),
    TRADE_APILEND_CARD_SIGN("trade_apiLend_card_sign", TrackingEventCode.TRADE_SERVER_CARD_SIGN,"绑卡验码"),

    //借款提交
    TRADE_APILEND_LEND_RECEIVE("trade_apiLend_lend_receive", TrackingEventCode.TRADE_SERVER_LEND_RECEIVE,"借款接收"),
    TRADE_APILEND_LEND_CHECK("trade_apiLend_lend_check", TrackingEventCode.TRADE_SERVER_LEND_CHECK,"借款校验"),
    TRADE_APILEND_LEND_ROUTE("trade_apiLend_lend_route", TrackingEventCode.TRADE_SERVER_LEND_ROUTE,"借款路由"),
    TRADE_APILEND_LEND_CARDBIND("trade_apiLend_lend_cardbind", TrackingEventCode.TRADE_SERVER_LEND_CARDBIND,"借款二次绑卡发码"),
    TRADE_APILEND_LEND_CARDSIGN("trade_apiLend_lend_cardsign", TrackingEventCode.TRADE_SERVER_LEND_CARDSIGN,"借款二次绑卡验码"),

    TRADE_APILEND_LEND_SUBMIT("trade_apiLend_lend_submit", TrackingEventCode.TRADE_SERVER_LEND_SUBMIT,"借款提交"),
    TRADE_APILEND_LEND_LBS("trade_apiLend_lend_lbs", TrackingEventCode.TRADE_SERVER_LEND_LBS,"贷中补件LBS转换"),
    TRADE_APILEND_LEND_IMAGE("trade_apiLend_lend_image", TrackingEventCode.TRADE_SERVER_LEND_IMAGE,"贷中补件影像件下载"),
    TRADE_APILEND_LEND_OCR("trade_apiLend_lend_ocr", TrackingEventCode.TRADE_SERVER_LEND_OCR,"贷中补件OCR识别"),
    TRADE_APILEND_LEND_SUPPLEMENT("trade_apiLend_lend_supplement", TrackingEventCode.TRADE_SERVER_LEND_SUPPLEMENT,"贷中补件补件发起"),
    TRADE_APILEND_LEND_ORDER("trade_apiLend_lend_order", TrackingEventCode.TRADE_SERVER_ORDER,"发起借款"),
    ;

    private String bizActionCode;
    private TrackingEventCode trackingEventCode;
    private String eventTitle;

}
