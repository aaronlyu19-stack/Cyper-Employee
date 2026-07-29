package cn.sunline.cls.base.surface.api.loanInq.protocol;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 客户额度信息返回类
 * @author 赵旭东
 *
 */
public class CustomerQuotaResp implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	//可用额度
	private BigDecimal availQuota;
	//总额度
	private BigDecimal totalQuota;
	//客户姓名
	private String custName;
	//custId
	private String custNo;
	//合同编号
	private String contract;
	//产品
	private String productCd;
	//客户身份证号码
	private String certNo;
	//已经支用额度
	private BigDecimal disburb;
	//透支额度
	private BigDecimal overdraft;
	public BigDecimal getAvailQuota() {
		return availQuota;
	}
	public void setAvailQuota(BigDecimal availQuota) {
		this.availQuota = availQuota;
	}
	public BigDecimal getTotalQuota() {
		return totalQuota;
	}
	public void setTotalQuota(BigDecimal totalQuota) {
		this.totalQuota = totalQuota;
	}
	public String getCustName() {
		return custName;
	}
	public void setCustName(String custName) {
		this.custName = custName;
	}
	public String getCustNo() {
		return custNo;
	}
	public void setCustNo(String custNo) {
		this.custNo = custNo;
	}
	public String getContract() {
		return contract;
	}
	public void setContract(String contract) {
		this.contract = contract;
	}
	public String getProductCd() {
		return productCd;
	}
	public void setProductCd(String productCd) {
		this.productCd = productCd;
	}
	public BigDecimal getDisburb() {
		return disburb;
	}
	public void setDisburb(BigDecimal disburb) {
		this.disburb = disburb;
	}
	public BigDecimal getOverdraft() {
		return overdraft;
	}
	public void setOverdraft(BigDecimal overdraft) {
		this.overdraft = overdraft;
	}
	public String getCertNo() {
		return certNo;
	}
	public void setCertNo(String certNo) {
		this.certNo = certNo;
	}


	


}
