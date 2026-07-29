package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * bizflow流程bizkey
 *
 */
@AllArgsConstructor
@Getter
public enum BizFlowKeyEnum {

    OFFLINE_RESERVE_REPAY_PROCESS("offline_reserve_repay_process","PF-custaccountoffline_reserve_repay_process_migrate","预约线下还款主流程"),
    ENJOY_MANUAL_DEDUCT_SUBMIT("enjoyManualDeductSubmit","PF-custaccountenjoyManualDeductSubmit_migrate","还享花-人工扣款-提交扣款"),
    ENJOY_MANUAL_DEDUCTION_TRAIL("enjoyManualDeductionTrail", "PF-custaccountenjoyManualDeductionTrail_migrate", "还享花-人工扣款-试算"),
    MANUAL_DEDUCT_SUBMIT_FLOW("manualDeductSubmitFlow","PF-custaccountmanualDeductSubmitFlow_migrate","人工扣款提交流程"),
    MANUAL_DEDUCT_TRAIL_FLOW("manualDeductTrailFlow","PF-custaccountmanualDeductTrailFlow_migrate","人工扣款试算流程")
    ;

    private String v14;
    private String v15;
    private String desc;

}
