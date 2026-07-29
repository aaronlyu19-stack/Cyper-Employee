package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.IncomeBillSynchStatusEnum;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.repayment.IncomeBillOrderInfo;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentIncomeBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.assetbank.FundInComeNotifyService;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentIncomeBillService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 通知资方入账
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170041V1)
public class RepayApplyBizFlowPH170041V1ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IRepayApplyService repayApplyService;

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private FundInComeNotifyService fundInComeNotifyService;


    @Autowired
    private IRepaymentIncomeBillService repaymentIncomeBillService;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private GrayApiConfigs grayApiConfigs;


    @Override
    public void init() {

    }

    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170041V1;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();

        List<DeductBill> deductBillList = deductBillService.getByRepaymentBillNo(repayApplyBo.getCurrentRepaymentBillNo());
        List<DeductBill> notifiedDeductBillList = deductBillList.stream().filter(deductBill -> deductBill.getDeductStatus() == DeductStatus.RECORD_SUCCESS).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(notifiedDeductBillList)) {
            return createSuccessProcessResult();
        }

        List<RepaymentIncomeBill> repaymentIncomeBillList = repaymentIncomeBillService.getByRepaymentBillNo(repayApplyBo.getCurrentRepaymentBillNo(), null);
        if (CollectionUtils.isEmpty(repaymentIncomeBillList)
                || repaymentIncomeBillList.stream().noneMatch(item -> IncomeBillSynchStatusEnum.INIT == item.getSynchStatus())) {
            // 无待入账账单
            return createSuccessProcessResult();
        }

        // 待入账账单信息
        repaymentIncomeBillList = repaymentIncomeBillList.stream()
                .filter(item -> IncomeBillSynchStatusEnum.INIT == item.getSynchStatus())
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(repaymentIncomeBillList)) {
            return createSuccessProcessResult();
        }

        // 检查是否为小贷无担保资产
        boolean isXdUnsecuredAsset = false;
        if (!repaymentIncomeBillList.isEmpty()) {
            // 检查所有入账账单是否都是小贷无担保资产
            isXdUnsecuredAsset = repaymentIncomeBillList.stream()
                    .allMatch(item -> grayApiConfigs.getXdUnsecuredAssetList().contains(item.getAssetId()));
        }

        //资方扣场景下，有且只有一种还款场景，不可能存在多场景，存在则异常。
        // 但小贷无担保资产虽然是资方扣，需要支持多种还款场景
        if(notifiedDeductBillList.stream().anyMatch(deductBill -> deductBill.getPayChannel().isDocking())
                && repaymentIncomeBillList.size() > 1
                && !isXdUnsecuredAsset){
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.INCOME_BILL_SIZE_ERROR.getMsg(), repayApplyBo.getRepayApplyNo()));
            throw REExceptionUtils.newServerException(ErrorCode.INCOME_BILL_SIZE_ERROR,repayApplyBo.getCurrentRepaymentBillNo());
        }
        try {
            RepayApply repayApply = repayApplyService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo(), false);
            for (RepaymentIncomeBill incomeBill : repaymentIncomeBillList) {
                if (configFunctions.noneIncomeNotify(incomeBill.getAssetBank(), incomeBill.getAssetId())) {
                    // 不需要通知资金入账
                    repaymentIncomeBillService.updateByIncomeBillNo(incomeBill.getIncomeBillNo(), RepaymentIncomeBill.builder().synchStatus(IncomeBillSynchStatusEnum.ABORTED).build());
                    continue;
                }

                // 待入账分期信息
                List<String> stagePlanNoList = incomeBill.getIncomeOrderList().stream()
                        .map(IncomeBillOrderInfo::getPlanInfoList)
                        .flatMap(Collection::stream)
                        .map(IncomeBillOrderInfo.IncomeBillPlanInfo::getPlanNo)
                        .distinct()
                        .collect(Collectors.toList());
                // 通知资方入账处理
                // 客账入账信息
                List<StagePlanRepayComponent> hbInComeComponentList = repayApplyBo.getInComeComponentList().stream()
                                                                    .filter(component ->  stagePlanNoList.contains(component.getStagePlanNo()))
                                                                    .collect(Collectors.toList());

                if (CollectionUtils.isEmpty(hbInComeComponentList)) {
                    repaymentIncomeBillService.updateByIncomeBillNo(incomeBill.getIncomeBillNo(), RepaymentIncomeBill.builder().synchStatus(IncomeBillSynchStatusEnum.ABORTED).build());
                    continue;
                }

                fundInComeNotifyService.incomeNotifyToFund(repayApply, notifiedDeductBillList, incomeBill, hbInComeComponentList);
                repaymentIncomeBillService.updateByIncomeBillNo(incomeBill.getIncomeBillNo(), RepaymentIncomeBill.builder().synchStatus(IncomeBillSynchStatusEnum.SYNCH_SUCCESS).build());
            }
        } catch (Exception e) {
            log.warn("「PH170041V1」incomeNotifyList处理出现异常", e);
            throw e;
        }
        return createSuccessProcessResult();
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
