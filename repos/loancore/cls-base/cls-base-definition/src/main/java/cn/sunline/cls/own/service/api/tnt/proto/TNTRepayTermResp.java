/**
 * 
 */
package cn.sunline.cls.own.service.api.tnt.proto;

import java.math.BigDecimal;
import java.util.List;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;
/**
 * 按期还款试算响应体
 * @author tanghaitao
 *
 */
public class TNTRepayTermResp extends RespInfo{

	private static final long serialVersionUID = 1L;
	/**
	 * 合同号
	 */
	@NotBlank(message="合同号不能为空")
	@JsonProperty
	private String contrNo;
	
	/**
	 * 借据号
	 */
	@NotBlank(message="借据号不能为空")
	@JsonProperty
	private String billNo;
	
	/**
	 * 还款金额
	 */
	@DecimalMin(value="0", inclusive=false, message="还款金额必须大于0")
	@JsonProperty
	private BigDecimal repayAmt;
	
	/**
	 * 期供列表
	 */
	@JsonProperty
	private List<ClsTermItemer> termList;
	/**
	 * 余额成分列表
	 */
	@JsonProperty
	private List<ClsBnpItemer> bnpList;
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
	public BigDecimal getRepayAmt() {
		return repayAmt;
	}
	public void setRepayAmt(BigDecimal repayAmt) {
		this.repayAmt = repayAmt;
	}
	public List<ClsTermItemer> getTermList() {
		return termList;
	}
	public void setTermList(List<ClsTermItemer> termList) {
		this.termList = termList;
	}
	public List<ClsBnpItemer> getBnpList() {
		return bnpList;
	}
	public void setBnpList(List<ClsBnpItemer> bnpList) {
		this.bnpList = bnpList;
	}
}
