package cn.caijiajia.hbloandeal.vo;

import cn.caijiajia.hbloandeal.common.bo.HbDebitCard;
import cn.caijiajia.loanproduct.common.constant.UserDefaultRepayCardStatusEnum;
import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCardListVo {

    private List<HbCreditCard> creditCardList;

    private List<HbDebitCard> debitCardList;

    private DefaultRepayCardInfo defaultRepayCardInfo;

    private String hbCustomerName;

    /**
     * 储蓄卡解除绑定提示信息
     */
    private String debitUnbindTips;

    /**
     * 是否实名
     */
    private Boolean realUser;

    /**
     * 控制银行卡详情页设置默认卡新老页面灰度切换
     */
    private Boolean newProcess;

    private NotRealUserGuide notRealUserGuide;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NotRealUserGuide {

        /**
         * 未实名用户提示话术
         */
        private String notRealUserTips;

        /**
         * 未实名用户引导文案
         */
        private String notRealUserGuideUrl;

    }

    @Setter
    @Getter
    public static class DefaultRepayCardInfo {

        private List<DefaultRepayCard> defaultRepayCardList;
        private String hintMsg;

        @Setter
        @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class DefaultRepayCard {
            private String assetId;
            private String bank;
            private String cardBankLogo;
            private String cardBankName;
            private String institutionName;
            private String shortCardNo;
            private UserDefaultRepayCardStatusEnum status;
            private String productType;
            private String assetType;
            private String cardId;
            /**
             * 角标文案
             */
            private String cornerMarkDesc;

            /**
             * 角标样式
             */
            private String cornerMarkStyle;
        }
    }

}
