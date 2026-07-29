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
public enum FunctionCodeEnum {
    APPLY_AUDITING("applyAuditing","授信审核中"),
    LEND_RESULT("lendResult","借款结果"),
    REPAY_RESULT("repayResult","借款结果"),

    ;

    private String code;
    private String msg;
}
