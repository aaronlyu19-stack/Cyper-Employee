package cn.caijiajia.hbloandeal.common.enums;

/**
 * 轻资产试算异常动作类型枚举
 *
 * @author: chenjingxuan
 * @date: 2025-11-04
 */
public enum LightTrialActionTypeEnum {

    /**
     * 仅展示Toast
     */
    TOAST_ONLY,

    /**
     * 展示错误弹窗
     */
    ERROR_DIALOG,

    /**
     * 展示上次试算结果
     */
    SHOW_LAST_TRIAL,

    /**
     * 跳转下一个资方
     */
    JUMP_NEXT_FUND
}
