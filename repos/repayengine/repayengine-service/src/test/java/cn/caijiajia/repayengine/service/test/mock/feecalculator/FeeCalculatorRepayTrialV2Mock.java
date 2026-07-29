package cn.caijiajia.repayengine.service.test.mock.feecalculator;

import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.feecalculator.common.v2.bo.RepaySplitDetail;
import cn.caijiajia.feecalculator.common.v2.req.repay.*;
import cn.caijiajia.feecalculator.common.v2.resp.repay.*;
import cn.caijiajia.feecalculator.rpc.feign.RepayTrialFeignClientV2;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.service.test.mock.bgw.Bgw4HeavyAssetBankMock;
import com.google.common.base.Enums;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/7/3
 */
public class FeeCalculatorRepayTrialV2Mock {

    public static void stab(RepayTrialFeignClientV2 repayTrialFeignClient) {
        Mockito.when(repayTrialFeignClient.repaymentTrial(Mockito.any())).thenAnswer(mock -> {
            RepaymentTrialReqV2 repayTrialReqV2 = mock.getArgument(0);
            RepayTrialOrderV2 repayTrialOrderV2 = repayTrialReqV2.getRepayTrialOrders().get(0);


            RepaymentTrialRespV2 repayTrialRespV2 = new RepaymentTrialRespV2();
            repayTrialRespV2.setRepayAmount(repayTrialReqV2.getRepayAmount());
            repayTrialRespV2.setRealTotalAmount(repayTrialReqV2.getRepayAmount());

            RepayTrialOrderResp repayTrialOrderResp = buildRepayTrialOrderResp(repayTrialOrderV2, repayTrialOrderV2.getRepayStagePlans(), repayTrialOrderV2.getPreBankPlans());

            Map<Integer, CommonRepayTrialResp.BalanceItemPlan> map = Bgw4HeavyAssetBankMock.buildBalanceItemList(repayTrialReqV2.getRepayAmount(), repayTrialOrderV2.getRepayStagePlans().stream()
                    .map(RepayTrialPlan::getStageNo)
                    .collect(Collectors.toList()))
                    .stream().collect(Collectors.toMap(CommonRepayTrialResp.BalanceItemPlan::getStage, Function.identity()));

            repayTrialOrderResp.getRepayTrialPlanRespList().forEach(repayTrialPlanRespItem -> {
                repayTrialPlanRespItem.setAdjustAmountInfoBo(buildAdjustAmountInfoBoMap(map.get(repayTrialPlanRespItem.getStageNo())));
            });
            repayTrialRespV2.setRepaySplitDetails(buildRepaySplitDetails(repayTrialOrderResp));
            return repayTrialRespV2;
        });

        Mockito.when(repayTrialFeignClient.incomeTrial(Mockito.any())).thenAnswer(mock -> {
            IncomeTrialReqV2 req = mock.getArgument(0);
            IncomeTrialRespV2 resp = new IncomeTrialRespV2();
            resp.setRepayDate(req.getRepayDate());
            resp.setIncomeDetailByDeducts(req.getIncomeTrialByDeducts().stream().map(item -> FeeCalculatorRepayTrialV2Mock.buildAdjustAmountInfoBoMap(item, req)).collect(Collectors.toList()));
            return resp;
        });
    }

    private static ArrayList<RepaySplitDetail> buildRepaySplitDetails(RepayTrialOrderResp repayTrialOrderResp) {
        return Lists.newArrayList(RepaySplitDetail.builder()
                .repayTrialOrderResps(Lists.newArrayList(repayTrialOrderResp))
                .build());
    }

    private static Map<ComponentsEnum, AdjustAmountInfoBo> buildAdjustAmountInfoBoMap(CommonRepayTrialResp.BalanceItemPlan balanceItemPlan) {
        Map<ComponentsEnum, AdjustAmountInfoBo> map = Maps.newHashMap();
        if (balanceItemPlan == null) {
            return map;
        }
        balanceItemPlan.getBalanceItems().forEach(item -> {
            map.put(Enums.getIfPresent(ComponentsEnum.class, item.getType()).orNull(), AdjustAmountInfoBo.builder().repayValue(item.getAmount()).build());
        });
        return map;
    }

