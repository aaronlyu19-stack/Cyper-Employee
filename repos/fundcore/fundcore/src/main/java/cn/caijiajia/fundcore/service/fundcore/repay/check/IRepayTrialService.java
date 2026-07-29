package cn.caijiajia.fundcore.service.fundcore.repay.check;

import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.loanutil.enums.BankEnum;

import java.util.List;

/**
 * Created by wangzhiwei on 2019/9/6.
 */
public interface IRepayTrialService {
    Integer getRepayTrial(String stageOrderNo);

    BankEnum getBank();

    default Integer getRepayTrial(StageOrder stageOrder, List<RepayPlanStoreResult.RepayPlan> fundPlans) {
        return 0;
    }
}
