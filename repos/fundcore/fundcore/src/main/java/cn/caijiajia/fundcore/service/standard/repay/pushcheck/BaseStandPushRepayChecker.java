package cn.caijiajia.fundcore.service.standard.repay.pushcheck;

import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.pushcheck.StandPushRepayCheckerContext;
import cn.caijiajia.fundcore.enums.repay.pushcheck.StandPushRepayCheckerType;

/**
 * @desc ：基础入账模型
 * @auth ：majc
 * @date ：2023/9/15
 **/
public interface BaseStandPushRepayChecker {

    /**
     * 是否支持该场景
     *
     * @param context
     * @return
     */
    boolean support(StandPushRepayCheckerContext context, RepayTransBo repayTransBo);

    /**
     * 执行
     *
     * @param context
     */
    boolean check(StandPushRepayCheckerContext context, RepayTransBo repayTransBo);

    StandPushRepayCheckerType checkerType();


}
