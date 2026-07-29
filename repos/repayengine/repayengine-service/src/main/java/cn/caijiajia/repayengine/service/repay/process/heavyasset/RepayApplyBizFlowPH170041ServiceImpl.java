package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.assetbank.FundInComeNotifyService;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.loan.impl.LoanCoreQueryServiceImpl;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.util.RELog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 通知资方入账
 * @author: wuqingwu
 * @create: 2023/09/11 17:35
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170041)
public class RepayApplyBizFlowPH170041ServiceImpl extends AbstractRepayBizFlowServiceImpl {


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
    private FundInComeNotifyService fundInComeNotifyService;

    @Autowired
    private LoanCoreQueryServiceImpl loanCoreQueryService;


    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170041;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            notifyFund(repayContext.getBo());
        } catch (Exception e) {
            RE_LOG.warn(e, "入账结果推送资方「PH170041」异常");
            throw e;
        }
        return createSuccessProcessResult();
    }

    private void notifyFund(RepayApplyBo repayApplyBo) {
        String repaymentBillNo = repayApplyBo.getCurrentRepaymentBillNo();
        List<DeductBill> deductBillList = deductBillService.getByRepaymentBillNo(repaymentBillNo);
        List<DeductBill> notifiedDeductBillList = deductBillList.stream().filter(deductBill -> deductBill.getDeductStatus() == DeductStatus.RECORD_SUCCESS).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(notifiedDeductBillList)) {
            return;
        }

        RepaymentBill repaymentBill = repaymentBillService.getByRepaymentBillNo(repaymentBillNo, Boolean.TRUE);
        List<String> stagePlanNoList = repaymentBill.getStagePlanItemList().stream().map(RepaymentStagePlanItem::getStagePlanNo).collect(Collectors.toList());
        List<String> stageOrderNoList = repaymentBill.getStagePlanItemList().stream().map(RepaymentStagePlanItem::getStageOrderNo).collect(Collectors.toList());
        RepayApply repayApply = repayApplyService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo(), false);

        List<StageOrderWrapper> stageOrderWrapperList = loanCoreQueryService.listStageOrderWrapper(repayApply.getUid(), stageOrderNoList,
                stagePlanNoList, ContractQueryRangeEnum.BNP.getRange(), null, null, null);
        List<StagePlanItem> stagePlanItemList = refreshStagePlanItemList(stageOrderWrapperList);
        repayApplyBo.setStagePlanItemList(stagePlanItemList);
        fundInComeNotifyService.incomeNotifyToFund(repayApply, notifiedDeductBillList, repayApplyBo);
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
