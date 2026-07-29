package cn.sunline.cls.base.service.api.comm.cust.proto;

import java.io.Serializable;
import java.util.Date;

import javax.validation.constraints.NotNull;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.hibernate.validator.constraints.Length;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 客户地址信息</p>
 *  被引用服务列表:</br>
 *  {TNQCustInfoResp}</br>
 *  { TFDSetupWithdrawReq}</br>
 * 
 * @author liruilin
 */
public class CustAddress implements Serializable {
	private static final long serialVersionUID = 7336659127175916557L;

	@NotNull(message="地址类型[addrType]不能为空")
	@Length(max=1, message="地址类型[addrType]长度不能超过1位")
	@JsonProperty
	private String addrType;

	@Length(max=3, message="国家[country]长度不能超过3位")
	@JsonProperty
	private String country;

	@Length(max=40, message="省份[province]长度不能超过40位")
	@JsonProperty
	private String province;

	@Length(max=40, message="国家[city]长度不能超过40位")
	@JsonProperty
	private String city;

	@Length(max=40, message="地域[area]长度不能超过40位")
	@JsonProperty
	private String area;

	@NotNull(message="详细地址[address]不能为空")
	@Length(max=256, message="详细地址[address]长度不能超过256位")
	@JsonProperty
	private String address;

	@Length(max=10, message="邮政编码[postalcode]长度不能超过10位")
	@JsonProperty
	private String postalcode;

	@Length(max=20, message="电话[phone]长度不能超过20位")
	@JsonProperty
	private String phone;

	@JsonProperty
	private Date standFrom;

	public String getAddrType() {
		return addrType;
	}

	public void setAddrType(String addrType) {
		this.addrType = addrType;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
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

	public String getArea() {
		return area;
	}

	public void setArea(String area) {
		this.area = area;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getPostalcode() {
		return postalcode;
	}

	public void setPostalcode(String postalcode) {
		this.postalcode = postalcode;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public Date getStandFrom() {
		return standFrom;
	}

	public void setStandFrom(Date standFrom) {
		this.standFrom = standFrom;
	}

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
	}
}
