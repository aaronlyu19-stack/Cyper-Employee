package cn.caijiajia.hbloandeal.bo.mainpage;

import lombok.*;

import java.util.List;

/**
 * @author shehong
 * @date 2019/1/16
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppMainPageInfo {

    /**
     * 首页配置BannerKey
     */
    private String bannerKey;

    /**
     * 首页配置的货架key
     */
    private String shelfKey;

    /**
     * 首页TYPE
     */
    private String homeType;

    /**
     * 首页类型描述
     */
    private String homeTypeDesc;

    /**
     * 待还信息
     */
    private RepayInfo repayInfo;

    /**
     * 账户卡片
     */
    private List<Card> assetCards;

    /**
     * 审核未通过展示信息
     */
    private CardInfo applyInfo;

    /**
     * 审核通过额度信息
     */
    private LimitInfo limitInfo;

    /**
     * 上拉显示内容
     */
    private CardInfo topTipInfo;




    @Setter
 @Getter
    @Builder
    public static class LimitInfo {

        /**
         * 标题信息
         */
        private String primaryInfo;

        /**
         * 副标题信息
         */
        private String secondaryInfo;
    }


    @Setter
    @Getter
    @Builder
    public static class CardInfo {

        /**
         * 标题信息
         */
        private String primaryInfo;

        /**
         * 副标题信息
         */
        private String secondaryInfo;

        /**
         * 按钮话术
         */
        private String buttonName;

        /**
         * 按钮跳转链接
         */
        private String buttonUrl;
    }


    @Setter
    @Getter
    @Builder
    public static class RepayInfo {

        /**
         * 内容
         */
        private String content;

        /**
         * 跳转路径
         */
        private String url;

        /**
         * 是否逾期
         */
        private boolean exceedStatus;
    }




    @Setter
    @Getter
    @Builder
    public static class Card {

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

    }

    @Setter
    @Getter
    @Builder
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
}
