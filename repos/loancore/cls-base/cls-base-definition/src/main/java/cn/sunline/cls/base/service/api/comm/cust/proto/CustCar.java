package cn.sunline.cls.base.service.api.comm.cust.proto;

import java.math.BigDecimal;
import java.util.Date;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotNull;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.hibernate.validator.constraints.Length;

import cn.sunline.common.enums.Indicator;


import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 客户车辆信息</p> 被引用服务列表:</br> {TFDSetupWithdrawReq}</br>
 * {TNQCustInfoResp} 客户信息查询</br> {ContractInfo} 合同详情</br>
 * 
 * @author liruilin
 */
public class CustCar extends CustMortgage{
	private static final long serialVersionUID = 283178739901621126L;

	// /**
	//  * 合同号
	//  */
	// @NotNull(message = "合同编号[contrNo]不能为空")
	// @Length(max = 32, message = "合同编号[contrNo]长度不能超过32位")
	// private String contrNo;

	/**
	 * 借据号
	 */
	@JsonProperty
	private String billNo;

	/**
	 * 车牌号
	 */
	@NotNull(message = "车牌号[plateNo]不能为空")
	@Length(max = 16, message = "车牌号[plateNo]长度不能超过16位")
	@JsonProperty
	private String plateNo;

	/**
	 * 车辆类型
	 */
	@Length(max = 1, message = "车辆类型[vehicleType]长度不能超过1位")
	@JsonProperty
	private String vehicleType;

	/**
	 * 车辆所有人
	 */
	@Length(max = 64, message = "车辆所有人[carOwner]长度不能超过64位")
	@JsonProperty
	private String carOwner;

	/**
	 * 详细地址
	 */
	@Length(max = 256, message = "详细地址[address]长度不能超过256位")
	@JsonProperty
	private String address;

	/**
	 * 使用性质
	 */
	@Length(max = 1, message = "车辆使用性质[useCharacter]长度不能超过1位")
	@JsonProperty
	private String useCharacter;

	/**
	 * 车辆品牌
	 */
	@Length(max = 64, message = "车辆品牌[carBrand]长度不能超过64位")
	@JsonProperty
	private String carBrand;

	/**
	 * 车辆型号
	 */
	@Length(max = 64, message = "车辆型号[carModel]长度不能超过64位")
	@JsonProperty
	private String carModel;

	/**
	 * 车辆识别代号
	 */
	@Length(max = 20, message = "车辆识别代号[carVin]长度不能超过20位")
	@JsonProperty
	private String carVin;

	/**
	 * 发动机号码
	 */
	@NotNull(message = "发动机号码不能为空")
	@Length(max = 12, message = "发动机号码[engineNo]长度不能超过12位")
	@JsonProperty
	private String engineNo;

	/**
	 * 注册日期
	 */
	@JsonProperty
	private Date carRegDate;

	/**
	 * 发证日期
	 */
	@JsonProperty
	private Date carIssueDate;

	/**
	 * 购买日期
	 */
	@JsonProperty
	private Date purchaseDate;

	/**
	 * 购买价格
	 */
	@DecimalMin(value = "0", inclusive = true, message = "购买价格[purchasePrice]必须大于0")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	private BigDecimal purchasePrice;

