package cn.caijiajia.payment.service.common.paygw.paychannelapi;

import cn.caijiajia.payment.common.constant.PayGwAppId;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2019/9/18
 */
public enum ChinaPayGwApi implements IPayChannelGwApi {

    /**
     * chinaPayGwApi
     */
    CHINAPAY_CARD_CERTIFICATION("chinapay.card.certification", "银行卡验卡"),
    ;

    @Getter
    private final String payGwApi;

    @Getter
    private final String apiDesc;

    ChinaPayGwApi(String payGwApi, String apiDesc) {
        this.payGwApi = payGwApi;
        this.apiDesc = apiDesc;
    }

    @Override
    public PayGwAppId getPayGwAppId() {
        return PayGwAppId.CHINA_PAY;
    }
}
