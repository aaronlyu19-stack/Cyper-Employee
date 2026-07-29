package cn.caijiajia.repayengine.service.impl.repay.persistence;

import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repay.repositoryproxy.RepayRepositoryProxy;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * 还款相关数据库存取
 *
 * @author liMingLiang
 * @date 2018/12/3
 */
@Slf4j
@Service
public class RepayDataServiceImpl implements IRepayDataService {

    private static final RELog RE_LOG = RELog.of(log);


    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private IRepaymentBillService repaymentBillService;

    @Autowired
    private IRepayApplyService repayApplyService;

    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private RepayRepositoryProxy repayRepositoryProxy;


    /**
     * deductBill还款成功，更新数据库，返回repayApply的总处理结果
     */
    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public RepayStatus repayDeductBillSuccessful(DeductBill deductBill) {
        int successAmount = deductBill.getRealDeductAmount();
        int failureAmount = deductBill.getDeductAmount() - successAmount;
        deductBill.setDeductStatus(DeductStatus.RECORD_SUCCESS);
        return dealRepayDeductBill(deductBill, successAmount, failureAmount);
    }

    /**
     * deductBill还款成功一部分，更新数据库，返回repayApply的总处理结果
     */
    @Override
    public RepayStatus updateForDeductPrecessing(DeductBill deductBill, int successAmount) {
        deductBill.setRealDeductAmount(deductBill.getRealDeductAmount() + successAmount);
        if (deductBill.getRealDeductAmount().intValue() == deductBill.getDeductAmount().intValue()) {
            deductBill.setDeductStatus(DeductStatus.RECORD_SUCCESS);
        } else {
            deductBill.setDeductStatus(DeductStatus.DEDUCTING);
        }
        return dealRepayDeductBill(deductBill, successAmount, 0);
    }

    @Override
    public RepayStatus updateForDeductTerminal(DeductBill deductBill) {
        int successAmount = deductBill.getRealDeductAmount();
        int failureAmount = deductBill.getDeductAmount() - successAmount;
        deductBill.setDeductStatus(calcDeductStatus(deductBill, successAmount, failureAmount));
        deductBill.setDeductDesc(deductBill.getDeductStatus().getCaption());
        return dealRepayDeductBill(deductBill, 0, failureAmount);
    }

    private DeductStatus calcDeductStatus(DeductBill deductBill, int successAmount, int failureAmount) {
        if (failureAmount < 0) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.LOAN_INCOME_TRIAL_RESP_DEAL_ERROR.getMsg(), "calcDeductStatus:DeductBillNo: " + deductBill.getDeductBillNo()));
            throw REExceptionUtils.newClientException(ErrorCode.LOAN_INCOME_TRIAL_RESP_DEAL_ERROR);
        }
        if (successAmount == 0) {
            return DeductStatus.RECORD_FAILED;
        }
        return DeductStatus.RECORD_SUCCESS;
    }

    /**
     * deductBill还款成功，更新数据库
     */
    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public RepayStatus repayDeductBillFailure(DeductBill deductBill) {
        int successAmount = 0;
        int failureAmount = deductBill.getDeductAmount();
        deductBill.setDeductStatus(DeductStatus.RECORD_FAILED);
        return dealRepayDeductBill(deductBill, successAmount, failureAmount);
    }




    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void updateForProcessing(String repayApplyNo) {
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayApplyNo);
        deductBillList.stream()
                .filter(item -> item.getDeductSeqNo() < 2)
                .filter(item -> item.getDeductStatus() == DeductStatus.INIT)
                .forEach(item -> deductBillService.updateStatus(item.getDeductBillNo(), DeductStatus.PRE_DEDUCT, null, CommonConst.REPAY_ENGINE));
        repayApplyService.updateStatus(repayApplyNo, RepayStatus.PROCESSING,
                RepayStatus.PROCESSING.getCaption(), CommonConst.REPAY_ENGINE);
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void updateForFailed(String repayApplyNo, String errorMsg) {
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayApplyNo);
        deductBillList.stream()
                .forEach(item -> deductBillService.updateStatus(item.getDeductBillNo(), DeductStatus.ABORTED, errorMsg, CommonConst.REPAY_ENGINE));
        repayApplyService.updateStatus(repayApplyNo, RepayStatus.INIT_ABORT,
                errorMsg, CommonConst.REPAY_ENGINE);
    }

    public RepayStatus dealRepayDeductBill(DeductBill deductBill, int successAmount, int failureAmount) {
        RepayApply repayApply = repayApplyService.getByRepayApplyNo(deductBill.getRepayApplyNo(), false);
        RepaymentBill repaymentBill = repaymentBillService.getByRepaymentBillNo(deductBill.getRepaymentBillNo(), false);

        int repaymentBillLeftAmount = repaymentBill.getLeftDeductAmount();
        int repayApplyFailureAmount = repayApply.getRepayFailureAmount();

        repaymentBillLeftAmount -= successAmount;
        repayApplyFailureAmount += failureAmount;

        RepayStatus repayApplyStatus = null;
        deductBillService.updateSuccessAmountAndStatusAndExtInfo(deductBill.getDeductBillNo(), deductBill.getDeductAmount(), deductBill.getRealDeductAmount(), deductBill.getDeductStatus(), deductBill.fetchExtInfo());
        RepayStatus repaymentBillStatus = getRepaymentBillStatus(deductBill.getRepaymentBillNo());
        repaymentBillService.updateLeftDeductAmountAndStatus(deductBill.getRepaymentBillNo(), Math.max(repaymentBillLeftAmount, 0), repaymentBillStatus);
        if (repaymentBillStatus == RepayStatus.SUCCESS || repaymentBillStatus == RepayStatus.PART_SUCCESS || repaymentBillStatus == RepayStatus.FAILURE) {
            repayApplyStatus = getRepayApplyStatus(deductBill.getRepayApplyNo());
        }
        repayApplyService.updateAmountAndStatus(deductBill.getRepayApplyNo(), repayApply.getRepayAmount(),successAmount, repayApplyFailureAmount, repayApplyStatus);
        return repayApplyStatus;
    }

