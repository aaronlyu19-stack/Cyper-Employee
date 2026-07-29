package cn.caijiajia.payment.service.common.paygw.paychannelapi;

import cn.caijiajia.payment.common.constant.PayGwAppId;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2019/9/17
 */
public enum BaoFooPayGwApi implements IPayChannelGwApi {

    /**
     * baoFooPayGwApi
     */
    BAOFOOPAY_CONTRACT_PAY("baofoopay.contract_pay", "协议支付"),
    BAOFOOPAY_USER_PAY("baofoopay.user_pay", "普通代扣"),
    BAOFOOPAY_CARD_CERTIFICATION("baofoopay.card_certification", "银行卡验卡"),

    /**
     * 代付交易接口(BF0040001)
     */
    BAOFOOPAY_MERCH_PAY_SUBMIT("baofoopay.merch_pay.submit", "代付交易提交"),
    /**
     * 代付交易状态查证接口(BF0040002)
     */
    BAOFOOPAY_MERCH_PAY_RESULT("baofoopay.merch_pay.result", "代付交易结果查询"),
    /**
     * 已废弃
     */
    BAOFOOPAY_COMMON("baofoopay.common", "代扣"),
    BAOFOOPAY_CREDIT_CERTIFICATION("baofoopay.credit.certification", "信用卡验卡"),
    ;

    @Getter
    private final String payGwApi;

    @Getter
    private final String apiDesc;

    BaoFooPayGwApi(String payGwApi, String apiDesc) {
        this.payGwApi = payGwApi;
        this.apiDesc = apiDesc;
    }

    @Override
    public PayGwAppId getPayGwAppId() {
        return PayGwAppId.BAO_FOO_PAY;
    }
}
