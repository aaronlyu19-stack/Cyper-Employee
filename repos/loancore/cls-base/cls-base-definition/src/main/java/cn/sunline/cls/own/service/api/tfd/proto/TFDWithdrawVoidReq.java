package cn.sunline.cls.own.service.api.tfd.proto;

import cn.sunline.rpc.common.txn.process.ReqInfo;

import javax.validation.constraints.NotNull;

/**
 * 提款撤销请求
 *
 * @author yuyang
 */
public class TFDWithdrawVoidReq extends ReqInfo {
	private static final long serialVersionUID = 1L;

	/**
	 * 外部业务订单号
	 */
	@NotNull(message = "外部业务订单号[exBizOrderId]不能为空")
	private String exBizOrderId;

	/**
	 * 外部商户交易流水号
	 */
	@NotNull(message = "外部商户交易流水号[exMerTxnSeq]不能为空")
	private String exMerTxnSeq;

	/**
	 * 外部系统
	 */
	@NotNull(message = "外部系统[exSystem]不能为空")
	private String exSystem;


	/**
	 * 客户编号
	 */
	@NotNull(message = "客户编号[custId]不能为空")
	private String custId;

	/**
	 * 合同号
	 */
	@NotNull(message = "合同号不能为空")
	private String contrNo;

	/**
	 * 借据号
	 */
	@NotNull(message = "借据号不能为空")
	private String billNo;

	public String getExBizOrderId() {
		return exBizOrderId;
	}

	public void setExBizOrderId(String exBizOrderId) {
		this.exBizOrderId = exBizOrderId;
	}

	public String getExMerTxnSeq() {
		return exMerTxnSeq;
	}

	public void setExMerTxnSeq(String exMerTxnSeq) {
		this.exMerTxnSeq = exMerTxnSeq;
	}

	public String getExSystem() {
		return exSystem;
	}

	public void setExSystem(String exSystem) {
		this.exSystem = exSystem;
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

	public String getCustId() {
		return custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}
}
