package cn.caijiajia.repayengine.domain.bo.dcp;

import cn.caijiajia.feecalculator.common.v2.resp.repay.IncomeTrialRespV2;
import cn.caijiajia.loan.common.resp.repay.RepayIncomeResp;
import cn.caijiajia.repayengine.common.vo.CouponDeductVo;
import lombok.Data;

/**
 * @author liMingLiang
 * @date 2020/10/27
 */
@Data
public class IncomeTrialHandleBo {

    /**
     * 入账试算步骤枚举
     */
    private LoanIncomeStepEnum loanIncomeStep;

    /**
     * 还款试算结果
     */
    private IncomeTrialRespV2 incomeTrialResp;

    /**
     * 入账结果
     */
    private RepayIncomeResp repayIncomeResp;

    private String couponDeductBillNo;

    private CouponDeductVo couponDeductVo;

    /**
     * （本次还款）减免金额
     */
    private Integer earlySettleAmount = 0;

    private IncomeTrialHandleBo() {
        this.loanIncomeStep = LoanIncomeStepEnum.INIT;
    }

    public static IncomeTrialHandleBo create() {
        return new IncomeTrialHandleBo();
    }

    public enum LoanIncomeStepEnum {
        /**
         * 初始
         */
        INIT,
        /**
         * 入账试算成功
         */
        TRIAL_FINISH,
        /**
         * 入账成功
         */
        INCOME_FINISH,
        /**
         * 入账结果保存成功
         */
        SAVE_FINISH
    }
}
