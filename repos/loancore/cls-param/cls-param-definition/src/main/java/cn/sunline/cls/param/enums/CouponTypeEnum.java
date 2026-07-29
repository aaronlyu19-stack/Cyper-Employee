package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 优惠券类型
 */
@EnumInfo({
	"NONE| ",
	"INTEREST_DISCOUNT_COUPON|利息减免券",
	"FIXED_RATE_COUPON|利率折扣券",
	"INTEREST_FREE|免息券",
	"INTEREST|利息抵用券",
	"INTEREST_OFF|利息直减券",
	"FIXED_FEE_RATE_COUPON|利率折扣券",
	"REPAY_INTEREST|还款利息直减券",
	"REPAY_INTEREST_DISCOUNT|还款利息折扣券",
	"INTEREST_DISCOUNT|借款券-利息折扣",
	"ASSIGN_INTEREST_RATE|指定利率券",
	"DCP_REDUCE|DCP交易立减",
	"LEND_CASH_REWARD|返现红包",
	"TRADE_FULL_MINUS|交易满减券",
	"INTEREST_DISCOUNT|利息优惠券",
	"INTEREST_RATE_DISCOUNT|新利率折扣券",
	"YHQ_INTEREST|息费优惠券",
	"YHQ_FEERATE|息费利率券"
})
public enum CouponTypeEnum {
	NONE(""),
    INTEREST_DISCOUNT_COUPON("利息减免券"),
    FIXED_RATE_COUPON("利率折扣券"),
    INTEREST_FREE("免息券"),
    INTEREST("利息抵用券"),
    INTEREST_OFF("利息直减券"),
    FIXED_FEE_RATE_COUPON("利率折扣券"),
    REPAY_INTEREST("还款利息直减券"),
    REPAY_INTEREST_DISCOUNT("还款利息折扣券"),
	//INTEREST_DISCOUNT("借款券-利息折扣"),
	ASSIGN_INTEREST_RATE("指定利率券"),
	DCP_REDUCE("DCP交易立减"),
	LEND_CASH_REWARD("返现红包"),
	/****************************************营销工具项目新增******************************************/
	// "交易满减券"
	TRADE_FULL_MINUS("交易满减券"),
	// "利息优惠券"
	INTEREST_DISCOUNT("利息优惠券"),
	// "新利率折扣券"
	INTEREST_RATE_DISCOUNT("新利率折扣券"),
	/****************************************营销工具项目新增******************************************/
	INTEREST_FREE_NEW("新免息券"),
	/****************************************息费改造新增******************************************/
	YHQ_INTEREST("息费优惠券"),
	YHQ_FEERATE("息费利率券")
	;
	
	private CouponTypeEnum(String desc) {
		this.desc = desc;
	}

	private String desc;

	public String getDesc() {
		return desc;
	}

	public void setDesc(String desc) {
		this.desc = desc;
	}
	
}