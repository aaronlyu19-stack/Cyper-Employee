package cn.caijiajia.hbloandeal.enjoypay;

import cn.caijiajia.tradecommon.tradebase.bo.ButtonInfo;
import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnjoyPayAccountPageVo {

    private List<AccountCardInfo> accountCardInfoList;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AccountCardInfo {

        private String pageType;

        private String payType;

        private String accountType;

        private String title;

        private String subTitle;

        private String openAccountStatus;

        private String topPictureUrl;

        private CardInfo cardInfo;

        private String pictureUrl;

        private AlertInfo alertInfo;

        private String topBackStartColor;

        private String topBackEndColor;

    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CardInfo {

        private String iconUrl;

        private String cardDesc;

        private String buttonDesc;

        private String buttonUrl;

        private String buttonIconUrl;

        private boolean disabled;

        private String cardName;

        private String cardNo;

        private String buttonStartColor;

        private String buttonEndColor;

        private String cardPictureUrl;

    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AlertInfo {

        private String title;

        private String content;

        private ButtonInfo negativeButton;

        private ButtonInfo positiveButton;
    }

}
