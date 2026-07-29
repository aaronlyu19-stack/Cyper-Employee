package cn.sunline.feignclient.model.tfm;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;


/**
 * 账单日修改响应体
 * @author gaomeiling
 *
 */
public class TFMBillDayChangeRespFeign extends RespInfo {
	private static final long serialVersionUID = 1L;
	/**
	 * 合同号
	 */
	@JsonProperty
	private String contrNo;
	public String getContrNo() {
		return contrNo;
	}
	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	
}
