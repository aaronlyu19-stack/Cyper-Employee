package cn.caijiajia.channelcore.service.common.repay;

import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.Repay;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;

public interface IRepayPlanService extends Repay {

    /**
     * 通过防腐层聚合轻重查询
     *
     * @param req
     * @return
     */
    OrderInfoResp getRepayPlan(RepayPlanReq req);

    /**
     * 重资产直接通过新核心查询
     * 轻资产通过防腐层聚合查询
     *
     * @param req
     * @return
     */
    OrderInfoResp getRepayPlanV2(RepayPlanReq req);

    /**
     * 处理出让结清分期计划
     * @param planResp 包含订单信息和支付详情的响应对象
     */
    void dealSoldPayOffPlanResp(OrderPlanResp planResp);
}
