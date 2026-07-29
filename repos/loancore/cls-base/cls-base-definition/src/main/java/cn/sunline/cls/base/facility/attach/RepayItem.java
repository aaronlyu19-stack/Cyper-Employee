package cn.sunline.cls.base.facility.attach;

import java.math.BigDecimal;

/**
 * 还款Attach
 * @author liruilin
 *
 */
public class RepayItem {
	/**
	 * 减免
	 */
	private WaiveItem waiveItem;
	/**
	 * 银行流水号(对公还款)
	 */
	private String bankFlowNo;
	
	private BigDecimal remainAmt;

	private Long  txnseq;

	private String termStatus;
	

	public WaiveItem getWaiveItem() {
		return waiveItem;
	}
	public void setWaiveItem(WaiveItem waiveItem) {
		this.waiveItem = waiveItem;
	}
	public String getBankFlowNo() {
		return bankFlowNo;
	}
	public void setBankFlowNo(String bankFlowNo) {
		this.bankFlowNo = bankFlowNo;
	}
	public BigDecimal getRemainAmt() {
		return remainAmt;
	}
	public void setRemainAmt(BigDecimal remainAmt) {
		this.remainAmt = remainAmt;
	}
	public Long getTxnseq() {
		return txnseq;
	}
	public void setTxnseq(Long txnseq) {
		this.txnseq = txnseq;
	}
	public String getTermStatus() {
		return termStatus;
	}
	public void setTermStatus(String termStatus) {
		this.termStatus = termStatus;
	}
	
}