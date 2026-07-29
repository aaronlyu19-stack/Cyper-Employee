package cn.sunline.cls.base.service.api.comm.cust.proto;

import cn.sunline.common.enums.Indicator;
import cn.sunline.yer.dictionary.enums.CertType;
import cn.sunline.yer.dictionary.enums.Gender;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 客户联系人信息</p>
 *  被引用服务列表:</br>
 *  {TFDSetupWithdrawReq}</br>
 *  {TNQCustInfoResp}</br>
 * 
 * @author liruilin
 */
public class CustContact implements Serializable {
	private static final long serialVersionUID = -2631799174713182513L;

	/**
	 * 联系人姓名
	 */
	@NotNull(message="联系人姓名[contactName]不能为空")
	@Length(max=80, message="联系人姓名[contactName]长度不能超过80位")
	@JsonProperty
	private String contactName;
	
	/**
	 * 联系人关系
	 */
	@NotNull(message="联系人关系[contactRelation]不能为空")
	@Length(max=1, message="联系人关系[contactRelation]长度不能超过1位")
	@JsonProperty
	private String contactRelation;

	/**
	 * 联系人移动电话
	 */
	@NotNull(message="联系人移动电话[mobile]不能为空")
	@Length(max=11, message="联系人移动电话[mobile]长度不能超过11位")
	@JsonProperty
	private String mobile;
	
	@JsonProperty
	private CertType certType;

	@Length(max=30, message="证件号码[certNo]长度不能超过30位")
	@JsonProperty
	private String certNo;
	
	@JsonProperty
	private Gender gender;

	@JsonProperty
	private Date birthDate;
	
	@Length(max = 80, message = "公司名称[corpName]长度不能超过80位")
	@JsonProperty
	private String corpName;

	@Length(max = 1, message = "公司职务[corpPost]长度不能超过1位")
	@JsonProperty
	private String corpPost;

	@Length(max = 20, message = "公司电话[corpPost]长度不能超过20位")
	@JsonProperty
	private String corpPhone;

	@Length(max = 20, message = "公司传真[corpFax]长度不能超过20位")
	@JsonProperty
	private String corpFax;

	@JsonProperty
	private Indicator isKnowLoan;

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
	
	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
	}
}
