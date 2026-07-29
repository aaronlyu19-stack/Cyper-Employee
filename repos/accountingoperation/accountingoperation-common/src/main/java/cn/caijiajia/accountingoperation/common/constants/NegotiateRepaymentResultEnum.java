package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/16 10:32
 */
@Getter
@AllArgsConstructor
public enum NegotiateRepaymentResultEnum {
    SUCCESS("NR000", "成功"),
    VALIDATE_ERROR("NR400", "参数异常"),
    SYSTEM_ERROR("NR500", "系统异常"),
    BANK_GUARANTEE_ERROR("NR501", "当前订单主体不符合要求"),
    NEGOTIATE_AMOUNT_ERROR("NR502", "当前协商还款金额不在可协商还款金额范围"),
    NEGOTIATE_STAGE_ERROR("NR503", "期数不正确"),
    FIRST_REPAYMENT_DATE_ERROR("NR504", "首次还款日期不正确"),
    NEGOTIATE_STAGE_PLAN_TRIAL_CHANGE("NR505", "试算结果发生变化"),
    CONTRACT_VALIDATE_ERROR("NR505", "协议校验失败"),
    NEGOTIATE_AVAILABLE_ERROR("NR507", "系统异常_协商还款已生效"),
    NEGOTIATE_AVAILABLE_UNCERTAIN_ERROR("NR508", "系统异常_协商还款生效未知");


    public static List<String> NEGOTIATE_CONFIRM_LIST = Arrays.asList(
            VALIDATE_ERROR.getCode(), BANK_GUARANTEE_ERROR.getCode(), NEGOTIATE_AMOUNT_ERROR.getCode(),
            NEGOTIATE_STAGE_ERROR.getCode(),FIRST_REPAYMENT_DATE_ERROR.getCode(), NEGOTIATE_STAGE_PLAN_TRIAL_CHANGE.getCode());

    private String code;
    private String msg;
}
