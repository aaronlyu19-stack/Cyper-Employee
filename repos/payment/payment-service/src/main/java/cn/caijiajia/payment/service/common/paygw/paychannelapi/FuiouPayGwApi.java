package cn.caijiajia.payment.service.common.paygw.paychannelapi;

import cn.caijiajia.payment.common.constant.PayGwAppId;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2019/9/18
 */
public enum FuiouPayGwApi implements IPayChannelGwApi {

    /**
     * fuiouPayGwApi
     */
    FUIOUPAY_DEBIT_CERTIFICATION("fuioupay.debit.certification", "储蓄卡验卡"),
    FUIOUPAY_CREDIT_CERTIFICATION("fuioupay.credit.certification", "信用卡验卡"),
    ;

    @Getter
    private final String payGwApi;

    @Getter
    private final String apiDesc;

    FuiouPayGwApi(String payGwApi, String apiDesc) {
        this.payGwApi = payGwApi;
        this.apiDesc = apiDesc;
    }

    @Override
    public PayGwAppId getPayGwAppId() {
        return PayGwAppId.FUIOU_PAY;
    }
}
