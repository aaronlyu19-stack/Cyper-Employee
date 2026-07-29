package cn.sunline.cls.base.service.api.comm.cust.proto;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 商品订单信息
 * 被引用服务列表:</br>
 *  {ContractInfo}</br>
 *  {TFDSetupWithdrawReq}</br>
 *  {TFDWithdrawReq}</br>
 * 
 * @author chenpengyu 13526652680
 * 2017年3月21日 下午6:30:38
 */
public class ShoppingList implements Serializable {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 商品件数
	 */
	@JsonProperty
	private Integer itemCnt;
	
	/**
	 * 业务订单金额
	 */
	// @NotNull(message="业务订单金额[bizOrderAmt]不能为空")
	@JsonProperty
	private BigDecimal bizOrderAmt;
	
	/**
	 * 首付金额
	 */
	// @NotNull(message="首付金额[downPayment]不能为空")
	@JsonProperty
	private BigDecimal downPayment;
	
	/**
	 * 补贴金额
	 */
	// @NotNull(message="补贴金额[subsidyAmt]不能为空")
	@JsonProperty
	private BigDecimal subsidyAmt;
	
	/**
	 * 提款金额
	 */
	// @NotNull(message="提款金额[withdrawAmt]不能为空")
	@JsonProperty
	private BigDecimal withdrawAmt;
	
	/**
	 * 配送地址
	 */
	@JsonProperty
	private String consigneeAddress;
	
	/**
	 * 购物日期
	 */
	@JsonProperty
	private Date setupDate;
	
	/**
	 * 支付方式
	 */
	@JsonProperty
	private String payMode;
	
	/**
	 * 付款码
	 */
	@JsonProperty
	private String payAuthCode;
	
	/**
	 * 销售人
	 */
	@JsonProperty
	private String promoter;
	
	/**
	 * 营销活动编号
	 */
	@JsonProperty
	private String promotionCd;
	
	/**
	 * 商品详情列表
	 */
	// @NotNull(message="商品详情列表不能为空")
	@JsonProperty
	private List<ShoppingItem> shoppingItems;
	

	public BigDecimal getBizOrderAmt() {
		return bizOrderAmt;
	}

	public void setBizOrderAmt(BigDecimal bizOrderAmt) {
		this.bizOrderAmt = bizOrderAmt;
	}

	public BigDecimal getDownPayment() {
		return downPayment;
	}

	public void setDownPayment(BigDecimal downPayment) {
		this.downPayment = downPayment;
	}

	public BigDecimal getSubsidyAmt() {
		return subsidyAmt;
	}

	public void setSubsidyAmt(BigDecimal subsidyAmt) {
		this.subsidyAmt = subsidyAmt;
	}

	public BigDecimal getWithdrawAmt() {
		return withdrawAmt;
	}

	public void setWithdrawAmt(BigDecimal withdrawAmt) {
		this.withdrawAmt = withdrawAmt;
	}

	public String getPayMode() {
		return payMode;
	}

	public void setPayMode(String payMode) {
		this.payMode = payMode;
	}

	public String getPayAuthCode() {
		return payAuthCode;
	}

	public void setPayAuthCode(String payAuthCode) {
		this.payAuthCode = payAuthCode;
	}

	public String getPromoter() {
		return promoter;
	}

	public void setPromoter(String promoter) {
		this.promoter = promoter;
	}

	public String getPromotionCd() {
		return promotionCd;
	}

	public void setPromotionCd(String promotionCd) {
		this.promotionCd = promotionCd;
	}

	public List<ShoppingItem> getShoppingItems() {
		return shoppingItems;
	}

	public void setShoppingItems(List<ShoppingItem> shoppingItems) {
		this.shoppingItems = shoppingItems;
	}

	public Integer getItemCnt() {
		return itemCnt;
	}

	public void setItemCnt(Integer itemCnt) {
		this.itemCnt = itemCnt;
	}

	public Date getSetupDate() {
		return setupDate;
	}

	public void setSetupDate(Date setupDate) {
		this.setupDate = setupDate;
	}
	
	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
	}

	public String getConsigneeAddress() {
		return consigneeAddress;
	}

	public void setConsigneeAddress(String consigneeAddress) {
		this.consigneeAddress = consigneeAddress;
	}
}
