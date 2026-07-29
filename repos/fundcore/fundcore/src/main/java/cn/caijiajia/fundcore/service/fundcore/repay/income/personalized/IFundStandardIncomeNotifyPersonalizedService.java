package cn.caijiajia.fundcore.service.fundcore.repay.income.personalized;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;

import java.util.List;

/**
 * 标准还款个性化处理接口
 *
 * @author liuchenglong
 * @date 2022/04/25/15:12
 */
public interface IFundStandardIncomeNotifyPersonalizedService {

    default Integer queryFundSettleTrialAmount(IncomeNotify incomeNotify, IncomeNotify.NotifyPlan notifyPlan, StageOrder order) {
        return null;
    }

    default TransLog getFileRepayTransLog(IncomeNotify incomeNotify, StageOrder order) {
        return null;
    }

    /**
     * @param incomeNotify
     * @param stagePlans
     * @param checkItems
     * @return
     */
    default boolean isPersonalizedHold(IncomeNotify incomeNotify, List<StagePlan> stagePlans, List<String> checkItems){
        return false;
    };

    default String queryFundRepayInfo(IncomeNotify incomeNotify, IncomeNotify.NotifyPlan notifyPlan, StageOrder order) {
        return null;
    }

    default void updateStagePlanFundStatus(IncomeNotify incomeNotify, StageOrder order) {
    }

    default Boolean noNeedIncome(IncomeNotify incomeNotify,StageOrder order) {
        return false;
    }


    default Boolean isOnlineByChannel(IncomeNotify incomeNotify) {
        return null;
    }

    default void filterIsMarginPlanPersonalizedHandler(List<StagePlan> stagePlans,  Integer gracePeriod, IncomeNotify incomeNotify) {

    }

    default void beforeHbIncomeProcess(StandIncomeNotifyContext context, IncomeNotify oriReq) {

    }
}
