package cn.sunline.cls.own.batch.export.s1000.items;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import cn.sunline.common.enums.Indicator;
import cn.sunline.common.struct.CChar;
import cn.sunline.yer.dictionary.enums.CertType;
import cn.sunline.yer.dictionary.enums.Gender;

/**
 * 卸数文件接口 客户
 * @author chenpengyu 13526652680
 * 2017年6月6日 下午3:06:15
 */
public class CustInfoExpItem implements Serializable {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 客户编号
	 */
	@CChar(value = 32, order = 10)
	public String custId;
	
	/**
	 * 证件号码
	 */
	@CChar(value = 32, order = 20)
	public String certNo;
	
	/**
	 * 证件类型
	 */
	@CChar(value = 32, order = 30)
	public CertType certType;
	
	/**
	 * 客户姓名
	 */
	@CChar(value = 80, order = 40)
	public String custName;
	
	/**
	 * 性别
	 */
	@CChar(value = 32, order = 50)
	public Gender gender;
	
	/**
	 * 出生日期
	 */
	@CChar(value = 32, order = 60, datePattern = "yyyy-MM-dd")
	public Date birthDate;
	
	/**
	 * 手机号
	 */
	@CChar(value = 32, order = 70)
	public String mobile;
	
	/**
	 * 电话
	 */
	@CChar(value = 32, order = 80)
	public String phone;
	
	/**
	 * 电子邮箱
	 */
	@CChar(value = 80, order = 90)
	public String email;
	
	/**
	 * 内部员工号
	 */
	@CChar(value = 32, order = 110)
	public String exStaffId;
	
	/**
	 * 国籍
	 */
	@CChar(value = 32, order = 120)
	public String nationality;
	
	/**
	 * 称谓
	 */
	@CChar(value = 8, order = 130)
	public String title;
	
	/**
	 * 职业
	 */
	@CChar(value = 8, order = 140)
	public String occupation;
	
	/**
	 * 是否永久居住
	 */
	@CChar(value = 8, order = 150)
	public Indicator prOfCountry;
	
	/**
	 * 永久居住地国家代码
	 */
	@CChar(value = 32, order = 160)
	public String residencyCountryCd;
	
	/**
	 * 是否在职
	 */
	@CChar(value = 8, order = 170)
	public Indicator isWorking;
	
	/**
	 * 婚姻状况
	 */
	@CChar(value = 8, order = 180)
	public String maritalStatus;
	
	/**
	 * 教育状况
	 */
	@CChar(value = 8, order = 190)
	public String education;
	
	/**
	 * 风险情况
	 */
	@CChar(value = 8, order = 200)
	public String socialStatus;
	
	/**
	 * 发证机关所在地址
	 */
	@CChar(value = 200, order = 210)
	public String idIssAddr;
	
	/**
	 * 流动资产等级
	 */
	@CChar(value = 8, order = 220)
	public String liquidAssetsLv;
	
	/**
	 * 抚养人数
	 */
	@CChar(value = 32, order = 230)
	public Integer nbrOfDependents;
	
	/**
	 * 社保缴存金额
	 */
	@CChar(value = 32, order = 240)
	public BigDecimal socialInsAmt;
	
	/**
	 * 驾驶证号
	 */
	@CChar(value = 32, order = 250)
	public String driveLicenseNbr;
	
	/**
	 * 驾驶证登记日期
	 */
	@CChar(value = 32, order = 260, datePattern = "yyyy-MM-dd")
	public Date driveLicenseDate;
	
	/**
	 * 预留问题
	 */
	@CChar(value = 80, order = 270)
	public String secureQuestion;
	
	/**
	 * 预留答案
	 */
	@CChar(value = 80, order = 280)
	public String secureAnswer;
	
	/**
	 * 最高学历
	 */
	@CChar(value = 8, order = 290)
	public String eduexperience;
	
	/**
	 * 个人收入标识 
	 */
	@CChar(value = 8, order = 300)
	public String incomeFlag;
	
	/**
	 * 个人月收入
	 */
	@CChar(value = 32, order = 310)
	public BigDecimal monthlyWages;
	
	/**
	 * 生效日期
	 */
	@CChar(value = 32, order = 320, datePattern = "yyyy-MM-dd")
	public Date setupDate;
	
	/**
	 * 客户浮动利率
	 */
	@CChar(value = 32, order = 330)
	public BigDecimal floatRate;
	
