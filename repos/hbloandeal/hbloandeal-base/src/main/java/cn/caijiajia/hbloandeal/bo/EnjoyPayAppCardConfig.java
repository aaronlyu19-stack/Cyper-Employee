package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.hbloandeal.common.bo.ColorInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Map;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnjoyPayAppCardConfig {

    @ApiModelProperty("标题图片地址配置")
    private String titlePictureUrl;

    @ApiModelProperty("副标题配置")
    private String subTitle;

    @ApiModelProperty("底部标题配置")
    private String bottomCopy;

    @ApiModelProperty("底部副标题配置")
    private String bottomCopySub;

    @ApiModelProperty("小额卡片配置")
    private Lend lend;

    @ApiModelProperty("还享花卡片配置")
    private EnjoyPay enjoyPay;

    @ApiModelProperty("精选贷款卡片配置")
    private InnovateLend innovateLend;

    @ApiModelProperty("我的账单配置")
    private BillInfo myBillInfo;

    @ApiModelProperty("按钮展示的优先级")
    private Map<String,String> buttonShowLevel;

    @ApiModelProperty("我的页面：我的订单是否展示-true展示/false不展示")
    private boolean canShowMyBill;

    @ApiModelProperty("我的页面：商城信息")
    private ShoppingMallInfo shoppingMallInfo;

    @ApiModelProperty("主卡片阴影部分色值")
    private String shadowColor;

    @ApiModelProperty("待还：前置字体")
    private String prePositionAmountRichText;

    @ApiModelProperty("待还：后置字体")
    private String postPositionAmountRichText;

    @ApiModelProperty("我的账单：字体")
    private String myBillAmountRichText;

    @ApiModelProperty("想借就借未过审特殊金额：前置字体")
    private String lendSecondaryInfo;

    @ApiModelProperty("想借就借未过审特殊金额：后置字体")
    private String lendThirdInfo;

    @ApiModelProperty("想花就花未过审特殊金额：前置字体")
    private String enjoySecondaryInfo;

    @ApiModelProperty("想花就花未过审特殊金额：后置字体")
    private String enjoyThirdInfo;

    @ApiModelProperty("精选贷款：BUSINESS_LOAN 中文标题,和首页过审卡片中的标题要保持一致")
    private String businessLoanTitle;

    @ApiModelProperty("精选贷款：LARGE_LOAN 中文标题,和首页过审卡片中的标题要保持一致")
    private String largeLoanTitle;

    @ApiModelProperty("精选贷款：HB_IMPREST 中文标题,和首页过审卡片中的标题要保持一致")
    private String impRestTitle;


    @Setter
 @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Lend{

        @ApiModelProperty("卡片标题")
        private String title;

        @ApiModelProperty("主卡片阴影部分图片")
        private String shadowPictureUrl;

        @ApiModelProperty("卡片副标题")
        private String subtitle;

        @ApiModelProperty("卡片背景渐变色")
        private ColorInfo backgroundColor;

        @ApiModelProperty("卡片分割线渐变色")
        private ColorInfo borderColor;
    }

    @Setter
 @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EnjoyPay{

        @ApiModelProperty("卡片标题")
        private String title;

        @ApiModelProperty("标题背景色")
        private String titleColor;

        @ApiModelProperty("卡片背景色")
        private String cardColor;

        @ApiModelProperty("分割线背景色")
        private String borderColor;

        @ApiModelProperty("卡片副标题")
        private String subTitle;
    }

    @Setter
 @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InnovateLend{

        @ApiModelProperty("卡片标题")
        private String title;

        @ApiModelProperty("标题颜色")
        private String titleColor;

        @ApiModelProperty("背景颜色")
        private String backgroundColor;

    }

    @Setter
 @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BillInfo{

        @ApiModelProperty("卡片标题")
        private String title;

        @ApiModelProperty("描述")
        private String desc;

        @ApiModelProperty("跳转地址")
        private String jumpUrl;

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
