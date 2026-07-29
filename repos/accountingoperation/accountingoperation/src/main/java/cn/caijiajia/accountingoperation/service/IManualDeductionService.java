package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.common.bo.manualdeduction.*;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.CheckTrialResp;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.RepaymentTrialResp;

public interface IManualDeductionService {

    /**
     * <p>Current method used to handle the "repayment trial"
     * request. The mainly logical is executed by the "loan"
     * system.</p>
     *
     * @param repaymentTrialInput Parameters required to initiate a repayment trial request.
     * @return The result of "Repayment Trial" that adapt to the "AOMgr" requirement.
     */
    RepaymentTrialOutput repaymentTrial(RepaymentTrialInput repaymentTrialInput);

    /**
     * <p>Current method used to handle the "manual deduction"
     * request, record the request and call the "tradeorder"
     * system to execute the "repayment" logical.</p>
     *
     * <p>The "tradeorder" will not response directly, instead
     * of push a repayment result message. Then just need
     * consume the message from the message queue, update the
     * deduction record's status.</p>
     *
     * @param manualDeductionInput Parameters required to initiate a manual deduction service.
     */
    void manualDeduction(ManualDeductionInput manualDeductionInput);

    /**
     * <p>使用客户端给定的查询条件，查询对应的扣款记录列表；</p>
     * <p>此方法只能查询新的人工扣款所存留的记录，不会返回老人工
     * 扣款页面提交的记录。而且对于扣款的状态来说并不是实时准确的，
     * 延迟受消息的影响。</p>
     *
     * @param manualDeductionQueryInput 客户端给定的查询条件
     * @return 对应的扣款记录列表
     */
    ManualDeductionQueryOutput manualDeductionQuery(ManualDeductionQueryInput manualDeductionQueryInput);

    void buildTuominResp(RepaymentTrialResp repaymentTrialResp);

    void filterStatusResp(RepaymentTrialResp repaymentTrialResp, String calType);

    CheckTrialResp checkTrialResp(ManualDeductionInput manualDeductionReq);

}