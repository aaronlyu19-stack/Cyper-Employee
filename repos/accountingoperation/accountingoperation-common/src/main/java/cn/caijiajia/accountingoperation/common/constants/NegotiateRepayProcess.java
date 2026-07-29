package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/27 14:48
 */
@Getter
@AllArgsConstructor
public enum NegotiateRepayProcess {
    TRIAL_AMOUNT("试算金额"),
    TRIAL_PLAN("试算计划"),
    APPLY("申请"),
    CONFIRM("确认"),
    QUERY("查询"),
    CANCEL("取消"),
    ;
    private String desc;
}
