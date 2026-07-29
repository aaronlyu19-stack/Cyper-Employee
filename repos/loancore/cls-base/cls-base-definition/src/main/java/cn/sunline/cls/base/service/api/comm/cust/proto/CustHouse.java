package cn.sunline.cls.base.service.api.comm.cust.proto;

import cn.sunline.common.enums.Indicator;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 客户房产信息</p>
 *  被引用服务列表:</br>
 *  {TFDSetupWithdrawReq}</br>
 *  {TNQCustInfoResp} 客户信息查询</br>
 *  {ContractInfo} 合同详情</br>
 * 
 * @author liruilin
 */
public class CustHouse extends CustMortgage{
	private static final long serialVersionUID = 5658833087802450171L;
	
	/**
	 * 合同号
	 */
	@NotNull(message="合同编号[contrNo]不能为空")
	@Length(max = 32, message = "合同编号[contrNo]长度不能超过32位")
	@JsonProperty
	private String contrNo;
	
	/**
	 * 借据号
	 */
	@JsonProperty
	private String billNo;
	
	/**
	 * 房地产权证号
	 */
	@NotNull(message="房地产权证号[realEstateNo]不能为空")
	@Length(max = 20, message = "房地产权证号[realEstateNo]长度不能超过20位")
	@JsonProperty
	private String realEstateNo;
	
	/**
	 * 省份
	 */
	@Length(max = 40, message = "省份[province]长度不能超过40位")
	@JsonProperty
	private String province;
	
	/**
	 * 城市
	 */
	@Length(max = 40, message = "城市[city]长度不能超过40位")
	@JsonProperty
	private String city;
	/**
	 * 区域
	 */
	@Length(max = 40, message = "区域[area]长度不能超过40位")
	@JsonProperty
	private String area;
	
	/**
	 * 详细地址
	 */
	@NotNull(message="详细地址[address]不能为空")
	@Length(max = 256, message = "详细地址[address]长度不能超过256位")
	@JsonProperty
	private String address;
	
	/**
	 * 房产面积
	 */
	@Length(max = 32, message = "房产面积[floorSpace]长度不能超过32位")
	@JsonProperty
	private String floorSpace;
	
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
	
	/**
	 * 备注
	 */
	@Length(max = 400, message = "备注[memo]长度不能超过400位")
	@JsonProperty
	private String memo;
	
	/**
	 * 市场快出值
	 */
	@DecimalMin(value = "0", inclusive = true, message = "市场快出值金额[purchasePrice]必须大于0")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	protected BigDecimal quickPrice;
	/**
	 * 最高可贷金额
	 */
	@DecimalMin(value = "0", inclusive = true, message = "最高可贷金额[purchasePrice]必须大于0")
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	protected BigDecimal highestLoanAmt;
	/**
	 *共有人姓名
	*/
	@JsonProperty
	protected String coOwnerName;
	/**
	 *产权比例
	*/
	@Digits(integer = 10, fraction = 6)
	@JsonProperty
	protected BigDecimal propertyRate;
	/**
	 *房产年限
	*/
	@JsonProperty
	protected String houseAge;
	/**
	 *结构改变信息
	*/
	@JsonProperty
	protected String reconstructList;
	/**
	 *居住人员状况
	*/
	@JsonProperty
	protected String resident;
	/**
	 *是否租出
	*/
	@JsonProperty
	protected Indicator isLend;
	/**
	 *出租对象
	*/
	@JsonProperty
	protected String lender;
	/**
	 *月租金
	*/
	@Digits(integer = 15, fraction = 2)
	@JsonProperty
	protected BigDecimal monthlyRent;
	/**
	 *剩余租赁期限
	*/
	@JsonProperty
	protected String remainLendTerm;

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
	
	public BigDecimal getQuickPrice() {
		return quickPrice;
	}

	public BigDecimal getHighestLoanAmt() {
		return highestLoanAmt;
	}

	public String getCoOwnerName() {
		return coOwnerName;
	}

	public BigDecimal getPropertyRate() {
		return propertyRate;
	}

	public String getHouseAge() {
		return houseAge;
	}

	public String getReconstructList() {
		return reconstructList;
	}

	public String getResident() {
		return resident;
	}

	public Indicator getIsLend() {
		return isLend;
	}

	public String getLender() {
		return lender;
	}

	public BigDecimal getMonthlyRent() {
		return monthlyRent;
	}

	public String getRemainLendTerm() {
		return remainLendTerm;
	}

	public void setQuickPrice(BigDecimal quickPrice) {
		this.quickPrice = quickPrice;
	}

	public void setHighestLoanAmt(BigDecimal highestLoanAmt) {
		this.highestLoanAmt = highestLoanAmt;
	}

	public void setCoOwnerName(String coOwnerName) {
		this.coOwnerName = coOwnerName;
	}

	public void setPropertyRate(BigDecimal propertyRate) {
		this.propertyRate = propertyRate;
	}

	public void setHouseAge(String houseAge) {
		this.houseAge = houseAge;
	}

	public void setReconstructList(String reconstructList) {
		this.reconstructList = reconstructList;
	}

	public void setResident(String resident) {
		this.resident = resident;
	}

	public void setIsLend(Indicator isLend) {
		this.isLend = isLend;
	}

	public void setLender(String lender) {
		this.lender = lender;
	}

	public void setMonthlyRent(BigDecimal monthlyRent) {
		this.monthlyRent = monthlyRent;
	}

	public void setRemainLendTerm(String remainLendTerm) {
		this.remainLendTerm = remainLendTerm;
	}

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
	}
}
