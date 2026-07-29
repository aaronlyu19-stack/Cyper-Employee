package cn.sunline.cls.own.service.api.tfm.proto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 还款锁分期响应体
 * @author tanghaitao
 *
 */
@ApiModel(value="还款锁分期响应体")
public class TFMRepayPlansResp extends RespInfo {
	private static final long serialVersionUID = 1L;
	/**
	 * 	账期
	 */
	@ApiModelProperty(value="账期")
	@JsonProperty
	private String stmtNo;
	
	/**
	 * 	借据号列表
	 */
	@ApiModelProperty(value="借据号列表")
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
