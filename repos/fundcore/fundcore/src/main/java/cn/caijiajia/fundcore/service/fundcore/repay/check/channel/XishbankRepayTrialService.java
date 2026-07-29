package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 锡商银行提前结清还款试算
 *
 * @author wangjingyuan
 * @date 2020-05-27 16:53
 */
@Component
@SupportBank(value = BankEnum.XISHBANK, supportBanks = {BankEnum.DYCCB, BankEnum.QINNOBANK, BankEnum.XISHANG})
public class XishbankRepayTrialService implements IRepayTrialService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CommonRepayTrialService commonRepayTrialService;
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public Integer getRepayTrial(String stageOrderNo) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);

        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(order.getFund())
                .loanNo(order.getLoanReceiptNo())
                .principal(getFundUnRepaiedPlansTotalPrincipal(stageOrderNo))
                .settle(true)
                .uid(order.getUid())
                .build();
        RepayTrialResp repayTrialResp = commonRepayTrialService.repayTrialV2(repayTransBo);
        if (repayTrialResp != null && StatusEnum.SUCCESS.equals(repayTrialResp.getStatus())) {
            return repayTrialResp.getTrialAmount().intValue();
        }
        return null;
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.XISHBANK;
    }

    private Integer getFundUnRepaiedPlansTotalPrincipal(String orderNo) {
        return stagePlanService.getStagePlanByStageOrderNo(orderNo).stream().filter(stagePlan -> !StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus())).mapToInt(StagePlan::getPrincipal).sum();
    }
}
