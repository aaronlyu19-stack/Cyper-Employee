package cn.sunline.cls.base.facility.attach;

import java.math.BigDecimal;

public class ShortenItem {
	private Integer loanTerm;
	private Integer loanTermOrig;
	private BigDecimal applyPmtAmt;
	
	
	public Integer getLoanTerm() {
		return loanTerm;
	}
	public void setLoanTerm(Integer loanTerm) {
		this.loanTerm = loanTerm;
	}
	public Integer getLoanTermOrig() {
		return loanTermOrig;
	}
	public void setLoanTermOrig(Integer loanTermOrig) {
		this.loanTermOrig = loanTermOrig;
	}
	public BigDecimal getApplyPmtAmt() {
		return applyPmtAmt;
	}
	public void setApplyPmtAmt(BigDecimal applyPmtAmt) {
		this.applyPmtAmt = applyPmtAmt;
	}
}
