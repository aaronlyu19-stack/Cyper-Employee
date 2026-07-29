/**
 * 
 */
package cn.sunline.cls.own.service.api.tfc.adv.proto;

import java.math.BigDecimal;
import java.util.List;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * 退货接口
 * 
 * @author Lisy
 * @date 2017年3月20日
 * @version 1.0 
 */
public class TFCReturnReq extends AdvanceReq{

	private static final long serialVersionUID = 1L;
	
	/**
	 * 商品订单编号
	 */
	// @NotNull(message="退货商品订单编号不能为空")
	@JsonProperty
	private Long shoppingListId;
	
	/**
	 * 商品列表
	 */
	// @NotNull(message="退货商品列表不能为空")
	@JsonProperty
	private List<Long> shoppingItemList;
	
	/**
	 * 退货金额
	 */
	@NotNull(message="退货金额[returnAmt]不能为空")
	@DecimalMin(value="0", inclusive=false, message="退货金额[returnAmt]必须大于0")
	@Digits(integer=15, fraction=2)
	@JsonProperty
	private BigDecimal returnAmt;
	
	/**
	 * 商户计划代码
	 */
	@JsonProperty
	private String merPlanCd;
	/**
	 * 合作商户代码
	 */
	@JsonProperty
	private String merPartnerCd;
	/**
	 * 合作子商户代码
	 */
	@JsonProperty
	private String merSubCd;
	
	/**
	 * 外部业务订单号
	 */
	@NotNull(message="外部业务订单号[exBizOrderId]不能为空")
	@JsonProperty
	private String exBizOrderId;
	
	/**
	 * 外部商户交易流水号
	 */
	@NotNull(message="外部商户交易流水号[exMerTxnSeq]不能为空")
	@JsonProperty
	private String exMerTxnSeq;
	
	public BigDecimal getReturnAmt() {
		return returnAmt;
	}

	public void setReturnAmt(BigDecimal returnAmt) {
		this.returnAmt = returnAmt;
	}
	
	public Long getShoppingListId() {
		return shoppingListId;
	}

	public List<Long> getShoppingItemList() {
		return shoppingItemList;
	}

	public String getMerPlanCd() {
		return merPlanCd;
	}

	public String getMerPartnerCd() {
		return merPartnerCd;
	}

	public String getMerSubCd() {
		return merSubCd;
	}

	public String getExBizOrderId() {
		return exBizOrderId;
	}

	public String getExMerTxnSeq() {
		return exMerTxnSeq;
	}

	public void setMerPlanCd(String merPlanCd) {
		this.merPlanCd = merPlanCd;
	}

	public void setMerPartnerCd(String merPartnerCd) {
		this.merPartnerCd = merPartnerCd;
	}

	public void setMerSubCd(String merSubCd) {
		this.merSubCd = merSubCd;
	}

	public void setExBizOrderId(String exBizOrderId) {
		this.exBizOrderId = exBizOrderId;
	}

	public void setExMerTxnSeq(String exMerTxnSeq) {
		this.exMerTxnSeq = exMerTxnSeq;
	}

	public void setShoppingListId(Long shoppingListId) {
		this.shoppingListId = shoppingListId;
	}

	public void setShoppingItemList(List<Long> shoppingItemList) {
		this.shoppingItemList = shoppingItemList;
	}
}
