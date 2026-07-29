package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialCheckService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 还款金额一致性校验
 * 还款试算金额==上游传入的还款金额
 *
 * @author liuchenglong
 * @date 2022/07/28/11:12
 */
@Service
public class RepayTrailAmountConsistencyCheckServiceImpl implements IRepayTrialCheckService {

    @Override
    public boolean repayTrialCheck(RepayTransBo repayTransBo, RepayTrialResp repayTrialResp) {
        // 试算结果不成功，不做金额校验
        if (Objects.isNull(repayTrialResp) || !Objects.equals(StatusEnum.SUCCESS, repayTrialResp.getStatus())) {
            return true;
        }

        // 上游还款总金额 != 资方试算金额，则还款失败
        if (Objects.isNull(repayTrialResp.getTrialAmount()) ||
                repayTransBo.getRepayReq().getRepayTotal() != repayTrialResp.getTrialAmount().intValue()) {
            putRepayTrialCheckResult(repayTrialResp, "RE传入的扣款总金额与资方试算金额不一致");
            return false;
        }

        return true;
    }
}
