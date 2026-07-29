package cn.sunline.cls.own.batch.export.s1000.items;

import cn.sunline.common.struct.CChar;

import java.io.Serializable;
import java.util.Date;

/**
 * 卸数文件接口 客户地址
 * @author chenpengyu 13526652680
 * 2017年6月6日 下午2:28:02
 */
public class CustAddressExpItem implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 地址编号
	 */
	@CChar(value = 32, order = 10)
	public String addrId;
	
	/**
	 * 客户编号
	 */
	@CChar(value = 32, order = 20)
	public String custId;
	
	/**
	 * 地址类型
	 */
	@CChar(value = 8, order = 30)
	public String addrType;
	
	/**
	 * 国家
	 */
	@CChar(value = 8, order = 40)
	public String country;
	
	/**
	 * 省份
	 */
	@CChar(value = 40, order = 50)
	public String province;
	
	/**
	 * 城市
	 */
	@CChar(value = 40, order = 60)
	public String city;
	
	/**
	 * 区域
	 */
	@CChar(value = 40, order = 70)
	public String area;
	
	/**
	 * 详细地址
	 */
	@CChar(value = 256, order = 80)
	public String address;
	
	/**
	 * 邮政编码
	 */
	@CChar(value = 16, order = 90)
	public String postalcode;
	
	/**
	 * 电话
	 */
	@CChar(value = 32, order = 100)
	public String phone;
	
	/**
	 * 现地址起始日期
	 */
	@CChar(value = 32, order = 110, datePattern = "yyyy-MM-dd")
	public Date standFrom;

	public String getAddrId() {
		return addrId;
	}

	public void setAddrId(String addrId) {
		this.addrId = addrId;
	}

	public String getCustId() {
		return custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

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
	
}
