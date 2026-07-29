package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.EarlySettleFeeRuleEnum;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BizFlowRepaymentTrialBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderRepayBizFlowContext;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.OrderConfigsBo;
import cn.caijiajia.feecalculator.common.v3.req.*;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.DeductService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.OrderInfoVirtuallyService;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service("PV10001")
public class RepayTrialBizFlowPV10001Service extends BaseOrderRepayTrialBizFlowProcess {

    @Autowired
    private OrderInfoVirtuallyService orderService;

    @Autowired
    private DeductService deductService;

    @Override
    public String getName() {
        return "PV10001-请求转换";
    }

    @Override
    protected ProcessResult process(OrderRepayBizFlowContext repayBizFlowContext) {
        RepaymentTrialVirtuallyReqV3 virtuallyReqV3 = repayBizFlowContext.getVirtuallyReqV3();
        // 起息日转换
        virtuallyReqV3.getOrderList().forEach(order->{
            Date firstInterestDate = new DateTime(order.getFirstInterestDate()).withTimeAtStartOfDay().toDate();
            order.setFirstInterestDate(firstInterestDate);
        });
        // 还款日转换
        Date repayDay = new DateTime(virtuallyReqV3.getRepayDate()).withTimeAtStartOfDay().toDate();
        virtuallyReqV3.setRepayDate(repayDay);
        BizFlowRepaymentTrialBo repaymentTrialBo = BeanCopyUtil.depthCopy(virtuallyReqV3, BizFlowRepaymentTrialBo.class);
        //查询订单信息
        List<OrderInfoBo> orderList = orderService.queryOrderInfo(virtuallyReqV3.getOrderList(), repaymentTrialBo.getRepayTrialConfigsMap());
        //订单根据还款日拆单为逾期/非逾期
        Map<String, List<StagePlanInfoBo>> exceedPlanMap = new HashMap<>();
        for (OrderInfoBo orderInfo : orderList) {
            OrderConfigsBo repayTrialOrderConfig = orderInfo.getRepayTrialOrderConfigs();
            EarlySettleFeeRuleEnum earlySettleFeeRule = repayTrialOrderConfig.getEarlySettleFeeRule();
            //非灵活还款拆单处理
            if(!EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_FREE_PAY.equals(earlySettleFeeRule)) {
                List<StagePlanInfoBo> exceedPlans = orderInfo.getOriginalStagePlanList().stream()
                        .filter(stagePlanBo -> stagePlanBo.getRepaymentDate().before(virtuallyReqV3.getRepayDate()))
                        .collect(Collectors.toList());
                exceedPlanMap.put(orderInfo.getOrderNo(), exceedPlans);
                List<String> exceedStagePlanNos = exceedPlans.stream().map(StagePlanInfoBo::getStagePlanNo).collect(Collectors.toList());
                //还款分期排除已逾期的分期
                orderInfo.getRepayStagePlanNos().removeAll(exceedStagePlanNos);
            }
        }
        repaymentTrialBo.setOrderList(orderList);

        //内部构造试算单
        deductService.buildTrialDeduct(repaymentTrialBo);
        repayBizFlowContext.setRepaymentTrialBo(repaymentTrialBo);
        repayBizFlowContext.setExceedPlanMap(exceedPlanMap);
        return createSuccessProcessResult();
    }

}
