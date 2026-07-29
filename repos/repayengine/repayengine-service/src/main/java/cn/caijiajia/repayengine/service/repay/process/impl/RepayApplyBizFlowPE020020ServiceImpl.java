package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderContext;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.client.FacadeBankGateWayClient;
import cn.caijiajia.repayengine.util.RELog;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description: 还享花资方数据初始化
 * @author: wuqingwu
 * @create: 2021/08/16 11:24
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPE020020ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);
    @Autowired
    private FacadeBankGateWayClient facadeBankGateWayClient;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE020020;
    }

    @Override
    public void destroy() {
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        Map<String, StageOrderContext> stageOrderContextMap = repayContext.getStageOrderContextMap();
        try {
            refreshStageOrderContextFromBg(repayContext.getBo(), stageOrderContextMap);
        } catch (Exception e) {
            repayContext.setMessage(e.getMessage());
            RE_LOG.warn(e, "集成资金账到业务上下文「PE020020」异常");
            return createErrorProcessResult(repayContext.getMessage());
        }
        return createSuccessProcessResult();
    }

    /**
     * StageOrderContext 中集成资金账相关数据
     */
    private void refreshStageOrderContextFromBg(RepayApplyBo repayApplyBo, Map<String, StageOrderContext> stageOrderContextMap) {
        Map<String, StageOrderContext.StagePlanContext> stagePlanContextMap = stageOrderContextMap.values().stream()
                .map(StageOrderContext::fetchStagePlanContextList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(StageOrderContext.StagePlanContext::getStagePlanNo, Function.identity()));
        repayApplyBo.getRepaymentBillHandleForDcpList().stream()
                .map(RepaymentBillHandleForDcp::fetchUnmergeRepayTrialPlanListComponentList)
                .flatMap(Collection::stream)
                .forEach(repayTrialPlanListComponent -> {
                    List<String> stageOrderNoList = repayTrialPlanListComponent.getStagePlanRepayComponentList().stream().map(StagePlanRepayComponent::getStageOrderNo).distinct().collect(Collectors.toList());
                    List<String> stagePlanNoList = repayTrialPlanListComponent.getStagePlanRepayComponentList().stream().map(StagePlanRepayComponent::getStagePlanNo).distinct().collect(Collectors.toList());
                    List<BankStageOrderBo> bankStageOrderBoList = facadeBankGateWayClient.getBankStageOrderBoList(repayApplyBo.getUid(),
                            repayTrialPlanListComponent.getAssetBank(), repayTrialPlanListComponent.getAssetId(), stageOrderNoList, stagePlanNoList);
                    Map<String, BankStagePlanBo> bankStagePlanBoMap = bankStageOrderBoList.stream()
                            .map(BankStageOrderBo::getStagePlans)
                            .flatMap(Collection::stream)
                            .collect(Collectors.toMap(BankStagePlanBo::getStagePlanNo, Function.identity()));
                    stagePlanNoList.forEach(stagePlanNo -> {
                        StageOrderContext.StagePlanContext stagePlanContext = stagePlanContextMap.get(stagePlanNo);
                        BankStagePlanBo bankStagePlanBo = bankStagePlanBoMap.get(stagePlanNo);
                        if (bankStagePlanBo == null) {
                            return;
                        }
                        stagePlanContext.setClaimed(StringUtils.equals("1", bankStagePlanBo.getFundPreStatus()));
                        stagePlanContext.setFundPayOff(StagePlanStatusEnum.PAY_OFF.name().equals(bankStagePlanBo.getFundStatus()));
                    });
                });
    }
}
