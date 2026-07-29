package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BizFlowRepaymentTrialBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderRepayBizFlowContext;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.TrialDeductBo;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.DeductService;
import cn.caijiajia.feecalculator.service.OrderInfoService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.RepaymentCouponService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.methord.BizFlowEarlySettleFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2021-01-21 14:17
 */
@Service("P10003")
@Deprecated
public class RepayTrialBizFlowP10003Service extends BaseOrderRepayTrialBizFlowProcess {

    @Autowired
    private OrderInfoService orderService;

    @Autowired
    private DeductService deductService;

    @Autowired
    private BizFlowEarlySettleFactory earlySettleFactory;

    @Autowired
    private RepaymentCouponService repaymentCouponService;

    @Override
    protected ProcessResult process(OrderRepayBizFlowContext repayBizFlowContext) {
        BizFlowRepaymentTrialBo repaymentTrialBo = repayBizFlowContext.getRepaymentTrialBo();

        //原始订单
        Map<String, OrderInfoBo> originalOrderMap = repaymentTrialBo.getOrderList()
                .stream()
                .collect(Collectors.toMap(OrderInfoBo::getOrderNo, Function.identity()));

        //还款分期根据还款日排序
        List<StagePlanInfoBo> repayPlanBoList = orderService.getRepayPlanSortedByRepaymentDate(repaymentTrialBo.getOrderList());

        //优惠券处理
        repaymentCouponService.couponTrial(repayPlanBoList, originalOrderMap, null);

        //试算单总金额
        int totalRepayAmount = repaymentTrialBo.getTrialDeducts()
                .stream()
                .mapToInt(TrialDeductBo::getTrialAmount)
                .sum();

        repayPlanBoList = earlySettleFactory.earlySettleTrial(repaymentTrialBo.getOrderList(), repaymentTrialBo.getRepayDate()
                , totalRepayAmount, false, repayPlanBoList);



        //还款金额分配到分期
        Map<String, List<StagePlanInfoBo>> deductRepayPlan = deductService.deductDistributionByPlan(repaymentTrialBo.getTrialDeducts(), repayPlanBoList, originalOrderMap);

        repayBizFlowContext.setDeductRepayPlan(deductRepayPlan);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "P10003-试算数据组装";
    }
}
