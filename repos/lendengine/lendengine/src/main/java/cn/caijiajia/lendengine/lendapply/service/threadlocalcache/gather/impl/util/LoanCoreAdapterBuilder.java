package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.impl.util;

import cn.caijiajia.lendengine.bo.TnqBillInfo;
import cn.caijiajia.loan.common.constants.ExceedStatus;
import cn.caijiajia.loan.feignclient.bo.StageOrderInfo;
import cn.caijiajia.loan.feignclient.constant.HbStatus;
import cn.caijiajia.loan.feignclient.converter.EnumConverter;
import cn.caijiajia.loan.feignclient.converter.TnqBillQueryEnumConverter;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;

import java.util.Optional;

/**
 * @author limingliang
 */
public class LoanCoreAdapterBuilder {

    private LoanCoreAdapterBuilder() {
    }

    public static TnqBillInfo buildTnqBillInfo(LoanInfoNewItemFeign loanInfoNewItemFeign) {
        TnqBillInfo tnqBillInfo = new TnqBillInfo();
        tnqBillInfo.setUid(loanInfoNewItemFeign.getUid());
        tnqBillInfo.setBillNo(loanInfoNewItemFeign.getBillNo());
        tnqBillInfo.setCusOrderNo(loanInfoNewItemFeign.getCusOrderNo());
        tnqBillInfo.setProductCd(loanInfoNewItemFeign.getProductCd());
        tnqBillInfo.setProductSubCd(loanInfoNewItemFeign.getProductSubCd());
        tnqBillInfo.setBank(loanInfoNewItemFeign.getBank());
        tnqBillInfo.setAssetId(loanInfoNewItemFeign.getAssetId());
        tnqBillInfo.setBusinessType(loanInfoNewItemFeign.getBusinessType());
        tnqBillInfo.setLendCardId(loanInfoNewItemFeign.getBankCardId());
        tnqBillInfo.setLendStatus(TnqBillQueryEnumConverter.loanCoreLoanStatus2orderStatus(loanInfoNewItemFeign.getLoanStatus(), loanInfoNewItemFeign.getBusinessType(), null, loanInfoNewItemFeign.getProcessTagType()));
        tnqBillInfo.setProcessTagType(loanInfoNewItemFeign.getProcessTagType());

        return tnqBillInfo;
    }

