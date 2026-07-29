package cn.caijiajia.accountingoperation.service.resolver.deduction;

import cn.caijiajia.accountingoperation.common.bo.manualdeduction.ManualDeductionInput;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.RepaymentTrialInput;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.RepaymentTrialOutput;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.TradeSubmitReq.TradeSubmitReqBuilder;


public interface IManualDeductionResolver {

    /**
     * 执行分期试算，对于不同的业务类型（分期还款试算、还享花账单试算）
     * 有不同的试算方式。
     *
     * @param repaymentTrialInput {@link RepaymentTrialInput}
     */
    RepaymentTrialOutput resolveRepaymentTrial(RepaymentTrialInput repaymentTrialInput);

    /**
     * 执行人工扣款提交，对于不同的业务类型（分期还款试算、还享花账单试算）
     * 扣款的接口一致，但需要的扣款参数可能不同，由 resolver 负责进行扣
     * 款参数的转换。
     *
     * @param manualDeductionInput {@link ManualDeductionInput}
     */
    TradeSubmitReqBuilder resolveManualDeduction(TradeSubmitReqBuilder tradeSubmitReqBuilder, ManualDeductionInput manualDeductionInput);
}