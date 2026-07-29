package cn.caijiajia.lendengine.service.coupon;

import cn.caijiajia.lendengine.bo.StagePlanDom;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class CouponDom {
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
    private String disableMsg;

    /**
     * 优惠券一级描述
     */
    private String subTitle;

    /**
     * 优惠券描述
     */
    private String mainTitle;

    /**
     * 总抵扣金额;优惠券的总抵扣金额，通过调用试算接口获取,默认0
     */
    private String discountAmount = "0";

    /**
     * 优惠券最低借款门槛
     */
    private String minLoan;


    private List<StagePlanDom> stagePlansWithCoupon;
}
