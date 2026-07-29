package cn.caijiajia.hbloandeal.bo.configs;

import cn.caijiajia.hbloandeal.common.bo.ButtonBo;
import cn.caijiajia.hbloandeal.repay.resp.MyPendingPageResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @program: hbloandeal
 * @description: 待还2.0配置
 * @author: chenxinxin
 * @create: 2020-07-22 14:52
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendingV2Config {

    /**
     * 概览配置
     */
    private PendingViewConfig pendingViewConfig;

    /**
     * 条目标签
     */
    private Map<String, MyPendingPageResp.RepaySpecialTag> specialTags;

    /**
     * 待还金额描述
     */
    private Map<String, String> pendingLendDesc;

    /**
     * 待还公告
     */
    private Map<String, String> pendingNotice;

    /**
     * 无待还按钮
     */
    private Map<String, ButtonBo> bottomButton;

    /**
     * 待还公告
     */
    private Map<String, PendingDisplayInfo> pendingDisplayInfo;

    /**
     * 无待还按钮
     */
    private Map<String, String> pendingMsg;

    /**
     * 无待还按钮
     */
    private Map<String, MyPendingPageResp.ConfirmInfo> confirmInfo;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PendingViewConfig {
        /**
         * 头部话术配置
         */
        private Map<String, String> headDescMap;

        /**
         * 按钮话术配置
         */
        private Map<String, String> buttonDescMap;

        /**
         * 合计描述
         */
        private String totalDesc;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BottomButton {
        /**
         * 按钮描述
         */
        private String buttonDesc;

        /**
         * 按钮路径
         */
        private String buttonUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PendingDisplayInfo {
        /**
         * tab名字
         */
        private String pendingTabName;

        /**
         * 是否只读
         */
        private Boolean pendingReadOnly;
    }
}
