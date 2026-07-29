package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustTrialResp;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayTrialContext;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.impl.RepayTrialForGrayTemplate;
import cn.caijiajia.repayengine.service.repaytrial.IAdjustTrialService;
import cn.caijiajia.repayengine.service.repaytrial.service.RepayFeeCalculatorTrialService;
import cn.caijiajia.repayengine.service.repaytrial.util.RepayTrialResultBuilder;
import cn.caijiajia.repayengine.util.NumberUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.REUtils;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Enums;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 目前专用于大地保险试算
 *
 * @author liMingLiang
 * @date 2020/4/1
 * @see RepayTrialBizFlowP010041S3ServiceImpl
 * @deprecated 此节点即将废弃，请参考新节点
 */
@Slf4j
@Builder
@Getter
@Setter
@Deprecated
public class RepayTrialBizFlowP010041S2ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Autowired
    private LoanClient loanClient;

    @Autowired
    private IAdjustTrialService adjustTrialService;

    @Autowired
    private RepayFeeCalculatorTrialService repayFeeCalculatorTrialService;

    @Autowired
    private RepayTrialForGrayTemplate repayTrialForGrayTemplate;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_TRIAL_PROCESS_NODE_P010041S2;
    }

    @Override
    public void destroy() {
    }

    @Override
    public ProcessResult process(RepayTrialContext repayContext) {
        try {
            return realProcess(repayContext);
        } catch (RuntimeException e) {
            RE_LOG.warn(e, "大地保险试算发生异常");
            return createErrorProcessResult(REUtils.getErrorMsg(e.getMessage()));
        }
    }

    /**
     * 大地保险提前结清不可部分还款，逾期后支持部分还款，符合业务要求。
     * 对于feecalculator来说：
     * 1. 逾期前全部期次试算会返回提前结清
     * 2. 逾期前单期返回非提前结清
     * 3. 提前时，最后一期返回提前结清
     * 4. 当前，最后一期返回非提前结清
     * 5. 逾期后，返回非提前结清
     */
    private ProcessResult realProcess(RepayTrialContext repayContext) {
        // feecalculator 的试算结果，只为获取提前结清标识，其他返回数据均不可信
        repayFeeCalculatorTrialService.getStageOrderWrapperIsEarlySettle(repayContext.getBo());
        List<StageOrderWrapper> stageOrderWrapperList = repayContext.getBo().getStageOrderWrapperList();
        if (stageOrderWrapperList.size() != 1) {
            RE_LOG.warn(null, LogPayLoad.of("还款试算订单数量有误", stageOrderWrapperList.stream()
                    .map(StageOrderWrapper::getOrderNo)
                    .collect(Collectors.toList())));
        }

        StageOrderWrapper stageOrderWrapper = stageOrderWrapperList.get(0);

        // 资方还款试算
        CommonRepayTrialReq req = CommonRepayTrialReq.builder()
                .bank(stageOrderWrapper.getBank().name())
                .orderNo(stageOrderWrapper.getOrderNo())
                .stageNoList(stageOrderWrapper.getStagePlanList().stream().map(StageOrderWrapper.StagePlan::getStageNo).collect(Collectors.toList()))
                .trialAmount(repayContext.getBo().getRepayAmount())
                .build();
        CommonRepayTrialResp resp = bankGateWayClient.commonTrial(req);

        List<StagePlanRepayComponent> stagePlanRepayComponent = null;
        if (CollectionUtils.isNotEmpty(resp.getBalanceItemList())) {
            stagePlanRepayComponent = resp.getBalanceItemList().stream()
                    .map(balanceItem -> {
                        List<RepayComponentInfo> repayComponentInfoList = balanceItem.getBalanceItems().stream()
                                .map(this::buildRepayComponentInfo)
                                .filter(item -> ComponentsEnum.AMOUNT != item.getComponentsEnum())
                                .collect(Collectors.toList());
                        return StagePlanRepayComponent.builder()
                                .stageNo(balanceItem.getStage())
                                .repayComponentInfoList(repayComponentInfoList)
                                .build();
                    }).collect(Collectors.toList());
        }

        List<StagePlanRepayComponent> dockingStagePlanRepayComponentList = buildStagePlanRepayComponentList(repayContext, stageOrderWrapper);
        refreshStageOrderWrapper(dockingStagePlanRepayComponentList, stageOrderWrapper);
        RepayTrialResp repayTrialResp = repayTrialForGrayTemplate.doRepayTrial(repayContext);
        repayTrialResp.setRepayAmount(resp.getRepayAmount());
        repayTrialResp.setStagePlanInfoByDockingList(dockingStagePlanRepayComponentList);
        repayTrialResp.setStagePlanRepayComponentList(stagePlanRepayComponent);

        List<StageOrderWrapper> orderWrappers = loanClient.getOrderDetailNoActByConditions(repayContext.getBo().getUid(),
                null, Lists.newArrayList(stageOrderWrapper.getOrderNo()), null);
        StageOrderWrapper orderWrapper = orderWrappers.get(0);

        List<StagePlanRepayComponent> stagePlanRepayComponentList = orderWrapper.getPlanInfoList().stream()
                .map(item -> RepayTrialResultBuilder.buildStagePlanRepayComponent(orderWrapper, item))
                .collect(Collectors.toList());
        doLoanAdjust(repayTrialResp, orderWrapper, stagePlanRepayComponentList);
        refreshForPlanReturn(repayTrialResp, stagePlanRepayComponent, stageOrderWrapper);
        repayContext.setResp(repayTrialResp);
        return createSuccessProcessResult();
    }

    /**
     * 向loan同步还款计划
     */
    private void doLoanAdjust(RepayTrialResp repayTrialResp, StageOrderWrapper orderWrapper, List<StagePlanRepayComponent> stagePlanRepayComponentList) {
        try {
            AdjustTrialResp adjustTrialResp = adjustTrialService.adjustTrial(orderWrapper.getOrderNo(), stagePlanRepayComponentList, repayTrialResp.getStagePlanInfoByDockingList());
            adjustTrialService.loanAdjust(adjustTrialResp);
        } catch (Exception e) {
            RE_LOG.warn(e, "还款试算后，向loan同步还款计划出现异常，不阻塞流程");
        }
    }

    /**
     * 更新返回上游的还款计划
     *
     * @param repayTrialResp          还款试算结果响应
     * @param stagePlanRepayComponent 本次试算还款成分
     * @param stageOrderWrapper       已刷新的分期计划
     */
    private void refreshForPlanReturn(RepayTrialResp repayTrialResp, List<StagePlanRepayComponent> stagePlanRepayComponent, StageOrderWrapper stageOrderWrapper) {
        List<RepayTrialResp.StageRepayTrial> planRepayTrialList = repayTrialResp.getPlanRepayTrialList();
        if (CollectionUtils.isEmpty(stagePlanRepayComponent)) {
            return;
        }
        int planLeftAmountTotal = 0;
        Map<Integer, List<StagePlanRepayComponent>> stagePlanRepayComponentByStageNoMap = stagePlanRepayComponent.stream().collect(Collectors.groupingBy(StagePlanRepayComponent::getStageNo));
        List<Map.Entry<Integer, List<StagePlanRepayComponent>>> stagePlanRepayComponentByStageNoList = stagePlanRepayComponentByStageNoMap.entrySet().stream().sorted(Comparator.comparingInt(Map.Entry::getKey)).collect(Collectors.toList());
        for (Map.Entry<Integer, List<StagePlanRepayComponent>> stagePlanRepayComponentByStageNo : stagePlanRepayComponentByStageNoList) {
            refreshForPlanReturnByStageNo(planRepayTrialList, stagePlanRepayComponentByStageNo, stageOrderWrapper);
            planLeftAmountTotal += fetchPlanLeftAmountForCurrentStage(stageOrderWrapper, stagePlanRepayComponentByStageNo.getKey());
        }

        if (repayTrialResp.getRepayAmount() == planLeftAmountTotal) {
            repayTrialResp.getOrderRepayTrialList().get(0).setPlanSettle(true);
        }
    }

    private int fetchPlanLeftAmountForCurrentStage(StageOrderWrapper stageOrderWrapper, int currentStageNo) {
        return stageOrderWrapper.getStagePlanList().stream()
                .filter(item -> item.getStageNo() == currentStageNo)
                .findAny()
                .map(StageOrderWrapper.StagePlan::getLeftAmount)
                .orElse(0);
    }

    private void refreshForPlanReturnByStageNo(List<RepayTrialResp.StageRepayTrial> planRepayTrialList, Map.Entry<Integer, List<StagePlanRepayComponent>> stagePlanRepayComponent, StageOrderWrapper stageOrderWrapper) {
        int currentStageNo = stagePlanRepayComponent.getKey();

        // 非提前结清根据试算金额刷新还款计划
        if (BooleanUtils.isNotTrue(stageOrderWrapper.getIsEarlySettle())) {
            for (RepayTrialResp.StageRepayTrial stageRepayTrial : planRepayTrialList) {
                if (stageRepayTrial.getStageNo() == currentStageNo) {
                    refreshForCurrentStage(stageRepayTrial, stagePlanRepayComponent.getValue());
                }
            }
            return;
        }

        // 提前结清，将被缩期的那一期刷为当前还款成分，其他未还分期均刷为0
        for (RepayTrialResp.StageRepayTrial stageRepayTrial : planRepayTrialList) {
            if (stageRepayTrial.getStageNo() > currentStageNo) {
                refreshForZero(stageRepayTrial);
            }
            if (stageRepayTrial.getStageNo() == currentStageNo) {
                refreshForCurrentStage(stageRepayTrial, stagePlanRepayComponent.getValue());
            }
        }
    }

    /**
     * 根据资方试算结果更新分期计划
     *
     * @param planInfo                被更新的分期
     * @param stagePlanRepayComponent 资方试算结果
     */
    private void refreshForCurrentStage(RepayTrialResp.StageRepayTrial planInfo, List<StagePlanRepayComponent> stagePlanRepayComponent) {
        Map<ComponentsEnum, RepayComponentInfo> componentMap = stagePlanRepayComponent.stream()
                .map(StagePlanRepayComponent::getRepayComponentInfoList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(RepayComponentInfo::getComponentsEnum, Function.identity()));
        componentMap.remove(ComponentsEnum.AMOUNT);

        planInfo.setOriginPrincipal(calcPlanComponent(ComponentsEnum.PRINCIPAL, RepayComponentInfo::getRepayAmount, componentMap));
        planInfo.setOriginFee(calcPlanComponent(ComponentsEnum.FEE, RepayComponentInfo::getRepayAmount, componentMap));
        planInfo.setOriginWarrantyFee(calcPlanComponent(ComponentsEnum.WARRANTY_FEE, RepayComponentInfo::getRepayAmount, componentMap));
        planInfo.setOriginLateFee(calcPlanComponent(ComponentsEnum.LATE_FEE, RepayComponentInfo::getRepayAmount, componentMap));
        planInfo.setOriginInterest(calcPlanComponent(ComponentsEnum.INTEREST, RepayComponentInfo::getRepayAmount, componentMap));
        planInfo.setOriginEarlySettleFee(calcPlanComponent(ComponentsEnum.EARLY_SETTLE_FEE, RepayComponentInfo::getRepayAmount, componentMap));

        planInfo.setPrincipal(calcPlanComponent(ComponentsEnum.PRINCIPAL, RepayComponentInfo::getRepayAmount, componentMap));
        planInfo.setFee(calcPlanComponent(ComponentsEnum.FEE, RepayComponentInfo::getRepayAmount, componentMap));
        planInfo.setWarrantyFee(calcPlanComponent(ComponentsEnum.WARRANTY_FEE, RepayComponentInfo::getRepayAmount, componentMap));
        planInfo.setLateFee(calcPlanComponent(ComponentsEnum.LATE_FEE, RepayComponentInfo::getRepayAmount, componentMap));
        planInfo.setInterest(calcPlanComponent(ComponentsEnum.INTEREST, RepayComponentInfo::getRepayAmount, componentMap));
        planInfo.setEarlySettleFee(calcPlanComponent(ComponentsEnum.EARLY_SETTLE_FEE, RepayComponentInfo::getRepayAmount, componentMap));

        planInfo.setTotalAmount(componentMap.values().stream()
                .mapToInt(RepayComponentInfo::getRepayAmount)
                .sum());
        planInfo.setPlanRepayAmount(componentMap.values().stream()
                .mapToInt(RepayComponentInfo::getRepayAmount)
                .sum());
    }

    private void refreshForZero(RepayTrialResp.StageRepayTrial planInfo) {

        planInfo.setOriginPrincipal(0);
        planInfo.setOriginFee(0);
        planInfo.setOriginWarrantyFee(0);
        planInfo.setOriginLateFee(0);
        planInfo.setOriginInterest(0);
        planInfo.setOriginEarlySettleFee(0);

        planInfo.setPrincipal(0);
        planInfo.setFee(0);
        planInfo.setWarrantyFee(0);
        planInfo.setLateFee(0);
        planInfo.setInterest(0);
        planInfo.setEarlySettleFee(0);

        planInfo.setTotalAmount(0);
        planInfo.setPlanRepayAmount(0);
    }

    /**
     * 根据资方还款计划更新上下文还款计划的还款成分
     */
    private void refreshStageOrderWrapper(List<StagePlanRepayComponent> source, StageOrderWrapper target) {
        Map<Integer, StagePlanRepayComponent> componentMapByStageNo = source.stream().collect(Collectors.toMap(StagePlanRepayComponent::getStageNo, Function.identity()));
        Iterator<OrdersInfo.PlanInfo> iterator = target.getPlanInfoList().iterator();
        while (iterator.hasNext()) {
            OrdersInfo.PlanInfo planInfo = iterator.next();

            StagePlanRepayComponent stagePlanRepayComponent = componentMapByStageNo.get(planInfo.getStageNo());
            if (stagePlanRepayComponent == null) {
                iterator.remove();
                continue;
            }
            Map<ComponentsEnum, RepayComponentInfo> componentMap = stagePlanRepayComponent.getRepayComponentInfoList().stream()
                    .collect(Collectors.toMap(RepayComponentInfo::getComponentsEnum, Function.identity()));
            componentMap.remove(ComponentsEnum.AMOUNT);

            planInfo.setPrincipal(calcPlanComponent(ComponentsEnum.PRINCIPAL, RepayComponentInfo::getTotalAmount, componentMap));
            planInfo.setFee(calcPlanComponent(ComponentsEnum.FEE, RepayComponentInfo::getTotalAmount, componentMap));
            planInfo.setWarrantyFee(calcPlanComponent(ComponentsEnum.WARRANTY_FEE, RepayComponentInfo::getTotalAmount, componentMap));
            planInfo.setLateFee(calcPlanComponent(ComponentsEnum.LATE_FEE, RepayComponentInfo::getTotalAmount, componentMap));
            planInfo.setInterest(calcPlanComponent(ComponentsEnum.INTEREST, RepayComponentInfo::getTotalAmount, componentMap));
            planInfo.setPrepaymentFee(calcPlanComponent(ComponentsEnum.EARLY_SETTLE_FEE, RepayComponentInfo::getTotalAmount, componentMap));
            planInfo.setCompoundInterest(calcPlanComponent(ComponentsEnum.COMPOUND_INTEREST, RepayComponentInfo::getTotalAmount, componentMap));

            planInfo.setLeftPrincipal(calcPlanComponent(ComponentsEnum.PRINCIPAL, RepayComponentInfo::getLeftAmount, componentMap));
            planInfo.setLeftFee(calcPlanComponent(ComponentsEnum.FEE, RepayComponentInfo::getLeftAmount, componentMap));
            planInfo.setLeftWarrantyFee(calcPlanComponent(ComponentsEnum.WARRANTY_FEE, RepayComponentInfo::getLeftAmount, componentMap));
            planInfo.setLeftLateFee(calcPlanComponent(ComponentsEnum.LATE_FEE, RepayComponentInfo::getLeftAmount, componentMap));
            planInfo.setLeftInterest(calcPlanComponent(ComponentsEnum.INTEREST, RepayComponentInfo::getLeftAmount, componentMap));
            planInfo.setLeftPrepaymentFee(calcPlanComponent(ComponentsEnum.EARLY_SETTLE_FEE, RepayComponentInfo::getLeftAmount, componentMap));
            planInfo.setLeftCompoundInterest(calcPlanComponent(ComponentsEnum.COMPOUND_INTEREST, RepayComponentInfo::getLeftAmount, componentMap));

            planInfo.setAmount(componentMap.values().stream()
                    .filter(item -> item.getComponentsEnum() != ComponentsEnum.AMOUNT)
                    .mapToInt(RepayComponentInfo::getTotalAmount)
                    .sum());
            planInfo.setLeftAmount(componentMap.values().stream()
                    .filter(item -> item.getComponentsEnum() != ComponentsEnum.AMOUNT)
                    .mapToInt(RepayComponentInfo::getLeftAmount)
                    .sum());
        }
    }

    private int calcPlanComponent(ComponentsEnum componentsEnum, Function<RepayComponentInfo, Integer> function, Map<ComponentsEnum, RepayComponentInfo> componentMap) {
        RepayComponentInfo componentInfo = componentMap.get(componentsEnum);
        if (componentInfo == null) {
            return 0;
        }
        return intValue(function.apply(componentInfo));
    }

    /**
     * 获取最新资方还款计划
     */
    private List<StagePlanRepayComponent> buildStagePlanRepayComponentList(RepayTrialContext repayContext, StageOrderWrapper stageOrderWrapper) {
        GetStageOrderReq getStageOrderReq = GetStageOrderReq.builder()
                .orderNo(stageOrderWrapper.getOrderNo())
                .bank(stageOrderWrapper.getBank().name())
                .uid(repayContext.getUid())
                .build();
        BankStageOrderBo bankStageOrderBo = bankGateWayClient.getStageOrder(getStageOrderReq);
        return bankStageOrderBo.getStagePlans().stream().map(RepayTrialResultBuilder::buildStagePlanRepayComponent).collect(Collectors.toList());
    }

    private RepayComponentInfo buildRepayComponentInfo(CommonRepayTrialResp.BalanceItem balanceItem) {
        return RepayComponentInfo.builder()
                .componentsEnum(Enums.getIfPresent(ComponentsEnum.class, balanceItem.getType())
                        .toJavaUtil()
                        .orElseThrow(() -> REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.ENUM_CAST_EXCEPTION, JSON.toJSONString(balanceItem))))
                .repayAmount(NumberUtils.intValue(balanceItem.getAmount()))
                .build();

    }

    private int intValue(Integer value) {
        return NumberUtils.intValue(value);
    }
}
