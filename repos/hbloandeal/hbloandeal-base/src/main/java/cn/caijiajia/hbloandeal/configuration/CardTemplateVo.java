package cn.caijiajia.hbloandeal.configuration;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CardTemplateVo {
    /**
     * 卡片主信息
     */
    private String primaryInfo;

    /**
     * 卡片次要信息
     */
    private String secondaryInfo;

    /**
     * 跳转链接
     */
    private String url;

    /**
     * 图标
     */
    private String imageUrl;

    /**
     * 背景颜色
     */
    private String backgroundColor;

    /**
     * 边框颜色
     */
    private String borderColor;

    private ExtInfo extInfo;

    @Setter
    @Getter
    public static class ExtInfo {

        boolean canUpLimit;

        /**
         * 标签内容
         */
        private String canUpLimitTip;

        /**
         * 字体颜色
         */
        private String noUpLimitTip;
        /**
         * 页面图片url
         */
        private String pageImageUrl;

        /**
         * 背景颜色
         */
        private String title;
        /**
         * 安全页跳转url
         */
        private String raiseUrl;
    }

}
