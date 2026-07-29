package cn.caijiajia.repayengine.service.test.mock.feecalculator;

import cn.caijiajia.feecalculator.common.bo.RepaySplitDetail;
import cn.caijiajia.feecalculator.common.req.repay.*;
import cn.caijiajia.feecalculator.common.resp.repay.*;
import cn.caijiajia.feecalculator.rpc.feign.RepayTrialFeignClient;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.google.common.collect.Lists;
import org.mockito.Mockito;
import org.springframework.beans.BeanUtils;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/7/3
 */
public class FeeCalculatorRepayTrialMock {

    public static void stab(RepayTrialFeignClient repayTrialFeignClient) {
        // 该接口暂时无需mock
        Mockito.when(repayTrialFeignClient.repaymentTrial(Mockito.any())).thenAnswer(mock -> {
            RepaymentTrialReq repaymentTrialReq = mock.getArgument(0);
            RepaymentTrialResp repaymentTrialResp = new RepaymentTrialResp();
            repaymentTrialResp.setRepayAmount(repaymentTrialReq.getRepayAmount());

            List<RepayTrialOrderResp> repayTrialOrderRespList = Lists.newArrayList();
            repaymentTrialReq.getRepayTrialOrders().stream().forEach(repayTrialOrder -> {
                RepayTrialOrderResp repayTrialOrderResp = buildRepayTrialOrderResp(repayTrialOrder);
                repayTrialOrderRespList.add(repayTrialOrderResp);
            });
            RepaySplitDetail repaySplitDetail = RepaySplitDetail.builder().realRepayAmount(repaymentTrialReq.getRepayAmount()).repayTrialOrderResps(repayTrialOrderRespList).build();
            repaymentTrialResp.setRepaySplitDetails(Lists.newArrayList(repaySplitDetail));
            return repaymentTrialResp;
        });
        Mockito.when(repayTrialFeignClient.incomeTrial(Mockito.any())).thenAnswer(mock -> {
            IncomeTrialReq req = mock.getArgument(0);
            IncomeTrialResp resp = new IncomeTrialResp();
            resp.setRepayDate(req.getRepayDate());
            resp.setIncomeDetailByDeducts(req.getIncomeTrialByDeducts().stream().map(item -> FeeCalculatorRepayTrialMock.build(item, req)).collect(Collectors.toList()));
            return resp;
        });
    }

    private static RepayTrialOrderResp buildRepayTrialOrderResp(RepayTrialOrder repayTrialOrder) {
        RepayTrialOrderResp repayTrialOrderResp = RepayTrialOrderResp.builder().build();
        BeanUtils.copyProperties(repayTrialOrder, repayTrialOrderResp);
        List<RepayTrialPlanResp> repayTrialPlanRespList = Lists.newArrayList();
        repayTrialOrder.getRepayStagePlans().stream().forEach(stagePlanItem -> {
            RepayTrialPlanResp repayTrialPlanResp = RepayTrialPlanResp.builder().build();
            BeanUtils.copyProperties(stagePlanItem, repayTrialPlanResp);
            repayTrialPlanRespList.add(repayTrialPlanResp);
        });
        repayTrialOrderResp.setRepayTrialPlanRespList(repayTrialPlanRespList);
        return repayTrialOrderResp;
    }

    private static IncomeDetailByDeduct build(IncomeTrialByDeduct incomeTrialByDeduct, IncomeTrialReq req) {
        return IncomeDetailByDeduct.builder()
                .bizSerial(incomeTrialByDeduct.getBizSerial())
                .incomeSerial(incomeTrialByDeduct.getIncomeSerial())
                .incomeOrder(incomeTrialByDeduct.getIncomeOrder())
                .incomeOrderTrials(buildDeduct(incomeTrialByDeduct, Lists.newArrayList(req.getRepayStageOrders())))
                .build();
    }

