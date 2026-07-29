package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.insure.common.Resp.InsureQueryResp;
import cn.caijiajia.loanproduct.common.Resp.cash.PoundageInfo;
import lombok.*;

import java.util.List;

/**
 * @ClassName SpreadsheetResultBo
 * @Author wangzhenbin
 * @Date 2019/3/18 11:32 AM
 * @Version 1.0
 **/
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class SpreadsheetResultBo {

    private boolean interestFreeForAllPlans;

    private List<PlanInfo> plans;
    private List<CouponInfo> coupons;
    private List<StageBo> stageList;
    private List<RepaymentInfo> repaymentInfo;   // 命名不规范：主要兼容老版本：repaymentInfoList

    private PoundageInfo poundageInfo;

    private InsureQueryResp loanInsureInfo;      //复借保险信息

    /**
     * 是否强制使用指定的优惠券
     */
    private Boolean couponForceUse;
    /**
     * 返现金额的客户端显示
     */
    private String rewardAmount;


    @AllArgsConstructor
    @NoArgsConstructor
    @Setter
    @Getter
    public class PlanInfo {
        private String amount;          //每期总金额
        private String principal;       // 本金
        private String fee;             //剩余利息
        private Integer feeInteger;             //剩余利息
        private String repaymentDate;
        private String preferential;    //利息优惠金额
        private String poundageAmount;  // 取现手续费金额
        private List<String> itemDetails;   //无缝模式客户端展示话术
        private String warrantyFee;      //保费
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Setter
    @Getter
    public class CouponInfo {
//        private String type;
//        private boolean effective;
//        private String value;
//        private String name;
//
//        private String effectiveTimeslot;
//        private String desp;
//        private String couponId;

        //
//        private List<Map<String,Object>> useConditions;
        private String useConditions;
        private String fee;
        private String stageAmount;
        private String approachExpired;
        private String effectiveTimeslot;
        private String couponId;
        private String type;
        private String feeRate;
        private String jumpUrl;
        private String reqId;
        private String desp;
        private String effectiveTo;
        private boolean effective;
        private String valueStr;
        private String name;
        private String campaignName;
        private String effectiveFrom;
        private String value;
        private String actionName;
        private String campaignCode;
        private String status;
        private String disableMsg;  //不可用的显示话术
        private String subTitle; //优惠券一级描述
        private String mainTitle; //优惠券二级描述


    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Setter
    @Getter
    public class RepaymentInfo {
        private RepaymentValue value;
        private String title;
        private String key;
        //复借流程返回是否在每月详细页面中字段showInDetail
        private Boolean showInDetail;

        @AllArgsConstructor
        @NoArgsConstructor
        @Setter
        @Getter
        public class RepaymentValue {
            private String feeRateDsp;
            private String amount;
        }
    }
}
