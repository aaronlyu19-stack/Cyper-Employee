package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.hbloandeal.common.enums.LightTrialActionTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 轻资产试算异常分流配置
 *
 * @author: chenjingxuan
 * @date: 2025-11-04
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LightTrialErrorRoutingConfig {

    /**
     * 标准异常码
     */
    private String standardErrorCode;

    /**
     * 错误名称
     */
    private String errorName;

    /**
     * 动作类型
     * TOAST_ONLY: 仅Toast提示
     * ERROR_DIALOG: 错误弹框提示
     * SHOW_LAST_TRIAL: Toast提示 + 展示上次试算结果
     * JUMP_NEXT_FUND: Toast提示 + 跳转下一个资方
     */
    private LightTrialActionTypeEnum actionType;

    /**
     * Toast提示文案
     */
    private String toastMessage;

    /**
     * 错误弹框配置（当actionType=ERROR_DIALOG时使用）
     */
    private ErrorDialog errorDialog;

}