	/**
	 * 客户分类
	 */
	@CChar(value = 32, order = 340)
	public String custGroup;

	
	public String getCustId() {
		return custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getCertNo() {
		return certNo;
	}

	public void setCertNo(String certNo) {
		this.certNo = certNo;
	}

	public CertType getCertType() {
		return certType;
	}

	public void setCertType(CertType certType) {
		this.certType = certType;
	}

	public String getCustName() {
		return custName;
	}

	public void setCustName(String custName) {
		this.custName = custName;
	}

	public Gender getGender() {
		return gender;
	}

	public void setGender(Gender gender) {
		this.gender = gender;
	}

	public Date getBirthDate() {
		return birthDate;
	}

	public void setBirthDate(Date birthDate) {
		this.birthDate = birthDate;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getExStaffId() {
		return exStaffId;
	}

	public void setExStaffId(String exStaffId) {
		this.exStaffId = exStaffId;
	}

	public String getNationality() {
		return nationality;
	}

	public void setNationality(String nationality) {
		this.nationality = nationality;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getOccupation() {
		return occupation;
	}

	public void setOccupation(String occupation) {
		this.occupation = occupation;
	}

	public Indicator getPrOfCountry() {
		return prOfCountry;
	}

	public void setPrOfCountry(Indicator prOfCountry) {
		this.prOfCountry = prOfCountry;
	}

	public String getResidencyCountryCd() {
		return residencyCountryCd;
	}

	public void setResidencyCountryCd(String residencyCountryCd) {
		this.residencyCountryCd = residencyCountryCd;
	}

	public Indicator getIsWorking() {
		return isWorking;
	}

	public void setIsWorking(Indicator isWorking) {
		this.isWorking = isWorking;
	}

	public String getMaritalStatus() {
		return maritalStatus;
	}

	public void setMaritalStatus(String maritalStatus) {
		this.maritalStatus = maritalStatus;
	}

	public String getEducation() {
		return education;
	}

	public void setEducation(String education) {
		this.education = education;
	}

	public String getSocialStatus() {
		return socialStatus;
	}

	public void setSocialStatus(String socialStatus) {
		this.socialStatus = socialStatus;
	}

	public String getIdIssAddr() {
		return idIssAddr;
	}

	public void setIdIssAddr(String idIssAddr) {
		this.idIssAddr = idIssAddr;
	}

	public String getLiquidAssetsLv() {
		return liquidAssetsLv;
	}

	public void setLiquidAssetsLv(String liquidAssetsLv) {
		this.liquidAssetsLv = liquidAssetsLv;
	}

	public Integer getNbrOfDependents() {
		return nbrOfDependents;
	}

	public void setNbrOfDependents(Integer nbrOfDependents) {
		this.nbrOfDependents = nbrOfDependents;
	}

	public BigDecimal getSocialInsAmt() {
		return socialInsAmt;
	}

	public void setSocialInsAmt(BigDecimal socialInsAmt) {
		this.socialInsAmt = socialInsAmt;
	}

	public String getDriveLicenseNbr() {
		return driveLicenseNbr;
	}

	public void setDriveLicenseNbr(String driveLicenseNbr) {
		this.driveLicenseNbr = driveLicenseNbr;
	}

	public Date getDriveLicenseDate() {
		return driveLicenseDate;
	}

	public void setDriveLicenseDate(Date driveLicenseDate) {
		this.driveLicenseDate = driveLicenseDate;
	}

	public String getSecureQuestion() {
		return secureQuestion;
	}

	public void setSecureQuestion(String secureQuestion) {
		this.secureQuestion = secureQuestion;
	}

	public String getSecureAnswer() {
		return secureAnswer;
	}

	public void setSecureAnswer(String secureAnswer) {
		this.secureAnswer = secureAnswer;
	}

	public String getEduexperience() {
		return eduexperience;
	}

	public void setEduexperience(String eduexperience) {
		this.eduexperience = eduexperience;
	}

	public String getIncomeFlag() {
		return incomeFlag;
	}

	public void setIncomeFlag(String incomeFlag) {
		this.incomeFlag = incomeFlag;
	}

	public BigDecimal getMonthlyWages() {
		return monthlyWages;
	}

	public void setMonthlyWages(BigDecimal monthlyWages) {
		this.monthlyWages = monthlyWages;
	}

	public Date getSetupDate() {
		return setupDate;
	}

	public void setSetupDate(Date setupDate) {
		this.setupDate = setupDate;
	}

	public BigDecimal getFloatRate() {
		return floatRate;
	}

	public void setFloatRate(BigDecimal floatRate) {
		this.floatRate = floatRate;
	}

	public String getCustGroup() {
		return custGroup;
	}

	public void setCustGroup(String custGroup) {
		this.custGroup = custGroup;
	}
	
}
