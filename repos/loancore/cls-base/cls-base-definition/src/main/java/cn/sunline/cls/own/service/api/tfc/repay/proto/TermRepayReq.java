package cn.sunline.cls.own.service.api.tfc.repay.proto;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 按期还款req
 * @author liruilin
 */
public class TermRepayReq extends RepayReq{
	private static final long serialVersionUID = -1;
	
	/**
	 * 最大期数
	 * 从逾期第一期还到该期
	 */
	@NotNull
	@DecimalMin(value="0", inclusive=false, message="还款金额必须大于0")
	@JsonProperty
	private Integer termNo;
	/**
	 * 优惠券
	 */
	@JsonProperty
	protected Coupons coupons;

	public Integer getTermNo() {
		return termNo;
	}

	public void setTermNo(Integer termNo) {
		this.termNo = termNo;
	}

	public Coupons getCoupons() {
		return coupons;
	}

	public void setCoupons(Coupons coupons) {
		this.coupons = coupons;
	}
	
}
