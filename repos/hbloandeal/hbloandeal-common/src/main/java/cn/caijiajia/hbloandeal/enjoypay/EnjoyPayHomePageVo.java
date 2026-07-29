package cn.caijiajia.hbloandeal.enjoypay;

import cn.caijiajia.tradecommon.tradebase.bo.ButtonInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnjoyPayHomePageVo {

    /**页面标题*/
    private String title;

    private TopCard topCard;

    private SecondCard secondCard;

    private ThirdCard thirdCard;

    private FourthCard fourthCard;

    /**首页二维码是否显示*/
    private boolean codeCanHide;

    /** 首页百信二类户类型 */
    @ApiModelProperty("二类户银行名字")

    private String accountStatus;

    /**埋点*/
    private String trackName;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopCard {

        private String pictureUrl;

        private String tips;

        private String availableAmount;

        private String totalAmount;

        private String rightPart;
    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SecondCard {

        private String buttonDesc;

        private String buttonUrl;

        private boolean disable;

        private String overpaymentTips;
    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ThirdCard {
        /**快速还款金额*/
        private String fastRepayAmount;

        /**快速还款角标*/
        private String iconDesc;

        /**快速还款按钮*/
        private ButtonInfo fastRepayButton;

        /**我的账单内容*/
        private String myBillContent;

        /**我的账单按钮*/
        private ButtonInfo myBillButton;


    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FourthCard {

        private String pictureUrl;

        private String jumpUrl;

    }
}
