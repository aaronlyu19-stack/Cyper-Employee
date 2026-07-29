package cn.sunline.feignclient.model.tfd;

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

import cn.sunline.cls.param.enums.RatePeriod;


/**
 * 协议定价表</p>
 *  被引用服务列表:</br>
 *  {TFDSetupWithdrawReq}</br>
 *  {TFDWithdrawReq}</br>
 *  {TNTWithdrawReq}</br>
 * 
 * @author yuyang
 */
public class AgreementRateReqFeign implements Serializable {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 基准利率单位
	 */
	@JsonProperty
	private RatePeriod interestRatePeriod;
	
	/**
	 * 默认基准利率
	 */
	@DecimalMin(value="0", inclusive=true, message="默认基准利率[interestRate]应不小于0")
	@Digits(integer=12, fraction=8)
	@JsonProperty
	private BigDecimal interestRate;
	
	/**
	 * 客户风险定价
	 */
	@Digits(integer=12, fraction=8)
	@JsonProperty
	private BigDecimal riskIntRate;
	
	/**
	 * 资金方靠档利率
	 */
	@Digits(integer=12, fraction=8)
	@JsonProperty
	private BigDecimal fundDepIntRate;
	
	/**
	 * 资金方成本利率
	 */
	@Digits(integer=12, fraction=8)
	@JsonProperty
	private BigDecimal fundCostIntRate;
	
	/**
	 * 贷款服务费
	 */
	@Valid
	@JsonProperty
	private ServiceFeeDefItemFeign loanServFeeDef;
	
	/**
	 * 分期服务费
	 */
	@Valid
	@JsonProperty
	private ServiceFeeDefItemFeign termServFeeDef;
	
	/**
	 * 其他服务费定价
	 */
	@Valid
	@JsonProperty
	private List<ServiceFeeDefItemFeign> serviceFeeList = new ArrayList<ServiceFeeDefItemFeign>();
	
	/**
	 * 提款提货手续费
	 */
	@Valid
	@JsonProperty
	private ChargeFeeDefItemFeign withdrawFeeDef;
	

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


	public ServiceFeeDefItemFeign getLoanServFeeDef() {
		return loanServFeeDef;
	}


	public void setLoanServFeeDef(ServiceFeeDefItemFeign loanServFeeDef) {
		this.loanServFeeDef = loanServFeeDef;
	}


	public ServiceFeeDefItemFeign getTermServFeeDef() {
		return termServFeeDef;
	}


	public void setTermServFeeDef(ServiceFeeDefItemFeign termServFeeDef) {
		this.termServFeeDef = termServFeeDef;
	}


	public List<ServiceFeeDefItemFeign> getServiceFeeList() {
		return serviceFeeList;
	}


	public void setServiceFeeList(List<ServiceFeeDefItemFeign> serviceFeeList) {
		this.serviceFeeList = serviceFeeList;
	}


	public ChargeFeeDefItemFeign getWithdrawFeeDef() {
		return withdrawFeeDef;
	}


	public void setWithdrawFeeDef(ChargeFeeDefItemFeign withdrawFeeDef) {
		this.withdrawFeeDef = withdrawFeeDef;
	}


	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
	}
	
}
