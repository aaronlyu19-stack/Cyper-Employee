package cn.sunline.cls.param.proto.tnt;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import cn.sunline.cls.param.enums.TermStatus;

/**
 * 期供信息
 * 被引用服务列表:</br>
 * {@link ContractInfo} 合同详情</br>
 * 
 * @author chenpengyu 13526652680
 * 2017年3月22日 下午2:23:40
 */
public class LoanTermItem implements Serializable {
	private static final long serialVersionUID = -8225576735173662825L;
	
	/**
	 * 当前期数
	 */
	private String termNo;
	/**
	 * 到期还款日
	 */
	@JsonFormat(pattern="yyyy-MM-dd", timezone="GMT+8")
	private Date pmtDueDate;
	/**
	 * 剩余本金
	 */
	private BigDecimal loanRemainPrin;
	/**
	 * 应还金额
	 */
	private BigDecimal schdAmt;
	/**
	 * 已还金额
	 */
	private BigDecimal paidAmt;
	/**
	 * 逾期金额
	 */
	private BigDecimal overDueAmt;
	/**
	 * 减免金额
	 */
	private BigDecimal wavAmt;
	/**
	 * 账龄
	 */
	private String ageCd;
	/**
	 * 结清日期
	 */
    @JsonFormat(pattern="yyyy-MM-dd", timezone="GMT+8")
	private Date paidOutDate;
	/**
	 * 期供状态
	 */
	private TermStatus termStatus;
	
	/**
	 * 余额成分
	 */
	private List<LoanBnpItem> bnpList = new ArrayList<LoanBnpItem>();
	
	public String getTermNo() {
		return termNo;
	}
	public void setTermNo(String termNo) {
		this.termNo = termNo;
	}
	public BigDecimal getSchdAmt() {
		return schdAmt;
	}
	public void setSchdAmt(BigDecimal schdAmt) {
		this.schdAmt = schdAmt;
	}
	public BigDecimal getPaidAmt() {
		return paidAmt;
	}
	public void setPaidAmt(BigDecimal paidAmt) {
		this.paidAmt = paidAmt;
	}
	public BigDecimal getLoanRemainPrin() {
		return loanRemainPrin;
	}
	public void setLoanRemainPrin(BigDecimal loanRemainPrin) {
		this.loanRemainPrin = loanRemainPrin;
	}
	public String getAgeCd() {
		return ageCd;
	}
	public void setAgeCd(String ageCd) {
		this.ageCd = ageCd;
	}
	public TermStatus getTermStatus() {
		return termStatus;
	}
	public void setTermStatus(TermStatus termStatus) {
		this.termStatus = termStatus;
	}
	public List<LoanBnpItem> getBnpList() {
		return bnpList;
	}
	public void setBnpList(List<LoanBnpItem> bnpList) {
		this.bnpList = bnpList;
	}
	public BigDecimal getWavAmt() {
		return wavAmt;
	}
	public void setWavAmt(BigDecimal wavAmt) {
		this.wavAmt = wavAmt;
	}
	public Date getPaidOutDate() {
		return paidOutDate;
	}
	public void setPaidOutDate(Date paidOutDate) {
		this.paidOutDate = paidOutDate;
	}
    public Date getPmtDueDate() {
        return pmtDueDate;
    }
    public void setPmtDueDate(Date pmtDueDate) {
        this.pmtDueDate = pmtDueDate;
    }
    public BigDecimal getOverDueAmt() {
		return overDueAmt;
	}
	public void setOverDueAmt(BigDecimal overDueAmt) {
		this.overDueAmt = overDueAmt;
	}
	
}
