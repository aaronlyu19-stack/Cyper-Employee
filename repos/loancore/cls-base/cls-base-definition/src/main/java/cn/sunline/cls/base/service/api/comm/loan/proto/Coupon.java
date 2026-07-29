package cn.sunline.cls.base.service.api.comm.loan.proto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.CouponTypeEnum;


/**
 *  优惠券</p>
 *  被引用服务列表:</br>
 *  { TFDSetupWithdrawReq}</br>
 *  { TFDWithdrawReq}</br>
 *  { TNTWithdrawReq}</br>
 * 
 * @author yuyang
 */
public class Coupon implements Serializable {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 优惠券ID
	 */
	@JsonProperty
	private String couponId;
	
	/**
	 * 优惠券类型
		INTEREST_DISCOUNT|借款券-利息折扣
		INTEREST_FREE|借款券-免息
		ASSIGN_INTEREST_RATE|指定利率券
		DCP_REDUCE|DCP交易立减
	 */
	@JsonProperty
	private CouponTypeEnum couponTypeEnum;
	
	/**
	 * 优惠值
	 */
	@JsonProperty
	private Integer value;
	
	/**
	 * 优惠券扩展信息
	 */
	@JsonProperty
	private String useConditions;

	public String getCouponId() {
		return couponId;
	}

	public void setCouponId(String couponId) {
		this.couponId = couponId;
	}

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

	public String getUseConditions() {
		return useConditions;
	}

	public void setUseConditions(String useConditions) {
		this.useConditions = useConditions;
	}
	
}
