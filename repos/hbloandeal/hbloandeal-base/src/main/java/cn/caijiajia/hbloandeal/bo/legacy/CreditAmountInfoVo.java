package cn.caijiajia.hbloandeal.bo.legacy;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditAmountInfoVo {

    private Integer availableAmount;

    private Integer totalAmount;
    /**
     * 我的额度页「旧版」
     */
    private List<DetailInfo> detailInfoList;

    private List<FunctionInfo> functionInfoList;
    /**
     * 我的额度页 v1
     */
    private List<AmountInfo> amountInfoList;
    /**
     * 额度详情页
     */
    private List<AmountDetail> amountDetailList;

    private String respTip;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DetailInfo {
        private String title;
        private List<DescriptionInfo> describeInfoList;

        @Data
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class DescriptionInfo {
            private String describeInfo;
            private String popInfo;
        }
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FunctionInfo {
        private boolean available;
        private String jumpUrl;
        private String logoUrl;
        private String status;
        private String title;
    }


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AmountInfo {
        private String title;
        private String imageUrl;
        private String desp;
        private String amount;
        private List<DescriptionInfo> describeInfoList;

        @Data
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class DescriptionInfo {
            private String describeInfo;
            private String popInfo;
        }
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AmountDetail {
        private String title;
        private String desp;
        private List<Detail> detailList;

        @Data
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class Detail {
            private String title;
            private Integer totalAmount;
            private Integer availableAmount;
            private String describeInfo;
        }
    }
}
