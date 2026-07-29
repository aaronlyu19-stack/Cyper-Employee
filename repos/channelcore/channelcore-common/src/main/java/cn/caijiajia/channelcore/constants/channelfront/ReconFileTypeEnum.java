package cn.caijiajia.channelcore.constants.channelfront;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 对账文件类型
 * @author wuxiaoxing
 * @date 2024/6/14 14:08
 */
@Getter
@AllArgsConstructor
public enum ReconFileTypeEnum {
    LEND_FILE("lendFile","借款文件"),
    REPAY_FILE("repayFile","还款文件"),
    COMPENSATION_FILE("compensationFile","代偿文件"),
    BUY_BACK_FILE("buyBackFile","回购文件"),
    SUB_BUY_BACK_FILE("subBuyBackFile","子回购文件"),
    SUB_LEND_FILE("subLendFile","子借款文件"),
    SUB_REPAY_FILE("subRepayFile","子还款文件"),
    SUB_COMPENSATION_FILE("subCompensationFile","子代偿文件"),
    REPAY_PLAN_FILE("repayPlanFile","还款计划文件"),
    UNSECURED_REPAY_PLAN_FILE("unsecuredRepayPlan","无担保还款计划文件"),
    ACCOUNT_FILE("accountFile","账户文件"),
    SETTLEMENT_FILE("settlementFile","结算文件"),
    ;

    private String code;
    private String msg;
}
