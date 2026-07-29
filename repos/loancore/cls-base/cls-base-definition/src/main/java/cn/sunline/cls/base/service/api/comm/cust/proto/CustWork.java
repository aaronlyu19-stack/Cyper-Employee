package cn.sunline.cls.base.service.api.comm.cust.proto;

import cn.sunline.common.enums.Indicator;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 客户工作信息
 * </p>
 * 被引用服务列表:</br>
 * {TFDSetupWithdrawReq}</br>
 * 
 * @author liruilin
 */
public class CustWork implements Serializable {
	private static final long serialVersionUID = -6573158021001055237L;

	@NotNull(message = "公司名称不能为空")
	@Length(max = 80, message = "公司名称[corpName]长度不能超过80位")
	@JsonProperty
	private String corpName;
	
	@Length(max = 1, message = "公司行业[corpIndustry]长度不能超过1位")
	@JsonProperty
	private String corpIndustry;
	
	@Length(max = 1, message = "公司性质[corpStructure]长度不能超过1位")
	@JsonProperty
	private String corpStructure;
	
	@Length(max = 80, message = "任职部门[corpDept]长度不能超过80位")
	@JsonProperty
	private String corpDept;
	
	@Length(max = 1, message = "公司职务[corpPost]长度不能超过1位")
	@JsonProperty
	private String corpPost;
	
	@Length(max = 20, message = "公司电话[corpPost]长度不能超过20位")
	@JsonProperty
	private String corpPhone;
	
	@Length(max = 20, message = "公司传真[corpFax]长度不能超过20位")
	@JsonProperty
	private String corpFax;
	
	@Length(max = 100, message = "公司邮箱[corpEmail]长度不能超过100位")
	@JsonProperty
	private String corpEmail;
	
	@Length(max = 10, message = "职称[titleOfTechnical]长度不能超过10位")
	@JsonProperty
	private String titleOfTechnical;

	@JsonProperty
	private Date corpStandFrom;
	
	@Digits(fraction = 0, integer = 2, message = "工作年限[workingYears]长度应为2位正整数")
	@JsonProperty
	private Integer workingYears;
	
	@Length(max = 1, message = "职业[occupation]长度不能超过1位")
	@JsonProperty
	private String occupation;
	
	@Length(max = 10, message = "发薪方式[corpPayWay]长度不能超过10位")
	@JsonProperty
	private String corpPayWay;
	
	@Length(max = 2, message = "发薪日[corpPayDay]长度不能超过2位")
	@JsonProperty
	private String corpPayDay;
	
	@Length(max = 10, message = "私营企业类型[priEnterpriseType]长度不能超过10位")
	@JsonProperty
	private String priEnterpriseType;
	
	/**
	 * 是否私营业主
	 */
	@JsonProperty
	private Indicator isEnterpriseOwner;
	
	@Length(max = 100, message = "主营业务[mainBusiness]长度不能超过100位")
	@JsonProperty
	private String mainBusiness;
	
	@DecimalMin(value = "0", inclusive = true, message = "年营业额[annualTurnover]应不小于0")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private BigDecimal annualTurnover;
	
	@DecimalMin(value = "0", inclusive = true, message = "公司月总收入/万元[corpMonthAmt]应不小于")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private BigDecimal corpMonthAmt;
	
	@Digits(fraction = 0, integer = 5, message = "员工人数/人[employeeCnt]长度应为5位正整数")
	@JsonProperty
	private Integer employeeCnt;

	public String getCorpName() {
		return corpName;
	}

	public void setCorpName(String corpName) {
		this.corpName = corpName;
	}

	public String getCorpIndustry() {
		return corpIndustry;
	}

	public void setCorpIndustry(String corpIndustry) {
		this.corpIndustry = corpIndustry;
	}

	public String getCorpStructure() {
		return corpStructure;
	}

	public void setCorpStructure(String corpStructure) {
		this.corpStructure = corpStructure;
	}

	public String getCorpDept() {
		return corpDept;
	}

	public void setCorpDept(String corpDept) {
		this.corpDept = corpDept;
	}

	public String getCorpPost() {
		return corpPost;
	}

	public void setCorpPost(String corpPost) {
		this.corpPost = corpPost;
	}

	public String getCorpPhone() {
		return corpPhone;
	}

	public void setCorpPhone(String corpPhone) {
		this.corpPhone = corpPhone;
	}

	public String getCorpFax() {
		return corpFax;
	}

	public void setCorpFax(String corpFax) {
		this.corpFax = corpFax;
	}

	public String getCorpEmail() {
		return corpEmail;
	}

	public void setCorpEmail(String corpEmail) {
		this.corpEmail = corpEmail;
	}

	public String getTitleOfTechnical() {
		return titleOfTechnical;
	}

	public void setTitleOfTechnical(String titleOfTechnical) {
		this.titleOfTechnical = titleOfTechnical;
	}

	public Date getCorpStandFrom() {
		return corpStandFrom;
	}

	public void setCorpStandFrom(Date corpStandFrom) {
		this.corpStandFrom = corpStandFrom;
	}

	public Integer getWorkingYears() {
		return workingYears;
	}

	public void setWorkingYears(Integer workingYears) {
		this.workingYears = workingYears;
	}

	public String getOccupation() {
		return occupation;
	}

	public void setOccupation(String occupation) {
		this.occupation = occupation;
	}

	public String getCorpPayWay() {
		return corpPayWay;
	}

	public void setCorpPayWay(String corpPayWay) {
		this.corpPayWay = corpPayWay;
	}

	public String getCorpPayDay() {
		return corpPayDay;
	}

	public void setCorpPayDay(String corpPayDay) {
		this.corpPayDay = corpPayDay;
	}

	public String getPriEnterpriseType() {
		return priEnterpriseType;
	}

	public void setPriEnterpriseType(String priEnterpriseType) {
		this.priEnterpriseType = priEnterpriseType;
	}

	public Indicator getIsEnterpriseOwner() {
		return isEnterpriseOwner;
	}

	public void setIsEnterpriseOwner(Indicator isEnterpriseOwner) {
		this.isEnterpriseOwner = isEnterpriseOwner;
	}

	public String getMainBusiness() {
		return mainBusiness;
	}

	public void setMainBusiness(String mainBusiness) {
		this.mainBusiness = mainBusiness;
	}

	public BigDecimal getAnnualTurnover() {
		return annualTurnover;
	}

	public void setAnnualTurnover(BigDecimal annualTurnover) {
		this.annualTurnover = annualTurnover;
	}

	public BigDecimal getCorpMonthAmt() {
		return corpMonthAmt;
	}

	public void setCorpMonthAmt(BigDecimal corpMonthAmt) {
		this.corpMonthAmt = corpMonthAmt;
	}

	public Integer getEmployeeCnt() {
		return employeeCnt;
	}

	public void setEmployeeCnt(Integer employeeCnt) {
		this.employeeCnt = employeeCnt;
	}

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
	}
}