//    private RepayStatus dealRepayDeductBill(BaseDeductBill deductBill,
//                                            int successAmount, int failureAmount) {
//        RepayApply repayApply = repayApplyService.getByRepayApplyNo(deductBill.getRepayApplyNo(), false);
//        RepaymentBill repaymentBill = repaymentBillService.getByRepaymentBillNo(deductBill.getRepaymentBillNo(), false);
//
//        int repaymentBillLeftAmount = repaymentBill.getLeftDeductAmount();
//        int repayApplySuccessAmount = repayApply.getRepaySuccessAmount();
//        int repayApplyFailureAmount = repayApply.getRepayFailureAmount();
//
//        repaymentBillLeftAmount -= successAmount;
//        repayApplySuccessAmount += successAmount;
//        repayApplyFailureAmount += failureAmount;
//
//        RepayStatus repayApplyStatus = null;
//        deductBillService.updateSuccessAmountAndStatusAndExtInfo(deductBill.getDeductBillNo(), deductBill.getDeductAmount(), deductBill.getRealDeductAmount(), deductBill.getDeductStatus(), deductBill.fetchExtInfo());
//        RepayStatus repaymentBillStatus = getRepaymentBillStatus(deductBill.getRepaymentBillNo());
//        repaymentBillService.updateLeftDeductAmountAndStatus(deductBill.getRepaymentBillNo(), repaymentBillLeftAmount, repaymentBillStatus);
//        if (repaymentBillStatus == RepayStatus.SUCCESS || repaymentBillStatus == RepayStatus.PART_SUCCESS || repaymentBillStatus == RepayStatus.FAILURE) {
//            repayApplyStatus = getRepayApplyStatus(deductBill.getRepayApplyNo());
//        }
//        repayApplyService.updateAmountAndStatus(deductBill.getRepayApplyNo(), repayApply.getRepayAmount(),repayApplySuccessAmount, repayApplyFailureAmount, repayApplyStatus);
//        return repayApplyStatus;
//    }

    @Override
    public boolean repayApplySplitMultiDeductBill(String repayApplyNo) {
        if (StringUtils.isNotBlank(repayApplyNo)) {
            List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayApplyNo);
            if (CollectionUtils.isNotEmpty(deductBillList)) {
                long finishedCount = deductBillList.stream().filter(item -> {
                    DeductStatus status = item.getDeductStatus();
                    return status == DeductStatus.RECORD_FAILED || status == DeductStatus.RECORD_SUCCESS;
                }).count();
                return finishedCount > 1;
            }
        }
        return false;
    }

    /**
     * 根据扣款单明细判断是否拆分扣款
     */
    @Override
    public boolean repayApplySplitMultiDeductBill(List<DeductBill> deductBillList) {
        if (CollectionUtils.isNotEmpty(deductBillList)) {
            long finishedCount = deductBillList.stream().filter(item -> {
                DeductStatus status = item.getDeductStatus();
                return status == DeductStatus.RECORD_FAILED || status == DeductStatus.RECORD_SUCCESS;
            }).count();
            return finishedCount > 1;
        }
        return false;
    }

    /**
     * 终态时，返回RepayApply的状态
     */
    private RepayStatus getRepayApplyStatus(String repayApplyNo) {
        List<RepaymentBill> repaymentBillList = repaymentBillService.getByRepayApplyNo(repayApplyNo, false);
        Set<RepayStatus> repayStatusSet = Sets.newHashSet();
        for (RepaymentBill repaymentBill : repaymentBillList) {
            if (repaymentBill.getRepayStatus() == RepayStatus.FAILURE ||
                    repaymentBill.getRepayStatus() == RepayStatus.SUCCESS ||
                    repaymentBill.getRepayStatus() == RepayStatus.PART_SUCCESS) {
                repayStatusSet.add(repaymentBill.getRepayStatus());
            } else {
                return null;
            }
        }

        if (repayStatusSet.contains(RepayStatus.FAILURE)) {
            if (repayStatusSet.contains(RepayStatus.SUCCESS) || repayStatusSet.contains(RepayStatus.PART_SUCCESS)) {
                return RepayStatus.PART_SUCCESS;
            } else {
                return RepayStatus.FAILURE;
            }
        }
        if (repayStatusSet.contains(RepayStatus.PART_SUCCESS)) {
            return RepayStatus.PART_SUCCESS;
        }
        return RepayStatus.SUCCESS;
    }

    /**
     * 终态时，返回RepaymentBill的状态
     */
    private RepayStatus getRepaymentBillStatus(String repaymentBillNo) {
        List<DeductBill> deductBillList = deductBillService.getByRepaymentBillNo(repaymentBillNo);
        int runningCount = 0;
        int realAmount = 0;
        int desiredAmount = 0;
        RepayStatus repayStatus;
        for (DeductBill deductBill : deductBillList) {
            if (deductBill.getDeductStatus() == DeductStatus.ABORTED) {
                continue;
            }
            if (deductBill.getDeductStatus() == DeductStatus.RECORD_FAILED ||
                    deductBill.getDeductStatus() == DeductStatus.RECORD_SUCCESS ||
                    deductBill.getDeductStatus() == DeductStatus.DEDUCT_FAILED) {
                desiredAmount += deductBill.getDeductAmount();
                realAmount += deductBill.getRealDeductAmount();
            } else {
                runningCount++;
            }
        }
        if (runningCount == 0) {
            repayStatus = getRepaymentBillStatus(realAmount, desiredAmount);
        } else {
            repayStatus = RepayStatus.PROCESSING;
        }
        return repayStatus;
    }


    private RepayStatus getRepaymentBillStatus(int realAmount, int desiredAmount) {
        if (realAmount <= 0) {
            return RepayStatus.FAILURE;
        }
        if (realAmount >= desiredAmount ) {
            return RepayStatus.SUCCESS;
        }
        return RepayStatus.PART_SUCCESS;
        //TODO
        //  throw REExceptionUtils.newServerException(ErrorCode.REPAY_AMOUNT_FAILURE, "realAmount : " + realAmount + "desiredAmount : " + desiredAmount);
    }

    private class CalculatorDeductAmount {
        private int runningCount;
        private int realAmount;
        private int desiredAmount;
        private DeductBill deductBill;

        public CalculatorDeductAmount(int runningCount, int realAmount, int desiredAmount, DeductBill deductBill) {
            this.runningCount = runningCount;
            this.realAmount = realAmount;
            this.desiredAmount = desiredAmount;
            this.deductBill = deductBill;
        }

        public int getRunningCount() {
            return runningCount;
        }

        public int getRealAmount() {
            return realAmount;
        }

        public int getDesiredAmount() {
            return desiredAmount;
        }

        public CalculatorDeductAmount invoker() {
            if (deductBill.getDeductStatus() == DeductStatus.ABORTED) {
                return this;
            }
            if (deductBill.getDeductStatus() == DeductStatus.RECORD_FAILED ||
                    deductBill.getDeductStatus() == DeductStatus.RECORD_SUCCESS ||
                    deductBill.getDeductStatus() == DeductStatus.DEDUCT_FAILED) {
                desiredAmount += deductBill.getDeductAmount();
                realAmount += deductBill.getRealDeductAmount();
            } else {
                runningCount++;
            }
            return this;
        }

        public CalculatorDeductAmount calculator() {
            if (deductBill.getDeductStatus() == DeductStatus.ABORTED
                    || deductBill.getDeductStatus() == DeductStatus.DEDUCT_SUCCESS
                    || deductBill.getDeductStatus() == DeductStatus.DEDUCT_FAILED) {
                desiredAmount += deductBill.getDeductAmount();
                return this;
            }
            if (deductBill.getDeductStatus() == DeductStatus.RECORD_FAILED
                    || deductBill.getDeductStatus() == DeductStatus.RECORD_SUCCESS
                    || deductBill.getDeductStatus() == DeductStatus.DEDUCT_FAILED) {
                desiredAmount += deductBill.getDeductAmount();
                realAmount += deductBill.getRealDeductAmount();
            } else {
                runningCount++;
            }
            return this;
        }
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public RepayStatus repayDeductBillAborted(DeductBill deductBill) {
        deductBill.setDeductStatus(DeductStatus.ABORTED);
        return dealRepayDeductBill(deductBill, 0, deductBill.getDeductAmount());
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void batchSaveNew(List<RepaymentBill> repaymentBills) {
        List<RepaymentStagePlanItem> stagePlanItemList = repaymentBills.stream().map(RepaymentBill::getStagePlanItemList).flatMap(Collection::stream).collect(Collectors.toList());
        repaymentBillService.batchSaveNew(repaymentBills, CommonConst.REPAY_ENGINE);
        repayRepositoryProxy.saveRepayApplyStagePlanItem(
                stagePlanItemList, repaymentBills.get(0).getRepayApplyNo(), repaymentBills.get(0).getUid());
    }
}
