package cn.caijiajia.fundcore.constant.exception;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.constant.ErrorResponse;

/**
 * Created by zhanghao on 2019/6/13.
 */
public class CommonExceptionFactory {

    /**
     * 正常还款
     */
    // 应还日部分还款
    public static CjjClientException duePartRepayException = new CjjClientException(ErrorResponse.DUE_PART_REPAY_CODE, ErrorResponse.DUE_PART_REPAY_MSG);
    // 应还日还款
    public static CjjClientException dueRepayException = new CjjClientException(ErrorResponse.DUE_REPAY_CODE, ErrorResponse.DUE_REPAY_MSG);


    /**
     * 提前还款
     */
    //借款日还款
    public static CjjClientException repayInPayDayException = new CjjClientException(ErrorResponse.PAY_DATE_NOT_SUPPORT_REPAY_CODE, ErrorResponse.PAY_DATE_NOT_SUPPORT_REPAY_MSG);

    //提前还款
    public static CjjClientException repayAdvanceException = new CjjClientException(ErrorResponse.REPAY_ADVANCE_CODE, ErrorResponse.REPAY_ADVANCE_MSG);

    // 提前部分还款
    public static CjjClientException earlyPartRepayException = new CjjClientException(ErrorResponse.PART_REPAY_CODE, ErrorResponse.PART_REPAY_MSG);

    /**
     * 提前结清还款
     */
    //提前结清还款
    public static CjjClientException settleAdvanceRepayException = new CjjClientException(ErrorResponse.SETTLE_ADVANCE_CODE, ErrorResponse.SETTLE_ADVANCE_MSG);

    // 提前还当期后提前结清
    public static CjjClientException earlySettleAfterRepayAdvanceException = new CjjClientException(ErrorResponse.EARLY_SETTLE_AFTER_REPAY_ADVANCE_CODE, ErrorResponse.EARLY_SETTLE_AFTER_REPAY_ADVANCE_MSG);

    //还款日结清
    public static CjjClientException dueSettleException = new CjjClientException(ErrorResponse.DUE_SETTLE_CODE, ErrorResponse.DUE_SETTLE_MSG);

    // 最后一期提前结清
    public static CjjClientException earlySettleOnLastPlan = new CjjClientException(ErrorResponse.EARLY_SETTLE_ON_LAST_PLAN_CODE, ErrorResponse.EARLY_SETTLE_ON_LAST_PLAN_MSG);

    /**
     * 逾期还款
     */
    //结清不允许包含逾期分期
    public static CjjClientException SETTLE_MIX_OVER_DUE = new CjjClientException(ErrorResponse.SETTLE_MIX_OVER_DUE_CODE, ErrorResponse.SETTLE_MIX_OVER_DUE_MSG);

    //代偿分期未先还款
    public static CjjClientException overdueMixRepayException = new CjjClientException(ErrorResponse.COMPENSATED_STAGE_NOT_REPAY_CODE, ErrorResponse.COMPENSATED_STAGE_NOT_REPAY_MASSAGE);

    //请先把宽限期内的订单分期还清
    public static CjjClientException overdueMarginedMixRepayException = new CjjClientException(ErrorResponse.OVERDUE_MARGINED_MIX_CODE, ErrorResponse.OVERDUE_MARGINED_MIX_MSG);

    // 逾期还款（单期）
    public static CjjClientException overdueRepayException = new CjjClientException(ErrorResponse.OVER_DUE_SINGLE_REPAY_CODE, ErrorResponse.OVER_DUE_SINGLE_REPAY_MSG);

    // 逾期多期一笔还
    public static CjjClientException multiOverdueRepayInOneException = new CjjClientException(ErrorResponse.MULTI_OVER_DUE_REPAY_IN_ONE_CODE, ErrorResponse.MULTI_OVER_DUE_REPAY_IN_ONE_MSG);
    // 逾期部分还款
    public static CjjClientException partOverDueRepayException = new CjjClientException(ErrorResponse.PART_OVER_DUE_REPAY_CODE, ErrorResponse.PART_OVER_DUE_REPAY_MSG);
    // 逾期非逾期一笔还
    public static CjjClientException overDueNormalRepayInOneException = new CjjClientException(ErrorResponse.OVER_DUE_NORMAL_REPAY_IN_ONE_CODE, ErrorResponse.OVER_DUE_NORMAL_REPAY_IN_ONE_MSG);

