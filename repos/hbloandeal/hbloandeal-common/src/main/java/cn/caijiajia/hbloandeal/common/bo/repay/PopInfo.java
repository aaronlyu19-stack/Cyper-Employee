package cn.caijiajia.hbloandeal.common.bo.repay;

import lombok.*;

/**
 * @author shehong
 * @date 2020-03-03
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PopInfo {

    /**
     * 确认框相关标题
     */
    private String title;

    /**
     * 确认框相关信息
     */
    private String message;

    /**
     * 订单信息
     */
    private String orderDesc;

    /**
     * 背景图片链接
     */
    private String backgroundImageUrl;

    /**
     * 拒绝按钮信息
     */
    private ButtonInfo negativeInfo;

    /**
     * 成功按钮信息
     */
    private ButtonInfo positiveInfo;


    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ButtonInfo {

        /**
         * 按钮文本
         */
        private String text;

        /**
         * 按钮跳转动作（CLOSE,SUBMIT_AUDIT)
         */
        private String action;
    }

}
