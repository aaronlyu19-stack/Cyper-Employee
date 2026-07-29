package cn.caijiajia.payment.service.common.paygw.paychannelapi;

import cn.caijiajia.payment.common.constant.PayGwAppId;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2019/9/3
 */
public enum PingAnYqbGwApi implements IPayChannelGwApi {

    /**
     * pingAnPayGwApi
     */
    PING_AN_YQB_CAPS("pingan_yqb.caps", "caps信用卡还款"),
    PING_AN_YQB_IAPS("pingan_yqb.iaps", "iaps快捷支付签约");

    @Getter
    private final String payGwApi;

    @Getter
    private final String apiDesc;

    PingAnYqbGwApi(String payGwApi, String apiDesc) {
        this.payGwApi = payGwApi;
        this.apiDesc = apiDesc;
    }

    @Override
    public PayGwAppId getPayGwAppId() {
        return PayGwAppId.PING_AN_YQB;
    }
}
