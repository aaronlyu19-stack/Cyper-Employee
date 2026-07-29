package cn.sunline.cls.own.batch.export.s1000.items;

import cn.sunline.common.enums.Indicator;
import cn.sunline.common.struct.CChar;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 卸数文件接口 车信息
 * @author chenpengyu 13526652680
 * 2017年6月6日 下午2:34:12
 */
public class CustCarExpItem implements Serializable {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 客户编号
	 */
	@CChar(value = 32, order = 10)
	public String custId;
	
	/**
	 * 车辆编号
	 */
	@CChar(value = 32, order = 20)
	public String carId;
	
	/**
	 * 借据编号
	 */
	@CChar(value = 32, order = 30)
	public String billNo;
	
	/**
	 * 合同编号
	 */
	@CChar(value = 32, order = 40)
	public String contrNo;
	
	/**
	 * 抵质押物编号
	 */
	@CChar(value = 32, order = 50)
	public String mortId;
	
	/**
	 * 颜色
	 */
	@CChar(value = 10, order = 60)
	public String carColor;
	
	/**
	 * 车牌号
	 */
	@CChar(value = 16, order = 70)
	public String plateNo;
	
	/**
	 * 车辆类型
	 */
	@CChar(value = 8, order = 80)
	public String vehicleType;
	
	/**
	 * 车辆品牌
	 */
	@CChar(value = 64, order = 90)
	public String carBrand;
	
	/**
	 * 车辆型号
	 */
	@CChar(value = 64, order = 100)
	public String carModel;
	
	/**
	 * 车辆识别代号
	 */
	@CChar(value = 20, order = 110)
	public String carVin;
	
	/**
	 * 使用性质
	 */
	@CChar(value = 20, order = 120)
	public String useCharacter;
	
	/**
	 * 发动机号码
	 */
	@CChar(value = 12, order = 130)
	public String engineNo;
	
	/**
	 * 注册日期
	 */
	@CChar(value = 32, order = 140, datePattern = "yyyy-MM-dd")
	public Date carRegDate;
	
	/**
	 * 发证日期
	 */
	@CChar(value = 32, order = 150, datePattern = "yyyy-MM-dd")
	public Date carIssueDate;
	
	/**
	 * 购买日期
	 */
	@CChar(value = 32, order = 160, datePattern = "yyyy-MM-dd")
	public Date purchaseDate;
	
	/**
	 * 购买价格
	 */
	@CChar(value = 32, order = 170)
	public BigDecimal purchasePrice;
	
	/**
	 * 制造商
	 */
	@CChar(value = 32, order = 180)
	public String manufacture;
	
	/**
	 * 当前售价
	 */
	@CChar(value = 32, order = 190)
	public BigDecimal currPrice;
	
	/**
	 * 最高可贷金额
	 */
	@CChar(value = 32, order = 200)
	public BigDecimal highestLoanAmt;
	
	/**
	 * 车辆估值
	 */
	@CChar(value = 32, order = 210)
	public BigDecimal valuation;
	
	/**
	 * 市场快出值
	 */
	@CChar(value = 32, order = 220)
	public BigDecimal quickPrice;
	
	/**
	 * 注册省
	 */
	@CChar(value = 40, order = 230)
	public String registProv;
	
	/**
	 * 注册市
	 */
	@CChar(value = 40, order = 240)
	public String registCity;
	
	/**
	 * 注册区
	 */
	@CChar(value = 40, order = 250)
	public String registArea;
	
	/**
	 * 销售省
	 */
	@CChar(value = 40, order = 260)
	public String salesProv;
	
	/**
	 * 销售市
	 */
	@CChar(value = 40, order = 270)
	public String salesCity;
	
	/**
	 * 销售区
	 */
	@CChar(value = 40, order = 280)
	public String salesArea;
	
	/**
	 * 是否押车
	 */
	@CChar(value = 8, order = 290)
	public Indicator isMortgage;
	
	/**
	 * 是否安装GPS
	 */
	@CChar(value = 8, order = 300)
	public Indicator hasInstallGps;
	
	/**
	 * 保险
	 */
	@CChar(value = 400, order = 310)
	public String insuranceList;
	
	/**
	 * 最近一次年检日期
	 */
	@CChar(value = 32, order = 320, datePattern = "yyyy-MM-dd")
	public Date lastAnnualInspDate;
	
	/**
	 * 最近一次走查日期
	 */
	@CChar(value = 32, order = 330, datePattern = "yyyy-MM-dd")
	public Date lastWalkInspDate;
	
	/**
	 * 车辆所有人
	 */
	@CChar(value = 32, order = 340)
	public String carOwner;
	
