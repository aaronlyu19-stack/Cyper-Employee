package cn.caijiajia.hbloandeal.bo.mainpage;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class AppCardTemplate {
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
     * 卡片标签
     */
    private Tag tag;

    private ExtInfo extInfo;

    @Setter
    @Getter
    public static class Tag {

        /**
         * 标签内容
         */
        private String content;

        /**
         * 字体颜色
         */
        private String fontColor;

        /**
         * 背景颜色
         */
        private String backgroundColor;
    }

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
