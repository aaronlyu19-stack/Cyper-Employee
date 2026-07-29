package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.*;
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
 *  废弃，计算逻辑迁移sparkling
 * @author zhangxin
 * @date 2021-01-21 14:17
 */
@Service("P20004")
@Deprecated
public class RepayTrialBizFlowP20004Service extends BaseBillRepayTrialBizFlowProcess {

    @Autowired
    private OrderInfoService orderService;

    @Autowired
    private DeductService deductService;

    @Autowired
    private BizFlowEarlySettleFactory earlySettleFactory;

    @Autowired
    private RepaymentCouponService repaymentCouponService;

    @Override
    protected ProcessResult process(BillRepayBizFlowContext repayBizFlowContext) {
        BizFlowRepaymentTrialBo repaymentTrialBo = repayBizFlowContext.getRepaymentTrialBo();

        //原始订单
        Map<String, OrderInfoBo> originalOrderMap = repaymentTrialBo.getOrderList()
                .stream()
                .collect(Collectors.toMap(OrderInfoBo::getOrderNo, Function.identity()));

        //还款分期根据还款日排序
        List<StagePlanInfoBo> repayPlanBoList = orderService.getRepayPlanSortedByRepaymentDate(repaymentTrialBo.getOrderList());

        //优惠券处理
        repaymentCouponService.couponTrial(repayPlanBoList, originalOrderMap, repayBizFlowContext.getRepayCoupon());

        //试算单总金额
        int totalRepayAmount = repaymentTrialBo.getTrialDeducts()
                .stream()
                .mapToInt(TrialDeductBo::getTrialAmount)
                .sum();

        repayPlanBoList = earlySettleFactory.earlySettleTrial(repaymentTrialBo.getOrderList(), repaymentTrialBo.getRepayDate()
                , totalRepayAmount, true, repayPlanBoList);


        //还款金额分配到分期
        Map<String, List<StagePlanInfoBo>> deductRepayPlan = deductService.deductDistributionByPlan(repaymentTrialBo.getTrialDeducts(), repayPlanBoList, originalOrderMap);

        repayBizFlowContext.setDeductRepayPlan(deductRepayPlan);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "P20004-优惠券&提前结清计算";
    }
}
