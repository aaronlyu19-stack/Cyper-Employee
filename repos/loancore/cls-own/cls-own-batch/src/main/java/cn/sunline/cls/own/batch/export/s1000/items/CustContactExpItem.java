package cn.sunline.cls.own.batch.export.s1000.items;

import cn.sunline.common.enums.Indicator;
import cn.sunline.common.struct.CChar;
import cn.sunline.yer.dictionary.enums.CertType;
import cn.sunline.yer.dictionary.enums.Gender;

import java.io.Serializable;
import java.util.Date;

/**
 * 卸数文件接口 联系人
 * @author chenpengyu 13526652680
 * 2017年6月6日 下午2:54:10
 */
public class CustContactExpItem implements Serializable {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 联系人编号
	 */
	@CChar(value = 32, order = 10)
	public String contactId;
	
	/**
	 * 客户编号
	 */
	@CChar(value = 32, order = 20)
	public String custId;
	
	/**
	 * 联系人关系
	 */
	@CChar(value = 8, order = 30)
	public String contactRelation;
	
	/**
	 * 联系人姓名
	 */
	@CChar(value = 80, order = 40)
	public String contactName;
	
	/**
	 * 证件类型
	 */
	@CChar(value = 32, order = 50)
	public CertType certType;
	
	/**
	 * 证件号码
	 */
	@CChar(value = 32, order = 60)
	public String certNo;
	
	/**
	 * 性别
	 */
	@CChar(value = 32, order = 70)
	public Gender gender;
	
	/**
	 * 手机号
	 */
	@CChar(value = 32, order = 80)
	public String mobile;
	
	/**
	 * 出生日期
	 */
	@CChar(value = 32, order = 90, datePattern = "yyyy-MM-dd")
	public Date birthDate;
	
	/**
	 * 公司名称
	 */
	@CChar(value = 80, order = 100)
	public String corpName;
	
	/**
	 * 公司职务
	 */
	@CChar(value = 16, order = 110)
	public String corpPost;
	
	/**
	 * 公司电话
	 */
	@CChar(value = 32, order = 120)
	public String corpPhone;
	
	/**
	 * 公司传真
	 */
	@CChar(value = 32, order = 130)
	public String corpFax;
	
	/**
	 * 是否知晓贷款
	 */
	@CChar(value = 16, order = 140)
	public Indicator isKnowLoan;
	
	public String getContactId() {
		return contactId;
	}

	public void setContactId(String contactId) {
		this.contactId = contactId;
	}

	public String getCustId() {
		return custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getContactRelation() {
		return contactRelation;
	}

	public void setContactRelation(String contactRelation) {
		this.contactRelation = contactRelation;
	}

	public String getContactName() {
		return contactName;
	}

	public void setContactName(String contactName) {
		this.contactName = contactName;
	}

	public CertType getCertType() {
		return certType;
	}

	public void setCertType(CertType certType) {
		this.certType = certType;
	}

	public String getCertNo() {
		return certNo;
	}

	public void setCertNo(String certNo) {
		this.certNo = certNo;
	}

	public Gender getGender() {
		return gender;
	}

	public void setGender(Gender gender) {
		this.gender = gender;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public Date getBirthDate() {
		return birthDate;
	}

	public void setBirthDate(Date birthDate) {
		this.birthDate = birthDate;
	}

	public String getCorpName() {
		return corpName;
	}

	public void setCorpName(String corpName) {
		this.corpName = corpName;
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

	public Indicator getIsKnowLoan() {
		return isKnowLoan;
	}

	public void setIsKnowLoan(Indicator isKnowLoan) {
		this.isKnowLoan = isKnowLoan;
	}
	
}
