package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentDetailByDeduct;
import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.loan.common.resp.repay.RepayIncomeResp;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.deduct.util.DeductBillUtils;
import cn.caijiajia.repayengine.service.impl.repayapply.RepayApplyServiceImpl;
import cn.caijiajia.repayengine.service.loan.LoanCoreRepayService;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.sunline.feignclient.model.tfc.IncomeBoFeign;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tfc.RepayIncomeReqFeign;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 入账
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070036S3ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private LoanCoreRepayService loanCoreRepayService;

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private IRepayDataService repayDataService;

    @Autowired
    private RepayApplyServiceImpl repayApplyService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070036S3;
    }

    @Override
    public void destroy() {
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        List<DeductBill> deductBillList = deductBillService.getByRepaymentBillNo(repayApplyBo.getCurrentRepaymentBillNo());
        updateDeductFailedBill(deductBillList);
        List<DeductBill> deductSuccessBillList = fetchDeductSuccessBill(deductBillList);

        if (CollectionUtils.isNotEmpty(deductSuccessBillList)) {
            DeductBillUtils.arrangeDeductSeqNo(deductSuccessBillList);
            RepayIncomeReqFeign feign = buildRepayIncomeReqFeign(repayApplyBo, deductSuccessBillList);
            RepayIncomeResp repayIncomeResp = loanCoreRepayService.repayIncomeV2(feign, repayContext.getStageOrderWrapperList());

            if (!ObjectUtils.allNotNull(repayIncomeResp, repayIncomeResp.getRepayDetailBos())) {
                throw REExceptionUtils.newServerException(ErrorCode.REPAY_LOAN_INCOME_EXCEPTION);
            }

            for (RepayDetailBo repayDetailBo : repayIncomeResp.getRepayDetailBos()) {
                DeductBill deductBill = deductBillService.getByDeductBillNo(repayDetailBo.getIncomeDetail());
                saveDeductProcessResult(repayDetailBo, deductBill);
            }
            // 更新还款结果扩展域名（减免金额）。由于无事务，可能导致不一致「即下行代码未执行」
            repayApplyService.addRepayDeductedAmountToExtInfo(repayContext.getBo().getRepayApplyNo(), Constant.REPAY_DEDUCTED_AMOUNT, ObjectUtils.defaultIfNull(repayIncomeResp.getEarlySettleAmount(), 0));
        }
        return createSuccessProcessResult();
    }

    /**
     * 注意：新核心入账时，incomeNo必须大于0，程序已做兼容
     */
    private RepayIncomeReqFeign buildRepayIncomeReqFeign(RepayApplyBo repayApplyBo, List<DeductBill> deductSuccessBillList) {
        Map<String, DeductBill> deductBillMapByDeductBillNo = deductSuccessBillList.stream().collect(Collectors.toMap(DeductBill::getDeductBillNo, Function.identity()));
        List<RepaymentDetailByDeduct> repaymentDetailByDeducts = repayApplyBo.getRepaymentDetailByDeducts();
        List<IncomeBoFeign> incomeBoFeignList = repaymentDetailByDeducts.stream()
                .map(repaymentDetailByDeduct -> buildIncomeBoFeign(repaymentDetailByDeduct, deductBillMapByDeductBillNo.get(repaymentDetailByDeduct.getBizSerial())))
                .collect(Collectors.toList());
        RepayIncomeReqFeign feign = new RepayIncomeReqFeign();
        feign.setUid(repayApplyBo.getUid());
        feign.setOrigExtBizOrderId(repayApplyBo.getRepayApplyNo());
        feign.setRepayDate(DateUtil.toDate(repayApplyBo.getRepayApplyDate()));
        feign.setBillNoList(calcIncomeStageOrderNo(repaymentDetailByDeducts));
        feign.setTotalAmount(deductSuccessBillList.stream().mapToInt(DeductBill::getRealDeductAmount).sum());
        feign.setRepayIncomeBos(incomeBoFeignList);
        return feign;
    }

    private List<String> calcIncomeStageOrderNo(List<RepaymentDetailByDeduct> repaymentDetailByDeducts) {
        return repaymentDetailByDeducts.stream()
                .map(RepaymentDetailByDeduct::getRepaymentOrderInfos)
                .flatMap(Collection::stream)
                .map(IncomeOrderTrialFeign::getBillNo)
                .distinct()
                .collect(Collectors.toList());
    }

    private IncomeBoFeign buildIncomeBoFeign(RepaymentDetailByDeduct repaymentDetailByDeduct, DeductBill deductBill) {
        IncomeBoFeign feign = new IncomeBoFeign();
        feign.setExtBizOrderId(repaymentDetailByDeduct.getBizSerial());
        feign.setAmount(deductBill.getRealDeductAmount());
        feign.setChannel(PayType.isWechatPay(deductBill.getPayType()) ? deductBill.fetchExtInfo().getWeChatSubAppPayChannel() : deductBill.fetchExtInfo().getRepayChannel());
        feign.setIncomeNo(deductBill.getDeductSeqNo());
        feign.setIncomeOrderTrialList(repaymentDetailByDeduct.getRepaymentOrderInfos());
        return feign;
    }


    /**
     * 从扣款单列表中当前需要入账的扣款单
     *
     * @param deductBillList 扣款单列表
     */
    private List<DeductBill> fetchDeductSuccessBill(List<DeductBill> deductBillList) {
        return deductBillList.stream()
                .filter(item -> DeductStatus.DEDUCT_SUCCESS.equals(item.getDeductStatus()))
                .sorted(Comparator.comparing(DeductBill::getDeductSeqNo))
                .collect(Collectors.toList());
    }

    /**
     * 从扣款单列表中当前需要入账的扣款单（非优惠券/折扣券类型）
     */
    private void updateDeductFailedBill(List<DeductBill> deductBillList) {
        deductBillList = deductBillList.stream()
                .filter(item -> DeductStatus.DEDUCT_FAILED.equals(item.getDeductStatus()))
                .sorted(Comparator.comparing(DeductBill::getDeductSeqNo))
                .collect(Collectors.toList());
        for (DeductBill deductBill : deductBillList) {
            repayDataService.repayDeductBillFailure(deductBill);
        }
    }

    /**
     * 入账结果更新
     *
     * @param repayDetailBo   -扣款单入账结果
     * @param repayDeductBill - 本次入账扣款单
     */
    private void saveDeductProcessResult(RepayDetailBo repayDetailBo, DeductBill repayDeductBill) {
        List<RepayDetailBo.RepayDetailPlan> repayDetails = repayDetailBo.getRepayDetailPlanList();
        repayDetails = repayDetails.stream().filter(repayDetail -> repayDetail.getRealRepayAmount() > 0).collect(Collectors.toList());
        repayDeductBill.getExtInfo().setRepayDetailList(repayDetails);
        repayDeductBill.setDeductStatus(DeductStatus.RECORD_SUCCESS);
        repayDataService.repayDeductBillSuccessful(repayDeductBill);
    }
}
