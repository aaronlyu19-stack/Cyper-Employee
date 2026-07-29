package cn.caijiajia.payment.service.common.paygw.paychannelapi;

import cn.caijiajia.payment.common.constant.PayGwAppId;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2019/12/05
 */
public enum AllInChinaPayPayGwApi implements IPayChannelGwApi {

    /**
     * allInChinaPayGwApi
     */
    ALLIN_CHINAPAY_MEMBER_REGISTER("allinpay.chinapay.member_register", "会员注册"),
    ALLIN_CHINAPAY_BIND_DEBIT_CARD_SUBMIT("allinpay.chinapay.bind_debit_card_submit", "开通借记卡"),
    ALLIN_CHINAPAY_BIND_DEBIT_CARD_RESULT("allinpay.chinapay.bind_debit_card_result", "开通借记卡结果查询"),
    ALLIN_CHINAPAY_CREDIT_CARD_REPAY_SUBMIT("allinpay.chinapay.credit_card_repay_submit", "信用卡还款提交"),
    ALLIN_CHINAPAY_CREDIT_CARD_REPAY_RESULT("allinpay.chinapay.credit_card_repay_result", "信用卡还款结果查询"),
    ;

    @Getter
    private final String payGwApi;

    @Getter
    private final String apiDesc;

    AllInChinaPayPayGwApi(String payGwApi, String apiDesc) {
        this.payGwApi = payGwApi;
        this.apiDesc = apiDesc;
    }

    @Override
    public PayGwAppId getPayGwAppId() {
        return PayGwAppId.ALLIN_CHINA_PAY;
    }
}
