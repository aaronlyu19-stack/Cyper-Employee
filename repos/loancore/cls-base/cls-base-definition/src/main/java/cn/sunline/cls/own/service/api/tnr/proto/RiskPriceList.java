package cn.sunline.cls.own.service.api.tnr.proto;

import java.io.Serializable;
import java.math.BigDecimal;

import javax.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 客户风险定价列表
 * @author niuxiwei
 *
 */
public class RiskPriceList implements Serializable{

	private static final long serialVersionUID = 1L;
	
	/**
	 * 产品组代码
	 */
	@NotBlank(message = "产品组代码不能为空")
	@JsonProperty
	private String productGroupCd;
	/**
	 * 产品代码
	 */
	@NotBlank(message = "产品代码不能为空")
	@JsonProperty
    private String productCd;
    /**
     * 期数
     */
	@NotBlank(message = "期数")
	@JsonProperty
    private Integer termNo;
    /**
     * 风险定价
     */
	@NotBlank(message = "风险定价")
	@JsonProperty
    private BigDecimal riskIntRate;
    public void setProductGroupCd(String productGroupCd) {
         this.productGroupCd = productGroupCd;
     }
     public String getProductGroupCd() {
         return productGroupCd;
     }

    public void setProductCd(String productCd) {
         this.productCd = productCd;
     }
     public String getProductCd() {
         return productCd;
     }
	public Integer getTermNo() {
		return termNo;
	}
	public void setTermNo(Integer termNo) {
		this.termNo = termNo;
	}
	public BigDecimal getRiskIntRate() {
		return riskIntRate;
	}
	public void setRiskIntRate(BigDecimal riskIntRate) {
		this.riskIntRate = riskIntRate;
	}

}
