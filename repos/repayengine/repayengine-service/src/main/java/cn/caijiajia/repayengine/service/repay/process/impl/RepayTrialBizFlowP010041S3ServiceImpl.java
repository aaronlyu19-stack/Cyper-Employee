package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustTrialResp;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayTrialContext;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.impl.DadiAssetRepayTrialTemplate;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.impl.FeecalculatorRepayTrialTemplate;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.impl.RepayTrialForGrayTemplate;
import cn.caijiajia.repayengine.service.repaytrial.IAdjustTrialService;
import cn.caijiajia.repayengine.service.repaytrial.util.RepayTrialResultBuilder;
import cn.caijiajia.repayengine.util.NumberUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.REUtils;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 目前专用于大地保险试算
 * 新还款试算 v2
 *
 * @author liMingLiang
 * @date 2020/7/28
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayTrialBizFlowP010041S3ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private FeecalculatorRepayTrialTemplate feecalculatorRepayTrialTemplate;

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Autowired
    private LoanClient loanClient;

    @Autowired
    private IAdjustTrialService adjustTrialService;

    @Autowired
    private DadiAssetRepayTrialTemplate dadiAssetRepayTrialTemplate;

    @Autowired
    private RepayTrialForGrayTemplate repayTrialForGrayTemplate;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_TRIAL_PROCESS_NODE_P010041S3;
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

    private ProcessResult realProcess(RepayTrialContext repayContext) {
        List<StageOrderWrapper> stageOrderWrapperList = repayContext.getBo().getStageOrderWrapperList();
        if (stageOrderWrapperList.size() != 1) {
            RE_LOG.warn(null, LogPayLoad.of("还款试算订单数量有误", stageOrderWrapperList.stream()
                    .map(StageOrderWrapper::getOrderNo)
                    .collect(Collectors.toList())));
        }
        StageOrderWrapper stageOrderWrapper = stageOrderWrapperList.get(0);
        List<StagePlanRepayComponent> dockingStagePlanRepayComponentList = buildStagePlanRepayComponentList(repayContext, stageOrderWrapper);
        repayContext.getBo().setBgStagePlanRepayInfoList(dockingStagePlanRepayComponentList);
        RepayTrialResp feeCalculatorTrialResp = dadiAssetRepayTrialTemplate.doRepayTrial(repayContext);
        RepayTrialResp repayTrialResp = repayTrialForGrayTemplate.doRepayTrial(repayContext);
        repayTrialResp.setStagePlanInfoByDockingList(dockingStagePlanRepayComponentList);
        assembleResp(feeCalculatorTrialResp, repayTrialResp);
        List<StageOrderWrapper> orderWrappers = loanClient.getOrderDetailNoActByConditions(repayContext.getBo().getUid(),
                null, Lists.newArrayList(stageOrderWrapper.getOrderNo()), null);
        StageOrderWrapper orderWrapper = orderWrappers.get(0);

        List<StagePlanRepayComponent> stagePlanRepayComponentList = orderWrapper.getPlanInfoList().stream()
                .map(item -> RepayTrialResultBuilder.buildStagePlanRepayComponent(orderWrapper, item))
                .collect(Collectors.toList());
        doLoanAdjust(repayTrialResp, orderWrapper.getOrderNo(), stagePlanRepayComponentList);
        refreshForPlanReturn(repayTrialResp, repayTrialResp.getStagePlanRepayComponentList());
        repayContext.setResp(repayTrialResp);
        return createSuccessProcessResult();
    }

    private void assembleResp(RepayTrialResp source, RepayTrialResp target) {
        target.setRepayAmount(source.getRepayAmount());
        target.setStagePlanRepayComponentList(source.getStagePlanRepayComponentList());

        RepayTrialResp.OrderRepayTrial orderSource = source.getOrderRepayTrialList().get(0);
        RepayTrialResp.OrderRepayTrial orderTarget = target.getOrderRepayTrialList().get(0);
        orderTarget.setEarlySettle(orderSource.getEarlySettle());
        orderTarget.setPlanSettle(orderSource.getPlanSettle());
    }

    /**
     * 向loan同步还款计划
     */
    private void doLoanAdjust(RepayTrialResp repayTrialResp, String orderNo, List<StagePlanRepayComponent> stagePlanRepayComponentList) {
        try {
            AdjustTrialResp adjustTrialResp = adjustTrialService.adjustTrial(orderNo, stagePlanRepayComponentList, repayTrialResp.getStagePlanInfoByDockingList());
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
     */
    private void refreshForPlanReturn(RepayTrialResp repayTrialResp, List<StagePlanRepayComponent> stagePlanRepayComponent) {
        List<RepayTrialResp.StageRepayTrial> planRepayTrialList = repayTrialResp.getPlanRepayTrialList();
        if (CollectionUtils.isEmpty(stagePlanRepayComponent)) {
            return;
        }
        Map<Integer, List<StagePlanRepayComponent>> stagePlanRepayComponentByStageNoMap = stagePlanRepayComponent.stream().collect(Collectors.groupingBy(StagePlanRepayComponent::getStageNo));
        List<Map.Entry<Integer, List<StagePlanRepayComponent>>> stagePlanRepayComponentByStageNoList = stagePlanRepayComponentByStageNoMap.entrySet().stream().sorted(Comparator.comparingInt(Map.Entry::getKey)).collect(Collectors.toList());
        for (Map.Entry<Integer, List<StagePlanRepayComponent>> stagePlanRepayComponentByStageNo : stagePlanRepayComponentByStageNoList) {
            refreshForPlanReturnByStageNo(planRepayTrialList, stagePlanRepayComponentByStageNo, repayTrialResp.getOrderRepayTrialList().get(0).getEarlySettle());
        }
    }

    private void refreshForPlanReturnByStageNo(List<RepayTrialResp.StageRepayTrial> planRepayTrialList, Map.Entry<Integer, List<StagePlanRepayComponent>> stagePlanRepayComponent, Boolean earlySettle) {
        int currentStageNo = stagePlanRepayComponent.getKey();

        // 非提前结清根据试算金额刷新还款计划
        if (BooleanUtils.isNotTrue(earlySettle)) {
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

    private int intValue(Integer value) {
        return NumberUtils.intValue(value);
    }
}