	/**
	 * 详细地址
	 */
	@CChar(value = 256, order = 350)
	public String address;
	
	public String getCustId() {
		return custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getCarId() {
		return carId;
	}

	public void setCarId(String carId) {
		this.carId = carId;
	}

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public String getMortId() {
		return mortId;
	}

	public void setMortId(String mortId) {
		this.mortId = mortId;
	}

	public String getCarColor() {
		return carColor;
	}

	public void setCarColor(String carColor) {
		this.carColor = carColor;
	}

	public String getPlateNo() {
		return plateNo;
	}

	public void setPlateNo(String plateNo) {
		this.plateNo = plateNo;
	}

	public String getVehicleType() {
		return vehicleType;
	}

	public void setVehicleType(String vehicleType) {
		this.vehicleType = vehicleType;
	}

	public String getCarBrand() {
		return carBrand;
	}

	public void setCarBrand(String carBrand) {
		this.carBrand = carBrand;
	}

	public String getCarModel() {
		return carModel;
	}

	public void setCarModel(String carModel) {
		this.carModel = carModel;
	}

	public String getCarVin() {
		return carVin;
	}

	public void setCarVin(String carVin) {
		this.carVin = carVin;
	}

	public String getUseCharacter() {
		return useCharacter;
	}

	public void setUseCharacter(String useCharacter) {
		this.useCharacter = useCharacter;
	}

	public String getEngineNo() {
		return engineNo;
	}

	public void setEngineNo(String engineNo) {
		this.engineNo = engineNo;
	}

	public Date getCarRegDate() {
		return carRegDate;
	}

	public void setCarRegDate(Date carRegDate) {
		this.carRegDate = carRegDate;
	}

	public Date getCarIssueDate() {
		return carIssueDate;
	}

	public void setCarIssueDate(Date carIssueDate) {
		this.carIssueDate = carIssueDate;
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

	public String getManufacture() {
		return manufacture;
	}

	public void setManufacture(String manufacture) {
		this.manufacture = manufacture;
	}

	public BigDecimal getCurrPrice() {
		return currPrice;
	}

	public void setCurrPrice(BigDecimal currPrice) {
		this.currPrice = currPrice;
	}

	public BigDecimal getHighestLoanAmt() {
		return highestLoanAmt;
	}

	public void setHighestLoanAmt(BigDecimal highestLoanAmt) {
		this.highestLoanAmt = highestLoanAmt;
	}

	public BigDecimal getValuation() {
		return valuation;
	}

	public void setValuation(BigDecimal valuation) {
		this.valuation = valuation;
	}

	public BigDecimal getQuickPrice() {
		return quickPrice;
	}

	public void setQuickPrice(BigDecimal quickPrice) {
		this.quickPrice = quickPrice;
	}

	public String getRegistProv() {
		return registProv;
	}

	public void setRegistProv(String registProv) {
		this.registProv = registProv;
	}

	public String getRegistCity() {
		return registCity;
	}

	public void setRegistCity(String registCity) {
		this.registCity = registCity;
	}

	public String getRegistArea() {
		return registArea;
	}

	public void setRegistArea(String registArea) {
		this.registArea = registArea;
	}

	public String getSalesProv() {
		return salesProv;
	}

	public void setSalesProv(String salesProv) {
		this.salesProv = salesProv;
	}

	public String getSalesCity() {
		return salesCity;
	}

	public void setSalesCity(String salesCity) {
		this.salesCity = salesCity;
	}

	public String getSalesArea() {
		return salesArea;
	}

	public void setSalesArea(String salesArea) {
		this.salesArea = salesArea;
	}

	public Indicator getIsMortgage() {
		return isMortgage;
	}

	public void setIsMortgage(Indicator isMortgage) {
		this.isMortgage = isMortgage;
	}

	public Indicator getHasInstallGps() {
		return hasInstallGps;
	}

	public void setHasInstallGps(Indicator hasInstallGps) {
		this.hasInstallGps = hasInstallGps;
	}

	public String getInsuranceList() {
		return insuranceList;
	}

	public void setInsuranceList(String insuranceList) {
		this.insuranceList = insuranceList;
	}

	public Date getLastAnnualInspDate() {
		return lastAnnualInspDate;
	}

	public void setLastAnnualInspDate(Date lastAnnualInspDate) {
		this.lastAnnualInspDate = lastAnnualInspDate;
	}

	public Date getLastWalkInspDate() {
		return lastWalkInspDate;
	}

	public void setLastWalkInspDate(Date lastWalkInspDate) {
		this.lastWalkInspDate = lastWalkInspDate;
	}

	public String getCarOwner() {
		return carOwner;
	}

	public void setCarOwner(String carOwner) {
		this.carOwner = carOwner;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

}
