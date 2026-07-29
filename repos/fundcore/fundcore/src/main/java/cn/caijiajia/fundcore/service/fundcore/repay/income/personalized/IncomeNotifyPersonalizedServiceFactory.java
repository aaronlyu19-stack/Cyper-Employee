package cn.caijiajia.fundcore.service.fundcore.repay.income.personalized;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 入账通知个性化操作接口工厂
 *
 * @author liuchenglong
 * @date 2022/04/25/15:26
 */
@Component
public class IncomeNotifyPersonalizedServiceFactory {

    @Autowired
    private DefaultIncomeNotifyPersonalizedServiceImpl defaultService;
    @Autowired
    private List<IFundStandardIncomeNotifyPersonalizedService> services;

    public Integer queryFundSettleTrialAmount(IncomeNotify incomeNotify, IncomeNotify.NotifyPlan notifyPlan, StageOrder order) {
        return getIncomeNotifyPersonalizedService(incomeNotify.getBank()).queryFundSettleTrialAmount(incomeNotify, notifyPlan, order);
    }

    public TransLog getFileRepayTransLog(IncomeNotify incomeNotify, StageOrder order) {
        return getIncomeNotifyPersonalizedService(incomeNotify.getBank()).getFileRepayTransLog(incomeNotify, order);
    }
    public boolean isPersonalizedHold(IncomeNotify incomeNotify, List<StagePlan> stagePlans, List<String> checkItems) {
        BankEnum bankEnum = BankEnum.valueOf(incomeNotify.getBank());
        return ServiceSupportUtils.getAnalysisService(services, bankEnum, defaultService).isPersonalizedHold(incomeNotify, stagePlans,checkItems);
    }

    public IFundStandardIncomeNotifyPersonalizedService getIncomeNotifyPersonalizedService(String bank) {
        return ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(bank), defaultService);
    }

    public String queryFundRepayInfo(IncomeNotify incomeNotify, IncomeNotify.NotifyPlan notifyPlan, StageOrder order) {
        return getIncomeNotifyPersonalizedService(incomeNotify.getBank()).queryFundRepayInfo(incomeNotify, notifyPlan, order);
    }

    public boolean noNeedIncome(IncomeNotify incomeNotify, StageOrder order) {
        return getIncomeNotifyPersonalizedService(incomeNotify.getBank()).noNeedIncome(incomeNotify, order);
    }

    public void updateStagePlanFundStatus(IncomeNotify incomeNotify, StageOrder order) {
        getIncomeNotifyPersonalizedService(incomeNotify.getBank()).updateStagePlanFundStatus(incomeNotify, order);
    }

    public Boolean isOnlineByChannel(IncomeNotify incomeNotify) {
        return getIncomeNotifyPersonalizedService(incomeNotify.getBank()).isOnlineByChannel(incomeNotify);
    }

    public void filterIsMarginPlanPersonalizedHandler(String bank, List<StagePlan> stagePlans, Integer gracePeriod, IncomeNotify incomeNotify) {
        getIncomeNotifyPersonalizedService(bank).filterIsMarginPlanPersonalizedHandler(stagePlans, gracePeriod, incomeNotify);
    }

    public void beforeHbIncomeProcess(StandIncomeNotifyContext context, IncomeNotify oriReq) {
        getIncomeNotifyPersonalizedService(context.getBank()).beforeHbIncomeProcess(context, oriReq);
    }
}
