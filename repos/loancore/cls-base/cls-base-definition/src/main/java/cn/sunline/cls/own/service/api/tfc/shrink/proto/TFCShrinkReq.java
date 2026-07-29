package cn.sunline.cls.own.service.api.tfc.shrink.proto;

import java.math.BigDecimal;
import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotNull;

import cn.sunline.cls.base.service.api.comm.loan.proto.Coupon;
import cn.sunline.cls.own.service.api.tfc.adv.proto.AdvanceReq;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.collect.Lists;


/** 
 * @author Lisy
 * @version 1.0 
 */
public class TFCShrinkReq extends AdvanceReq{

	private static final long serialVersionUID = 1L;

	
	/**
	 * 缩期期数
	 */
	@JsonProperty
	private Integer shrinkTerms;
	
	/**
	 * 还本金金额
	 */
	@NotNull(message="还本金金额[repayPrin]不能为空")
	@DecimalMin(value="0", inclusive=false, message="还本金金额[repayPrin]必须大于0")
	@Digits(integer=15, fraction=2)
	@JsonProperty
	private BigDecimal repayPrin;
	
	
	/**
	 * 优惠券信息信息
	 */
	@Valid
	@JsonProperty
	private List<Coupon> coupons = Lists.newArrayList();
	
	public BigDecimal getRepayPrin() {
		return repayPrin;
	}

	public void setRepayPrin(BigDecimal repayPrin) {
		this.repayPrin = repayPrin;
	}

	public Integer getShrinkTerms() {
		return shrinkTerms;
	}

	public void setShrinkTerms(Integer shrinkTerms) {
		this.shrinkTerms = shrinkTerms;
	}

	public List<Coupon> getCoupons() {
		return coupons;
	}

	public void setCoupons(List<Coupon> coupons) {
		this.coupons = coupons;
	}
	
}
