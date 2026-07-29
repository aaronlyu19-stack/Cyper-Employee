package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.hbloandeal.lend.resp.TryLendResp;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("还款详情")
public class RepayDetailBo {

    @ApiModelProperty("还款计划列表")
    private List<RepayPlanInfo> plans;

    @ApiModelProperty("还款信息列表")
    private List<RepaymentInfo> repaymentInfoList;

    @ApiModelProperty("是否使用免息券")
    private Boolean useInterestFree = false;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("还款计划信息")
    public static class RepayPlanInfo {

        @ApiModelProperty("每期还款总金额")
        private String amount;

        @ApiModelProperty("每期还款总金额(分)")
        private Integer amountInt;

        @ApiModelProperty("利息")
        private String fee;

        @ApiModelProperty("提现手续费")
        private String poundage;

        @ApiModelProperty("优惠金额")
        private String preferential;

        @ApiModelProperty("优惠金额数据")
        private Integer preferentialInt;

        @ApiModelProperty("本金")
        private String principal;

        @ApiModelProperty("还款日期")
        private String repaymentDate;

        @ApiModelProperty("还款日期时间戳")
        private Date repaymentDateTimestamp;

        @ApiModelProperty("保费")
        private String warrantyFee;

        @ApiModelProperty("服务费")
        private String merchantFee;

        @ApiModelProperty("资产管理咨询费")
        private String amcFee;

        @ApiModelProperty("还款信息客户端展示话术")
        List<String> itemDetails;

        @ApiModelProperty("分期序号")
        private Integer stageIdx;
    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("还款信息")
    public static class RepaymentInfo {

        @ApiModelProperty("还款信息key")
        private String key;

        @ApiModelProperty("是否显示在每月还款详细页面中")
        private Boolean showInDetail;

        @ApiModelProperty("还款条目")
        private String title;

        @ApiModelProperty("还款具体信息")
        private RepayValue value;

        @ApiModelProperty("预借款fullExpenditure")
        private String preLoanExpenditure;

        @ApiModelProperty("还款明细公告")
        private String repayDetailNotice;

        @ApiModelProperty("还款利率明细:灵活还款新增字段")
        private String repayDetailRate;

        @ApiModelProperty("说明提示")
        private String tips;

        @Setter
        @Getter
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        @ApiModel("还款具体信息")
        public static class RepayValue {

            @ApiModelProperty("还款具体描述")
            private String feeRateDsp;

            @ApiModelProperty("还款具体描述金额")
            private String amount;

            @ApiModelProperty("优惠券具体描述")
            private TryLendResp.ConfirmInfo couponTipInfo;
        }
    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("还款计化其他费项分期信息")
    public static class OtherRepayPlanInfo {

        @ApiModelProperty("每期其他费项总金额 格式转换后 ¥50.01")
        private String amount;

        @ApiModelProperty("优惠节省金额")
        private String discountAmt;

        @ApiModelProperty("还款日期 eg：2025.02.02")
        private String repaymentDate;

        @ApiModelProperty("分期数")
        private Integer stage;
    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("还款计算其他费项信息")
    public static class OtherRepayInfo {

        @ApiModelProperty("其他费项总金额 eg:服务费总计 100.01元")
        private String totalAmt;

        @ApiModelProperty("服务费tips eg:本费用为咨询.....")
        private String tips;

        @ApiModelProperty("其他费项详情 eg:原708元，优惠券-707元")
        private String otherFeeDetails;

        @ApiModelProperty("其他费项解释说明")
        private ExplainTip otherRepayInfoExplain;

        @ApiModelProperty("其他还款费项计划列表")
        private List<RepayDetailBo.OtherRepayPlanInfo> otherPlans;

    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("费项小i点击解释说明弹窗")
    public static class ExplainTip {

        @ApiModelProperty("弹窗标题")
        private String title;

        @ApiModelProperty("弹窗信息")
        private String message;

        @ApiModelProperty("左按钮")
        private ButtonBo negativeInfo;

        @ApiModelProperty("右按钮")
        private ButtonBo positiveInfo;
    }
}
