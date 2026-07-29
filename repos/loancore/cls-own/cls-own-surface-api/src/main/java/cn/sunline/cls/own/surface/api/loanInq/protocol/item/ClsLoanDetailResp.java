package cn.sunline.cls.own.surface.api.loanInq.protocol.item;

import java.io.Serializable;
import java.math.BigDecimal;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;

/**
 * 贷款详情返回类
 * @author 侯华兵 
 *
 */
public class ClsLoanDetailResp implements Serializable {


	/**
	 * 
	 */
	private static final long serialVersionUID = 2549695049229482912L;
	//借据信息
	private ClsLoan clsLoan;
	private BigDecimal intRate;
	private BigDecimal penRate;
	private BigDecimal penUpRate;
	//逾期天数
	private int overDueDays;
	//产品名称
	private String productName;
	//产品组名称
	private String productGroupName;
	//cpd天数
	private int cpdDays;
	//Dpd天数
	private int dpdDays;
	
	
	public ClsLoan getClsLoan() {
		return clsLoan;
	}
	public void setClsLoan(ClsLoan clsLoan) {
		this.clsLoan = clsLoan;
	}
	public int getOverDueDays() {
		return overDueDays;
	}
	public void setOverDueDays(int overDueDays) {
		this.overDueDays = overDueDays;
	}
	public String getProductName() {
		return productName;
	}
	public void setProductName(String productName) {
		this.productName = productName;
	}
	public String getProductGroupName() {
		return productGroupName;
	}
	public void setProductGroupName(String productGroupName) {
		this.productGroupName = productGroupName;
	}
	public int getCpdDays() {
		return cpdDays;
	}
	public void setCpdDays(int cpdDays) {
		this.cpdDays = cpdDays;
	}
	public int getDpdDays() {
		return dpdDays;
	}
	public void setDpdDays(int dpdDays) {
		this.dpdDays = dpdDays;
	}
	public BigDecimal getIntRate() {
		return intRate;
	}
	public void setIntRate(BigDecimal intRate) {
		this.intRate = intRate;
	}
	public BigDecimal getPenRate() {
		return penRate;
	}
	public void setPenRate(BigDecimal penRate) {
		this.penRate = penRate;
	}
	public BigDecimal getPenUpRate() {
		return penUpRate;
	}
	public void setPenUpRate(BigDecimal penUpRate) {
		this.penUpRate = penUpRate;
	}
	
}
