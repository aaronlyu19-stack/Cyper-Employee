package cn.sunline.cls.own.batch.export.s1000.items;

import cn.sunline.common.enums.Indicator;
import cn.sunline.common.struct.CChar;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 卸数文件接口 房产信息
 * @author chenpengyu 13526652680
 * 2017年6月6日 下午2:50:26
 */
public class CustHouseExpItem implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 房产编号
	 */
	@CChar(value = 32, order = 10)
	public String houseId;
	
	/**
	 * 房地产权证号
	 */
	@CChar(value = 32, order = 20)
	public String realEstateNo;
	
	/**
	 * 省份
	 */
	@CChar(value = 40, order = 30)
	public String province;
	
	/**
	 * 城市
	 */
	@CChar(value = 40, order = 40)
	public String city;
	
	/**
	 * 区域
	 */
	@CChar(value = 40, order = 50)
	public String area;
	
	/**
	 * 详细地址
	 */
	@CChar(value = 256, order = 60)
	public String address;
	
	/**
	 * 房产面积
	 */
	@CChar(value = 32, order = 70)
	public String floorSpace;
	
	/**
	 * 购买日期
	 */
	@CChar(value = 32, order = 80, datePattern = "yyyy-MM-dd")
	public Date purchaseDate;
	
	/**
	 * 购买价格
	 */
	@CChar(value = 32, order = 90)
	public BigDecimal purchasePrice;
	
	/**
	 * 备注
	 */
	@CChar(value = 400, order = 100)
	public String memo;
	
	/**
	 * 最高可贷金额
	 */
	@CChar(value = 32, order = 110)
	public BigDecimal highestLoanAmt;
	
	/**
	 * 市场快出值
	 */
	@CChar(value = 32, order = 120)
	public BigDecimal quickPrice;
	
	/**
	 * 共有人姓名
	 */
	@CChar(value = 64, order = 130)
	public String coOwnerName;
	
	/**
	 * 产权比例
	 */
	@CChar(value = 32, order = 140)
	public BigDecimal propertyRate;
	
	/**
	 * 房产年限
	 */
	@CChar(value = 32, order = 150)
	public String houseAge;
	
	/**
	 * 结构改变情况
	 */
	@CChar(value = 400, order = 160)
	public String reconstructList;
	
	/**
	 * 居住人员状况
	 */
	@CChar(value = 200, order = 170)
	public String resident;
	
	/**
	 * 是否租出
	 */
	@CChar(value = 8, order = 180)
	public Indicator isLend;
	
	/**
	 * 出租对象
	 */
	@CChar(value = 200, order = 190)
	public String lender;
	
	/**
	 * 月租金
	 */
	@CChar(value = 32, order = 200)
	public BigDecimal monthlyRent;
	
	/**
	 * 剩余租赁期限
	 */
	@CChar(value = 32, order = 210)
	public String remainLendTerm;
	
	/**
	 * 客户编号
	 */
	@CChar(value = 32, order = 220)
	public String custId;
	
	/**
	 * 抵质押物编号
	 */
	@CChar(value = 32, order = 230)
	public String mortId;
	
	/**
	 * 合同编号
	 */
	@CChar(value = 32, order = 240)
	public String contrNo;
	
	/**
	 * 借据编号
	 */
	@CChar(value = 32, order = 250)
	public String billNo;
	
	public String getHouseId() {
		return houseId;
	}

	public void setHouseId(String houseId) {
		this.houseId = houseId;
	}

	public String getRealEstateNo() {
		return realEstateNo;
	}

	public void setRealEstateNo(String realEstateNo) {
		this.realEstateNo = realEstateNo;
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

	public String getFloorSpace() {
		return floorSpace;
	}

	public void setFloorSpace(String floorSpace) {
		this.floorSpace = floorSpace;
	}

	public Date getPurchaseDate() {
		return purchaseDate;
	}

	public void setPurchaseDate(Date purchaseDate) {
		this.purchaseDate = purchaseDate;
	}

	public BigDecimal getPurchasePrice() {
		return purchasePrice;
	}

	public void setPurchasePrice(BigDecimal purchasePrice) {
		this.purchasePrice = purchasePrice;
	}

	public String getMemo() {
		return memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public BigDecimal getHighestLoanAmt() {
		return highestLoanAmt;
	}

	public void setHighestLoanAmt(BigDecimal highestLoanAmt) {
		this.highestLoanAmt = highestLoanAmt;
	}

	public BigDecimal getQuickPrice() {
		return quickPrice;
	}

	public void setQuickPrice(BigDecimal quickPrice) {
		this.quickPrice = quickPrice;
	}

	public String getCoOwnerName() {
		return coOwnerName;
	}

	public void setCoOwnerName(String coOwnerName) {
		this.coOwnerName = coOwnerName;
	}

	public BigDecimal getPropertyRate() {
		return propertyRate;
	}

	public void setPropertyRate(BigDecimal propertyRate) {
		this.propertyRate = propertyRate;
	}

	public String getHouseAge() {
		return houseAge;
	}

	public void setHouseAge(String houseAge) {
		this.houseAge = houseAge;
	}

	public String getReconstructList() {
		return reconstructList;
	}

	public void setReconstructList(String reconstructList) {
		this.reconstructList = reconstructList;
	}

	public String getResident() {
		return resident;
	}

	public void setResident(String resident) {
		this.resident = resident;
	}

	public Indicator getIsLend() {
		return isLend;
	}

	public void setIsLend(Indicator isLend) {
		this.isLend = isLend;
	}

	public String getLender() {
		return lender;
	}

	public void setLender(String lender) {
		this.lender = lender;
	}

	public BigDecimal getMonthlyRent() {
		return monthlyRent;
	}

	public void setMonthlyRent(BigDecimal monthlyRent) {
		this.monthlyRent = monthlyRent;
	}

	public String getRemainLendTerm() {
		return remainLendTerm;
	}

	public void setRemainLendTerm(String remainLendTerm) {
		this.remainLendTerm = remainLendTerm;
	}

	public String getCustId() {
		return custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getMortId() {
		return mortId;
	}

	public void setMortId(String mortId) {
		this.mortId = mortId;
	}

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

}
