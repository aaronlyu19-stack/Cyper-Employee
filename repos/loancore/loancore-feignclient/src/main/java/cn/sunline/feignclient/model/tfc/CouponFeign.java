package cn.sunline.feignclient.model.tfc;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.CouponTypeEnum;
import cn.sunline.cls.param.enums.RateType;

/**
 * @Author: Qin Ling
 * @Description: 数禾优惠券信息
 * @Date:Create：in 2020/4/24 15:59
 */
public class CouponFeign {

    /**
     * 优惠券类型
     */
    @JsonProperty
    private CouponTypeEnum couponTypeEnum;

    /**
     * 优惠券面值
     */
    @JsonProperty
    private Integer value;

    /**
     * 优惠券Id
     */
    @JsonProperty
    private String couponId;

    /**
     * 优惠券使用条件
     */
    @JsonProperty
    private String useConditions;

    /**
     * 费率信息
     */
    @JsonProperty
    private Map<RateType,Integer> fixedFeeRateMap;

    /**
     * 使用app
     */
    @JsonProperty
    private String applyToApp;

    public CouponTypeEnum getCouponTypeEnum() {
        return couponTypeEnum;
    }

    public void setCouponTypeEnum(CouponTypeEnum couponTypeEnum) {
        this.couponTypeEnum = couponTypeEnum;
    }

    public Integer getValue() {
        return value;
    }

    public void setValue(Integer value) {
        this.value = value;
    }

    public String getCouponId() {
        return couponId;
    }

    public void setCouponId(String couponId) {
        this.couponId = couponId;
    }

    public String getUseConditions() {
        return useConditions;
    }

    public void setUseConditions(String useConditions) {
        this.useConditions = useConditions;
    }

    public Map<RateType, Integer> getFixedFeeRateMap() {
        return fixedFeeRateMap;
    }

    public void setFixedFeeRateMap(Map<RateType, Integer> fixedFeeRateMap) {
        this.fixedFeeRateMap = fixedFeeRateMap;
    }

    public String getApplyToApp() {
        return applyToApp;
    }

    public void setApplyToApp(String applyToApp) {
        this.applyToApp = applyToApp;
    }
}
