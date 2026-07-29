package cn.caijiajia.hbloandeal.lend.v2.common;

import lombok.*;

/**
 * @ClassName ExitInterceptInfo
 * @Description TODO
 * @Author wangzhenbin
 * @Date 2020-04-20 15:30
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExitInterceptInfo {

    /**
     * 拦截框相关标题
     */
    private String title;

    /**
     * 拦截框相关信息
     */
    private String message;

    /**
     * 放弃按钮信息
     */
    private NegativeInfo negativeInfo;

    /**
     * 继续补充按钮信息
     */
    private PositiveInfo positiveInfo;

    /**
     * 客户端埋点
     */
    private String trackName;

    /**
     * 拦截框图片地址
     */
    private String imageUrl;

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
