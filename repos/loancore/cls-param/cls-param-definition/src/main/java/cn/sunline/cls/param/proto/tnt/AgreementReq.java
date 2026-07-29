package cn.sunline.cls.param.proto.tnt;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.DecimalMin;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import cn.sunline.cls.param.api.proto.param.ChargeFeeDefItem;
import cn.sunline.cls.param.api.proto.param.ServiceFeeDefItem;
import cn.sunline.cls.param.enums.RatePeriod;

/**
 * 协议定价表</p>
 * 
 * @author yuyang
 */
public class AgreementReq implements Serializable {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 基准利率单位
	 */
	private RatePeriod interestRatePeriod;
	
	/**
	 * 默认基准利率
	 */
	@DecimalMin(value="0", inclusive=true, message="默认基准利率[interestRate]应不小于0")
	private BigDecimal interestRate;
	
	/**
	 * 贷款服务费
	 */
	@Valid
	private ServiceFeeDefItem loanServFeeDef;
	
	/**
	 * 分期服务费
	 */
	@Valid
	private ServiceFeeDefItem termServFeeDef;
	
	/**
	 * 灵活包服务费
	 */
	@Valid
	private ServiceFeeDefItem GuaranteeFeeDef;
	
	/**
	 * 其他服务费定价
	 */
	@Valid
	private List<ServiceFeeDefItem> serviceFeeList = new ArrayList<ServiceFeeDefItem>();
	
	/**
	 * 印花税
	 */
	@Valid
	private ServiceFeeDefItem stampTaxDef;
	
	/**
	 * 增值税
	 */
	@Valid
	private ServiceFeeDefItem valueAddTaxDef;
	
	/**
	 * 提款提货手续费
	 */
	@Valid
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

	public ServiceFeeDefItem getGuaranteeFeeDef() {
		return GuaranteeFeeDef;
	}

	public void setGuaranteeFeeDef(ServiceFeeDefItem GuaranteeFeeDef) {
		this.GuaranteeFeeDef = GuaranteeFeeDef;
	}

	public List<ServiceFeeDefItem> getServiceFeeList() {
		return serviceFeeList;
	}

	public void setServiceFeeList(List<ServiceFeeDefItem> serviceFeeList) {
		this.serviceFeeList = serviceFeeList;
	}

	public ServiceFeeDefItem getStampTaxDef() {
		return stampTaxDef;
	}

	public void setStampTaxDef(ServiceFeeDefItem stampTaxDef) {
		this.stampTaxDef = stampTaxDef;
	}

	public ServiceFeeDefItem getValueAddTaxDef() {
		return valueAddTaxDef;
	}

	public void setValueAddTaxDef(ServiceFeeDefItem valueAddTaxDef) {
		this.valueAddTaxDef = valueAddTaxDef;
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
