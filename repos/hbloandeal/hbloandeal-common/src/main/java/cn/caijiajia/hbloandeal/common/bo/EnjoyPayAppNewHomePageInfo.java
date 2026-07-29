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
@ApiModel(description = "还享花APP首页V2")
public class EnjoyPayAppNewHomePageInfo {

    @ApiModelProperty("标题图片地址")
    private String titlePictureUrl;

    @ApiModelProperty("副标题")
    private String subtitle;

    @ApiModelProperty("底部标题")
    private String bottomCopy;

    @ApiModelProperty("底部副标题")
    private String bottomCopySub;

    @ApiModelProperty("小额贷")
    private LendInfo lendInfo;

    @ApiModelProperty("还享花")
    private EnjoyPayInfo enjoyPayInfo;

    @ApiModelProperty("我的账单")
    private MyBillInfo myBillInfo;

    @ApiModelProperty("创新贷")
    private InnovateLendInfo innovateLendInfo;

    @ApiModelProperty("我的页面-商城信息")
    private ShoppingMallInfo shoppingMallInfo;

    @ApiModelProperty("客户端埋点")
    private String trackName;

    @Setter
 @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LendInfo {

        @ApiModelProperty("卡片标题")
        private String title;

        @ApiModelProperty("卡片副标题")
        private String subtitle;

        @ApiModelProperty("主卡片阴影部分图片")
        private String shadowPictureUrl;

        @ApiModelProperty("主卡片阴影部分色值")
        private String shadowColor;

        @ApiModelProperty("卡片背景渐变色")
        private ColorInfo backgroundColor;

        @ApiModelProperty("卡片分割线渐变色")
        private ColorInfo borderColor;

        @ApiModelProperty("卡片放款状态角标")
        private String lendStatusDesc;

        @ApiModelProperty("卡片额度信息")
        private CreditLimitInfo creditLimitInfo;

        @ApiModelProperty("卡片按钮列表")
        private List<ButtonInfo> buttonList;

        @ApiModelProperty("卡片待还信息")
        private RepayInfo repayInfo;

        @Setter
 @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class CreditLimitInfo {

            @ApiModelProperty("金额标题：可用额度")
            private String title;

            @ApiModelProperty("金额")
            private String amountStr;
        }

        @Setter
 @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class RepayInfo {

            @ApiModelProperty("金额标题：可用额度")
            private String title;

            @ApiModelProperty("金额")
            private String amountStr;

            @ApiModelProperty("描述")
            private String desc;

            @ApiModelProperty("按钮标题")
            private String buttonTitle;

            @ApiModelProperty("跳转地址")
            private String jumpUrl;

            @ApiModelProperty("背景色")
            private String backgroundColor;
        }

    }

    @Setter
 @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EnjoyPayInfo {

        @ApiModelProperty("卡片标题")
        private String title;

        @ApiModelProperty("标题色")
        private String titleColor;

        @ApiModelProperty("卡片背景色")
        private String cardColor;

        @ApiModelProperty("线条色")
        private String borderColor;

        @ApiModelProperty("卡片副标题")
        private String subtitle;

        @ApiModelProperty("卡片额度信息")
        private EnjoyPayLimitInfo enjoyPayLimitInfo;

        @ApiModelProperty("卡片按钮列表")
        private List<ButtonInfo> buttonList;

        @Setter
 @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class EnjoyPayLimitInfo {

            @ApiModelProperty("金额标题：可用额度")
            private String title;

            @ApiModelProperty("金额")
            private String amountStr;
        }

    }

    @Setter
 @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MyBillInfo {

        @ApiModelProperty("标题")
        private String title;

        @ApiModelProperty("描述")
        private String desc;

        @ApiModelProperty("跳转地址")
        private String jumpUrl;

        @ApiModelProperty("状态")
        private String status;
    }

    @Setter
 @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InnovateLendInfo {

        @ApiModelProperty("标题")
        private String title;

        @ApiModelProperty("标题色")
        private String titleColor;

        @ApiModelProperty("背景色")
        private String backgroundColor;

        @ApiModelProperty("创新卡片信息")
        private List<Card> cardList;

        @Setter
 @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Card {

            @ApiModelProperty("logo地址")
            private String logoUrl;

            @ApiModelProperty("标题")
            private String title;

            @ApiModelProperty("跳转地址")
            private String jumpUrl;

            @ApiModelProperty("描述")
            private String desc;
        }
    }

    @Setter
 @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShoppingMallInfo {

        @ApiModelProperty("我的页面：商城订单跳转地址")
        private String jumpUrl;

        @ApiModelProperty("我的页面：商城标题")
        private String title;

        @ApiModelProperty("我的页面：商城按钮描述")
        private String buttonName;

    }
}
