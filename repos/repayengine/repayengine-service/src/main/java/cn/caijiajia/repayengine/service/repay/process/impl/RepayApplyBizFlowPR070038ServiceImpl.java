package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.loan.impl.LoanCoreQueryServiceImpl;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description: 入账后更新订单
 * @author: wuqingwu
 * @create: 2022/06/06 11:09
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR070038)
public class RepayApplyBizFlowPR070038ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    private static final RELog RE_LOG = RELog.of(log);
    @Autowired
    private LoanCoreQueryServiceImpl loanCoreQueryService;

    @Autowired
    private IRepayApplyService repayApplyService;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR070038;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "入账后处理准备异常「PR070038」");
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
        List<String> stageOrderNoList = repayContext.getStageOrderWrapperList().stream().map(StageOrderWrapper::getStageOrderNo).distinct().collect(Collectors.toList());
        List<StageOrderWrapper> stageOrderWrapperList = loanCoreQueryService.listStageOrderWrapper(repayContext.getUid(), stageOrderNoList,
                null, ContractQueryRangeEnum.BNP.getRange(), null, null, null);
        Map<String, StageOrderWrapper> stageOrderWrapperMapByStageOrderNo = stageOrderWrapperList.stream().collect(Collectors.toMap(StageOrderWrapper::getStageOrderNo, Function.identity()));
        Map<String, StageOrderWrapper.StagePlan> stagePlanMapByStagePlanNo = stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, Function.identity()));
        List<StagePlanItem> oldStagePlanItemList = repayApplyBo.getRepaymentBillList().stream().map(BaseRepaymentBill::getStageOrderItemList)
                .flatMap(Collection::stream).map(StageOrderItem::getStagePlanItemList)
                .flatMap(Collection::stream).collect(Collectors.toList());

        List<StagePlanItem> stagePlanItemList = oldStagePlanItemList.stream().map(stageRepayApply ->
                buildStagePlanItem(stageOrderWrapperMapByStageOrderNo.get(stageRepayApply.getStageOrderNo()), stagePlanMapByStagePlanNo.get(stageRepayApply.getStagePlanNo()))
        ).collect(Collectors.toList());

        // 无用数据清理，重新生成StagePlanItem兼容后续业务逻辑，重新获取最新的StageOrderWrapper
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
