package cn.caijiajia.repayengine.service.repay.repaytrialformer.impl;

import cn.caijiajia.feecalculator.common.constant.IncomeTypeEnum;
import cn.caijiajia.feecalculator.common.v2.req.repay.BankStagePlan;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepayTrialOrderV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepaymentTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RepaymentTrialRespV2;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.client.feign.FeecalculatorClient;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayTrialContext;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.StageTrialBo;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.RepayTrialV2Tool;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.NumberUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**大地调用算费的封装类*/
@Slf4j
@Service
public class DadiAssetRepayTrialTemplate extends RepayTrialTemplate {

    @Autowired
    private FeecalculatorClient feecalculatorClient;
    @Autowired
    private RepayTrialV2Tool repayTrialV2Tool;

    @Override
    public RepayTrialResp doRepayTrial(RepayTrialContext repayTrialContext) {
        RepayTrialBo repayTrialBo = repayTrialContext.getBo();
        RepaymentTrialReqV2 reqV2 = buildRepaymentTrialReqV2(repayTrialBo);
        RepaymentTrialRespV2 respV2 = feecalculatorClient.repayTrialV2(reqV2);
        return buildRepayTrialResp(repayTrialBo, respV2);
    }

    private RepaymentTrialReqV2 buildRepaymentTrialReqV2(RepayTrialBo repayTrialBo) {
        List<RepayTrialOrderV2> orderV2List = buildRepayTrialOrdersV2(repayTrialBo);

        RepaymentTrialReqV2 repaymentTrialReq = new RepaymentTrialReqV2();
        repaymentTrialReq.setRepayTrialOrders(orderV2List);
        repaymentTrialReq.setRepayDate(DateUtil.toDate(LocalDateTime.now()));
        repaymentTrialReq.setCoupon(null);
        repaymentTrialReq.setRepayAmount(repayTrialBo.getRepayAmount());
        repaymentTrialReq.setOverPayAmount(0);
        repaymentTrialReq.setIsBill(Boolean.FALSE);
        repaymentTrialReq.setIncomeTypeEnum(IncomeTypeEnum.SYNC_WITH_BANK);
        repaymentTrialReq.setBizSerialNo(repayTrialBo.getBizSerial());
        repaymentTrialReq.setFlowScene(repayTrialBo.getSceneCode());
        repaymentTrialReq.setUid(repayTrialBo.getUid());


        return repaymentTrialReq;
    }

    /**
     * 大地保险只支持单订单还款
     *
     * @param repayTrialBo 其中只会有一个订单信息
     */
    private List<RepayTrialOrderV2> buildRepayTrialOrdersV2(RepayTrialBo repayTrialBo) {
        List<RepayTrialOrderV2> orderV2List = repayTrialV2Tool.buildRepayTrialOrders(repayTrialBo.getStageOrderWrapperList());
        orderV2List.get(0).setPreBankPlans(buildPreBankPlanList(repayTrialBo.getBgStagePlanRepayInfoList()));
        return orderV2List;
    }

    private List<BankStagePlan> buildPreBankPlanList(List<StagePlanRepayComponent> bgStagePlanRepayInfoList) {
        return bgStagePlanRepayInfoList.stream()
                .map(item -> BankStagePlan.builder()
                        .stagePlanNo(item.getStagePlanNo())
                        .stageNo(item.getStageNo())
                        .componentAmountMap(item.getRepayComponentInfoList().stream()
                                .collect(Collectors.toMap(RepayComponentInfo::getComponentsEnum, this::buildComponentAmount)))
                        .build()).collect(Collectors.toList());

    }

    private BankStagePlan.ComponentAmount buildComponentAmount(RepayComponentInfo repayComponentInfo) {
        BankStagePlan.ComponentAmount componentAmount = new BankStagePlan.ComponentAmount();
        componentAmount.setAmount(repayComponentInfo.getTotalAmount());
        componentAmount.setLeftAmount(repayComponentInfo.getLeftAmount());
        return componentAmount;
    }

    /**
     * 构建返回
     */
    RepayTrialResp buildRepayTrialResp(RepayTrialBo repayTrialBo, RepaymentTrialRespV2 respV2) {
        return RepayTrialResp.builder()
                .repayAmount(respV2.getRealTotalAmount())
                .uid(repayTrialBo.getUid())
                .bizSerial(repayTrialBo.getBizSerial())
                .orderRepayTrialList(getOrderRepayTrialList(repayTrialBo, respV2))
                .stagePlanRepayComponentList(calcStagePlanRepayComponent(respV2))
                .build();
    }

