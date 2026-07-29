package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.assetbank.BankGateWayIncomeNotifyService;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.loan.impl.LoanCoreQueryServiceImpl;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 入账后通知资方
 * @author: wuqingwu
 * @create: 2021/08/30 17:27
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPH070041ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private IRepayApplyService repayApplyService;

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private IRepaymentBillService repaymentBillService;

    @Autowired
    private BankGateWayIncomeNotifyService bankGateWayIncomeNotifyService;

    @Autowired
    private LoanCoreQueryServiceImpl loanCoreQueryService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH070041;
    }

    @Override
    public void destroy() {
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            notifyFund(repayContext.getBo(), repayContext.getSubBizSerial());
        } catch (Exception e) {
            RE_LOG.warn(e, "入账结果推送资方「PH070041」异常");
            throw e;
        }
        return createSuccessProcessResult();
    }

    /**
     * 通知资方 需要关注微信支付、多订单打包还款时assetBank是SELF的场景
     */
    private void notifyFund(RepayApplyBo repayApplyBo, String repaymentBillNo) {

        List<DeductBill> deductBillList = null;
        List<String> stagePlanNoList = null;
        List<String> stageOrderNoList = null;
        if (StringUtils.isNotBlank(repaymentBillNo)) {
            deductBillList = deductBillService.getByRepaymentBillNo(repaymentBillNo);
            RepaymentBill repaymentBill = repaymentBillService.getByRepaymentBillNo(repaymentBillNo, Boolean.TRUE);
            stagePlanNoList = repaymentBill.getStagePlanItemList().stream().map(RepaymentStagePlanItem::getStagePlanNo).collect(Collectors.toList());
            stageOrderNoList = repaymentBill.getStagePlanItemList().stream().map(RepaymentStagePlanItem::getStageOrderNo).collect(Collectors.toList());
        } else {
            List<RepaymentBill> repaymentBillList = repaymentBillService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo(), Boolean.TRUE);
            stagePlanNoList = repaymentBillList.stream().map(RepaymentBill::getStagePlanItemList).flatMap(Collection::stream).map(RepaymentStagePlanItem::getStagePlanNo).collect(Collectors.toList());
            stageOrderNoList = repaymentBillList.stream().map(RepaymentBill::getStagePlanItemList).flatMap(Collection::stream).map(RepaymentStagePlanItem::getStageOrderNo).collect(Collectors.toList());
            deductBillList = deductBillService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo());
        }
        RepayApply repayApply = repayApplyService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo(), false);
        List<DeductBill> notifiedDeductBillList = deductBillList.stream().filter(deductBill -> deductBill.getDeductStatus() == DeductStatus.RECORD_SUCCESS).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(notifiedDeductBillList)) {
            return;
        }
        List<StageOrderWrapper> stageOrderWrapperList = loanCoreQueryService.listStageOrderWrapper(repayApply.getUid(), stageOrderNoList,
                stagePlanNoList, ContractQueryRangeEnum.BNP.getRange(), null, null, null);
        List<StagePlanItem> stagePlanItemList = refreshStagePlanItemList(stageOrderWrapperList);

        bankGateWayIncomeNotifyService.incomeNotifyToBank(repayApply, notifiedDeductBillList, stagePlanItemList, repayApplyBo);
    }

    /**
     * 重新构建StagePlanItem，供共用方法使用
     */
    private List<StagePlanItem> refreshStagePlanItemList(List<StageOrderWrapper> stageOrderWrapperList) {
        List<StagePlanItem> stagePlanItemList = Lists.newArrayList();
        stageOrderWrapperList.forEach(stageOrderWrapper -> {
            stageOrderWrapper.getStagePlanList().forEach(stagePlan -> {
                StagePlanItem stagePlanItem = buildStagePlanItem(stageOrderWrapper, stagePlan);
                stagePlanItemList.add(stagePlanItem);
            });
        });
        return stagePlanItemList;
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
