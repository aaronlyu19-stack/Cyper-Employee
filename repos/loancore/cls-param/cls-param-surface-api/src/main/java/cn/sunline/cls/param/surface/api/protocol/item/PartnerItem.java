package cn.sunline.cls.param.surface.api.protocol.item;

import java.io.Serializable;

import cn.sunline.common.annotation.paramdef.PropertyInfo;
import cn.sunline.common.enums.Indicator;

/** 
 * <p>合作方item</p>
 * @version 1.0 2017年7月17日 Zcoup 修改内容:初版
 */ 
public class PartnerItem implements Serializable {
	private static final long serialVersionUID = 1L;
	
	
	/***************** 营业执照 *****************/
	
	/** 
	 * 营业执照注册号
	 */  
	@PropertyInfo(name="营业执照注册号", length = 18)
	private String bizLicenseNo;
	
	/**
	 * 公司名称
	 */
	@PropertyInfo(name = "公司名称", length = 30)
	private String corpName;
	
	/**
	 * 公司类型(组成形式)
	 */
	@PropertyInfo(name = "公司类型", length = 30)
	private String corpType;
	
	/**
	 * 法人代表(经营者姓名)
	 */
	@PropertyInfo(name = "法人代表", length = 30)
	private String legalRepresent;
	
	/**
	 * 所属省
	 */
	@PropertyInfo(name = "所属省", length = 20)
	private String province;
	/**
	 * 所属市
	 */
	@PropertyInfo(name = "所属市", length = 20)
	private String city;
	/**
	 * 所属区、县
	 */
	@PropertyInfo(name = "所属区县", length = 20)
	private String district;
	
	/**
	 * 地址
	 */
	@PropertyInfo(name = "地址", length = 200)
	private String address;
	
	/**
	 * 经营范围
	 */
	@PropertyInfo(name="经营范围", length=100)
	private String bizScope;
	
	/**
	 * 营业执照有效期(时间段)
	 */
	@PropertyInfo(name = "营业执照有效期", length = 30)
	private String periodOfValidity;
	
	
	/******** 中华人民共和国组织机构代码证 *******/
	
	/**
	 * 组织机构代码Certificate of Organization Code
	 */
	@PropertyInfo(name = "组织机构代码", length = 20)
	private String orgCode;
	
	/**
	 * 机构类型
	 */
	@PropertyInfo(name = "机构类型", length = 20)
	private String orgType;
	
	
	/**************** 税务登记证 ****************/
	
	/** 
	 * 纳税登记号
	 */  
	@PropertyInfo(name="纳税登记号", length=20)
	private String taxRegistrationNo;
	
	
	/******************* 其它 ******************/
	
	/**
	 * 联络人
	 */
	@PropertyInfo(name = "联络人", length = 20)
	private String contactPerson;
	
	/**
	 * 联络电话
	 */
	@PropertyInfo(name = "联络电话", length = 20)
	private String contactPersonPhone;
	
	/**
	 * 电子邮箱
	 */
	@PropertyInfo(name = "电子邮箱", length = 40)
	private String email;
	
	/**
	 * 传真
	 */
	@PropertyInfo(name = "传真", length = 20)
	private String fax;
	
	
	/**
	 * 合作状态
	 */
	@PropertyInfo(name = "合作状态", length = 20)
	private Indicator cooperateState;


    
    public String getBizLicenseNo() {
        return bizLicenseNo;
    }
    
    public void setBizLicenseNo(String bizLicenseNo) {
        this.bizLicenseNo = bizLicenseNo;
    }
    
    public String getCorpName() {
        return corpName;
    }
    
    public void setCorpName(String corpName) {
        this.corpName = corpName;
    }
    
    public String getCorpType() {
        return corpType;
    }
    
    public void setCorpType(String corpType) {
        this.corpType = corpType;
    }
    
    public String getLegalRepresent() {
        return legalRepresent;
    }
    
    public void setLegalRepresent(String legalRepresent) {
        this.legalRepresent = legalRepresent;
    }
    
    public String getProvince() {
        return province;
    }
    
    public void setProvince(String province) {
        this.province = province;
    }
    
    public String getCity() {
        return city;
    }
    
    public void setCity(String city) {
        this.city = city;
    }
    
    public String getDistrict() {
        return district;
    }
    
    public void setDistrict(String district) {
        this.district = district;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getBizScope() {
        return bizScope;
    }
    
    public void setBizScope(String bizScope) {
        this.bizScope = bizScope;
    }
    
    public String getPeriodOfValidity() {
        return periodOfValidity;
    }
    
    public void setPeriodOfValidity(String periodOfValidity) {
        this.periodOfValidity = periodOfValidity;
    }
    
    public String getOrgCode() {
        return orgCode;
    }
    
    public void setOrgCode(String orgCode) {
        this.orgCode = orgCode;
    }
    
    public String getOrgType() {
        return orgType;
    }
    
    public void setOrgType(String orgType) {
        this.orgType = orgType;
    }
    
    public String getTaxRegistrationNo() {
        return taxRegistrationNo;
    }
    
    public void setTaxRegistrationNo(String taxRegistrationNo) {
        this.taxRegistrationNo = taxRegistrationNo;
    }
    
    public String getContactPerson() {
        return contactPerson;
    }
    
    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }
    
    public String getContactPersonPhone() {
        return contactPersonPhone;
    }
    
    public void setContactPersonPhone(String contactPersonPhone) {
        this.contactPersonPhone = contactPersonPhone;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getFax() {
        return fax;
    }
    
    public void setFax(String fax) {
        this.fax = fax;
    }
    
    public Indicator getCooperateState() {
        return cooperateState;
    }
    
    public void setCooperateState(Indicator cooperateState) {
        this.cooperateState = cooperateState;
    }
}
