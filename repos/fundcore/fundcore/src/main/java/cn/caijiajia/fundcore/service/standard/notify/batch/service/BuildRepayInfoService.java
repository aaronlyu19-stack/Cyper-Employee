package cn.caijiajia.fundcore.service.standard.notify.batch.service;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.standard.notify.batch.AbstractBenefitUpdateItemsClass;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.loanutil.enums.BankEnum.XYXJ;
import static java.util.stream.Collectors.toList;

@Service
@Slf4j
public class BuildRepayInfoService extends AbstractBenefitUpdateItemsClass {
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private RepayPlanService repayPlanService;

    public static final String SPLIT_SYMBOL = "-";

    public Map<String, String> buildRepayInfoMap(StageOrder stageOrder, RepayResult result) {

        Map<String, String> extInfoMap = new HashMap<>(16);
        List<StagePlanRepayComponent> components = new ArrayList<>();
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(stageOrder.getStageOrderNo(), stageOrder.getFund());
        Map<Integer, RepayPlanItemBo> repayPlanItemBoMap = repayPlanItemBos.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));

        for (RepayResult.RepayStagePlan plan : result.getRepayStagePlanList()) {
            //应还成分取本地还款计划
            RepayPlanItemBo repayPlan = repayPlanItemBoMap.get(plan.getStageNo());
            RepayComponentInfo principal = RepayComponentInfo.builder()
                    .componentsEnum(ComponentsEnum.PRINCIPAL)
                    .repayAmount(plan.getStageRepayPrinciple())
                    .totalAmount(checkOrDefault(repayPlan.getDuePrincipal()))
                    .build();
            RepayComponentInfo fee = RepayComponentInfo.builder()
                    .componentsEnum(ComponentsEnum.FEE)
                    .repayAmount(plan.getStageRepayInterest())
                    .totalAmount(checkOrDefault(repayPlan.getDueInterest()))
                    .build();
            RepayComponentInfo interest = RepayComponentInfo.builder()
                    .componentsEnum(ComponentsEnum.INTEREST)
                    .repayAmount(plan.getStageRepayPenalty())
                    .totalAmount(checkOrDefault(repayPlan.getDuePenalty()))
                    .build();
            RepayComponentInfo compoundInterest = RepayComponentInfo.builder()
                    .componentsEnum(ComponentsEnum.COMPOUND_INTEREST)
                    .repayAmount(0)
                    .totalAmount(0)
                    .build();
            RepayComponentInfo warrantyFee = RepayComponentInfo.builder()
                    .componentsEnum(ComponentsEnum.WARRANTY_FEE)
                    .repayAmount(checkOrDefault(plan.getStagePremium()))
                    .totalAmount(checkOrDefault(repayPlan.getDueCharge()))
                    .build();
            RepayComponentInfo earlySettel = RepayComponentInfo.builder()
                    .componentsEnum(ComponentsEnum.EARLY_SETTLE_FEE)
                    .repayAmount(plan.getStageRepayFee())
                    .totalAmount(checkOrDefault(repayPlan.getDueBreachEarlySettle()))
                    .build();

            RepayComponentInfo amount = RepayComponentInfo.builder()
                    .componentsEnum(ComponentsEnum.AMOUNT)
                    .repayAmount(plan.getStageRepayAmount())
                    .totalAmount(checkOrDefault(repayPlan.getDueTotalAmount()))
                    .build();
            components.add(StagePlanRepayComponent.builder()
                    .stageNo(plan.getStageNo())
                    .stageOrderNo(stageOrder.getStageOrderNo())
                    .repayComponentInfoList(Lists.newArrayList(principal, fee, interest, compoundInterest, warrantyFee, earlySettel, amount))
                    .build());
        }
    /*    //缩期部分处理
        if (checkIsSettle(result, stageOrder)) {
            int startStageNo = Collections.max(result.getPlanNos());
            List<StagePlan> stagePlanList = stagePlans.stream().filter(sp -> sp.getStageNo().intValue() > startStageNo).collect(toList());
            for (StagePlan plan : stagePlanList) {
                RepayComponentInfo principal = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.PRINCIPAL).repayAmount(0).totalAmount(0).build();
                RepayComponentInfo fee = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.FEE).repayAmount(0).totalAmount(0).build();
                RepayComponentInfo interest = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.INTEREST).repayAmount(0).totalAmount(0).build();
                RepayComponentInfo compoundInterest = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.COMPOUND_INTEREST).repayAmount(0).totalAmount(0).build();
                RepayComponentInfo warrantyFee = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.WARRANTY_FEE).repayAmount(0).totalAmount(0).build();
                RepayComponentInfo amount = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.AMOUNT).repayAmount(0).totalAmount(0).build();
                components.add(StagePlanRepayComponent.builder()
                        .stageNo(plan.getStageNo())
                        .stageOrderNo(stageOrder.getStageOrderNo())
                        .repayComponentInfoList(Lists.newArrayList(principal, fee, interest, compoundInterest, warrantyFee, amount))
                        .build());
            }
        }*/
        extInfoMap.put("stagePlanComponentList", JSONObject.toJSONString(components));
        if (result.getRepayTime() != null) {
            extInfoMap.put("dockingIncomeDate", DateUtils.dateToString(result.getRepayTime(), "yyyy-MM-dd HH:mm:ss"));
        }
        if (Objects.equals(stageOrder.getFund(), XYXJ.name())) {
            extInfoMap.put("trialMode", "RECHARGE_TRIAL");
        }
        return extInfoMap;
    }


    public List<RepayApplySubmitReq.StagePlanItem> buildStagePlanItemList(StageOrder stageOrder, RepayResult result, List<StagePlan> stagePlans) {
        List<RepayApplySubmitReq.StagePlanItem> stagePlanItems = new ArrayList<>();
        for (RepayResult.RepayStagePlan plan : result.getRepayStagePlanList()) {
            stagePlanItems.add(RepayApplySubmitReq.StagePlanItem.builder()
                    .stageOrderNo(stageOrder.getStageOrderNo())
                    .orderNo(stageOrder.getStageOrderNo())
                    .amount(plan.getStageRepayAmount())
                    .stageNo(plan.getStageNo())
                    .stagePlanNo(getStagePlanNo(stageOrder.getStageOrderNo(), plan.getStageNo()))
                    .build());
        }

        /*//缩期部分处理
        if (checkIsSettle(result, stageOrder)) {
            int startStageNo = Collections.max(result.getPlanNos());
            List<StagePlan> stagePlanList = stagePlans.stream().filter(sp -> sp.getStageNo().intValue() > startStageNo).collect(toList());
            for (StagePlan plan : stagePlanList) {
                stagePlanItems.add(RepayApplySubmitReq.StagePlanItem.builder()
                        .stageOrderNo(stageOrder.getStageOrderNo())
                        .orderNo(stageOrder.getStageOrderNo())
                        .amount(0)
                        .stageNo(plan.getStageNo())
                        .stagePlanNo(plan.getStagePlanNo())
                        .build());
            }
        }*/
        return stagePlanItems;
    }

    private boolean checkIsSettle(RepayResult result, StageOrder stageOrder) {
        if (result.getRepayExts() == null) {
            return false;
        }
        int startStageNo = result.getPlanNos().get(0);

        if (Objects.equals(result.getRepayExts().get("loanSts"), "SETL") && stageOrder.getTotalStage().intValue() > startStageNo) {
            return true;
        }
        return false;
    }

    private String getStagePlanNo(String stageOrderNo, Integer stageNo) {
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (stagePlan != null) {
            return stagePlan.getStagePlanNo();
        }
        return null;
    }
}
