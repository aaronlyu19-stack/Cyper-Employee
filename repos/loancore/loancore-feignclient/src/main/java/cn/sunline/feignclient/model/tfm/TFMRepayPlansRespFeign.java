package cn.sunline.feignclient.model.tfm;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;


/**
 * 还款锁分期响应体
 * @author tanghaitao
 *
 */
public class TFMRepayPlansRespFeign extends RespInfo {
	private static final long serialVersionUID = 1L;
	/**
	 * 	账期
	 */
	@JsonProperty
	private String stmtNo;
	
	/**
	 * 	借据号列表
	 */
	@JsonProperty
	private List<String> billNoList;

	public String getStmtNo() {
		return stmtNo;
	}

	public void setStmtNo(String stmtNo) {
		this.stmtNo = stmtNo;
	}

	public List<String> getBillNoList() {
		return billNoList;
	}

	public void setBillNoList(List<String> billNoList) {
		this.billNoList = billNoList;
	}
}
