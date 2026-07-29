package cn.caijiajia.payment.service.common.paygw.paychannelapi;

import cn.caijiajia.payment.common.constant.PayGwAppId;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2019/9/26
 */
public enum BaiduDxmPayGwApi implements IPayChannelGwApi {

    /**
     * pingAnPayGwApi
     */
    BAIDU_DXM_PAY_FULL_CARD_SUBMIT("baidu_dxmpay.full_card_pay.submit", "百度全卡要素交易提交"),
    BAIDU_DXM_PAY_FULL_CARD_RESULT("baidu_dxmpay.full_card_pay.result", "百度全卡要素交易结果查询"),
    BAIDU_DXM_PAY_CANCEL_ORDER("baidu_dxmpay.cancel_order", "百度取消订单交易提交"),
    ;

    @Getter
    private final String payGwApi;

    @Getter
    private final String apiDesc;

    BaiduDxmPayGwApi(String payGwApi, String apiDesc) {
        this.payGwApi = payGwApi;
        this.apiDesc = apiDesc;
    }

    @Override
    public PayGwAppId getPayGwAppId() {
        return PayGwAppId.BAIDU_DXM_PAY;
    }
}
