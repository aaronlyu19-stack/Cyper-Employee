package cn.sunline.cls.base.service.api.tnq.proto;

import java.util.List;

import cn.sunline.cls.base.service.api.comm.cust.proto.CustAddress;
import cn.sunline.cls.base.service.api.comm.cust.proto.CustBill;
import cn.sunline.cls.base.service.api.comm.cust.proto.CustCar;
import cn.sunline.cls.base.service.api.comm.cust.proto.CustContact;
import cn.sunline.cls.base.service.api.comm.cust.proto.CustHouse;
import cn.sunline.cls.base.service.api.comm.cust.proto.ShoppingItem;
import cn.sunline.rpc.common.txn.process.RespInfo;
import cn.sunline.yer.dictionary.enums.CertType;
import cn.sunline.yer.dictionary.enums.Gender;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 客户信息查询响应体
 * @author chenpengyu 13526652680
 * 2017年3月16日 下午3:23:15
 */
public class TNQCustInfoResp extends RespInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 客户编号
	 */
	@JsonProperty
	private String CustId;
	
	/**
	 * 内部员工编号
	 */
	@JsonProperty
	private String exStaffId;
	
	/**
	 * 姓名
	 */
	@JsonProperty
	private String custName;
	
	/**
	 * 证件类型
	 */
	@JsonProperty
	private CertType certType;
	
	/**
	 * 证件号码
	 */
	@JsonProperty
	private String certNo;
	
	/**
	 * 移动电话
	 */
	@JsonProperty
	private String mobile;
	    
	/**
	 * 性别
	 */
	@JsonProperty
	private Gender gender;
	
	/**
	 * 婚姻状况
	 */
	@JsonProperty
	private String marriage;
	
	/**
	 * 行业
	 */
	@JsonProperty
	private String occupation;
	
	/**
	 * 地址信息列表
	 */
	@JsonProperty
	private List<CustAddress> addressList;
	
	/**
	 * 联系人信息列表
	 */
	@JsonProperty
	private List<CustContact> contactList; 
	
	/**
	 * 商品列表
	 */
	@JsonProperty
	private List<ShoppingItem> shoppingList;
	
	/**
	 * 房产信息
	 */
	@JsonProperty
	private List<CustHouse> HouseList;
	
	/**
	 * 车辆信息
	 */
	@JsonProperty
	private List<CustCar> carList;
	
	/**
	 * 抵押票据信息
	 */
	@JsonProperty
	private List<CustBill> custBillList;
	

	public String getCustId() {
		return CustId;
	}

	public void setCustId(String custId) {
		CustId = custId;
	}

	public String getExStaffId() {
		return exStaffId;
	}

	public void setExStaffId(String exStaffId) {
		this.exStaffId = exStaffId;
	}

	public String getCustName() {
		return custName;
	}

	public void setCustName(String custName) {
		this.custName = custName;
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

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public Gender getGender() {
		return gender;
	}

	public void setGender(Gender gender) {
		this.gender = gender;
	}

	public String getMarriage() {
		return marriage;
	}

	public void setMarriage(String marriage) {
		this.marriage = marriage;
	}

	public String getOccupation() {
		return occupation;
	}

	public void setOccupation(String occupation) {
		this.occupation = occupation;
	}

	public List<CustAddress> getAddressList() {
		return addressList;
	}

	public void setAddressList(List<CustAddress> addressList) {
		this.addressList = addressList;
	}

	public List<CustContact> getContactList() {
		return contactList;
	}

	public void setContactList(List<CustContact> contactList) {
		this.contactList = contactList;
	}

	public List<ShoppingItem> getShoppingList() {
		return shoppingList;
	}

	public void setShoppingList(List<ShoppingItem> shoppingList) {
		this.shoppingList = shoppingList;
	}

	public List<CustHouse> getHouseList() {
		return HouseList;
	}

	public void setHouseList(List<CustHouse> houseList) {
		HouseList = houseList;
	}

	public List<CustCar> getCarList() {
		return carList;
	}

	public void setCarList(List<CustCar> carList) {
		this.carList = carList;
	}

	public List<CustBill> getCustBillList() {
		return custBillList;
	}

	public void setCustBillList(List<CustBill> custBillList) {
		this.custBillList = custBillList;
	}
	
	
}
