package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeHandlerType;

/**
 * @desc ：基础入账模型
 * @auth ：majc
 * @date ：2023/9/15
 **/
public interface BaseStandIncomeNotifyHandler {


    /**
     * 是否支持该场景
     *
     * @param context
     * @return
     */
    boolean support(StandIncomeNotifyContext context, IncomeNotify oriReq);

    /**
     * 执行
     *
     * @param context
     */
    default boolean preCheck(StandIncomeNotifyContext context, IncomeNotify oriReq) {
        return true;
    }

    /**
     * 执行
     *
     * @param context
     */
    void execute(StandIncomeNotifyContext context, IncomeNotify oriReq);

    boolean ifBase();

    StandIncomeHandlerType handlerType();


}
