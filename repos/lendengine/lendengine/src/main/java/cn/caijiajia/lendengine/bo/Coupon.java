package cn.caijiajia.lendengine.bo;

import cn.caijiajia.coupon.common.constants.CouponType;

/**
 * Created by zhangzhiwei on 17/2/8.
 */
public class Coupon {

    private CouponType couponType;
    private int value;

    private String couponId;

    private String useConditions;

    /**
     * 适用app列表JSONArray：样例：[\"hb\",\"hb_pay\"]
     */
    private String applyToApp;
    private String status;

    public String getUseConditions() {
        return useConditions;
    }

    public void setUseConditions(String useConditions) {
        this.useConditions = useConditions;
    }

    public CouponType getCouponType() {
        return couponType;
    }

    public void setCouponType(CouponType couponType) {
        this.couponType = couponType;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public String getCouponId() {
        return couponId;
    }

    public void setCouponId(String couponId) {
        this.couponId = couponId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getApplyToApp() {
        return applyToApp;
    }

    public void setApplyToApp(String applyToApp) {
        this.applyToApp = applyToApp;
    }
}
