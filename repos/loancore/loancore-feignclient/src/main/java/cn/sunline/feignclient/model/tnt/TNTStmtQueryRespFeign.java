package cn.sunline.feignclient.model.tnt;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.feignclient.model.tnt.stmt.StmtListFeign;
import cn.sunline.rpc.common.txn.process.RespInfo;
/**
 * 账单查询响应体
 * 
 * @author gaomeiling
 */
public class TNTStmtQueryRespFeign extends RespInfo{

	private static final long serialVersionUID = 1L;
	/**
	 * 客户UID
	 */
	@JsonProperty
	private String uid;
	
	/**
	 * 在途金额
	 */

	@JsonProperty
	private Integer payingAmt;
	
	/**
	 * 合同号
	 */
	@JsonProperty
	private String contrNo;
	
	/**
	 * 账期集合
	 */
	@JsonProperty
	private List<StmtListFeign> stmtList;

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public Integer getPayingAmt() {
		return payingAmt;
	}

	public void setPayingAmt(Integer payingAmt) {
		this.payingAmt = payingAmt;
	}

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public List<StmtListFeign> getStmtList() {
		return stmtList;
	}

	public void setStmtList(List<StmtListFeign> stmtList) {
		this.stmtList = stmtList;
	}
	
	
}