    private static RepayTrialOrderResp buildRepayTrialOrderResp(RepayTrialOrderV2 repayTrialOrderV2, List<RepayTrialPlan> repayStagePlans, List<BankStagePlan> preBankPlans) {
        // Map<String, BankStagePlan> planMap = preBankPlans.stream().collect(Collectors.toMap(BankStagePlan::getStagePlanNo, Function.identity()));
        RepayTrialOrderResp repayTrialOrderRespV2 = new RepayTrialOrderResp();
        repayTrialOrderRespV2.setStageOrderNo(repayTrialOrderV2.getOrderNo());
        repayTrialOrderRespV2.setIsAllPlanPayOff(true);
        repayTrialOrderRespV2.setIsEarlySettle(false);
        List<RepayTrialPlanResp> repayTrialPlanRespList = Lists.newArrayList();
        for (RepayTrialPlan repayStagePlan : repayStagePlans) {
            RepayTrialPlanResp repayTrialPlanResp = new RepayTrialPlanResp();
            repayTrialPlanResp.setStagePlanNo(repayStagePlan.getStagePlanNo());
            repayTrialPlanResp.setStageNo(repayStagePlan.getStageNo());
            repayTrialPlanResp.setAmount(repayStagePlan.getLeftAmount());
            repayTrialPlanResp.setPrincipal(repayStagePlan.getLeftPrincipal());
            repayTrialPlanResp.setFee(repayStagePlan.getLeftFee());
            repayTrialPlanResp.setInterest(repayStagePlan.getLeftInterest());
            repayTrialPlanResp.setWarrantyFee(repayStagePlan.getLeftWarrantyFee());
            repayTrialPlanRespList.add(repayTrialPlanResp);
        }
        repayTrialOrderRespV2.setRepayTrialPlanRespList(repayTrialPlanRespList);
        return repayTrialOrderRespV2;
    }

    private static Map<ComponentsEnum, AdjustAmountInfoBo> buildAdjustAmountInfoBoMap(BankStagePlan bankStagePlan) {
        Map<ComponentsEnum, AdjustAmountInfoBo> map = Maps.newHashMap();
        bankStagePlan.getComponentAmountMap().forEach((key, value) -> map.put(key, buildAdjustAmountInfoBoMap(value)));
        return map;
    }

    private static AdjustAmountInfoBo buildAdjustAmountInfoBoMap(BankStagePlan.ComponentAmount value) {
        AdjustAmountInfoBo infoBo = new AdjustAmountInfoBo();
        infoBo.setRepayValue(value.getRepayAmount());
        return infoBo;
    }


    private static IncomeDetailByDeduct buildAdjustAmountInfoBoMap(IncomeTrialByDeduct incomeTrialByDeduct, IncomeTrialReqV2 req) {
        return IncomeDetailByDeduct.builder()
                .bizSerial(incomeTrialByDeduct.getBizSerial())
                .incomeSerial(incomeTrialByDeduct.getIncomeSerial())
                .incomeOrder(incomeTrialByDeduct.getIncomeOrder())
                .incomeOrderTrials(buildDeduct(incomeTrialByDeduct, Lists.newArrayList(req.getRepayStageOrders())))
                .build();
    }

    private static List<IncomeOrderTrial> buildDeduct(IncomeTrialByDeduct incomeTrialByDeduct, List<RepayTrialOrderV2> repayTrialOrderList) {
        List<IncomeOrderTrial> incomeOrderTrialList = Lists.newArrayList();
        AtomicInteger amount = new AtomicInteger(incomeTrialByDeduct.getRepayAmount());
        int subAmount = incomeTrialByDeduct.getRepayAmount() / repayTrialOrderList.size();
        RepayTrialOrderV2 remainOrder = repayTrialOrderList.remove(repayTrialOrderList.size() - 1);

        for (RepayTrialOrderV2 order : repayTrialOrderList) {
            IncomeOrderTrial orderTrial = buildIncomeOrderTrial(subAmount, order);
            amount.set(amount.get() - subAmount);
            incomeOrderTrialList.add(orderTrial);
        }
        incomeOrderTrialList.add(buildIncomeOrderTrial(amount.get(), remainOrder));
        return incomeOrderTrialList;
    }

    private static IncomeOrderTrial buildIncomeOrderTrial(int subAmount, RepayTrialOrderV2 order) {
        return IncomeOrderTrial.builder()
                .orderNo(order.getOrderNo())
                .amount(subAmount)
                .repayAmount(subAmount)
                .leftAmount(subAmount)
                .incomePlanTrial(buildPlan(subAmount, Lists.newArrayList(order.getRepayStagePlans())))
                .build();

    }

    private static List<IncomePlanTrial> buildPlan(int amountInput, List<RepayTrialPlan> repayStagePlans) {
        List<IncomePlanTrial> incomePlanTrialList = Lists.newArrayList();
        AtomicInteger amount = new AtomicInteger(amountInput);
        int subAmount = amountInput / repayStagePlans.size();
        RepayTrialPlan remainPlan = repayStagePlans.remove(repayStagePlans.size() - 1);

        for (RepayTrialPlan repayStagePlan : repayStagePlans) {
            amount.set(amount.get() - subAmount);
            IncomePlanTrial planTrial = buildPlanTrial(subAmount, repayStagePlan);
            incomePlanTrialList.add(planTrial);
        }
        incomePlanTrialList.add(buildPlanTrial(amount.get(), remainPlan));
        return incomePlanTrialList;
    }

    private static IncomePlanTrial buildPlanTrial(int amount, RepayTrialPlan repayStagePlan) {
        return IncomePlanTrial.builder()
                .stageNo(repayStagePlan.getStageNo())
                .stagePlanNo(repayStagePlan.getStagePlanNo())
                .amount(amount)
                .leftAmount(amount)
                .repayAmount(amount)
                .adjustAmountInfoBo(Maps.newHashMap())
                .build();
    }
}
