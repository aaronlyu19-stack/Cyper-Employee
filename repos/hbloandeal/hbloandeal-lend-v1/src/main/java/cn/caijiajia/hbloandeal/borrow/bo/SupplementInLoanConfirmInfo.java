package cn.caijiajia.hbloandeal.borrow.bo;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplementInLoanConfirmInfo {

    /**
     * 确认框-相关标题
     */
    private String title;

    /**
     * 确认框-强制-相关信息
     */
    private String forceMessage;

    /**
     * 确认框-可选-相关信息
     */
    private String optionalMessage;

    /**
     * 客户端埋点
     */
    private String trackName;

    /**
     * 成功按钮信息
     */
    private PositiveInfo positiveInfo;

    /**
     * 拒绝按钮信息
     */
    private NegativeInfo negativeInfo;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PositiveInfo {

        private String text;

        private String url;
    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NegativeInfo {

        private String text;

        private String url;
    }
}
