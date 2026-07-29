package cn.sunline.cls.own.service.api.tnt.proto;

import java.math.BigDecimal;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;

import javax.validation.constraints.NotBlank;

import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.rpc.common.txn.process.ReqInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 借款试算接口请求
 * 
 * @author pengjingbei
 */
public class TNTLoanSetupReq extends ReqInfo {
	private static final long serialVersionUID = 8533808270983990372L;

	/**
	 * 贷款产品代码
	 */
	@NotBlank(message="贷款产品代码[productCd]不能为空")
	@JsonProperty
	private String productCd;
	
	/**
	 * 贷款子产品代码
	 */
	@NotBlank(message="贷款子产品代码[productSubCd]不能为空")
	@JsonProperty
	private String productSubCd;
	
	/**
	 * 申请金额 
	 */
	@NotNull(message="申请金额不能为空")
	@DecimalMin(value="0", inclusive=false, message="申请金额必须大于0")
	@JsonProperty
	private BigDecimal applyAmt;
	
	/**
	 * 申请期数
	 */
	@NotNull(message="申请期数不能为空")
	@DecimalMin(value="0", inclusive=false, message="申请期数必须大于0")
	@JsonProperty
	private Integer loanTerm;
	
	/**
	 * 基准利率单位
	 */
	@JsonProperty
	private RatePeriod intRatePeriod;
	/**
	 * 基础利率
	 */
	@DecimalMin(value="0", inclusive=false, message="申请期数必须大于0")
	@JsonProperty
	private BigDecimal baseRate;
	/**
	 * 浮动比例
	 */
	@DecimalMin(value="0", inclusive=false, message="申请期数必须大于0")
	@JsonProperty
	private BigDecimal floatRate;
	
	
	public String getProductCd() {
		return productCd;
	}
	public void setProductCd(String productCd) {
		this.productCd = productCd;
	}
	public String getProductSubCd() {
		return productSubCd;
	}
	public void setProductSubCd(String productSubCd) {
		this.productSubCd = productSubCd;
	}
	public BigDecimal getApplyAmt() {
		return applyAmt;
	}
	public void setApplyAmt(BigDecimal applyAmt) {
		this.applyAmt = applyAmt;
	}
	public Integer getLoanTerm() {
		return loanTerm;
	}
	public void setLoanTerm(Integer loanTerm) {
		this.loanTerm = loanTerm;
	}
	public RatePeriod getIntRatePeriod() {
		return intRatePeriod;
	}
	public void setIntRatePeriod(RatePeriod intRatePeriod) {
		this.intRatePeriod = intRatePeriod;
	}
	public BigDecimal getBaseRate() {
		return baseRate;
	}
	public void setBaseRate(BigDecimal baseRate) {
		this.baseRate = baseRate;
	}
	public BigDecimal getFloatRate() {
		return floatRate;
	}
	public void setFloatRate(BigDecimal floatRate) {
		this.floatRate = floatRate;
	}
}
