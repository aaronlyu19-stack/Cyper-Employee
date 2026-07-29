package cn.caijiajia.hbloandeal.repay.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 不合作资方配置信息
 *
 * @author weiguangshuai
 * @date 2023/7/22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UncooperativeAssetInfo {
    /**
     * 待还页面是否隐藏订单
     * true：隐藏
     * false：不隐藏
     */
    private boolean hideOrderFlag;

    /**
     * 借款记录是否弹窗提示
     * true：弹窗
     * false：不弹窗
     */
    private boolean popFlag;

    /**
     * 弹窗信息
     */
    private PopMessage message;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PopMessage {
        private String message;

        private String title;

        private Button positiveInfo;

        private Button negativeInfo;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Button {
        private String text;

        private String url;
    }
}
