package cn.caijiajia.feecalculator.service.v4.order;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentDetailByDeduct;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentOrderResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.common.v4.bo.OrderRepayBizFlowContextV4;
import cn.caijiajia.feecalculator.service.RepayRespDealService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.DeductService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess.RepayTrialBizFlowP10005Service;
import cn.caijiajia.feecalculator.service.v4.BaseRepayTrialBizFlowProcess;
import cn.caijiajia.feecalculator.service.v4.RepayProcessBeanNameV4;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/4/10 5:37 PM
 */
@Component("order70000MergeResp")
public class OrderRepayProcess70000MergeResp extends BaseRepayTrialBizFlowProcess<OrderRepayBizFlowContextV4> {

    @Autowired
    private DeductService deductService;
    @Autowired
    private RepayRespDealService repayRespDealService;

    @Override
    protected ProcessResult process(ProcessContext<OrderRepayBizFlowContextV4> contextV4ProcessContext, OrderRepayBizFlowContextV4 contextV4) {
        //原始订单
        Map<String, OrderInfoBo> originalOrderMap = contextV4.getThisRepayOrders()
                .stream().collect(Collectors.toMap(OrderInfoBo::getOrderNo, Function.identity()));

        // 还款入账明细处理
        List<RepaymentDetailByDeduct> thisRepaymentDetails = deductService.buildRepaymentDetail(contextV4.getTrialDeducts(), contextV4.getDeductRepayPlan(), originalOrderMap);
        // 入账结果处理
        Map<String, RepaymentOrderResult> thisOrderResultMap = repayRespDealService.getOrderResult(thisRepaymentDetails
                , contextV4.getThisRepayOrders(), null, contextV4.getRepayDate(), contextV4.getThisRepaySceneEnum());
        //新息费券 - 返现兜底逻辑
        repayRespDealService.planRebateCoupDeal(thisOrderResultMap, thisRepaymentDetails, originalOrderMap, contextV4.getRepayDate());
        // 入账明细赋值结息时间、还款模式字段
        RepayTrialBizFlowP10005Service.setRepayModelAndSettleFeeDate(thisRepaymentDetails, thisOrderResultMap);
        // 本次试算结果和历史结果合并
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayRespDealService.mergeResp(contextV4.getRepaymentTrialRespV3(),
                contextV4.getThisRepayOrders(), thisRepaymentDetails, thisOrderResultMap, contextV4.getTrialDeducts());
        contextV4.setRepaymentTrialRespV3(repaymentTrialRespV3);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return RepayProcessBeanNameV4.ORDER_70000_MERGE_RESP.getDesc();
    }
}
