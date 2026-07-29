package cn.caijiajia.feecalculator.service.interest.impl;

import cn.caijiajia.feecalculator.common.req.LendTrialReq;
import cn.caijiajia.feecalculator.common.resp.LendTrialResp;
import cn.caijiajia.feecalculator.service.interest.CalculationMethod;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.productconfig.common.constant.CalculationMethodEnum;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author yinjiaqi
 * @Date 2019/3/12 17:23
 */
@Service
@Slf4j
@Deprecated
public class SyncWithBankAndWarrantyFeeService implements CalculationMethod {

    @Autowired
    private EqualPrincipalAndFeeAndWarrantyFeeService equalPrincipalAndFeeAndWarrantyFeeService;

    @Override
    public List<LendTrialResp> getLendTrialList(LendTrialReq lendTrialReq) {
        List<LendTrialResp> lendTrialResps = equalPrincipalAndFeeAndWarrantyFeeService.getLendTrialList(lendTrialReq);
        return syncPlanWithBank(lendTrialResps,lendTrialReq.getBankStageOrderBo());
    }

    private List<LendTrialResp> syncPlanWithBank(List<LendTrialResp> lendTrialResps, BankStageOrderBo bankOrderInfoBo) {
        List<LendTrialResp> lendTrialRespList = Lists.newArrayList();
//        Preconditions.checkNotNull(bankOrderInfoBo,"资金方分期明细不能为空");
        // 试算时无法传入资方明细，去掉强制校验
        if (bankOrderInfoBo == null) {
            return lendTrialResps;
        }
        List<BankStagePlanBo> bankStagePlanInfoBos = bankOrderInfoBo.getStagePlans();
        for (final LendTrialResp lendTrialResp : lendTrialResps) {
            LendTrialResp realLendTrialResp = getBankStagePlanInfoBo(bankStagePlanInfoBos, lendTrialResp);
            lendTrialRespList.add(realLendTrialResp);
        }
        return lendTrialRespList;
    }

    private LendTrialResp getBankStagePlanInfoBo(List<BankStagePlanBo> bankStagePlanBos, LendTrialResp lendTrialResp) {

        BankStagePlanBo bankStagePlanInfoBo = bankStagePlanBos.stream().filter((b -> lendTrialResp.getStage().equals(b.getStageNo()))).findFirst().orElse(null);
        Preconditions.checkNotNull(bankStagePlanInfoBo,"分期异常，资金方无对应分期");

        int changePrincipal = calcAmount(lendTrialResp.getPrincipal(),bankStagePlanInfoBo.getPrincipal());
        int changeFee = calcAmount(lendTrialResp.getFee(),bankStagePlanInfoBo.getInterest());
        int changeTotalAmount = changePrincipal + changeFee;
        int changeWarrantyFee = calcChangeWarrantyFee(lendTrialResp.getWarrantyFee(), changeTotalAmount);

        int realPrincipal = lendTrialResp.getPrincipal() + changePrincipal;
        int realFee = lendTrialResp.getFee() + changeFee;
        int realWarranty = nullToZeroInt(lendTrialResp.getWarrantyFee()) + changeWarrantyFee;
        int totalAmount = realPrincipal + realFee + realWarranty;

        lendTrialResp.setPrincipal(realPrincipal);
        lendTrialResp.setOriginalPrincipal(realPrincipal);
        lendTrialResp.setFee(realFee);
        lendTrialResp.setOriginalFee(realFee);
        lendTrialResp.setWarrantyFee(realWarranty);
        lendTrialResp.setOriginalWarrantyFee(realWarranty);

        lendTrialResp.setTotalAmt(totalAmount);
        lendTrialResp.setRepayDay(bankStagePlanInfoBo.getRepayDate());

        return lendTrialResp;
    }

    private int calcChangeWarrantyFee(Integer warrantyFee, int changeTotalAmount) {
        int changeWarrantyFee;
        int originalWarrantyFee = nullToZeroInt(warrantyFee);
        if (changeTotalAmount < originalWarrantyFee) {
            changeWarrantyFee = 0 - changeTotalAmount;
        } else {
            changeWarrantyFee = 0 - originalWarrantyFee;
        }
        return changeWarrantyFee;
    }

    @Override
    public CalculationMethodEnum fitMethodName() {
        return CalculationMethodEnum.SYNC_WITH_BANK_AND_WARRANTY_FEE;
    }
}
