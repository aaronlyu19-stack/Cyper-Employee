/**
 * 
 */
package cn.sunline.feignclient.model.tfc;

import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;


/**
 * 退货通知接口
 * @author LHG
 *
 */
public class TFCReturnNoticeReqFeign extends ReqInfo{

	private static final long serialVersionUID = 1L;
	
	/**
	 * 合同编号
	 */
	@JsonProperty
	private String contrNo;
	
	/**
	 * 借据号
	 */
	@NotBlank(message="借据号不能为空")
	@JsonProperty
	private String billNo;
	
	/**
	 * 退货流水号
	 */
	@NotBlank(message="退货流水号不能为空")
	@JsonProperty
	private String refundSerNo;
	
	/**
	 * 退货金额
	 */
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private Integer returnAmt;
	
	/**
	 * 全部退货标识	
	 */
	@NotBlank(message="全部退货标识不能为空")
	@JsonProperty
	private String fullRefundInd;
	
	/**
	 * 还款计划列表
	 */
	@NotNull(message="退货成分列表不能为空")
	@Valid
	@JsonProperty
	private List<RefundListFeign> refundList;

	/**
	 * 退货类型
	 */
	@JsonProperty
	private String refundType;

	/**
	 * 营销退货金额
	 */
	@JsonProperty
	private Integer marketingRefundAmt;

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

	public String getRefundSerNo() {
		return refundSerNo;
	}

	public void setRefundSerNo(String refundSerNo) {
		this.refundSerNo = refundSerNo;
	}

	public Integer getReturnAmt() {
		return returnAmt;
	}

	public void setReturnAmt(Integer returnAmt) {
		this.returnAmt = returnAmt;
	}

	public String getFullRefundInd() {
		return fullRefundInd;
	}

	public void setFullRefundInd(String fullRefundInd) {
		this.fullRefundInd = fullRefundInd;
	}

	public List<RefundListFeign> getRefundList() {
		return refundList;
	}

	public void setRefundList(List<RefundListFeign> refundList) {
		this.refundList = refundList;
	}

	public String getRefundType() {
		return refundType;
	}

	public void setRefundType(String refundType) {
		this.refundType = refundType;
	}

	public Integer getMarketingRefundAmt() {
		return marketingRefundAmt;
	}

	public void setMarketingRefundAmt(Integer marketingRefundAmt) {
		this.marketingRefundAmt = marketingRefundAmt;
	}
}
