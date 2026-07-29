package cn.caijiajia.fundcore.service.fundcore.repay.income.personalized;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.channel.YillionRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.FundStrandIncomeNotifyPushService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Created by huangshimin on 2022-04-29.
 */
@Service
@SupportBank(BankEnum.SNCFC)
public class SncfcIncomeNotifyPersonalizedServiceImpl implements IFundStandardIncomeNotifyPersonalizedService {

    @Autowired
    private YillionRepayTrialService repayTrialService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private FundStrandIncomeNotifyPushService fundStrandIncomeNotifyPushService;



    @Override
    public Integer queryFundSettleTrialAmount(IncomeNotify incomeNotify, IncomeNotify.NotifyPlan notifyPlan, StageOrder order) {
        Integer earlySettleAmount = 0;
        if (order.getTotalStage().equals(notifyPlan.getStageNo())) {
            Integer stageNo = incomeNotify.getNotifyPlans().get(0).getStageNo();
            StagePlan firstPlan = stagePlanService.getStagePlanByStage(order.getStageOrderNo(), stageNo);
            if (DateUtils.compareDate(incomeNotify.getRepaymentDate(), firstPlan.getRepayDate()) <= 0) {
                earlySettleAmount = incomeNotify.getNotifyPlans().size() == 1
                        && stageNo.equals(order.getTotalStage())
                        && DateUtils.compareDate(incomeNotify.getRepaymentDate(), firstPlan.getRepayDate()) == 0 ? 0 : repayTrialService.getRepayTrial(incomeNotify.getStageOrderNo());
            }
        }

        if (earlySettleAmount == null) {
            throw new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, ErrorResponse.REPAY_ERROR_MSG);
        }

        return earlySettleAmount;
    }

    @Override
    public TransLog getFileRepayTransLog(IncomeNotify incomeNotify, StageOrder order) {
        return fundStrandIncomeNotifyPushService.buildTransLog(incomeNotify, order, false, TransResultStatus.SUCCESS.name());
    }
}
