package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayTrial.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductRepayTrialCheckModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayTrial.IRepayTrialCheck;
import org.springframework.stereotype.Service;

import java.util.Objects;

import static cn.caijiajia.fundconfig.common.workshop.constant.RepayTrialHandleRuleEnum.FUNDCORE_SET_FAIL;

/**
 * Created by huangshimin on 2024/2/29.
 */
@Service
public class RepayAmountFundTrialAmountCheck implements IRepayTrialCheck {
    @Override
    public void repayCheck(RepayTransBo repayTransBo, FundDeductRepayTrialCheckModule fundDeductRepayTrialCheckModule) {
        String amountLessThanTrialAmountRule = fundDeductRepayTrialCheckModule.getAmountLessThanTrialAmountRule();
        String amountGreaterThanTrialAmountRule = fundDeductRepayTrialCheckModule.getAmountGreaterThanTrialAmountRule();
        String amountEqualTrialAmountRule = fundDeductRepayTrialCheckModule.getAmountEqualTrialAmountRule();

        if (Objects.nonNull(repayTransBo.getRepayTrialResp()) && repayTransBo.getRepayTrialResp().getTrialAmount() != null) {
            if (repayTransBo.getRepayReq().getRepayTotal() < repayTransBo.getRepayTrialResp().getTrialAmount().intValue()
                    && FUNDCORE_SET_FAIL.name().equals(amountLessThanTrialAmountRule)) {
                throw CommonExceptionFactory.repayAmountLessFundTrialAmountException;
            }
            if (repayTransBo.getRepayReq().getRepayTotal() > repayTransBo.getRepayTrialResp().getTrialAmount().intValue()
                    && FUNDCORE_SET_FAIL.name().equals(amountGreaterThanTrialAmountRule)) {
                throw CommonExceptionFactory.repayAmountGreaterFundTrialAmountException;
            }
            if (repayTransBo.getRepayReq().getRepayTotal() == repayTransBo.getRepayTrialResp().getTrialAmount().intValue()
                    && FUNDCORE_SET_FAIL.name().equals(amountEqualTrialAmountRule)) {
                throw CommonExceptionFactory.repayAmountEqualFundTrialAmountException;
            }
        }

    }

    @Override
    public RepayTrialSceneType scene() {
        return RepayTrialSceneType.REPAY_AMOUNT_FUND_TRIAL_AMOUNT;
    }
}
