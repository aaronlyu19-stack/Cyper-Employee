package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.preprocessor.sceneprehandler;

import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeScenePreType;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeStageSceneType;

/**
 *  @desc  ：分期计划过滤器
 *      针对各个场景的分期计划，进行分类过滤，便于区分其还款性质
 *  @auth  ：majc
 *  @date  ：2023/9/21
 **/
public interface IncomeScenePreHandler {

    void hand(StandIncomeNotifyContext context);

    boolean support(StandIncomeNotifyContext context);
    StandIncomeScenePreType preType();


}
