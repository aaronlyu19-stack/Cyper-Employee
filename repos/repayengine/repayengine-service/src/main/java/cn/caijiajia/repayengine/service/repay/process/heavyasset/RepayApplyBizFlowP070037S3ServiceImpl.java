package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.assetbank.focusloancore.FocusLoanCoreIncomeNotifyService;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.loan.impl.LoanCoreQueryServiceImpl;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 入账后入账结果通知资方「小贷+担保」
 */
@SuppressWarnings("DuplicatedCode")
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070037S3ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private FocusLoanCoreIncomeNotifyService focusLoanCoreIncomeNotifyService;

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private LoanCoreQueryServiceImpl loanCoreQueryService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070037S3;
    }

    @Override
    public void destroy() {
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        BaseRepaymentBill repaymentBill = RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillList());
        List<StagePlanItem> stagePlanItemList = repaymentBill.getStageOrderItemList().stream()
                .map(StageOrderItem::getStagePlanItemList)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        if (stagePlanItemList.stream().noneMatch(plan -> configFunctions.focusLoanCore(plan.getAssetBank(), plan.getAssetId()))) {
            return createSuccessProcessResult();
        }

        List<DeductBill> deductBillList = deductBillService.getByRepaymentBillNo(repayApplyBo.getCurrentRepaymentBillNo());
        deductBillList = deductBillList.stream()
                .filter(item -> item.getDeductStatus() == DeductStatus.RECORD_SUCCESS)
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(deductBillList)) {
            return createSuccessProcessResult();
        }
        List<String> stageOrderNoList = repaymentBill.getStageOrderItemList().stream().map(StageOrderItem::getStageOrderNo).distinct().collect(Collectors.toList());
        List<StageOrderWrapper> stageOrderWrapperList = loanCoreQueryService.listStageOrderWrapper(repayContext.getUid(), stageOrderNoList,
                null, ContractQueryRangeEnum.BNP.getRange(), null, null, null);
        stagePlanItemList = refreshStagePlanItemList(stagePlanItemList, stageOrderWrapperList);
        focusLoanCoreIncomeNotifyService.incomeNotifyFocusLoanCore(deductBillList, repayApplyBo, stagePlanItemList);
        return createSuccessProcessResult();
    }

    /**
     * 重新构建StagePlanItem，供共用方法使用
     */
    private List<StagePlanItem> refreshStagePlanItemList(List<StagePlanItem> stagePlanItemList, List<StageOrderWrapper> stageOrderWrapperList) {
        Map<String, StageOrderWrapper> stageOrderWrapperMapByStageOrderNo = stageOrderWrapperList.stream().collect(Collectors.toMap(StageOrderWrapper::getStageOrderNo, Function.identity()));
        Map<String, StageOrderWrapper.StagePlan> stagePlanMapByStagePlanNo = stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, Function.identity()));
        return stagePlanItemList.stream()
                .map(stagePlanItem -> buildStagePlanItem(
                        stageOrderWrapperMapByStageOrderNo.get(stagePlanItem.getStageOrderNo()),
                        stagePlanMapByStagePlanNo.get(stagePlanItem.getStagePlanNo()))
                )
                .collect(Collectors.toList());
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
