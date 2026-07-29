package cn.sunline.cls.base.facility.repay.trial;

import java.math.BigDecimal;

public class Coupons {
	/**
	 * 优惠券ID
	 */
	private String couponsId;
	/**
	 * 优惠券类型
	 */
	private String couponsType;
	/**
	 * 优惠金额
	 */
	private BigDecimal couponAmt;
	/**
	 * 优惠折扣
	 */
	private BigDecimal discount;
	/**
	 * 最高减免金额
	 */
	private BigDecimal maxDiscountAmt;
	public String getCouponsId() {
		return couponsId;
	}
	public void setCouponsId(String couponsId) {
		this.couponsId = couponsId;
	}
	public String getCouponsType() {
		return couponsType;
	}
	public void setCouponsType(String couponsType) {
		this.couponsType = couponsType;
	}
	public BigDecimal getCouponAmt() {
		return couponAmt;
	}
	public void setCouponAmt(BigDecimal couponAmt) {
		this.couponAmt = couponAmt;
	}
	public BigDecimal getDiscount() {
		return discount;
	}
	public void setDiscount(BigDecimal discount) {
		this.discount = discount;
	}
	public BigDecimal getMaxDiscountAmt() {
		return maxDiscountAmt;
	}
	public void setMaxDiscountAmt(BigDecimal maxDiscountAmt) {
		this.maxDiscountAmt = maxDiscountAmt;
	}
	
}
