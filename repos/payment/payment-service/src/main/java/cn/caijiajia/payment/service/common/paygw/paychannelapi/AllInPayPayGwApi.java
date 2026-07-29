package cn.caijiajia.payment.service.common.paygw.paychannelapi;

import cn.caijiajia.payment.common.constant.PayGwAppId;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2019/9/12
 */
public enum AllInPayPayGwApi implements IPayChannelGwApi {

    /**
     * allInPayGwApi
     */
    ALLINPAY_USER_PAY("allinpay.user_pay", "普通代扣"),
    ALLINPAY_CONTRACT_USER_PAY("allinpay.contract_user_pay", "协议支付"),
    ;

    @Getter
    private final String payGwApi;

    @Getter
    private final String apiDesc;

    AllInPayPayGwApi(String payGwApi, String apiDesc) {
        this.payGwApi = payGwApi;
        this.apiDesc = apiDesc;
    }

    @Override
    public PayGwAppId getPayGwAppId() {
        return PayGwAppId.ALLIN_PAY;
    }
}
