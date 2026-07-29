package cn.caijiajia.channelcoreapi.integration.lend;

import cn.caijiajia.channelcoreapi.domain.lend.*;
import cn.caijiajia.channelcoreapi.integration.IDelegator;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;

/**
 * 调用Lendengine应用相关接口
 *
 * @author liuchenglong
 * @date 2025-02-28 18:36
 */
public interface ILendDelegator extends IDelegator {

    /**
     * 借款路由-重资产
     *
     * @param lendRouteReqBO 借款路由请求
     * @return 借款路由结果
     */
    LendRouteInfoBO lendRoute(LendRouteReqBO lendRouteReqBO);

    /**
     * 借款路由-轻资产
     *
     * @param lightLendRouteReq 借款路由请求
     * @return 借款路由结果
     */
    LendRouteV3Resp lendRoute(LightLendRouteReq lightLendRouteReq);

    /**
     * 借款试算
     *
     * @param lendTrialBO 借款试算请求
     * @return 借款试算结果
     */
    LeLendSchemeTrailResultBO trailLendScheme(LendEngineLendTrialBO lendTrialBO);

    /**
     * 借款申请提交
     *
     * @param leLendSubmitBO 借款申请请求
     * @return 借款申请结果
     */
    LeLendSubmitResultBO submitLend(LeLendSubmitBO leLendSubmitBO);

    /**
     * 借款申请确认
     *
     * @param leLendConfirmBO 借款申请确认请求
     * @return 借款申请确认结果
     */
    LeLendConfirmResultBO confirmLend(LeLendConfirmBO leLendConfirmBO);

    /**
     * 查询订单信息
     *
     * @param leQueryOrderInfoBO 查询订单信息请求
     * @return 查询订单信息结果
     */
    LeQueryOrderInfoResultBO orderInfoQuery(LeQueryOrderInfoBO leQueryOrderInfoBO);

    /**
     * 查询借款结果
     *
     * @param lendResultQueryBO 查询借款结果请求
     * @return 查询借款结果结果
     */
    LeLendResultBO getLendResultV2(LeLendResultQueryBO lendResultQueryBO);
    
    /**
     * 查询借款审核结果
     * 
     * @param lendResultQueryBO
     * @return
     */
    LeLendResultBO getLendAuditResult(LeLendResultQueryBO lendResultQueryBO);
    
    /**
     * <strong>融担放款状态同步</strong>
     * 
     * @param lendLoanedNotifyBO
     * @return
     */
    LeLendConfirmResultBO lendLoanedNotify(LendLoanedNotifyBO lendLoanedNotifyBO);

    /**
     * 同步借款结果
     * @param syncLendResultBO 同步借款结果请求
     * @return 结果
     */
    SyncLendResultBO syncLendResult(SyncLendResultBO syncLendResultBO);
}
