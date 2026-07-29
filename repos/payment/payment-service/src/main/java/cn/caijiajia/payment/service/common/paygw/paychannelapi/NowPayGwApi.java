package cn.caijiajia.payment.service.common.paygw.paychannelapi;

import cn.caijiajia.payment.common.constant.PayGwAppId;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2019/9/9
 */
public enum NowPayGwApi implements IPayChannelGwApi {

    /**
     * nowPayGwApi
     */
    NOWPAY_PAY_RESULT("nowpay.pay_result", "结果查询"),
    NOWPAY_REFUND_SUBMIT("nowpay.refund_submit", "退款提交"),
    NOWPAY_REFUND_RESULT("nowpay.refund_result", "退款结果查询"),
    ;

    @Getter
    private final String payGwApi;

    @Getter
    private final String apiDesc;

    NowPayGwApi(String payGwApi, String apiDesc) {
        this.payGwApi = payGwApi;
        this.apiDesc = apiDesc;
    }

    @Override
    public PayGwAppId getPayGwAppId() {
        return PayGwAppId.NOW_PAY;
    }
}
