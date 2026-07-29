package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayTrial;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductRepayTrialCheckModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @author huangshimin
 * @date 2024/2/20
 */
public interface IRepayTrialCheck {

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    enum RepayTrialSceneType {
        NEED_TRIAL(1, "试算场景"),
        REPAY_TRIAL_FAIL(2, "还款试算异常时是否能将扣款置成失败"),
        REPAY_AMOUNT_FUND_TRIAL_AMOUNT(2, "还款提交金额与资方试算金额校验处理逻辑"),
        JOINT_LOAN_TRIAL_AMOUNT(5, "联合贷试算金额校验"),


        ;
        private int sort;
        private String msg;
    }

    void repayCheck(RepayTransBo repayTransBo, FundDeductRepayTrialCheckModule fundDeductRepayTrialCheckModule);

    RepayTrialSceneType scene();

}
