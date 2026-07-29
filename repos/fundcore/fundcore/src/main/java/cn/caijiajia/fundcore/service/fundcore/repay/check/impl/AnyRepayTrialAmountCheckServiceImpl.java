package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialCheckService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;

/**
 * 灵活还款还款金额检查
 * 上游传入的还款金额 不能小于 还款试算返回的银行计提利息+0.01
 */
@Service
@SupportBank(value = BankEnum.FMBANK)
public class AnyRepayTrialAmountCheckServiceImpl implements IRepayTrialCheckService {
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public boolean repayTrialCheck(RepayTransBo repayTransBo, RepayTrialResp repayTrialResp) {
        // 试算结果不成功，不做金额校验
        if (Objects.isNull(repayTrialResp) || !Objects.equals(StatusEnum.SUCCESS, repayTrialResp.getStatus())) {
            return true;
        }

        // 灵活还款 上游还款总金额 < 资方试算银行计提利息+0.01，则还款失败
        if (!Objects.isNull(repayTrialResp.getInterest()) &&
                AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(repayTransBo.getAssetId()) &&
                isAnyRepay(repayTransBo) &&
                repayTransBo.getRepayReq().getRepayTotal() < (repayTrialResp.getInterest().intValue() + 0.01)) {
            putRepayTrialCheckResult(repayTrialResp, "RE传入的扣款总金额小于资方银行计提利息+0.01");
            return false;
        }

        return true;
    }

    public boolean isAnyRepay(RepayTransBo repayTransBo) {
        RepayReq repayReq = repayTransBo.getRepayReq();
        repayTransBo.getStagePlanNos();
        Boolean settle = Optional.of(repayReq.getExt()).map(map -> map.getBoolean("settle")).orElse(false);
        StagePlan stagePlan = stagePlanService.getStagePlan(repayReq.getOrderNo(), Collections.min(repayTransBo.getStageNoList()));
        if (!settle && DateUtils.compareDate(stagePlan.getRepayDate(), new Date()) > 0) {
            return true;
        }
        return false;
    }
}