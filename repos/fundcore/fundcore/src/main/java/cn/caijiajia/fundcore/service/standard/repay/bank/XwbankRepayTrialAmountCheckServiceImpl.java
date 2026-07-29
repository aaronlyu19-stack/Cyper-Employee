package cn.caijiajia.fundcore.service.standard.repay.bank;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialCheckService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author liuchenglong
 * @date 2023/05/17/17:10
 */
@SupportBank(value = BankEnum.XWBANK)
@Service
public class XwbankRepayTrialAmountCheckServiceImpl implements IRepayTrialCheckService {

    @Override
    public boolean repayTrialCheck(RepayTransBo repayTransBo, RepayTrialResp repayTrialResp) {
        // 试算结果不成功，不做金额校验
        if (Objects.isNull(repayTrialResp) || !Objects.equals(StatusEnum.SUCCESS, repayTrialResp.getStatus())) {
            return true;
        }

        if (Objects.equals(repayTransBo.getAssetId(), "XWBANK_YLC")) {
            return amountMustEqual(repayTransBo, repayTrialResp);
        }

        return amountLessThanTrialAmount(repayTransBo, repayTrialResp);
    }

    private boolean amountMustEqual(RepayTransBo repayTransBo, RepayTrialResp repayTrialResp) {
        // 上游还款总金额 != 资方试算金额，则还款失败
        if (Objects.isNull(repayTrialResp.getTrialAmount()) ||
                repayTransBo.getRepayReq().getRepayTotal() != repayTrialResp.getTrialAmount().intValue()) {
            putRepayTrialCheckResult(repayTrialResp, "RE传入的扣款总金额与资方试算金额不一致");
            return false;
        }

        return true;
    }

    private boolean amountLessThanTrialAmount(RepayTransBo repayTransBo, RepayTrialResp repayTrialResp) {
        // 上游还款总金额 < 资方试算金额，则还款失败
        if (repayTransBo.getRepayReq().getRepayTotal() < repayTrialResp.getTrialAmount().intValue()) {
            putRepayTrialCheckResult(repayTrialResp, "RE扣款总金额小于资方试算金额");
            return false;
        }

        return true;
    }
}