    private static List<IncomeOrderTrial> buildDeduct(IncomeTrialByDeduct incomeTrialByDeduct, List<RepayTrialOrder> repayTrialOrderList) {
        List<IncomeOrderTrial> incomeOrderTrialList = Lists.newArrayList();
        AtomicInteger amount = new AtomicInteger(incomeTrialByDeduct.getRepayAmount());
        int subAmount = incomeTrialByDeduct.getRepayAmount() / repayTrialOrderList.size();
        RepayTrialOrder remainOrder = repayTrialOrderList.remove(repayTrialOrderList.size() - 1);

        for (RepayTrialOrder order : repayTrialOrderList) {
            IncomeOrderTrial orderTrial = buildIncomeOrderTrial(subAmount, incomeTrialByDeduct, order);
            amount.set(amount.get() - subAmount);
            incomeOrderTrialList.add(orderTrial);
        }
        incomeOrderTrialList.add(buildIncomeOrderTrial(amount.get(), incomeTrialByDeduct, remainOrder));
        return incomeOrderTrialList;
    }

    private static IncomeOrderTrial buildIncomeOrderTrial(int subAmount, IncomeTrialByDeduct incomeTrialByDeduct, RepayTrialOrder order) {
        return IncomeOrderTrial.builder()
                .orderNo(order.getOrderNo())
                .amount(subAmount)
                .repayAmount(subAmount)
                .leftAmount(subAmount)
                .incomePlanTrial(buildPlan(subAmount, incomeTrialByDeduct.getRepayComponents(), Lists.newArrayList(order.getRepayStagePlans())))
                .build();

    }

    private static List<IncomePlanTrial> buildPlan(int amountInput, List<ComponentsEnum> repayComponents, List<RepayTrialPlan> repayStagePlans) {
        List<IncomePlanTrial> incomePlanTrialList = Lists.newArrayList();
        AtomicInteger amount = new AtomicInteger(amountInput);
        int subAmount = amountInput / repayStagePlans.size();
        RepayTrialPlan remainPlan = repayStagePlans.remove(repayStagePlans.size() - 1);

        for (RepayTrialPlan repayStagePlan : repayStagePlans) {
            amount.set(amount.get() - subAmount);
            IncomePlanTrial planTrial = buildPlanTrial(subAmount, repayComponents, repayStagePlan);
            incomePlanTrialList.add(planTrial);
        }
        incomePlanTrialList.add(buildPlanTrial(amount.get(), repayComponents, remainPlan));
        return incomePlanTrialList;
    }

    private static IncomePlanTrial buildPlanTrial(int amount, List<ComponentsEnum> repayComponents, RepayTrialPlan repayStagePlan) {
        return IncomePlanTrial.builder()
                .stageNo(repayStagePlan.getStageNo())
                .stagePlanNo(repayStagePlan.getStagePlanNo())
                .amount(amount)
                .leftAmount(amount)
                .repayAmount(amount)
                .adjustAmountInfoBo(build(amount, repayComponents))
                .build();
    }

    private static Map<ComponentsEnum, AdjustAmountInfoBo> build(int amount, List<ComponentsEnum> repayComponents) {
        int size = repayComponents.size();
        int balanceAmount = amount / size;
        List<Integer> amountList = Lists.newArrayList();
        for (int i = 0; i < size - 1; i++) {
            amountList.add(ThreadLocalRandom.current().nextInt(balanceAmount - balanceAmount / 20, balanceAmount + balanceAmount / 20));
        }
        amountList.add(amount - amountList.stream().mapToInt(Integer::intValue).sum());

        if (repayComponents.size() != amountList.size() || amountList.stream().anyMatch(integer -> integer <= 0)) {
            throw new RuntimeException("试算mock算法有误");
        }
        return repayComponents.stream()
                .collect(Collectors.toMap(Function.identity(), item ->
                        AdjustAmountInfoBo.builder()
                                .repayValue(amountList.remove(0))
                                .build()
                ));
    }
}
