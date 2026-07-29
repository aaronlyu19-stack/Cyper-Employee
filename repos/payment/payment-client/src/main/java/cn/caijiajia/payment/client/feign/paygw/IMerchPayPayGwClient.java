package cn.caijiajia.payment.client.feign.paygw;

import cn.caijiajia.payment.client.wrapper.paygw.*;

/**
 * 封装 merch pay 和 paygw 代扣的交互
 */
public interface IMerchPayPayGwClient {

    /**
     * 代付申请
     *
     * @param merchPayPayGwRequest
     * @return
     */
    @Deprecated
    MerchPayPayGwResponse merchPay(MerchPayPayGwRequest merchPayPayGwRequest);

    /**
     * 代付结果查询
     *
     * @param merchPayQueryPayGwRequest
     * @return
     */
    @Deprecated
    MerchPayQueryPayGwResponse merchPayQuery(MerchPayQueryPayGwRequest merchPayQueryPayGwRequest);

    /**
     * 代付申请
     *
     * @param merchPayPayGwRequestV2
     * @return
     */
    MerchPayPayGwResponse merchPayV2(MerchPayPayGwRequestV2 merchPayPayGwRequestV2);

    /**
     * 代付结果查询
     *
     * @param merchPayQueryPayGwRequest
     * @return
     */
    MerchPayQueryPayGwResponse merchPayQueryV2(MerchPayQueryPayGwRequest merchPayQueryPayGwRequest);

    /**
     * 查询代付账户余额
     *
     * @param merchPayQueryAccountBalanceGwRequest
     * @return
     */
    MerchPayQueryAccountBalanceGwResponse queryAccountBalance(MerchPayQueryAccountBalanceGwRequest merchPayQueryAccountBalanceGwRequest);

    /**
     * 代付开户
     *
     * @param openAccountGwRequest
     * @return
     */
    OpenAccountGwResponse openAccount(OpenAccountGwRequest openAccountGwRequest);

    /**
     * 获取协议信息
     *
     * @param getContractInfoGwRequest
     * @return
     */
    GetContractInfoGwResponse getContractInfo(GetContractInfoGwRequest getContractInfoGwRequest);

}