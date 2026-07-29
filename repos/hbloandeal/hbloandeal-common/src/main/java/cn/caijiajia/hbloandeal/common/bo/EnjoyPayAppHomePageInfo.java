package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "还享花APP首页")
public class EnjoyPayAppHomePageInfo {

    @ApiModelProperty("审核未通过展示信息")
    private CardInfo applyInfo;

    @ApiModelProperty("还享花账户卡片")
    private MainCardInfo mainCardInfo;

    @ApiModelProperty("还享花过审但没有开通卡片")
    private UnOpenCardInfo unOpenCardInfo;

    @ApiModelProperty("其他账户卡片")
    private SecondaryCardsInfo secondaryCardsInfo;

    @ApiModelProperty("首页二维码")
    private QuickAction quickAction;

    @ApiModelProperty("首页底部主文案")
    private String bottomCopy;

    @ApiModelProperty("首页底部副文案")
    private String bottomSubCopy;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UnOpenCardInfo {

        @ApiModelProperty("头部角标信息")
        private String cardLogoUrl;

        @ApiModelProperty("头部标题信息")
        private String topInfo;
    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CardInfo {

        @ApiModelProperty("头部角标信息")
        private String cardLogoUrl;

        @ApiModelProperty("头部标题信息")
        private String topInfo;

        @ApiModelProperty("标题信息")
        private String primaryInfo;

        @ApiModelProperty("副标题信息")
        private String secondaryInfo;

        @ApiModelProperty("按钮话术")
        private String buttonName;

        @ApiModelProperty("按钮跳转链接")
        private String buttonUrl;
    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SecondaryCardsInfo {

        @ApiModelProperty("其他卡片logo")
        private String cardLogoUrl;

        @ApiModelProperty("其他卡片借款账单")
        private RepayInfo repayInfo;

        @ApiModelProperty("其他账户卡片")
        private List<Card> cardList;

        @Setter
        @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class RepayInfo {

            @ApiModelProperty("不标红，正常颜色")
            private String desc;

            @ApiModelProperty("标红展示")
            private String tag;

            @ApiModelProperty("已格式化好的金额文本")
            private String repayAmount;

            @ApiModelProperty("其他卡片借款账单")
            private String url;
        }

        @Setter
        @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Card {

            @ApiModelProperty("标题：按钮文本")
            private String title;

            @ApiModelProperty("按钮跳转链接")
            private String actionUrl;

            @ApiModelProperty("文本描述")
            private String desc;

            @ApiModelProperty("图标")
            private String logoUrl;

            @ApiModelProperty("背景颜色")
            private String backgroundColor;

            @ApiModelProperty("边框颜色")
            private String borderColor;
        }

    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MainCardInfo {

        @ApiModelProperty("头部卡片角标url")
        private String cardLogoUrl;

        @ApiModelProperty("头部卡片我的账单")
        private BillInfo billInfo;

        @ApiModelProperty("头部卡片额度信息")
        private CreditLimitInfo creditLimitInfo;

        @ApiModelProperty("头部卡片快速还款")
        private RepayInfo repayInfo;

        @ApiModelProperty("头部卡片提示")
        private List<String> tipList;

        @ApiModelProperty("溢缴款相关")
        private ExtraDescInfo extraDescInfo;

        @ApiModelProperty("信用支付图片url")
        private String tipImgUrl;

        @ApiModelProperty("信用支付跳转url")
        private String tipActionUrl;


        @Setter
        @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class BillInfo {
            private String text;
            private String url;
        }

        @Setter
        @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class CreditLimitInfo {
            private String desc;
            private String amountMarkup;
        }

        @Setter
        @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class RepayInfo {
            private String desc;
            private String tag;
            private String repayAmount;
            private String url;
            private boolean disabled;
            private boolean canDisplay;

        }

        @Setter
        @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class ExtraDescInfo {

            @ApiModelProperty("溢缴款提示话术")
            private String desc;

            @ApiModelProperty("提现按钮")
            private Action action;

            @Setter
            @Getter
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            public static class Action {
                private String text;
                private String url;
            }
        }
    }
}
