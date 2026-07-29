package cn.caijiajia.hbloandeal.bo.loan;

import cn.caijiajia.hbloandeal.contants.RepaymentWay;
import cn.caijiajia.vipship.common.resp.VipEntranceResp;
import lombok.*;

import java.util.List;

/**
 * @author shehong
 * @date 2019/6/17
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreLoanRespInfo {

    private Content content;

    private boolean blocked;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Content {
        private Integer availableLimit;
        private Integer maxLimit;
        private String businessType;
        private ChannelInfo channelInfo;
        private List<Coupon> coupons;
        private String planDesc;
        private List<Plan> plans;
        private List<RepaymentInfo> repaymentInfo;
        private List<RepaymentWay> repaymentWayList;
        private List<StageInfo> stageList;
        private String title;
        private boolean useDebitCard;
        private String lendNotice;
        private String loanLifeToken;
        private VipEntranceResp vipEntrance;


        @Setter
 @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class ChannelInfo {
            private String limitHint;
            private List<ComUseType> comUseType;

            @Setter
 @Getter
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            public static class ComUseType {
                private String key;
                private String label;
            }
        }

        @Setter
 @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Coupon {
            private String actionName;
            private Integer approachExpired;
            private String campaignCode;
            private String campaignName;
            private String couponId;
            private String desp;
            private String disableMsg;
            private boolean effective;
            private String effectiveFrom;
            private String effectiveTimeslot;
            private String effectiveTo;
            private String jumpUrl;
            private String name;
            private Integer stageAmount;
            private String status;
            private String type;
            private String useConditions;
            private Integer value;
            private String valueStr;
        }

        @Setter
 @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Plan {
            private String amount;
            private String fee;
            private String principal;
            private String repaymentDate;
        }

        @Setter
 @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class RepaymentInfo {
            private String key;
            private String title;
            private Value value;

            @Setter
 @Getter
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            public static class Value {
                private String amount;
                private String feeRateDsp;
            }

        }

        @Setter
 @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class StageInfo {
            private boolean defaultFlag;
            private boolean enable;
            private String key;
            private String text;
        }
    }
}
