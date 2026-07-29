package cn.caijiajia.hbloandeal.bo;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnjoyPayAccountConfig {

    /** 微众头部图片 */
    private String topPictureUrlByWX;

    /** 云闪付头部图片 */
    private String topPictureUrlByCF;

    /** 手机支付头部图片 */
    private String topPictureUrlByMP;

    /** 微众卡片角标 */
    private String iconUrlByWX;

    /** 百信头卡片角标 */
    private String iconUrlByBX;

    /** 微众绑定流程图片地址 */
    private String pictureUrlByWX;

    /** 云闪付绑定流程图片地址 */
    private String pictureUrlByCF;

    /** 手机支付流程图片地址 */
    private String pictureUrlByAndroidMP;

    /** apple支付流程图片地址 */
    private String pictureUrlByIosMP;

    /** 微众开户流程图片地址 */
    private String pictureUrlDescribeByWX;

    /** 云闪付流程图片地址 */
    private String pictureUrlDescribeByCF;

    /** 手机支付开户流程图片地址 */
    private String pictureUrlDescribeByMP;

    /** 微众开户页面地址 */
    private String weBankOpenAccountUrl;

    /** 百信开户页面地址 */
    private String bxBankOpenAccountUrl;

    /** 微众绑定地址 */
    private String weBankBindUrl;

    /** 云闪付绑定地址 */
    private String cloudFlashPayBindUrl;

    /** 手机支付绑定地址 */
    private String mobilePayAndroidBindUrl;

    /** apple支付绑定地址 */
    private String mobilePayIosBindUrl;

    /** 微众正常按钮颜色 */
    private ButtonColor weButtonColorByCommon;

    /** 云闪付正常按钮颜色 */
    private ButtonColor cfButtonColorByCommon;

    /** 手机支付正常按钮颜色 */
    private ButtonColor mpButtonColorByCommon;

    /** 云闪付开户按钮小角标 */
    private String cfButtonIconUrl;

    /** 微众开户按钮小角标 */
    private String weButtonIconUrl;

    /** 手机支付开户按钮小角标 */
    private String mpButtonIconUrl;

    /** 百信卡片背景图 */
    private String bxCardPictureUrl;

    /** 微信卡片背景图 */
    private String weCardPictureUrl;

    @Setter
 @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ButtonColor {

        /** 起始按钮颜色 */
        private String startColor;

        /** 最终按钮颜色 */
        private String endColor;

    }
    /** 是否展示微众支付页面*/
    boolean canShowWeAccountPage;

    /** 是否展示云闪付页面 */
    boolean canShowCfAccountPage;

    /** 是否展示手机支付页面 */
    boolean canShowMpAccountPage;
}

