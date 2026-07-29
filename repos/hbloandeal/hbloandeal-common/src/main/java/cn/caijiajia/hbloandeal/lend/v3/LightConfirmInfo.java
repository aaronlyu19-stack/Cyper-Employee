package cn.caijiajia.hbloandeal.lend.v3;

import cn.caijiajia.hbloandeal.lend.v2.common.ConfirmInfo;
import lombok.*;



@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LightConfirmInfo {


    /**
     * 确认框相关标题
     */
    private String title;

    /**
     * 弹框类型（分为带tile、角标 和 不带）
     */
    private String type;

    /**
     * 确认框相关信息
     */
    private String message;

    /**
     * 角标
     */
    private String cornerMark;

    /**
     * 金额金额
     */
    private Integer lendAmount;

    /**
     * 拒绝按钮信息
     */
    private ConfirmInfo.NegativeInfo negativeInfo;

    /**
     * 成功按钮信息
     */
    private ConfirmInfo.PositiveInfo positiveInfo;

    /**
     * 客户端埋点-资方code
     */
    private String bank;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NegativeInfo {

        /**
         * 按钮文本
         */
        private String text;

        /**
         * 按钮跳转url
         */
        private String url;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PositiveInfo {

        /**
         * 按钮文本
         */
        private String text;

        /**
         * 按钮跳转url
         */
        private String url;
    }


}
