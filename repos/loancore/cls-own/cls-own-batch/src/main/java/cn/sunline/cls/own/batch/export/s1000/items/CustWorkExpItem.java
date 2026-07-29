package cn.sunline.cls.own.batch.export.s1000.items;

import cn.sunline.common.enums.Indicator;
import cn.sunline.common.struct.CChar;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 卸数文件接口 工作信息
 * @author chenpengyu 13526652680
 * 2017年6月6日 下午12:23:50
 */
public class CustWorkExpItem implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 工作编号
	 */
	@CChar(value = 32, order = 10)
	public String workId;
	
	/**
	 * 客户编号
	 */
	@CChar(value = 32, order = 20)
	public String custId;
	
	/**
	 * 公司名称
	 */
	@CChar(value = 80, order = 30)
	public String corpName;
	
	/**
	 * 公司行业
	 */
	@CChar(value = 8, order = 40)
	public String corpIndustry;
	
	/**
	 * 公司性质
	 */
	@CChar(value = 8, order = 50)
	public String corpStructure;
	
	/**
	 * 任职部门
	 */
	@CChar(value = 80, order = 60)
	public String corpDept;
	
	/**
	 * 公司职务
	 */
	@CChar(value = 8, order = 70)
	public String corpPost;
	
	/**
	 * 公司电话
	 */
	@CChar(value = 32, order = 80)
	public String corpPhone;
	
	/**
	 * 公司传真
	 */
	@CChar(value = 32, order = 90)
	public String corpFax;
	
	/**
	 * 公司邮箱
	 */
	@CChar(value = 100, order = 100)
	public String corpEmail;
	
	/**
	 * 职称
	 */
	@CChar(value = 16, order = 110)
	public String titleOfTechnical;
	
	/**
	 * 入职日期
	 * 现单位工作起始年月
	 */
	@CChar(value = 32, order = 120, datePattern = "yyyy-MM-dd")
	public Date corpStandFrom;
	
	/**
	 * 工作年限
	 * 本单位工作年限
	 */
	@CChar(value = 8, order = 130)
	public Integer workingYears;
	
	/**
	 * 职业
	 */
	@CChar(value = 8, order = 140)
	public String occupation;
	
	/**
	 * 发薪方式
	 */
	@CChar(value = 16, order = 150)
	public String corpPayWay;
	
	/**
	 * 发薪日
	 */
	@CChar(value = 32, order = 160)
	public String corpPayDay;
	
	/**
	 * 私营企业类型
	 */
	@CChar(value = 32, order = 170)
	public String priEnterpriseType;
	
	/**
	 * 是否私营业主
	 */
	@CChar(value = 8, order = 180)
	public Indicator isEnterpriseOwner;
	
	/**
	 * 主营业务
	 */
	@CChar(value = 100, order = 190)
	public String mainBusiness;
	
	/**
	 * 年营业额
	 */
	@CChar(value = 32, order = 200)
	public BigDecimal annualTurnover;
	
	/**
	 * 公司月总收入/万元
	 */
	@CChar(value = 32, order = 210)
	public BigDecimal corpMonthAmt;
	
	/**
	 * 员工人数/人
	 */
	@CChar(value = 16, order = 220)
	public Integer employeeCnt;

	public String getWorkId() {
		return workId;
	}

	public void setWorkId(String workId) {
		this.workId = workId;
	}

	public String getCustId() {
		return custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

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
	
}
