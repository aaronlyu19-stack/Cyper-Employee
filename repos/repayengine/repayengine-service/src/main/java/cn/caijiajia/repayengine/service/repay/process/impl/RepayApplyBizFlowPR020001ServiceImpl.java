package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.loan.impl.LoanCoreQueryServiceImpl;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.repositoryproxy.RepayRepositoryProxy;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description: 保存请求
 * @author: wuqingwu
 * @create: 2022/06/02 10:35
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR020001)
public class RepayApplyBizFlowPR020001ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    @Autowired
    private LoanCoreQueryServiceImpl loanCoreQueryService;
    @Autowired
    private RepayRepositoryProxy repayRepositoryProxy;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;

    private static final RELog RE_LOG = RELog.of(log);
    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR020001;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
            //添加还款视图埋点
            repayFlowTraceProxy.repayApplyRecord(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());
        } catch (Exception e) {
            repayContext.setMessage(e.getMessage());
            RE_LOG.warn(e,"保存还款申请单「PR010002」发生异常");
            throw e;
        }
        return createSuccessProcessResult();
    }

    /**
     * 初始化业务上下文信息
     */
    private void dealProcess(RepayApplyContext repayContext) {
        List<String> stageOrderNoList = calcOrderList(repayContext.getReq().getStageRepayApplyList());
        List<StageOrderWrapper> stageOrderWrapperList = loanCoreQueryService.listStageOrderWrapper(repayContext.getUid(), stageOrderNoList,
                null, ContractQueryRangeEnum.BNP.getRange(), null, null, null);
        checkStageOrderWrapper(Sets.newHashSet(stageOrderNoList), stageOrderWrapperList);
        refreshStageNo(repayContext.getReq().getStageRepayApplyList(), calcStagePlanList(stageOrderWrapperList));
        repayContext.setBo(RepayApplyBo.builder()
                .repayApplyDate(LocalDateTime.now())
                .build());

        repayContext.getBo().buildBoFromReq(repayContext.getReq());
        repayContext.getBo().setRepayApplyNo(repayContext.getBizSerial());
        repayContext.setStageOrderWrapperList(stageOrderWrapperList);
        repayRepositoryProxy.saveRepayApply(repayContext,Boolean.FALSE);
    }

    private void checkStageOrderWrapper(Set<String> stageOrderNoSet, List<StageOrderWrapper> stageOrderWrapperList) {
        if (CollectionUtils.isEmpty(stageOrderWrapperList) || stageOrderNoSet.size() != stageOrderWrapperList.size()) {
            throw REExceptionUtils.newClientException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY);
        }
        for (StageOrderWrapper stageOrderWrapper : stageOrderWrapperList) {
            stageOrderNoSet.remove(stageOrderWrapper.getStageOrderNo());
        }
        if (CollectionUtils.isNotEmpty(stageOrderNoSet)) {
            throw REExceptionUtils.newClientException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY);
        }
    }

    /**
     * 上游不一定传入分期的StageNo，所以需要重新写入StageNo
     */
    private void refreshStageNo(List<RepayApplyReq.StageRepayApply> targetList, List<StageOrderWrapper.StagePlan> sourceList) {
        Map<String, StageOrderWrapper.StagePlan> stagePlanMap = sourceList.stream().collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, Function.identity()));
        for (RepayApplyReq.StageRepayApply stagePlanReq : targetList) {
            StageOrderWrapper.StagePlan stagePlan = stagePlanMap.get(stagePlanReq.getStagePlanNo());
            stagePlanReq.setStageNo(stagePlan.getStageNo());
        }
    }

    private List<StageOrderWrapper.StagePlan> calcStagePlanList(List<StageOrderWrapper> stageOrderWrapperList) {
        return stageOrderWrapperList.stream().map(StageOrderWrapper::getStagePlanList).flatMap(Collection::stream).collect(Collectors.toList());
    }

    private List<String> calcOrderList(List<RepayApplyReq.StageRepayApply> stageRepayApplyList) {
        return stageRepayApplyList.stream().map(RepayApplyReq.StageRepayApply::getStageOrderNo).distinct().collect(Collectors.toList());
    }
}
