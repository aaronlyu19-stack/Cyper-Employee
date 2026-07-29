package cn.caijiajia.lendengine.common.bo;

import lombok.Data;

/**
 * @author liMingLiang
 * @date 2018/8/13
 * @description
 */
@Data
public class CouponBo {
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

    private String mainTitle;

    /**
     * 总抵扣金额;优惠券的总抵扣金额，通过调用试算接口获取
     */
    private String discountAmount;
    private String lendPageTitle;

}
