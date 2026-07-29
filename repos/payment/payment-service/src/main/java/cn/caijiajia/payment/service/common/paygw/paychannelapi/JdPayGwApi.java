package cn.caijiajia.payment.service.common.paygw.paychannelapi;

import cn.caijiajia.payment.common.constant.PayGwAppId;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2019/9/17
 */
public enum JdPayGwApi implements IPayChannelGwApi {

    /**
     * jdPayGwApi
     */
    JDPAY_USER_PAY("jdpay.user_pay", "普通代扣"),
    JDPAY_PAY_RESULT("jdpay.pay_result", "交易结果查询"),
    JDPAY_MERCH_PAY("jdpay.merch_pay", "普通代付"),
    ;

    @Getter
    private final String payGwApi;

    @Getter
    private final String apiDesc;

    JdPayGwApi(String payGwApi, String apiDesc) {
        this.payGwApi = payGwApi;
        this.apiDesc = apiDesc;
    }

    @Override
    public PayGwAppId getPayGwAppId() {
        return PayGwAppId.JD_PAY;
    }
}
