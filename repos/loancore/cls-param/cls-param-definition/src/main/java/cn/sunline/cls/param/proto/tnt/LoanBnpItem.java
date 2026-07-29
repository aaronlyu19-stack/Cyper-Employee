package cn.sunline.cls.param.proto.tnt;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 余额成分信息
 * 被引用服务列表:</br>
 * {@link ContractInfo} 合同详情</br>
 * 
 * @author chenpengyu 13526652680
 * 2017年3月22日 下午2:31:47
 */
public class LoanBnpItem implements Serializable {
	private static final long serialVersionUID = -8225576735173662825L;
	
	/**
	 * 余额成分代码
	 */
	private String bnpType;
	/**
	 * 余额成分名称
	 */
	private String bnpName;
	/**
	 * 当前余额
	 */
	private BigDecimal overDueAmt;
	/**
	 * 应还金额
	 */
	private BigDecimal schdAmt;
	/**
	 * 已还金额
	 */
	private BigDecimal paidAmt;
	/**
	 * 减免金额
	 */
	private BigDecimal wavAmt;
	/**
	 * 累计金额
	 */
	//不需要使用，暂时关闭
//	private BigDecimal totAmt;
	
	
	public String getBnpType() {
		return bnpType;
	}
	public void setBnpType(String bnpType) {
		this.bnpType = bnpType;
	}
	public String getBnpName() {
		return bnpName;
	}
	public void setBnpName(String bnpName) {
		this.bnpName = bnpName;
	}
    public BigDecimal getOverDueAmt() {
        return overDueAmt;
    }
    public void setOverDueAmt(BigDecimal overDueAmt) {
        this.overDueAmt = overDueAmt;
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
	public BigDecimal getWavAmt() {
		return wavAmt;
	}
	public void setWavAmt(BigDecimal wavAmt) {
		this.wavAmt = wavAmt;
	}
//	public BigDecimal getTotAmt() {
//		return totAmt;
//	}
//	public void setTotAmt(BigDecimal totAmt) {
//		this.totAmt = totAmt;
//	}
	
}