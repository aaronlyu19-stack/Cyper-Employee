package cn.caijiajia.feecalculator.controller;

import cn.caijiajia.feecalculator.common.req.adjust.order.*;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustOrderCalculateResp;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustOrderV1Resp;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustTrialResp;
import cn.caijiajia.feecalculator.common.resp.adjust.order.ReduceFeeAdjustOrderResp;
import cn.caijiajia.feecalculator.service.adjust.order.AdjustOrderCalculateService;
import cn.caijiajia.feecalculator.service.adjust.order.AdjustOrderV1Factory;
import cn.caijiajia.feecalculator.service.adjust.order.AdjustOrderV1Service;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 调账工单计算
 *
 * @author zhangxin
 * @date 2019-07-16 14:35
 */
@RestController
public class AdjustOrderCalculateController {

    @Autowired
    private AdjustOrderCalculateService adjustOrderCalculateService;

    @Autowired
    private AdjustOrderV1Factory adjustOrderV1Factory;

    /**
     * 调账工单调用,【已废弃】
     * @param adjustOrderCalculateReq
     * @return
     */
    @Deprecated
    @ApiOperation("调账计算接口")
    @RequestMapping(value = "adjustOrder/calculate", method = RequestMethod.POST)
    public AdjustOrderCalculateResp adjustOrderCalculate(@RequestBody @Valid AdjustOrderCalculateReq adjustOrderCalculateReq) {
        return adjustOrderCalculateService.adjustOrderCalculate(adjustOrderCalculateReq);
    }

    /**
     * 头条订单用，【已废弃】
     * @param adjustOrderReq
     * @return
     */
    @Deprecated
    @ApiModelProperty("调账试算接口，根据订单总金额计算")
    @PostMapping("adjustOrder")
    public AdjustOrderCalculateResp adjustOrderByTotalAmount(@RequestBody @Valid AdjustOrderReq adjustOrderReq){
        return adjustOrderCalculateService.adjustOrderCalculate(adjustOrderReq);
    }

    /**
     * 老核心放款confirm调用，已合并到借款试算，【已废弃】
     * @param req
     * @return
     */
    @Deprecated
    @ApiOperation("客户账减息试算")
    @PostMapping("adjustOrder/reduceFee")
    public ReduceFeeAdjustOrderResp reduceFeeAdjustCalculate(@RequestBody @Valid ReduceFeeAdjustReq req){
        return adjustOrderCalculateService.reduceFeeAdjustCalculate(req);
    }

    /**
     * 大地用，根据资方计划调整客户账
     * 场景：
     * - re试算流程
     * - loan每日同步对账文件（【已废弃】，loancore不再使用）
     * @param adjustTrialReq
     * @return
     */
    @ApiModelProperty("调账试算")
    @PostMapping("adjustTrial")
    public AdjustTrialResp adjustTrial(@RequestBody @Valid  AdjustTrialReq adjustTrialReq){
        return adjustOrderCalculateService.adjustTrial(adjustTrialReq);
    }

    /**
     * 线下预约还款调整
     * @param adjustOrderV1Req
     * @return
     */
    @ApiOperation("调账计算接口")
    @RequestMapping(value = "adjustOrder/v1", method = RequestMethod.POST)
    public AdjustOrderV1Resp adjustOrderV1(@RequestBody @Valid AdjustOrderV1Req adjustOrderV1Req) {
        CjjClientPreconditions.checkArgument(adjustOrderV1Req.getDirection() != null, "调整类型不能为null");

        AdjustOrderV1Service adjustOrderV1Service = adjustOrderV1Factory.getAdjustOrderV1Service(adjustOrderV1Req.getDirection());
        return adjustOrderV1Service.adjust(adjustOrderV1Req);
    }

}
