package cn.caijiajia.feecalculator.rpc.feign;

import cn.caijiajia.feecalculator.common.req.adjust.order.*;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustOrderCalculateResp;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustOrderV1Resp;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustTrialResp;
import cn.caijiajia.feecalculator.common.resp.adjust.order.ReduceFeeAdjustOrderResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;


/**
 * @author zhangxin
 * @date 2019-09-04 20:52
 */
@FeignClient(name = "feecalculator",path = "/feecalculator")
public interface AdjustOrderFeignClient {

    /**
     * 调账计算接口
     * 调账工单调用
     * @param adjustOrderCalculateReq
     * @return
     */
    @Deprecated
    @PostMapping(value = "adjustOrder/calculate")
    AdjustOrderCalculateResp adjustOrderCalculate(AdjustOrderCalculateReq adjustOrderCalculateReq);


    /**
     * 调账试算接口，根据订单总金额计算
     * 头条订单使用，已废弃
     * @param adjustOrderReq
     * @return
     */
    @Deprecated
    @PostMapping(value = "adjustOrder")
    AdjustOrderCalculateResp adjustOrderByTotalAmount(AdjustOrderReq adjustOrderReq);

    /**
     * 减一天息调账试算
     * 老核心放款confirm调用，已合并到借款试算，废弃
     * @param req
     * @return
     */
    @Deprecated
    @PostMapping("adjustOrder/reduceFee")
    ReduceFeeAdjustOrderResp reduceFeeAdjustCalculate(ReduceFeeAdjustReq req);

    /**
     * 调账试算
     * 大地用，试算流程根据资方计划调整客户账
     * @param adjustTrialReq
     * @return
     */
    @PostMapping("adjustTrial")
    AdjustTrialResp adjustTrial(AdjustTrialReq adjustTrialReq);


    /**
     * 按照调账总金额试算.
     * 线下预约还款调整
     */
    @PostMapping("adjustOrder/v1")
    AdjustOrderV1Resp adjustOrderV1(AdjustOrderV1Req adjustOrderV1Req);

}
