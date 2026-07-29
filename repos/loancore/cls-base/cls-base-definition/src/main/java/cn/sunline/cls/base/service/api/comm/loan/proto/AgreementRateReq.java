package cn.sunline.cls.base.service.api.comm.loan.proto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.base.service.api.comm.param.proto.ChargeFeeDefItem;
import cn.sunline.cls.base.service.api.comm.param.proto.ServiceFeeDefItem;
import cn.sunline.cls.param.enums.RatePeriod;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 协议定价表</p>
 *  被引用服务列表:</br>
 *  {TFDSetupWithdrawReq}</br>
 *  {TFDWithdrawReq}</br>
 *  {TNTWithdrawReq}</br>
 * 
 * @author yuyang
 */
@ApiModel(value="协议利率")
public class AgreementRateReq implements Serializable {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 基准利率单位
	 */
	@JsonProperty
	@ApiModelProperty(value="基准利率单位 Y|年 M|月 D|日")
	private RatePeriod interestRatePeriod;
	
	/**
	 * 默认基准利率
	 */
	@ApiModelProperty(value="默认基准利率")
	@DecimalMin(value="0", inclusive=true, message="默认基准利率[interestRate]应不小于0")
	@Digits(integer=12, fraction=8)
	@JsonProperty
	private BigDecimal interestRate;
	
	/**
	 * 客户风险定价
	 */
	@ApiModelProperty(value="客户风险定价")
	@Digits(integer=12, fraction=8)
	@JsonProperty
	private BigDecimal riskIntRate;
	
	/**
	 * 资金方靠档利率
	 */
	@ApiModelProperty(value="资金方靠档利率")
	@Digits(integer=12, fraction=8)
	@JsonProperty
	private BigDecimal fundDepIntRate;
	
	/**
	 * 资金方成本利率
	 */
	@ApiModelProperty(value="资金方成本利率")
	@Digits(integer=12, fraction=8)
	@JsonProperty
	private BigDecimal fundCostIntRate;
	
	/**
	 * 贷款服务费
	 */
	@ApiModelProperty(value="贷款服务费")
	@Valid
	@JsonProperty
	private ServiceFeeDefItem loanServFeeDef;
	
	/**
	 * 分期服务费
	 */
	@ApiModelProperty(value="分期服务费")
	@Valid
	@JsonProperty
	private ServiceFeeDefItem termServFeeDef;
	
	/**
	 * 其他服务费定价
	 */
	@ApiModelProperty(value="其他服务费定价")
	@Valid
	@JsonProperty
	private List<ServiceFeeDefItem> serviceFeeList = new ArrayList<ServiceFeeDefItem>();
	
	/**
	 * 提款提货手续费
	 */
	@ApiModelProperty(value="提款提货手续费")
	@Valid
	@JsonProperty
	private ChargeFeeDefItem withdrawFeeDef;
	

	public RatePeriod getInterestRatePeriod() {
		return interestRatePeriod;
	}


	public void setInterestRatePeriod(RatePeriod interestRatePeriod) {
		this.interestRatePeriod = interestRatePeriod;
	}


	public BigDecimal getInterestRate() {
		return interestRate;
	}


	public void setInterestRate(BigDecimal interestRate) {
		this.interestRate = interestRate;
	}


	public BigDecimal getRiskIntRate() {
		return riskIntRate;
	}


	public void setRiskIntRate(BigDecimal riskIntRate) {
		this.riskIntRate = riskIntRate;
	}


	public BigDecimal getFundDepIntRate() {
		return fundDepIntRate;
	}


	public void setFundDepIntRate(BigDecimal fundDepIntRate) {
		this.fundDepIntRate = fundDepIntRate;
	}


	public BigDecimal getFundCostIntRate() {
		return fundCostIntRate;
	}


	public void setFundCostIntRate(BigDecimal fundCostIntRate) {
		this.fundCostIntRate = fundCostIntRate;
	}


	public ServiceFeeDefItem getLoanServFeeDef() {
		return loanServFeeDef;
	}


	public void setLoanServFeeDef(ServiceFeeDefItem loanServFeeDef) {
		this.loanServFeeDef = loanServFeeDef;
	}


	public ServiceFeeDefItem getTermServFeeDef() {
		return termServFeeDef;
	}


	public void setTermServFeeDef(ServiceFeeDefItem termServFeeDef) {
		this.termServFeeDef = termServFeeDef;
	}


	public List<ServiceFeeDefItem> getServiceFeeList() {
		return serviceFeeList;
	}


	public void setServiceFeeList(List<ServiceFeeDefItem> serviceFeeList) {
		this.serviceFeeList = serviceFeeList;
	}


	public ChargeFeeDefItem getWithdrawFeeDef() {
		return withdrawFeeDef;
	}


	public void setWithdrawFeeDef(ChargeFeeDefItem withdrawFeeDef) {
		this.withdrawFeeDef = withdrawFeeDef;
	}


	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
	}
	
}
