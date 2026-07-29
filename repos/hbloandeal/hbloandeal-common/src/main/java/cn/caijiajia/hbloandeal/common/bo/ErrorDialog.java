package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.hbloandeal.common.enums.LightTrialActionTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
public class ErrorDialog {

    /**
     * 弹框标题
     */
    private String title;

    /**
     * 弹框内容
     */
    private String content;

    /**
     * 左侧按钮
     */
    private DialogButton leftButton;

    /**
     * 右侧按钮
     */
    private DialogButton rightButton;

    /**
     * 弹框按钮配置
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DialogButton {

        /**
         * 按钮文本
         */
        private String text;

        /**
         * 按钮跳转URL
         */
        private String url;
    }
}
