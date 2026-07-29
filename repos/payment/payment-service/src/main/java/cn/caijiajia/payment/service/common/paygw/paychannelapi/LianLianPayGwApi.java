package cn.caijiajia.payment.service.common.paygw.paychannelapi;

import cn.caijiajia.payment.common.constant.PayGwAppId;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2019/9/3
 */
public enum LianLianPayGwApi implements IPayChannelGwApi {

    /**
     * lianLianPayGwApi
     */
    LIANLIANPAY_INSTANT_PAY_RESULT("lianlianpay.instant_pay_result", "付款结果查询"),
    LIANLIANPAY_INSTANT_PAY("lianlianpay.instant_pay", "付款申请");

    @Getter
    private final String payGwApi;

    @Getter
    private final String apiDesc;

    LianLianPayGwApi(String payGwApi, String apiDesc) {
        this.payGwApi = payGwApi;
        this.apiDesc = apiDesc;
    }

    @Override
    public PayGwAppId getPayGwAppId() {
        return PayGwAppId.LIAN_LIAN_PAY;
    }
}
