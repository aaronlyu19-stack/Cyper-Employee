package cn.sunline.cls.base.surface.api.loanInq.protocol;
import java.io.Serializable;

import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.cls.param.enums.RepayRegStatus;
import cn.sunline.yer.dictionary.enums.InstructionType;
import cn.sunline.yer.dictionary.enums.OrderType;

public class OfflineReceiptResp implements Serializable{
	private static final long serialVersionUID = 1L;
	private String isAdvSettleOffline;
	private String orderId;
	private String cardNo;
	private OrderType orderType;
	private InstructionType instructionType;
	private RepayRegStatus repayRegStatus;
	private LoanRegStatus loanRegStatus;
	private String contrNo;
	private String custName;
	private String certNo;
	private String respCode;
	private String bankName;
	private String sendTime;
	private String respTime;
	private String partnerCd;
	private String billNo;
	private String productCd;	
	private String createTime;
	private String lendingDate;
	private String lendingAmt;
	private String cycleCnt;
	
	
	
	
	public String getLendingDate() {
		return lendingDate;
	}
	public void setLendingDate(String lendingDate) {
		this.lendingDate = lendingDate;
	}
	public String getLendingAmt() {
		return lendingAmt;
	}
	public void setLendingAmt(String lendingAmt) {
		this.lendingAmt = lendingAmt;
	}
	public String getCycleCnt() {
		return cycleCnt;
	}
	public void setCycleCnt(String cycleCnt) {
		this.cycleCnt = cycleCnt;
	}
	public String getCreateTime() {
		return createTime;
	}
	public void setCreateTime(String createTime) {
		this.createTime = createTime;
	}
	public String getBillNo() {
		return billNo;
	}
	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public String getPartnerCd() {
		return partnerCd;
	}
	public void setPartnerCd(String partnerCd) {
		this.partnerCd = partnerCd;
	}
	public String getProductCd() {
		return productCd;
	}
	public void setProductCd(String productCd) {
		this.productCd = productCd;
	}

	public String getIsAdvSettleOffline() {
		return isAdvSettleOffline;
	}
	public void setIsAdvSettleOffline(String isAdvSettleOffline) {
		this.isAdvSettleOffline = isAdvSettleOffline;
	}

	// 导出数据的总条数
	private Integer exportDataNum;

	public String getBankName() {
		return bankName;
	}
	public void setBankName(String bankName) {
		this.bankName = bankName;
	}
	public String getOrderId() {
		return orderId;
	}
	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}
	public String getCardNo() {
		return cardNo;
	}
	public void setCardNo(String cardNo) {
		this.cardNo = cardNo;
	}
	public OrderType getOrderType() {
		return orderType;
	}
	public void setOrderType(OrderType orderType) {
		this.orderType = orderType;
	}
	public InstructionType getInstructionType() {
		return instructionType;
	}
	public void setInstructionType(InstructionType instructionType) {
		this.instructionType = instructionType;
	}
	
	
	
	public RepayRegStatus getRepayRegStatus() {
		return repayRegStatus;
	}
	public void setRepayRegStatus(RepayRegStatus repayRegStatus) {
		this.repayRegStatus = repayRegStatus;
	}
	public LoanRegStatus getLoanRegStatus() {
		return loanRegStatus;
	}
	public void setLoanRegStatus(LoanRegStatus loanRegStatus) {
		this.loanRegStatus = loanRegStatus;
	}
	public String getContrNo() {
		return contrNo;
	}
	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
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
	public String getRespCode() {
		return respCode;
	}
	public void setRespCode(String respCode) {
		this.respCode = respCode;
	}
	public String getSendTime() {
		return sendTime;
	}
	public void setSendTime(String sendTime) {
		this.sendTime = sendTime;
	}
	public String getRespTime() {
		return respTime;
	}
	public void setRespTime(String respTime) {
		this.respTime = respTime;
	}

	public Integer getExportDataNum() {
		return exportDataNum;
	}

	public void setExportDataNum(Integer exportDataNum) {
		this.exportDataNum = exportDataNum;
	}

}
