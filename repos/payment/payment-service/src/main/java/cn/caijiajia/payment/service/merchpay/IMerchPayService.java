package cn.caijiajia.payment.service.merchpay;

import cn.caijiajia.payment.domain.bo.merchpay.*;
import cn.caijiajia.payment.domain.bo.merchpay.callback.MerchPayCallBackReponse;
import cn.caijiajia.payment.domain.bo.merchpay.callback.MerchPayCallBackRequest;

/**
 * 代付
 *
 * @date 2021-10-31 16:52
 */
public interface IMerchPayService {

    /**
     * 代扣申请
     *
     * @param merchPayApplyBo
     * @return
     */
    MerchPayApplyResultBo merchPay(MerchPayApplyBo merchPayApplyBo);

    /**
     * 代付结果查询
     *
     * @param merchPayQueryBo
     * @return
     */
    MerchPayQueryResultBo merchPayQuery(MerchPayQueryBo merchPayQueryBo);

    /**
     * 代付结果回调
     *
     * @param merchPayCallBackRequest
     * @return
     */
    MerchPayCallBackReponse merchPayResultCallBack(MerchPayCallBackRequest merchPayCallBackRequest);

    /**
     * 代付申请
     *
     * @param merchPayApplyInput
     * @return
     */
    MerchPayApplyOutput apply(MerchPayApplyInput merchPayApplyInput);

    /**
     * 渠道代收申请
     *
     * @param merchPayApplyChannelInput
     * @return
     */
    MerchPayApplyChannelOutput applyChannel(MerchPayApplyChannelInput merchPayApplyChannelInput);

    /**
     * 代付结果查询
     *
     * @param merchPayResultQueryInput
     * @return
     */
    MerchPayResultQueryOutput resultQuery(MerchPayResultQueryInput merchPayResultQueryInput);

    /**
     * 保存联合代付明细
     *
     * @param jointMerchPayDetailInfoInput
     * @return
     */
    JointMerchPayDetailInfoOutput saveJointPayDetail(JointMerchPayDetailInfoInput jointMerchPayDetailInfoInput);

    /**
     * 代付指标统计
     *
     * @param merchPayIndexStatisticsInput
     */
    MerchPayIndexStatisticsOutput indexStatistics(MerchPayIndexStatisticsInput merchPayIndexStatisticsInput);

    /**
     * 代付策略参数组装
     *
     * @param merchPayAssembleStrategyParamInput
     * @return
     */
    MerchPayAssembleStrategyParamOutput assembleStrategyParam(MerchPayAssembleStrategyParamInput merchPayAssembleStrategyParamInput);

    /**
     * 限流，true：限流，false：不限流
     * 对渠道调用限流
     *
     * @return
     */
    boolean rateLimitChannelInvoke(MerchPayRateLimitInput merchPayRateLimitInput);

    /**
     * 代付新流程灰度开关
     *
     * @param interfaceName
     * @param uid
     * @return
     */
    boolean v3GraySwitch(String interfaceName, String bizCode, String uid);

    /**
     * 账户余额查询
     *
     * @param merchPaySyncChannelAccountInfoInput
     * @return
     */
    MerchPaySyncChannelAccountInfoOutput syncChannelAccountInfo(MerchPaySyncChannelAccountInfoInput merchPaySyncChannelAccountInfoInput);

    /**
     * 获取指标信息
     */
    GetPayChannelMetricsInfoOutput getPayChannelMetricsInfo(GetPayChannelMetricsInfoInput getPayChannelMetricsInfoInput);

    /**
     * 开户申请
     *
     * @param openAccountInput
     * @return
     */
    OpenAccountOutput openAccount(OpenAccountInput openAccountInput);

    /**
     * 获取协议信息
     *
     * @param getContractInfoInput
     * @return
     */
    GetContractInfoOutput getContractInfo(GetContractInfoInput getContractInfoInput);

}
