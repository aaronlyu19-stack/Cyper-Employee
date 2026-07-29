package cn.sunline.cls.own.service.api.tfc.repayIncome.proto;

import cn.sunline.cls.param.enums.CouponTypeEnum;
import cn.sunline.cls.param.enums.RateType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.Map;

/**
 * @Author: Qin Ling
 * @Description: 数禾优惠券信息
 * @Date:Create：in 2020/4/24 15:59
 */
@ApiModel("数禾优惠券信息")
public class Coupon {

    /**
     * 优惠券类型
     */
	@ApiModelProperty("优惠券类型 NONE INTEREST_DISCOUNT_COUPON|利息减免券 FIXED_RATE_COUPON|利率折扣券 INTEREST_FREE|免息券 INTEREST|利息抵用券 INTEREST_OFF|利息直减券 FIXED_FEE_RATE_COUPON|利率折扣券 REPAY_INTEREST|还款利息直减券 REPAY_INTEREST_DISCOUNT|还款利息折扣券 INTEREST_DISCOUNT|借款券-利息折扣 ASSIGN_INTEREST_RATE|指定利率券 DCP_REDUCE|DCP交易立减 LEND_CASH_REWARD|返现红包")
    @JsonProperty
    private CouponTypeEnum couponType;

    /**
     * 优惠券面值
     */
	@ApiModelProperty("优惠券面值")
    @JsonProperty
    private BigDecimal value;

    /**
     * 优惠券Id
     */
	@ApiModelProperty("优惠券Id")
    @JsonProperty
    private String couponId;

    /**
     * 优惠券使用条件
     */
	@ApiModelProperty("优惠券使用条件")
    @JsonProperty
    private String useConditions;

    /**
     * 费率信息
     */
	@ApiModelProperty("费率信息  DayRate|日利率 MonthRate|月利率 YearRate|年利率")
    @JsonProperty
    private Map<RateType,BigDecimal> fixedFeeRateMap;

    /**
     * 使用app
     */
	@ApiModelProperty("使用app")
    @JsonProperty
    private String applyToApp;

    public CouponTypeEnum getCouponType() {
        return couponType;
    }

    public void setCouponType(CouponTypeEnum couponType) {
        this.couponType = couponType;
    }

    public BigDecimal getValue() {
        return value;
    }

    public void setValue(BigDecimal value) {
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

    public Map<RateType, BigDecimal> getFixedFeeRateMap() {
        return fixedFeeRateMap;
    }

    public void setFixedFeeRateMap(Map<RateType, BigDecimal> fixedFeeRateMap) {
        this.fixedFeeRateMap = fixedFeeRateMap;
    }

    public String getApplyToApp() {
        return applyToApp;
    }

    public void setApplyToApp(String applyToApp) {
        this.applyToApp = applyToApp;
    }
}
