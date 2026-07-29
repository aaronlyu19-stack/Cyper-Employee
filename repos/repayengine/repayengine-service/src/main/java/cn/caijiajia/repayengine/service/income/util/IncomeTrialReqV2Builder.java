package cn.caijiajia.repayengine.service.income.util;

import cn.caijiajia.feecalculator.common.v2.req.repay.BankStagePlan;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepayTrialOrderV2;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/5/14
 */
public class IncomeTrialReqV2Builder {

    private IncomeTrialReqV2Builder() {
    }

    public static List<BankStagePlan> assembleBankStagePlans(List<StagePlanRepayComponent> dockingStagePlanComponentList) {
        if (CollectionUtils.isEmpty(dockingStagePlanComponentList)) {
            return Lists.newArrayList();
        }
        return dockingStagePlanComponentList.stream()
                .map(IncomeTrialReqV2Builder::buildBankStagePlan)
                .collect(Collectors.toList());
    }

    public static void assembleRepayTrialOrder(RepayTrialOrderV2 repayTrialOrder, List<RepayTrialBill> repayTrialBillList, List<StagePlanRepayComponent> stagePlanRepayComponentList) {
        // 试算多笔还款单的情况需要重新设计，暂不支持
        if (CollectionUtils.isEmpty(repayTrialBillList) || CollectionUtils.size(repayTrialBillList) > 1 || CollectionUtils.isEmpty(stagePlanRepayComponentList)) {
            return;
        }
        RepayTrialBill repayTrialBill = repayTrialBillList.get(0);
        List<BankStagePlan> bankRepayTrialPlans = repayTrialBill.getTrialResultComponent().getStagePlanRepayComponentList().stream()
                .map(IncomeTrialReqV2Builder::buildRepayComponent)
                .collect(Collectors.toList());
        repayTrialOrder.setBankRepayTrialPlans(bankRepayTrialPlans);

        List<BankStagePlan> preBankPlans = repayTrialBill.getBgwTrialResult().getStagePlanInfoList().stream()
                .map(IncomeTrialReqV2Builder::buildRepayComponent)
                .collect(Collectors.toList());
        repayTrialOrder.setPreBankPlans(preBankPlans);

        List<BankStagePlan> bankRepayPlans = stagePlanRepayComponentList.stream()
                .map(IncomeTrialReqV2Builder::buildRepayComponent)
                .collect(Collectors.toList());
        repayTrialOrder.setBankRepayPlans(bankRepayPlans);
    }

    public static BankStagePlan buildRepayComponent(StagePlanRepayComponent stagePlanRepayComponent) {
        BankStagePlan bankStagePlan = new BankStagePlan();
        bankStagePlan.setStageNo(stagePlanRepayComponent.getStageNo());
        bankStagePlan.setComponentAmountMap(assembleBankStagePlanRepayAmount(stagePlanRepayComponent.getRepayComponentInfoList()));
        return bankStagePlan;
    }

    private static BankStagePlan buildBankStagePlan(StagePlanRepayComponent bankStagePlanBo) {
        Map<ComponentsEnum, BankStagePlan.ComponentAmount> componentAmountMap = Maps.newHashMap();
        for (RepayComponentInfo component : bankStagePlanBo.getRepayComponentInfoList()) {
            ComponentsEnum componentsEnum = component.getComponentsEnum();
            componentAmountMap.computeIfAbsent(componentsEnum, enumItem -> new BankStagePlan.ComponentAmount());
            componentAmountMap.get(componentsEnum).setAmount(component.getTotalAmount());
            componentAmountMap.get(componentsEnum).setLeftAmount(component.getLeftAmount());
        }

        BankStagePlan bankStagePlan = new BankStagePlan();
        bankStagePlan.setStageNo(bankStagePlanBo.getStageNo());
        bankStagePlan.setComponentAmountMap(componentAmountMap);
        return bankStagePlan;
    }

    private static Map<ComponentsEnum, BankStagePlan.ComponentAmount> assembleBankStagePlanRepayAmount(List<RepayComponentInfo> repayComponentInfoList) {
        Map<ComponentsEnum, BankStagePlan.ComponentAmount> target = Maps.newHashMap();
        repayComponentInfoList.forEach(repayComponentInfo -> {
            BankStagePlan.ComponentAmount componentAmount = new BankStagePlan.ComponentAmount();
            componentAmount.setRepayAmount(repayComponentInfo.getRepayAmount());
            componentAmount.setLeftAmount(repayComponentInfo.getLeftAmount());
            componentAmount.setAmount(repayComponentInfo.getTotalAmount());
            target.put(repayComponentInfo.getComponentsEnum(), componentAmount);
        });
        return target;
    }
}
