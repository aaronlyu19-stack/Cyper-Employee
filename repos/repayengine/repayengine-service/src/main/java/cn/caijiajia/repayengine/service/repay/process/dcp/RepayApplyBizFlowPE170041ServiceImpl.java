package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.IncomeBillSynchStatusEnum;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.repayment.IncomeBillOrderInfo;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentIncomeBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.assetbank.FundInComeNotifyService;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentIncomeBillService;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.util.RELog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @description: 同步客账状态到资金
 * @author: wuqingwu
 * @create: 2024/04/12 13:52
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170041)
public class RepayApplyBizFlowPE170041ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private IRepayApplyService repayApplyService;
    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private FundInComeNotifyService fundInComeNotifyService;


    @Autowired
    private IRepaymentIncomeBillService repaymentIncomeBillService;
    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170041;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();

        List<DeductBill> deductBillList = deductBillService.getByRepaymentBillNo(repayApplyBo.getCurrentRepaymentBillNo());
        if (deductBillList.stream().noneMatch(deductBill -> deductBill.getDeductStatus() == DeductStatus.RECORD_SUCCESS)) {
            return createSuccessProcessResult();
        }

        List<RepaymentIncomeBill> repaymentIncomeBillList = repaymentIncomeBillService.getByRepaymentBillNo(repayApplyBo.getCurrentRepaymentBillNo(), null);
        if(CollectionUtils.isEmpty(repaymentIncomeBillList) || repaymentIncomeBillList.stream().noneMatch(item -> IncomeBillSynchStatusEnum.INIT == item.getSynchStatus())){
            return createSuccessProcessResult();
        }

        RepaymentBillHandleForDcp repaymentBillHandleForDcp = RepaymentBillUtils.safetyRepaymentBillHandle(repayApplyBo.getCurrentRepaymentBillNo(),repayApplyBo.getRepaymentBillHandleForDcpList());
        List<RepayTrialPlanListComponent> repayTrialPlanListComponentList = repaymentBillHandleForDcp.fetchUnmergeRepayTrialPlanListComponentList();

        repaymentIncomeBillList = repaymentIncomeBillList.stream().filter(item -> IncomeBillSynchStatusEnum.INIT == item.getSynchStatus()).collect(Collectors.toList());
        List<RepaymentIncomeBill> focusLoanIncomeList = repaymentIncomeBillList.stream().filter(item -> configFunctions.focusLoanCore(item.getAssetBank(), item.getAssetId())).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(focusLoanIncomeList)){
            //推送小贷+担保特殊逻辑
            fundInComeNotifyService.incomeNotifyToFocusloancore(repayTrialPlanListComponentList, repayApplyBo, deductBillList);
            focusLoanIncomeList.forEach(incomeBill -> {
                repaymentIncomeBillService.updateByIncomeBillNo(incomeBill.getIncomeBillNo(),RepaymentIncomeBill.builder().synchStatus(IncomeBillSynchStatusEnum.SYNCH_SUCCESS).build());
            });
        }

        //不需要同步状态的资金包入账单置为废弃
        List<RepaymentIncomeBill> unIncomeNotifyList = repaymentIncomeBillList.stream().filter(item -> !configFunctions.focusLoanCore(item.getAssetBank(), item.getAssetId())
                                                    && !configFunctions.incomeNotify(item.getAssetBank(), item.getAssetId())).collect(Collectors.toList());
        unIncomeNotifyList.forEach(incomeBill -> {
            repaymentIncomeBillService.updateByIncomeBillNo(incomeBill.getIncomeBillNo(),RepaymentIncomeBill.builder().synchStatus(IncomeBillSynchStatusEnum.ABORTED).build());
        });


        List<RepaymentIncomeBill> incomeNotifyBillList = repaymentIncomeBillList.stream().filter(item -> configFunctions.incomeNotify(item.getAssetBank(), item.getAssetId())).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(incomeNotifyBillList)){
            return createSuccessProcessResult();
        }


        try {
            RepayApply repayApply = repayApplyService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo(), false);
            incomeNotifyBillList.sort(Comparator.comparingInt(RepaymentIncomeBill::getIncomeSeqNo));
            for (RepaymentIncomeBill incomeBill : incomeNotifyBillList){
                List<String> stagePlanNoList = incomeBill.getIncomeOrderList().stream().map(IncomeBillOrderInfo::getPlanInfoList)
                        .flatMap(Collection::stream)
                        .map(IncomeBillOrderInfo.IncomeBillPlanInfo::getPlanNo).distinct()
                        .collect(Collectors.toList());
                //普通资方处理

                List<RepayTrialPlanListComponent> trialPlanListComponentList = repayTrialPlanListComponentList.stream()
                        .map(component -> {
                            List<StagePlanRepayComponent> planRepayComponentList = component.getStagePlanRepayComponentList().stream()
                                    .filter(item -> stagePlanNoList.contains(item.getStagePlanNo())).collect(Collectors.toList());
                            if (CollectionUtils.isEmpty(planRepayComponentList)) {
                                return null;
                            } else {
                                return RepayTrialPlanListComponent.builder()
                                        .paymentTypeList(component.getPaymentTypeList())
                                        .repayAmount(component.getRepayAmount())
                                        .fundTag(component.getFundTag())
                                        .assetBank(component.getAssetBank())
                                        .assetId(component.getAssetId())
                                        .stagePlanRepayComponentList(planRepayComponentList)
                                        .build();
                            }
                        }).filter(Objects::nonNull)
                        .collect(Collectors.toList());

                if (CollectionUtils.isEmpty(trialPlanListComponentList)) {
                    repaymentIncomeBillService.updateByIncomeBillNo(incomeBill.getIncomeBillNo(),RepaymentIncomeBill.builder().synchStatus(IncomeBillSynchStatusEnum.ABORTED).build());
                    continue;
                }
                fundInComeNotifyService.incomeNotifyToFund(repayApplyBo.getInComeComponentList(), trialPlanListComponentList, incomeBill,repayApply.getCreateAt(),deductBillList.stream().anyMatch(item -> PayType.AO_OFFLINE_PAY == item.getPayType()));
                repaymentIncomeBillService.updateByIncomeBillNo(incomeBill.getIncomeBillNo(),RepaymentIncomeBill.builder().synchStatus(IncomeBillSynchStatusEnum.SYNCH_SUCCESS).build());
            }
        } catch (Exception e) {
            log.warn("「PE170041」incomeNotifyList处理出现异常",e);
            throw e;
        }
        return createSuccessProcessResult();
    }
}
