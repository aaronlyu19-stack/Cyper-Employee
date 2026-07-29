package cn.caijiajia.channelcore.service.consts;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * bizflow流程bizkey
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/4/8
 */
@Getter
@AllArgsConstructor
public enum BizFlowKey {

    /**
     * 撞库主流程
     */
    ACCESS_MAIN_PROCESS("access_main_process"),
    /**
     * 进件授信主流程
     */
    CREDIT_APPLY_MAIN_PROCESS("credit_apply_main_process"),
    /**
     * 绑卡主流程
     */
    BIND_CARD_MAIN_PROCESS("bind_card_main_process"),

    /**
     * 借款试算
     */
    LEND_TRIAL_PROCESS("lend_trial_process"),

    /**
     * 借款提交
     */
    LEND_SUBMIT_PROCESS("lend_submit_process"),

    /**
     * 还款试算
     */
    REPAY_TRIAL_PROCESS("repay_trial_process"),

    /**
     * 还款提交
     */
    REPAY_SUBMIT_PROCESS("repay_submit_process"),
    /**
     * 二次绑卡主流程
     */
    SECOND_BIND_CARD_MAIN_PROCESS("second_bind_card_main_process"),
    /**
     * 绑卡流程仅签约认证
     */
    SIGN_CARD_PROCESS("sign_card_process"),
    ;

    private String bizKey;
}
