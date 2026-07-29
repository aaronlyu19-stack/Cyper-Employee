package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialCheckService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 还款金额校验
 * 上游传入的还款金额 不能大于 还款试算金额
 *
 * 线上还款： RE传入的金额不能小于资方试算金额，否则报错
 * 线下还款： 无需校验
 */
@Service
@SupportBank(value = BankEnum.NCBANK,supportBanks = {BankEnum.ZXBANK, BankEnum.ZXXWDBANK,BankEnum.MEIZHOUBANK,BankEnum.NCXWDBANK,BankEnum.MSFUND,BankEnum.NYCFC})
public class NcbankRepayTrailAmountCheckServiceImpl implements IRepayTrialCheckService {

    @Override
    public boolean repayTrialCheck(RepayTransBo repayTransBo, RepayTrialResp repayTrialResp) {
        // 试算结果不成功，不做金额校验
        if (Objects.isNull(repayTrialResp) || !Objects.equals(StatusEnum.SUCCESS, repayTrialResp.getStatus())) {
            return true;
        }

        //线下还款，不做金额校验
        if (!Objects.equals(repayTransBo.getTransType(), TransType.REPAY.name())){
            return true;
        }

        // RE还款总金额 < 资方试算金额，则还款失败
        if (!Objects.isNull(repayTrialResp.getTrialAmount()) &&
                repayTransBo.getRepayReq().getRepayTotal() < repayTrialResp.getTrialAmount().intValue()) {
            putRepayTrialCheckResult(repayTrialResp, "RE传入的扣款总金额小于资方试算金额");
            return false;
        }

        return true;
    }
}
