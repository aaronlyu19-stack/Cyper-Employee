package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialCheckService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.stereotype.Service;

/**
 * @author machi
 */
@SupportBank(value = BankEnum.ZBBANK, supportBanks = {BankEnum.SNBANK,BankEnum.AIBANK,BankEnum.AIBANKDCP})
@Service
public class FundStandardRepayTrialCheckService implements IRepayTrialCheckService {

    /**
     * 还款试算金额校验
     *
     * @param repayTransBo
     * @param repayTrialResp
     * @return
     */
    @Override
    public boolean repayTrialCheck(RepayTransBo repayTransBo, RepayTrialResp repayTrialResp) {

        // 上游还款总金额 < 资方试算金额，则还款失败
        if (repayTransBo.getRepayReq().getRepayTotal() < repayTrialResp.getTrialAmount().intValue()) {
            putRepayTrialCheckResult(repayTrialResp, "RE扣款总金额小于资方试算金额");
            return false;
        }

        return true;
    }
}
