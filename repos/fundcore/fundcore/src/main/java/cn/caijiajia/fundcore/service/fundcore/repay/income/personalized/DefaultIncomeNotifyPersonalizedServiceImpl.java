package cn.caijiajia.fundcore.service.fundcore.repay.income.personalized;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 默认入账通知个性化处理
 *
 * @author liuchenglong
 * @date 2022/04/25/15:24
 */
@Service
public class DefaultIncomeNotifyPersonalizedServiceImpl implements IFundStandardIncomeNotifyPersonalizedService {

    @Override
    public Integer queryFundSettleTrialAmount(IncomeNotify incomeNotify, IncomeNotify.NotifyPlan notifyPlan, StageOrder order) {
        return null;
    }
    @Override
    public boolean isPersonalizedHold(IncomeNotify incomeNotify, List<StagePlan> stagePlans, List<String> checkItems) {
        return false;
    }

}
