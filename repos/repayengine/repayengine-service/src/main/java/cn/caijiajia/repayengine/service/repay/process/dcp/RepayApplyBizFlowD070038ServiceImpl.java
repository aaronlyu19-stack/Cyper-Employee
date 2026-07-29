package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.dcp.service.DcpLoanCoreService;
import cn.caijiajia.repayengine.service.loan.impl.LoanCoreQueryServiceImpl;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 入账后处理准备
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowD070038ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private LoanCoreQueryServiceImpl loanCoreQueryService;

    @Autowired
    private IRepayApplyService repayApplyService;

    @Autowired
    private DcpLoanCoreService dcpLoanCoreService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_D070038;
    }

    @Override
    public void destroy() {
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "入账后处理准备「D070038」异常");
            throw e;
        }
        return createSuccessProcessResult();
    }

    private void dealProcess(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        RepayApply repayApply = repayApplyService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo(), false);
        if (!repayApply.getRepayStatus().isFinished()) {
            throw REExceptionUtils.newClientException(ErrorCode.STAGE_CAN_NOT_BE_UNLOCKED_DUE_TO_UNFINISHED_REPAY_STATUS, repayApplyBo.getRepayApplyNo());
        }
        if (repayApply.getRepaySuccessAmount() + repayApply.getRepayFailureAmount() != repayApply.getRepayAmount()) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_BILL_AMOUNT_ERROR);
        }

        List<RepayTrialPlanListComponent> repayTrialPlanListComponentList = repayApplyBo.getRepaymentBillHandleForDcpList().stream()
                .map(RepaymentBillHandleForDcp::fetchUnmergeRepayTrialPlanListComponentList)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        List<StageOrderWrapper> stageOrderWrapperList = dcpLoanCoreService.fetchStageOrderWrapperList(repayApplyBo.getUid(), repayTrialPlanListComponentList, null);

        Map<String, StageOrderWrapper> stageOrderWrapperMapByStageOrderNo = stageOrderWrapperList.stream().collect(Collectors.toMap(StageOrderWrapper::getStageOrderNo, Function.identity()));
        Map<String, StageOrderWrapper.StagePlan> stagePlanMapByStagePlanNo = stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, Function.identity()));
        List<StagePlanItem> stagePlanItemList = repayTrialPlanListComponentList.stream()
                .map(RepayTrialPlanListComponent::getStagePlanRepayComponentList)
                .flatMap(Collection::stream)
                .map(stagePlanRepayComponent -> buildStagePlanItem(stageOrderWrapperMapByStageOrderNo.get(stagePlanRepayComponent.getStageOrderNo()), stagePlanMapByStagePlanNo.get(stagePlanRepayComponent.getStagePlanNo()))
                ).collect(Collectors.toList());

        // 重新生成StagePlanItem兼容后续业务逻辑，重新获取最新的StageOrderWrapper
        repayApplyBo.setStagePlanItemList(stagePlanItemList);
        repayContext.setStageOrderWrapperList(stageOrderWrapperList);
    }

    private StagePlanItem buildStagePlanItem(StageOrderWrapper stageOrderWrapper, StageOrderWrapper.StagePlan stagePlanItem) {
        return StagePlanItem.builder()
                .stageOrderNo(stageOrderWrapper.getStageOrderNo())
                .stagePlanNo(stagePlanItem.getStagePlanNo())
                .stageNo(stagePlanItem.getStageNo().shortValue())
                .assetBank(stageOrderWrapper.getBank())
                .assetId(stageOrderWrapper.getAssetId())
                .billStatus(stageOrderWrapper.getBillStatus())
                .orderStatus(stageOrderWrapper.getOrderStatus())
                .lendStatus(stagePlanItem.getLendStatus())
                .exceedStatus(stagePlanItem.getExceedStatus())
                .businessType(stageOrderWrapper.getBusinessType())
                .product(stageOrderWrapper.getProduct())
                .channel(stageOrderWrapper.getChannel())
                .firstInterestDate(stageOrderWrapper.getFirstInterestDate())
                .repaymentDate(stagePlanItem.getRepaymentDate())
                .build();
    }
}
