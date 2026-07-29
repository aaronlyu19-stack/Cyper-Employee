package cn.caijiajia.repayengine.service.dcp.repository;

import cn.caijiajia.feecalculator.common.v2.resp.repay.IncomeDetailByDeduct;
import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.loan.common.constants.RepayOffStatusEnum;
import cn.caijiajia.loan.common.resp.repay.RepayIncomeResp;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.dcp.IncomeTrialHandleBo;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/10/22
 */
@Slf4j
@Repository
public class DcpRepayRepositoryProxy {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IRepayApplyService repayApplyService;

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired
    private IRepaymentBillService repaymentBillService;

    @Autowired
    private IRepayDataService repayDataService;

    /**
     * 将repayApply解析生成的repaymentBill及DeductBill录入数据库
     */
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void batchUpdateRepayApplyAndBills(RepayApplyBo bo) {
        List<BaseDeductBill> deductBillList = Lists.newArrayList();
        bo.getRepaymentBillList().forEach(repaymentBill -> deductBillList.addAll(repaymentBill.getDeductBillList()));
        // 数据库状态校验
        if (!bo.getRepayStatus().isInit()) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_DATABASE_CONFUSION);
        }
        // 数据库更新
        Integer desiredAmount = deductBillList.stream().mapToInt(BaseDeductBill::getDeductAmount).sum();
        repayApplyService.updateForPreRepay(bo.getRepayApplyNo(), desiredAmount);
        repaymentBillService.batchSaveBill(bo.getRepaymentBillList(), bo.getRepaymentBillHandleForDcpList());
        deductBillService.batchSave(deductBillList);
    }

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void doSaveIncomeResult(RepayApplyContext repayContext, List<BaseDeductBill> deductBillListTotal, Map<String, RepaymentBillHandleForDcp> repaymentBillHandleForDcpMap) {
        saveIncomeResult(repayContext, deductBillListTotal, repaymentBillHandleForDcpMap);
        saveCouponResult(repaymentBillHandleForDcpMap);
    }

    private void saveCouponResult(Map<String, RepaymentBillHandleForDcp> repaymentBillHandleForDcpMap) {
        repaymentBillHandleForDcpMap.values().forEach(repaymentBillHandleForDcp -> {
            String couponDeductBillNo = repaymentBillHandleForDcp.getIncomeTrialHandleBo().getCouponDeductBillNo();
            if (StringUtils.isNotBlank(couponDeductBillNo)) {
                DeductBill deductBill = deductBillService.getByDeductBillNo(couponDeductBillNo);
                repayDataService.updateForDeductTerminal(deductBill);
            }
        });
    }

    private void saveIncomeResult(RepayApplyContext repayContext, List<BaseDeductBill> deductBillListTotal, Map<String, RepaymentBillHandleForDcp> repaymentBillHandleForDcpMap) {
        // 扣款失败的扣款单直接置为入账失败
        updateDeductFailedBill(deductBillListTotal);

        updateCouponDeductBillInit(deductBillListTotal);

        repaymentBillHandleForDcpMap.values().stream().map(RepaymentBillHandleForDcp::getIncomeTrialHandleBo).forEach(incomeTrialHandleBo -> {
            RepayIncomeResp repayIncomeResp = incomeTrialHandleBo.getRepayIncomeResp();
            if (repayIncomeResp == null) {
                return;
            }
            repayIncomeResp.getRepayDetailBos().forEach(repayDetailBo -> {
                Optional<IncomeDetailByDeduct> incomeDetailByDeduct = incomeTrialHandleBo.getIncomeTrialResp().getIncomeDetailByDeducts().stream()
                        .filter(item -> StringUtils.equals(item.getIncomeSerial(), repayDetailBo.getIncomeDetail()))
                        .findFirst();
                if (!incomeDetailByDeduct.isPresent()) {
                    RE_LOG.warn(null, LogPayLoad.of(ErrorCode.LOAN_INCOME_TRIAL_RESP_DEAL_ERROR.getMsg(), "saveIncomeResult: " + repayDetailBo.getIncomeDetail()));
                    throw REExceptionUtils.newClientException(ErrorCode.LOAN_INCOME_TRIAL_RESP_DEAL_ERROR);
                }
                DeductBill deductBill = deductBillService.getByDeductBillNo(repayDetailBo.getIncomeDetail());
                saveDeductBillIncomeResult(incomeTrialHandleBo, repayDetailBo, deductBill, incomeDetailByDeduct.get());
            });
        });

        // 更新还款结果扩展域名（减免金额）
        int earlySettleAmount = repaymentBillHandleForDcpMap.values().stream()
                .map(RepaymentBillHandleForDcp::getIncomeTrialHandleBo)
                .map(IncomeTrialHandleBo::getEarlySettleAmount)
                .mapToInt(Integer::intValue)
                .sum();
        repayApplyService.addExtInfoKV(repayContext.getBo().getRepayApplyNo(), Constant.REPAY_DEDUCTED_AMOUNT, Integer.toString(earlySettleAmount));
    }

    private void updateCouponDeductBillInit(List<BaseDeductBill> deductBillListTotal) {
        deductBillListTotal.stream()
                .filter(item -> PayType.isCouponPay(item.getPayType()) || PayType.isDeductPay(item.getPayType()))
                .filter(item -> item.getDeductStatus() == DeductStatus.DEDUCT_SUCCESS)
                .forEach(deductBill ->
                        deductBillService.updateSuccessAmountAndStatusAndExtInfo(deductBill.getDeductBillNo(),
                                null, 0, DeductStatus.DEDUCTING, null)
                );
    }

    /**
     * @param incomeTrialHandleBo 入账信息上下文
     * @param incomeDetailBo      入账结果
     * @param deductBill          入账结果对应的扣款单
     * @param incomeTrialByDeduct 扣款单对应的还款试算结果
     */
    private void saveDeductBillIncomeResult(IncomeTrialHandleBo incomeTrialHandleBo, RepayDetailBo incomeDetailBo, DeductBill deductBill, IncomeDetailByDeduct incomeTrialByDeduct) {
        // 如果有优惠券则获取优惠券的最新信息进行入账
        if (StringUtils.isNotBlank(incomeTrialHandleBo.getCouponDeductBillNo())) {
            DeductBill couponDeductBill = deductBillService.getByDeductBillNo(incomeTrialHandleBo.getCouponDeductBillNo());
            saveDeductProcessResult(incomeDetailBo, deductBill, couponDeductBill, incomeTrialByDeduct);
        } else {
            saveDeductProcessResult(incomeDetailBo, deductBill, null, incomeTrialByDeduct);
        }
    }

    /**
     * 入账结果更新
     *
     * @param repayDetailBo       扣款单入账结果
     * @param repayDeductBill     本次入账扣款单
     * @param couponDeductBill    本次入账优惠券，如有，没有传null
     * @param incomeTrialByDeduct 扣款单对应的还款试算结果
     */
    private void saveDeductProcessResult(RepayDetailBo repayDetailBo, DeductBill repayDeductBill, DeductBill couponDeductBill, IncomeDetailByDeduct incomeTrialByDeduct) {

        List<RepayDetailBo.RepayDetailPlan> repayDetails = repayDetailBo.getRepayDetailPlanList();
        repayDetails = repayDetails.stream().filter(repayDetail -> repayDetail.getRealRepayAmount() > 0)
                .collect(Collectors.toList());
        repayDeductBill.getExtInfo().setRepayDetailList(repayDetails);

        if (RepayOffStatusEnum.PARTIAL_REPAYING.equals(repayDetailBo.getRepayStatus())
                || RepayOffStatusEnum.PARTIAL_REPAID.equals(repayDetailBo.getRepayStatus())
                || RepayOffStatusEnum.REPAID.equals(repayDetailBo.getRepayStatus())) {
            repayDeductBill.setDeductStatus(DeductStatus.RECORD_SUCCESS);
        } else {
            repayDeductBill.setDeductStatus(DeductStatus.RECORD_FAILED);
        }

        switch (repayDeductBill.getDeductStatus()) {
            case RECORD_SUCCESS:
                if (couponDeductBill != null) {
                    repayDataService.updateForDeductPrecessing(couponDeductBill, incomeTrialByDeduct.getCouponUseAmount());
                }
                repayDataService.repayDeductBillSuccessful(repayDeductBill);
                break;
            case RECORD_FAILED:
                // 如果入账失败，优惠券已使用金额不变化
            default:
                repayDataService.repayDeductBillFailure(repayDeductBill);
                break;
        }
    }

    /**
     * 从扣款单列表中当前需要入账的扣款单（非优惠券/折扣券类型）
     */
    private void updateDeductFailedBill(List<BaseDeductBill> deductBillList) {
        deductBillList.stream().filter(item -> DeductStatus.DEDUCT_FAILED.equals(item.getDeductStatus()))
                .forEach(item -> {
                    DeductBill deductBill = deductBillService.getByDeductBillNo(item.getDeductBillNo());
                    repayDataService.repayDeductBillFailure(deductBill);
                });
    }

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void batchSaveRepayBilllist(List<BaseRepaymentBill> repaymentBillList) {
        int desiredAmount = repaymentBillList.stream().mapToInt(BaseRepaymentBill::getRepayAmount).sum();
        repayApplyService.updateForPreRepay(repaymentBillList.get(0).getRepayApplyNo(), desiredAmount);
        repaymentBillService.batchSaveRepaymentBill(repaymentBillList);
    }
}
