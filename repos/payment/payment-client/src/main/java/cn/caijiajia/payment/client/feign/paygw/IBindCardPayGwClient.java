package cn.caijiajia.payment.client.feign.paygw;

import cn.caijiajia.payment.client.wrapper.paygw.*;

/**
 * 绑卡业务和支付网关交互出口类
 * @version 1.0.0
 * @date 2021/11/4
 */
public interface IBindCardPayGwClient {
    /**
     * 获取支持的银行列表
     *
     * @param bindCardSupportBanksRequest    支付网关请求参数
     * @return BindCardSupportBankListResponse 支持的银行列表信息
     */
    BindCardSupportBanksResponse getBindCardBankList(BindCardSupportBanksRequest bindCardSupportBanksRequest);

    /**
     * 获取绑卡提交的交易参数
     *
     * @param bindCardParamsRequest 包含四要素的必要参数
     * @return BindCardParamsOutputBo 包含交易请求地址、入参等的提交参数
     */
    BindCardParamsResponse getAppSignParams(BindCardParamsRequest bindCardParamsRequest);


    /**
     * 查询绑卡签约结果
     *
     * @param bindCardSignResultRequest  查询请求参数
     * @return BindCardSignResultResponse 绑卡签约结果
     */
    BindCardSignResultResponse getBindCardSignResult(BindCardSignResultRequest bindCardSignResultRequest);
}
