package cn.sunline.feignclient.model.tnq;

import java.util.Date;

import javax.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;


/**
 * 账单日查询响应体
 * @author gaomeiling
 *
 */
public class TNQBillDayRespFeign extends RespInfo {
	private static final long serialVersionUID = 1L;
	/**
	 * 客户uid
	 */
	@JsonProperty
	private String uid;
	/**
	 * 合同号
	 */
	@JsonProperty
	private String contrNo;
	/**
	 * 账单日
	 */
	@JsonProperty
	private Integer stmtDay;
	/**
	 * 还款日
	 */
	@JsonProperty
	private Integer pmtDay;
	/**
	 * 更新时间
	 */
	@JsonProperty
	private Date updatedAt;
	/**
	 * 更新人
	 */
	@JsonProperty
	private String updatedBy;
	public String getUid() {
		return uid;
	}
	public void setUid(String uid) {
		this.uid = uid;
	}
	public Integer getStmtDay() {
		return stmtDay;
	}
	public void setStmtDay(Integer stmtDay) {
		this.stmtDay = stmtDay;
	}
	public Integer getPmtDay() {
		return pmtDay;
	}
	public void setPmtDay(Integer pmtDay) {
		this.pmtDay = pmtDay;
	}
	public Date getUpdatedAt() {
		return updatedAt;
	}
	public void setUpdatedAt(Date updatedAt) {
		this.updatedAt = updatedAt;
	}
	public String getUpdatedBy() {
		return updatedBy;
	}
	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}
	public String getContrNo() {
		return contrNo;
	}
	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}
	
}