	// 新增
	/**
	 * 当前售价
	 */
	@DecimalMin(value = "0", inclusive = true, message = "当前售价[purchasePrice]必须大于0")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	protected BigDecimal currPrice;
	/**
	 * 颜色
	 */
	// @NotNull(message = "[carColor]颜色不能为空")
	@Length(max = 10, message = "颜色[carColor]长度不能超过10位")
	@JsonProperty
	protected String carColor;
	/**
	 * 制造商
	 */
	@JsonProperty
	protected String manufacture;
	/**
	 * 最高可贷金额
	 */
	@DecimalMin(value = "0", inclusive = true, message = "最高可贷金额[purchasePrice]必须大于0")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	protected BigDecimal highestLoanAmt;
	/**
	 * 车辆估值
	 */
	@DecimalMin(value = "0", inclusive = true, message = "车辆估值金额[purchasePrice]必须大于0")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	protected BigDecimal valuation;
	/**
	 * 市场快出值
	 */
	@DecimalMin(value = "0", inclusive = true, message = "市场快出值金额[purchasePrice]必须大于0")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	protected BigDecimal quickPrice;
	/**
	 * 注册省
	 */
	@JsonProperty
	protected String registProv;
	/**
	 * 注册市
	 */
	@JsonProperty
	protected String registCity;
	/**
	 * 注册区
	 */
	@JsonProperty
	protected String registArea;
	/**
	 * 销售省
	 */
	@JsonProperty
	protected String salesProv;
	/**
	 * 销售市
	 */
	@JsonProperty
	protected String salesCity;
	/**
	 * 销售区
	 */
	@JsonProperty
	protected String salesArea;
	/**
	 * 是否押车
	 */
	@JsonProperty
	protected Indicator isMortgage;
	/**
	 * 是否安装gps
	 */
	@JsonProperty
	protected Indicator hasInstallGps;
	/**
	 * 保险
	 */
	@JsonProperty
	protected String insuranceList;
	/**
	 * 最近一次年检日期
	 */
	@JsonProperty
	protected Date lastAnnualInspDate;
	/**
	 * 最近一次走查日期
	 */
	@JsonProperty
	protected Date lastWalkInspDate;

	public BigDecimal getCurrPrice() {
		return currPrice;
	}

	public String getCarColor() {
		return carColor;
	}

	public String getManufacture() {
		return manufacture;
	}

	public BigDecimal getHighestLoanAmt() {
		return highestLoanAmt;
	}

	public BigDecimal getValuation() {
		return valuation;
	}

	public BigDecimal getQuickPrice() {
		return quickPrice;
	}

	public String getRegistProv() {
		return registProv;
	}

	public String getRegistCity() {
		return registCity;
	}

	public String getRegistArea() {
		return registArea;
	}

	public String getSalesProv() {
		return salesProv;
	}

	public String getSalesCity() {
		return salesCity;
	}

	public String getSalesArea() {
		return salesArea;
	}

	public Indicator getIsMortgage() {
		return isMortgage;
	}

	public Indicator getHasInstallGps() {
		return hasInstallGps;
	}

	public String getInsuranceList() {
		return insuranceList;
	}

	public Date getLastAnnualInspDate() {
		return lastAnnualInspDate;
	}

	public Date getLastWalkInspDate() {
		return lastWalkInspDate;
	}

	public void setCurrPrice(BigDecimal currPrice) {
		this.currPrice = currPrice;
	}

	public void setCarColor(String carColor) {
		this.carColor = carColor;
	}

	public void setManufacture(String manufacture) {
		this.manufacture = manufacture;
	}

	public void setHighestLoanAmt(BigDecimal highestLoanAmt) {
		this.highestLoanAmt = highestLoanAmt;
	}

	public void setValuation(BigDecimal valuation) {
		this.valuation = valuation;
	}

	public void setQuickPrice(BigDecimal quickPrice) {
		this.quickPrice = quickPrice;
	}

	public void setRegistProv(String registProv) {
		this.registProv = registProv;
	}

	public void setRegistCity(String registCity) {
		this.registCity = registCity;
	}

	public void setRegistArea(String registArea) {
		this.registArea = registArea;
	}

	public void setSalesProv(String salesProv) {
		this.salesProv = salesProv;
	}

	public void setSalesCity(String salesCity) {
		this.salesCity = salesCity;
	}

	public void setSalesArea(String salesArea) {
		this.salesArea = salesArea;
	}

	public void setIsMortgage(Indicator isMortgage) {
		this.isMortgage = isMortgage;
	}

	public void setHasInstallGps(Indicator hasInstallGps) {
		this.hasInstallGps = hasInstallGps;
	}

	public void setInsuranceList(String insuranceList) {
		this.insuranceList = insuranceList;
	}

	public void setLastAnnualInspDate(Date lastAnnualInspDate) {
		this.lastAnnualInspDate = lastAnnualInspDate;
	}

	public void setLastWalkInspDate(Date lastWalkInspDate) {
		this.lastWalkInspDate = lastWalkInspDate;
	}

	// public String getContrNo() {
	// 	return contrNo;
	// }
	//
	// public void setContrNo(String contrNo) {
	// 	this.contrNo = contrNo;
	// }

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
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

	public String getUseCharacter() {
		return useCharacter;
	}

	public void setUseCharacter(String useCharacter) {
		this.useCharacter = useCharacter;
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

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
	}

}
