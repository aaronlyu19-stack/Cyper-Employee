package cn.caijiajia.repayengine.service.repaytrial.util;

import cn.caijiajia.feecalculator.common.bo.AdjustPlanBo;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.billextend.RepayTrialLoanResult;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.billextend.RepayTrialRequest;
import cn.caijiajia.repayengine.service.util.ComponentsEnumConverter;
import com.google.common.base.Enums;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/5/14
 */
public class RepayTrialResultBuilder {

    private RepayTrialResultBuilder() {
    }

    public static RepayTrialRequest buildFromTrialV3Request(List<StageOrderItem> stageOrderItemList) {
        List<RepayTrialRequest.StageOrderInfo> stageOrderInfoList = Lists.newArrayList();
        for (StageOrderItem stageOrderItem : stageOrderItemList) {
            for (StagePlanItem stagePlanItem : stageOrderItem.getStagePlanItemList()) {
                RepayTrialRequest.StageOrderInfo stageOrderInfo = new RepayTrialRequest.StageOrderInfo();
                stageOrderInfo.setStageOrderNo(stageOrderItem.getStageOrderNo());
                stageOrderInfo.setStagePlanNo(stagePlanItem.getStagePlanNo());
                stageOrderInfo.setStageNo((int) stagePlanItem.getStageNo());
                stageOrderInfoList.add(stageOrderInfo);
            }
        }
        return RepayTrialRequest.builder().stageOrderInfoList(stageOrderInfoList).build();
    }
    public static List<RepayComponentInfo> buildByExtend(DeductBillExtInfo fetchExtInfo) {
        Map<ComponentsEnum, Integer> map = ComponentsEnumConverter.parse(fetchExtInfo);
        return map.entrySet().stream()
                .map(entry -> RepayComponentInfo.builder()
                        .componentsEnum(entry.getKey())
                        .repayAmount(entry.getValue())
                        .build())
                .collect(Collectors.toList());
    }

    public static RepayTrialRequest buildFromTrialRequest(List<RepayTrialReq.StageRepayTrial> stageRepayTrialList) {
        return RepayTrialRequest.builder()
                .stageOrderInfoList(stageRepayTrialList.stream().map(RepayTrialResultBuilder::build).collect(Collectors.toList()))
                .build();
    }

    public static RepayTrialLoanResult buildFromLoanStageOrder(List<StageOrderWrapper> stageOrderWrapperList) {
        List<StagePlanRepayComponent> stagePlanInfoList = Lists.newArrayList();
        for (StageOrderWrapper orderWrapper : stageOrderWrapperList) {
            for (OrdersInfo.PlanInfo planInfo : orderWrapper.getPlanInfoList()) {
                StagePlanRepayComponent component = new StagePlanRepayComponent();
                component.setStageNo(planInfo.getStageNo());
                component.setStageOrderNo(orderWrapper.getOrderNo());
                component.setStagePlanNo(planInfo.getStagePlanNo());
                RepayComponentInfo componentInfo = new RepayComponentInfo();
                componentInfo.setComponentsEnum(ComponentsEnum.AMOUNT);
                componentInfo.setLeftAmount(planInfo.getLeftAmount());
                componentInfo.setTotalAmount(planInfo.getAmount());
                component.setRepayComponentInfoList(Lists.newArrayList(componentInfo));
                stagePlanInfoList.add(component);
            }
        }
        return RepayTrialLoanResult.builder()
                .stagePlanInfoList(stagePlanInfoList)
                .build();
    }

    public static StagePlanRepayComponent buildStagePlanRepayComponent(BankStagePlanBo bankStagePlanBo) {
        return StagePlanRepayComponent.builder()
                .stageOrderNo(bankStagePlanBo.getStageOrderNo())
                .stagePlanNo(bankStagePlanBo.getStagePlanNo())
                .stageNo(bankStagePlanBo.getStageNo())
                .repayComponentInfoList(buildRepayComponent(bankStagePlanBo))
                .build();
    }

    public static StagePlanRepayComponent buildStagePlanRepayComponent(StageOrderWrapper orderWrapper, OrdersInfo.PlanInfo planInfo) {
        return StagePlanRepayComponent.builder()
                .stageNo(planInfo.getStageNo())
                .stagePlanNo(planInfo.getStagePlanNo())
                .stageOrderNo(orderWrapper.getOrderNo())
                .repayComponentInfoList(Lists.newArrayList(ComponentsEnumConverter.assembleDetailAmount(planInfo).values()))
                .build();
    }

    public static AdjustPlanBo buildAdjustPlanBo(StagePlanRepayComponent stagePlanRepayComponent) {
        Map<ComponentsEnum, AdjustPlanBo.ComponentAmount> componentAmountMap = Maps.newHashMap();
        AdjustPlanBo adjustPlanBo = new AdjustPlanBo();
        adjustPlanBo.setStageNo(stagePlanRepayComponent.getStageNo());
        adjustPlanBo.setStagePlanNo(stagePlanRepayComponent.getStagePlanNo());
        adjustPlanBo.setComponentAmountMap(componentAmountMap);
        stagePlanRepayComponent.getRepayComponentInfoList().forEach(repayComponentInfo -> {
            ComponentsEnum componentsEnum = repayComponentInfo.getComponentsEnum();
            componentAmountMap.computeIfAbsent(componentsEnum, enumItem -> new AdjustPlanBo.ComponentAmount());
            componentAmountMap.get(componentsEnum).setAmount(repayComponentInfo.getTotalAmount());
            componentAmountMap.get(componentsEnum).setLeftAmount(repayComponentInfo.getLeftAmount());
        });
        return adjustPlanBo;
    }

    private static RepayTrialRequest.StageOrderInfo build(RepayTrialReq.StageRepayTrial stageRepayTrial) {
        return RepayTrialRequest.StageOrderInfo.builder()
                .stageNo(stageRepayTrial.getStageNo())
                .stageOrderNo(stageRepayTrial.getStageOrderNo())
                .stagePlanNo(stageRepayTrial.getStagePlanNo())
                .build();
    }

    private static List<RepayComponentInfo> buildRepayComponent(BankStagePlanBo bankStagePlanBo) {
        Map<ComponentsEnum, RepayComponentInfo> map = Maps.newHashMap();
        bankStagePlanBo.getComponents().forEach(balanceItem -> {
            ComponentsEnum componentsEnum = Enums.getIfPresent(ComponentsEnum.class, balanceItem.getType()).orNull();
            map.computeIfAbsent(componentsEnum, enumItem -> RepayComponentInfo.builder().componentsEnum(enumItem).build());
            map.get(componentsEnum).setTotalAmount(balanceItem.getAmount());
        });
        bankStagePlanBo.getOweComponents().forEach(balanceItem -> {
            ComponentsEnum componentsEnum = Enums.getIfPresent(ComponentsEnum.class, balanceItem.getType()).orNull();
            map.computeIfAbsent(componentsEnum, enumItem -> RepayComponentInfo.builder().componentsEnum(enumItem).build());
            map.get(componentsEnum).setLeftAmount(balanceItem.getAmount());
        });
        return Lists.newArrayList(map.values());
    }
}
