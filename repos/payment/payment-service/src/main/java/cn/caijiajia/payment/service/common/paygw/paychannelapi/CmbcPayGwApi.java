package cn.caijiajia.payment.service.common.paygw.paychannelapi;

import cn.caijiajia.payment.common.constant.PayGwAppId;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2019/9/19
 */
public enum CmbcPayGwApi implements IPayChannelGwApi {

    /**
     * cmbcPayGwApi
     */
    CMBCPAY_PAY("cmbc.pay.direct_pay", "支付请求"),
    CMBCPAY_PAY_RESULT("cmbc.pay.direct_pay_result", "支付结果查询"),
    ;

    @Getter
    private final String payGwApi;

    @Getter
    private final String apiDesc;

    CmbcPayGwApi(String payGwApi, String apiDesc) {
        this.payGwApi = payGwApi;
        this.apiDesc = apiDesc;
    }

    @Override
    public PayGwAppId getPayGwAppId() {
        return PayGwAppId.CMBC_PAY;
    }
}
