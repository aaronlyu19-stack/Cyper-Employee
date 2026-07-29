package cn.sunline.cls.own.surface.api.trade.protocol;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.cls.param.enums.PostingFlag;
import cn.sunline.cls.param.enums.RepayMethod;

/**
 * <p>
 * TODO 完善类描述：放款管理数据返回体
 * </p>
 *
 * @version 1.0 2017/4/17 yangwq 修改内容:初版
 */
public class TradeLoanManagerResp implements Serializable {
	private static final long serialVersionUID = 2900411223342839791L;

	private String loanRegId;
	private String contrNo;
	private String orderId;
	private String custName;
	private String certNo;
	private String custId;

	private String billNo;
	private String productCd;
	private BigDecimal loanPrin;
	private Integer loanTerm;
	private LoanRegStatus loanRegStatus;
	private RepayMethod repayMethod;
	private BigDecimal txnFeeAmt;
	private Date setupDate;
	private PostingFlag postingFlag;

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public String getLoanRegId() {
		return loanRegId;
	}

	public void setLoanRegId(String loanRegId) {
		this.loanRegId = loanRegId;
	}

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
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

	public String getCustId() {
		return custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getProductCd() {
		return productCd;
	}

	public void setProductCd(String productCd) {
		this.productCd = productCd;
	}

	public BigDecimal getLoanPrin() {
		return loanPrin;
	}

	public void setLoanPrin(BigDecimal loanPrin) {
		this.loanPrin = loanPrin;
	}

	public Integer getLoanTerm() {
		return loanTerm;
	}

	public void setLoanTerm(Integer loanTerm) {
		this.loanTerm = loanTerm;
	}

	public RepayMethod getRepayMethod() {
		return repayMethod;
	}

	public void setRepayMethod(RepayMethod repayMethod) {
		this.repayMethod = repayMethod;
	}

	public BigDecimal getTxnFeeAmt() {
		return txnFeeAmt;
	}

	public void setTxnFeeAmt(BigDecimal txnFeeAmt) {
		this.txnFeeAmt = txnFeeAmt;
	}

	public Date getSetupDate() {
		return setupDate;
	}

	public void setSetupDate(Date setupDate) {
		this.setupDate = setupDate;
	}

	public LoanRegStatus getLoanRegStatus() {
		return loanRegStatus;
	}

	public void setLoanRegStatus(LoanRegStatus loanRegStatus) {
		this.loanRegStatus = loanRegStatus;
	}
    
    public PostingFlag getPostingFlag() {
        return postingFlag;
    }
    
    public void setPostingFlag(PostingFlag postingFlag) {
        this.postingFlag = postingFlag;
    }

	
}