    /**
     * 多期提前还款
     */

    //多分期还款
    public static CjjClientException multiStageRepayException = new CjjClientException(ErrorResponse.REPAY_MULTIPLE_CODE, ErrorResponse.REPAY_MULTIPLE_MSG);
    //多订单还款
    public static CjjClientException multiOrderRepayException = new CjjClientException(ErrorResponse.UNSUPPORT_MULIT_ORDER_REPAY_CODE, ErrorResponse.UNSUPPORT_MULIT_ORDER_REPAY_MSG);


    /**
     * 其他异常
     */
    // 灵活还款-剩余本金最小金额要求
    public static CjjClientException flexibleRepayResidualPrincipalMinAmountException = new CjjClientException(ErrorResponse.FLEXIBLE_REPAY_REMAIN_PRINCIPAL_MIN_AMOUNT_CODE, ErrorResponse.FLEXIBLE_REPAY_REMAIN_PRINCIPAL_MIN_AMOUNT_MSG);
    // 灵活还款-还款最小金额要求
    public static CjjClientException flexibleRepayMinRepayAmountException = new CjjClientException(ErrorResponse.FLEXIBLE_REPAY_MIN_AMOUNT_CODE, ErrorResponse.FLEXIBLE_REPAY_MIN_AMOUNT_MSG);
    // job执行异常
    public static CjjClientException jobExecuteException = new CjjClientException(ErrorResponse.JOB_EXECUTE_EXCEPTION_CODE, ErrorResponse.JOB_EXECUTE_EXCEPTION_MSG);
    // 系统异常
    public static CjjClientException systemException = new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE, ErrorResponse.SYSTEM_ERROR_MSG);
    // 请求参数错误
    public static CjjClientException requestValidException = new CjjClientException(ErrorResponse.REQ_PARAM_ERROR_CODE, ErrorResponse.REQ_PARAM_ERROR_MSG);
    // 找不到订单
    public static CjjClientException orderNotFoundException = new CjjClientException(ErrorResponse.NOT_FOUND_STAGE_ORDER_CODE, ErrorResponse.NOT_FOUND_STAGE_ORDER_MSG);
    // 找不到人行记录
    public static CjjClientException creditPortraitNotFoundException = new CjjClientException(ErrorResponse.NOT_FOUND_CREDIT_PORTRAIT_CODE, ErrorResponse.NOT_FOUND_CREDIT_PORTRAIT_MSG);
    // 找不到授信信息
    public static CjjClientException creditNotFountException = new CjjClientException(ErrorResponse.CREDIT_NOT_FOUND_CODE, ErrorResponse.CREDIT_NOT_FOUND_MSG);
    // 找不到分期
    public static CjjClientException stagePlanNotFoundException = new CjjClientException(ErrorResponse.NOT_FOUND_STAGE_ORDER_CODE, ErrorResponse.NOT_FOUND_STAGE_ORDER_MSG);


    //当日多次还款
    public static CjjClientException curDateNoSupportRepay = new CjjClientException(ErrorResponse.CUR_DATE_NO_SUPPORT_REPAY_CODE, ErrorResponse.CUR_DATE_NO_SUPPORT_REPAY_ERROR_MSG);
    //订单已逾期，不允许结清
    public static CjjClientException OVER_DUE_SETTLE_EXCEPTION = new CjjClientException(ErrorResponse.OVER_DUE_SETTLE_CODE, ErrorResponse.OVER_DUE_SETTLE_MSG);


    //还款计划同步失败
    public static CjjClientException syncRepayPlanException = new CjjClientException(ErrorResponse.REPAY_PLAN_SYNC_ERROR_CODE, ErrorResponse.REPAY_PLAN_SYNC_ERROR_MSG);
    //不支持逾期多期时单期还款
    public static CjjClientException settleAllOverdueStageException = new CjjClientException(ErrorResponse.SETTLE_ALL_OVERDUE_STAGE_CODE, ErrorResponse.SETTLE_ALL_OVERDUE_STAGE_MSG);
    // 跳期还款
    public static CjjClientException skipPlanException = new CjjClientException(ErrorResponse.SKIP_PLAN_ERROR_CODE, ErrorResponse.SKIP_PLAN_ERROR_MSG);

    //宽限期与非宽限期一起还款
    public static CjjClientException NOT_PERIOD_MIX_EXCEPTION = new CjjClientException(ErrorResponse.NOT_PERIOD_MIX_CODE, ErrorResponse.NOT_PERIOD_MIX_MSG);

    // 三方分账金额大于用户还款金额
    public static CjjClientException bankAmountGtRepayAmountException = new CjjClientException(ErrorResponse.BANK_AMOUNT_GT_REPAY_AMOUNT_ERROR_CODE, ErrorResponse.BANK_AMOUNT_GT_REPAY_AMOUNT_ERROR_MSG);
    // 前面存在未同步资方还款信息
    public static CjjClientException existUnSyncRepayInfoException = new CjjClientException(ErrorResponse.EXIST_UNSYNC_REPAY_ERROR_CODE, ErrorResponse.EXIST_UNSYNC_REPAY_ERROR_MSG);
    // 未找到相关配置信息
    public static CjjClientException notfoundConfigException = new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE, ErrorResponse.NOT_FOUND_CONFIG_MSG);

    // 回调处理失败
    public static CjjClientException callbackHandleException = new CjjClientException(ErrorResponse.CALLBACK_ERROR_CODE, ErrorResponse.CALLBACK_ERROR_MSG);
    // 还款交易资方状态已payoff
    public static CjjClientException fundStatusIsPayoff = new CjjClientException(ErrorResponse.PLAN_IS_PAY_OFF, ErrorResponse.PLAN_IS_PAY_OFF_MSG);

    // 超放流程处理失败
    public static CjjClientException ultraOrderProcessException = new CjjClientException(ErrorResponse.ULTRA_ORDER_FIX_ERROR_CODE, ErrorResponse.ULTRA_ORDER_FIX_ERROR_MSG);

    // 未绑还款卡
    public static CjjClientException NOT_BIND_REPAY_CARD_EXCEPTION = new CjjClientException(ErrorResponse.NOT_BIND_REPAY_CARD_CODE, ErrorResponse.NOT_BIND_REPAY_CARD_MSG);

    // 试算失败
    public static CjjClientException repayTrialFailException = new CjjClientException(ErrorResponse.REPAY_TRIAL_FAIL_CODE, ErrorResponse.REPAY_TRIAL_FAIL_MSG);
    // 还款提交金额小于资方试算金额
    public static CjjClientException repayAmountLessFundTrialAmountException = new CjjClientException(ErrorResponse.REPAY_AMOUNT_LESS_FUND_TRIAL_AMOUNT_CODE, ErrorResponse.REPAY_AMOUNT_LESS_FUND_TRIAL_AMOUNT_MSG);
    // 已过切扣时间，还款失败
    public static CjjClientException cutDeductDaysException = new CjjClientException(ErrorResponse.CUT_DEDUCT_DAYS_CODE, ErrorResponse.CUT_DEDUCT_DAYS_MSG);
    // 包含对资结清分期
    public static CjjClientException fundStatusIsPayoffException = new CjjClientException(ErrorResponse.FUND_STATUS_IS_PAY_OFF_CODE, ErrorResponse.FUND_STATUS_IS_PAY_OFF_MSG);
    // 还款提交金额大于资方试算金额
    public static CjjClientException repayAmountGreaterFundTrialAmountException = new CjjClientException(ErrorResponse.REPAY_AMOUNT_GREATER_FUND_TRIAL_AMOUNT_CODE, ErrorResponse.REPAY_AMOUNT_GREATER_FUND_TRIAL_AMOUNT_MSG);
    // 还款提交金额等于资方试算金额
    public static CjjClientException repayAmountEqualFundTrialAmountException = new CjjClientException(ErrorResponse.REPAY_AMOUNT_EQUAL_FUND_TRIAL_AMOUNT_CODE, ErrorResponse.REPAY_AMOUNT_EQUAL_FUND_TRIAL_AMOUNT_MSG);

    // 订单打了预债转标或债转标，还款失败
    public static CjjClientException debtTransferException = new CjjClientException(ErrorResponse.DEBT_TRANSFER_CHECK_ERROR_CODE, ErrorResponse.DEBT_TRANSFER_CHECK_ERROR_MSG);
}