    public static StageOrderInfo.PlanInfo convertStagePlan(BankStagePlanBo bankStagePlanBo) {
        StageOrderInfo.PlanInfo planInfo = new StageOrderInfo.PlanInfo();
        planInfo.setInterest(0);
        planInfo.setLeftInterest(0);
        planInfo.setPaidInterest(0);
        planInfo.setPaidWarrantyFee(0);
        planInfo.setPaidPrepaymentFee(0);
        planInfo.setPrepaymentFee(0);
        planInfo.setLeftPrepaymentFee(0);
        planInfo.setWarrantyFee(0);
        planInfo.setLeftWarrantyFee(0);
        planInfo.setCouponFeeDownAmount(0);
        planInfo.setCouponWarrantyFeeDownAmount(0);
        planInfo.setAheadRepayDayFeeDownAmount(0);
        planInfo.setAheadRepayDayWarrantyFeeDownAmount(0);
        planInfo.setRefundPrin(0);
        planInfo.setRefundFee(0);
        planInfo.setRefundLateFee(0);
        planInfo.setRefundInterest(0);
        planInfo.setRefundGuarFee(0);
        planInfo.setRefundPrepaymentFee(0);
        planInfo.setRefundCompound(0);
        planInfo.setReturnDepositBal(0);
        planInfo.setStagePlanNo(bankStagePlanBo.getStagePlanNo());
        planInfo.setLendStatus(EnumConverter.lightAssetPlanStatus2PlanStatus(bankStagePlanBo.getHbStatus()));
        planInfo.setRepaidAt(bankStagePlanBo.getRealRepayDate());
        planInfo.setRepaymentDate(bankStagePlanBo.getRepayDate());
        planInfo.setStageNo(bankStagePlanBo.getStageNo());
        planInfo.setLastDeductAt(bankStagePlanBo.getRealRepayDate());
        planInfo.setCreatedAt(bankStagePlanBo.getCreatedAt());
        planInfo.setExceedStatus(ExceedStatus.M0.name());
        planInfo.setUpdatedAt(bankStagePlanBo.getRealRepayDate() != null ? bankStagePlanBo.getRealRepayDate() : bankStagePlanBo.getCreatedAt());
        // 轻资产没有部分还款场景
        if (HbStatus.LENDING.name().equals(bankStagePlanBo.getHbStatus())
                || HbStatus.THIRD_PAYING.name().equals(bankStagePlanBo.getHbStatus())) {
            // 支付中docking返回的是剩余金额,应还和剩余应还一样
            planInfo.setPrincipal(Optional.ofNullable(bankStagePlanBo.getPrincipal()).orElse(0));
            planInfo.setFee(Optional.ofNullable(bankStagePlanBo.getInterest()).orElse(0));
            planInfo.setAmount(Optional.ofNullable(bankStagePlanBo.getTotalAmount()).orElse(0));
            planInfo.setLateFee(Optional.ofNullable(bankStagePlanBo.getDamageFee()).orElse(0));
            planInfo.setLeftPrincipal(Optional.ofNullable(bankStagePlanBo.getPrincipal()).orElse(0));
            planInfo.setLeftFee(Optional.ofNullable(bankStagePlanBo.getInterest()).orElse(0));
            planInfo.setLeftAmount(Optional.ofNullable(bankStagePlanBo.getTotalAmount()).orElse(0));
            planInfo.setLeftLateFee(Optional.ofNullable(bankStagePlanBo.getDamageFee()).orElse(0));
            planInfo.setPaidPrincipal(0);
            planInfo.setPaidFee(0);
            planInfo.setPaidLateFee(0);
            planInfo.setSchdTotPrin(Optional.ofNullable(bankStagePlanBo.getPrincipal()).orElse(0));
            planInfo.setSchdTotFee(Optional.ofNullable(bankStagePlanBo.getInterest()).orElse(0));
            planInfo.setSchdTotLateFee(Optional.ofNullable(bankStagePlanBo.getDamageFee()).orElse(0));
            planInfo.setSchdTotAmount(Optional.ofNullable(bankStagePlanBo.getTotalAmount()).orElse(0));
        }
        if (HbStatus.PAY_OFF.name().equals(bankStagePlanBo.getHbStatus())) {
            // 结清时docking返回的是已还金额,剩余应还都是0
            planInfo.setPrincipal(Optional.ofNullable(bankStagePlanBo.getPrincipal()).orElse(0));
            planInfo.setFee(Optional.ofNullable(bankStagePlanBo.getInterest()).orElse(0));
            planInfo.setAmount(Optional.ofNullable(bankStagePlanBo.getTotalAmount()).orElse(0));
            planInfo.setLateFee(Optional.ofNullable(bankStagePlanBo.getDamageFee()).orElse(0));
            planInfo.setLeftPrincipal(0);
            planInfo.setLeftFee(0);
            planInfo.setLeftAmount(0);
            planInfo.setLeftLateFee(0);
            planInfo.setPaidPrincipal(Optional.ofNullable(bankStagePlanBo.getPrincipal()).orElse(0));
            planInfo.setPaidFee(Optional.ofNullable(bankStagePlanBo.getInterest()).orElse(0));
            planInfo.setPaidLateFee(Optional.ofNullable(bankStagePlanBo.getDamageFee()).orElse(0));
            planInfo.setSchdTotPrin(Optional.ofNullable(bankStagePlanBo.getPrincipal()).orElse(0));
            planInfo.setSchdTotFee(Optional.ofNullable(bankStagePlanBo.getInterest()).orElse(0));
            planInfo.setSchdTotLateFee(Optional.ofNullable(bankStagePlanBo.getDamageFee()).orElse(0));
            planInfo.setSchdTotAmount(Optional.ofNullable(bankStagePlanBo.getTotalAmount()).orElse(0));
        }
        return planInfo;
    }

}
