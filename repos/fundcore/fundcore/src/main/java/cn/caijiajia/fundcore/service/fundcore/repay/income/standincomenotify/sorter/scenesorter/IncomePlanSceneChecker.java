package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.sorter.scenesorter;

import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import org.apache.commons.lang3.tuple.Pair;

/**
 * @desc ：入账分期场景过滤
 * @auth ：majc
 * @date ：2023/10/30
 **/
public interface IncomePlanSceneChecker {


    Pair<Boolean,Boolean> checkAbleIncomeByOrder(StandIncomeNotifyContext context);

    Pair<Boolean,Boolean> checkAbleIncomeByPlan(StandIncomeNotifyContext.StageIncomePlanBo stageIncomePlanBo, StandIncomeNotifyContext context);


    boolean support(StandIncomeNotifyContext context);

}
