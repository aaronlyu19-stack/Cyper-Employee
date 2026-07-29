package cn.caijiajia.loancore.function.enums;

import lombok.Getter;

public enum CouponType {
	RATECUT(CouponGroup.AMOUNT,"息费直减"),
	RATEOUT(CouponGroup.AMOUNT,"息费折扣"),
	LIMITCUT(CouponGroup.AMOUNT,"额度免息"),
	PERIODCUT(CouponGroup.AMOUNT,"期数免息"),
	DAYSCUT(CouponGroup.AMOUNT,"天数免息"),
	FEERATE_OUT(CouponGroup.RATE,"利率打折"),
	FEERATE_DESIGN(CouponGroup.RATE,"利率指定"),
	;

	@Getter
	private CouponGroup couponGroup;
	@Getter
	private String description;

	private CouponType(CouponGroup couponGroup,String description){
		this.couponGroup = couponGroup;
		this.description = description;
	}


}
