package cn.sunline.cls.own.surface.api.loanInq.protocol.item;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import cn.sunline.cls.param.enums.PostingFlag;
import cn.sunline.yer.dictionary.enums.InstructionType;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;

/**
 * 重入账 返回体
 * @author chenpengyu 13526652680
 * 2017年5月24日 下午3:48:08
 */
public class RePostingResp implements Serializable {
	private static final long serialVersionUID = 1L;
	
	private String orderId;
	private String contrNo;
	private String billNo;
	private String custName;
	private String certNo;
	private OrderType orderType;
	private String payChannel;
	private String bankName;
	private String cardNo;
	private InstructionType instrType;
	private BigDecimal orderAmt;
	private String exTxnSeq;
	private PostingFlag postingFlag;
	private Date setupDate;
	private Date respTime;
	private BigDecimal dealAmt;
	private Date dealTime;
	private OrderStatus orderStatus;
	private String respCode;
	private String respMemo;
	
	public String getOrderId() {
		return orderId;
	}
	public void setOrderId(String orderId) {
		this.orderId = orderId;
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
	public String getCustName() {
		return custName;
	}
	public void setCustName(String custName) {
		this.custName = custName;
	}
	public String getCertNo() {
		return certNo;
	}
	public void setCertNo(String certNo) {
		this.certNo = certNo;
	}
	public OrderType getOrderType() {
		return orderType;
	}
	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}
	public String getPayChannel() {
		return payChannel;
	}
	public void setPayChannel(String payChannel) {
		this.payChannel = payChannel;
	}
	public String getBankName() {
		return bankName;
	}
	public void setBankName(String bankName) {
		this.bankName = bankName;
	}
	public String getCardNo() {
		return cardNo;
	}
	public void setCardNo(String cardNo) {
		this.cardNo = cardNo;
	}
	public InstructionType getInstrType() {
		return instrType;
	}
	public void setInstrType(InstructionType instrType) {
		this.instrType = instrType;
	}
	public BigDecimal getOrderAmt() {
		return orderAmt;
	}
	public void setOrderAmt(BigDecimal orderAmt) {
		this.orderAmt = orderAmt;
	}
	public String getExTxnSeq() {
		return exTxnSeq;
	}
	public void setExTxnSeq(String exTxnSeq) {
		this.exTxnSeq = exTxnSeq;
	}
	public PostingFlag getPostingFlag() {
		return postingFlag;
	}
	public void setPostingFlag(PostingFlag postingFlag) {
		this.postingFlag = postingFlag;
	}
	public Date getSetupDate() {
		return setupDate;
	}
	public void setSetupDate(Date setupDate) {
		this.setupDate = setupDate;
	}
	public Date getRespTime() {
		return respTime;
	}
	public void setRespTime(Date respTime) {
		this.respTime = respTime;
	}
	public BigDecimal getDealAmt() {
		return dealAmt;
	}
	public void setDealAmt(BigDecimal dealAmt) {
		this.dealAmt = dealAmt;
	}
	public Date getDealTime() {
		return dealTime;
	}
	public void setDealTime(Date dealTime) {
		this.dealTime = dealTime;
	}
	public OrderStatus getOrderStatus() {
		return orderStatus;
	}
	public void setOrderStatus(OrderStatus orderStatus) {
		this.orderStatus = orderStatus;
	}
	public String getRespCode() {
		return respCode;
	}
	public void setRespCode(String respCode) {
		this.respCode = respCode;
	}
	public String getRespMemo() {
		return respMemo;
	}
	public void setRespMemo(String respMemo) {
		this.respMemo = respMemo;
	}
	
}