    private List<StagePlanRepayComponent> calcStagePlanRepayComponent(RepaymentTrialRespV2 respV2) {
        List<StagePlanRepayComponent> stagePlanRepayComponentList = Lists.newArrayList();
        respV2.getRepaySplitDetails().forEach(repaySplitDetail ->
                repaySplitDetail.getRepayTrialOrderResps().forEach(repayTrialOrder -> {
                    if (CollectionUtils.isEmpty(repayTrialOrder.getRepayTrialPlanRespList())) {
                        return;
                    }
                    repayTrialOrder.getRepayTrialPlanRespList().forEach(trialPlan -> {
                        if (MapUtils.isEmpty(trialPlan.getAdjustAmountInfoBo())) {
                            return;
                        }
                        stagePlanRepayComponentList.add(StagePlanRepayComponent.builder()
                                .stageOrderNo(repayTrialOrder.getStageOrderNo())
                                .stagePlanNo(trialPlan.getStagePlanNo())
                                .stageNo(trialPlan.getStageNo())
                                .repayComponentInfoList(trialPlan.getAdjustAmountInfoBo().entrySet().stream()
                                        .map(this::buildRepayComponentInfo)
                                        .collect(Collectors.toList()))
                                .build());
                    });
                }));
        clearStagePlanRepayComponentList(stagePlanRepayComponentList);
        return stagePlanRepayComponentList;
    }

    private void clearStagePlanRepayComponentList(List<StagePlanRepayComponent> stagePlanRepayComponentList) {
        Iterator<StagePlanRepayComponent> iteratorPlan = stagePlanRepayComponentList.iterator();
        while (iteratorPlan.hasNext()) {
            StagePlanRepayComponent stagePlanRepayComponent = iteratorPlan.next();
            stagePlanRepayComponent.getRepayComponentInfoList().removeIf(componentInfo ->
                    NumberUtils.intValue(componentInfo.getRepayAmount()) == 0 ||
                            componentInfo.getComponentsEnum() == ComponentsEnum.AMOUNT);
            if (CollectionUtils.isEmpty(stagePlanRepayComponent.getRepayComponentInfoList())) {
                iteratorPlan.remove();
            }
        }
    }

    private RepayComponentInfo buildRepayComponentInfo(Map.Entry<ComponentsEnum, AdjustAmountInfoBo> repayComponentEntry) {
        return RepayComponentInfo.builder()
                .componentsEnum(repayComponentEntry.getKey())
                .repayAmount(Optional.ofNullable(repayComponentEntry.getValue())
                        .map(AdjustAmountInfoBo::getRepayValue)
                        .orElse(0))
                .build();
    }

    private List<RepayTrialResp.OrderRepayTrial> getOrderRepayTrialList(RepayTrialBo repayTrialBo,
                                                                        RepaymentTrialRespV2 respV2) {
        Map<String, StageTrialBo> stageTrialBoMap = Maps.newHashMap();
        respV2.getRepaySplitDetails().forEach(repaySplitDetail ->
                repaySplitDetail.getRepayTrialOrderResps().forEach(repayTrialOrder -> {
                    StageTrialBo stageTrialBo =
                            StageTrialBo.builder()
                                    .earlySettle(repayTrialOrder.getIsEarlySettle())
                                    .planSettle(repayTrialOrder.getIsAllPlanPayOff())
                                    .build();
                    stageTrialBoMap.put(repayTrialOrder.getStageOrderNo(), stageTrialBo);
                }));

        List<RepayTrialResp.OrderRepayTrial> orderRepayTrialList = Lists.newArrayList();
        List<StageOrderWrapper> stageOrderWrapperList = repayTrialBo.getStageOrderWrapperList();
        stageOrderWrapperList.forEach(stageOrderWrapper -> {
            StageTrialBo stageTrialBo = stageTrialBoMap.get(stageOrderWrapper.getOrderNo());
            RepayTrialResp.OrderRepayTrial orderRepayTrial = RepayTrialResp.OrderRepayTrial.builder()
                    .totalStage(stageOrderWrapper.getTotalStage())
                    .stageOrderNo(stageOrderWrapper.getOrderNo())
                    .bankEarlySettleAmount(stageOrderWrapper.getBankEarlySettleTotalAmount())
                    .earlySettle(stageTrialBo.getEarlySettle())
                    .planSettle(stageTrialBo.getPlanSettle())
                    .build();
            orderRepayTrialList.add(orderRepayTrial);
        });
        return orderRepayTrialList;
    }
}
