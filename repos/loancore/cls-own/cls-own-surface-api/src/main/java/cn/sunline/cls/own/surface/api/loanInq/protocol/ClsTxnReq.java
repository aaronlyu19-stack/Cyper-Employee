package cn.sunline.cls.own.surface.api.loanInq.protocol;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 交易流水查询实体类
 * @author 侯华兵
 *
 */
public class ClsTxnReq implements Serializable{
	
	private static final long serialVersionUID = -3297096984681926337L;
	private String billNo;
	private String postDate;
	//所属期数
	private String termNo;
	private String dbCrInd;
	private String txnDate;
	private String txnCode;


	public String getBillNo() {
		return billNo;
	}



	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}



	public String getPostDate() {
		return postDate;
	}



	public void setPostDate(String postDate) {
		this.postDate = postDate;
	}



	public String getTermNo() {
		return termNo;
	}



	public void setTermNo(String termNo) {
		this.termNo = termNo;
	}



	public String getDbCrInd() {
		return dbCrInd;
	}



	public void setDbCrInd(String dbCrInd) {
		this.dbCrInd = dbCrInd;
	}



	public String getTxnDate() {
		return txnDate;
	}

	public void setTxnDate(String txnDate) {
		this.txnDate = txnDate;
	}

	public String getTxnCode() {
		return txnCode;
	}



	public void setTxnCode(String txnCode) {
		this.txnCode = txnCode;
	}



	@Override
	public String toString() {
		return ReflectionToStringBuilder.toString(this, ToStringStyle.NO_CLASS_NAME_STYLE);
	}
	
}
