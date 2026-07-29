package cn.caijiajia.fundcore.service.fundcore.settle;

import cn.caijiajia.bankgateway.common.bo.FundCanSettleReq;
import cn.caijiajia.bankgateway.common.bo.FundCanSettleResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static cn.caijiajia.loanutil.enums.BankEnum.FUQICBHB;
import static cn.caijiajia.loanutil.enums.BankEnum.FUQICEB;

@SupportBank(value = FUQICEB, supportBanks = {FUQICBHB})
@Service
public class FuqiCommonSettleAmountService extends FuqiSettleAmountService {
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    protected void getFundCanSettleAmount0(FundCanSettleResp fundCanSettleResp, FundCanSettleReq fundCanSettleReq, ClaimsFlag claimsFlag) {
        List<StagePlan> stagePlanByStageOrderNo = stagePlanService.getStagePlanByStageOrderNo(fundCanSettleReq.getOrderNo());
        for (StagePlan stagePlan : stagePlanByStageOrderNo) {
            if (Boolean.TRUE.equals(stagePlan.getIsMargin())) {
                claimsFlag.claims = true;
                return;
            }
        }
    }
}
