package cn.caijiajia.hbloandeal.common.resp;

import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayDetailResp {

    private String assetId;
    //放款机构
    private String bankDesc;
    //借款卡图标路径
    private String cardImageUrl;
    //借款卡描述
    private String cardDesc;
    //借款卡标题
    private String cardTypeTitle;
    //订单编号
    private String orderId;
    //借款金额(本金)
    private String amountStr;
    //借款时间(lendTime)
    private String transDate;
    //放款机构
    private String bank;
    //订单状态
    private String orderStatus;
    //总期数
    private Integer stageTotal;
    //逾期金额
    private String exceedAmount;
    //分期列表
    private List<StagePlanDetail> stagePlanDetailList;
    //是否有三方代扣中
    private Boolean isThirdPaying;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StagePlanDetail {
        //分期金额
        private Integer repayAmount;
        //分期金额
        private String repayAmountStr;
        //分期还日
        private String repaymentDate;
        //分期编号
        private String stagePlanNo;
        //分期号描述
        private String stageStr;
        //期数
        private Integer stageNo;
        //分期状态描述
        private String statusExtContent;
        //分期状态
        private String stagesStatus;
        //是否置灰
        private Boolean gray;
        //是否逾期
        private Boolean exceedStatus;

        private PlanDetail planDetail;
    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PlanDetail {

        private String amount;

        List<PlanDetailInfo> planDetailInfoList;

    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PlanDetailInfo {
        //分期项目
        private String key;
        //分期项目金额
        private String value;

        private String imageUrl;
    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Status {
        //分期状态描述
        private String statusExtContent;
        //分期状态
        private String stagesStatus;
    }


}
