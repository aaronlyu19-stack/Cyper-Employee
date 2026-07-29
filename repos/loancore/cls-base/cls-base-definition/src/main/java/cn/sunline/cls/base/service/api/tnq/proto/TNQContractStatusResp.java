package cn.sunline.cls.base.service.api.tnq.proto;

import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.RespInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 合同状态查询
 * @author chenpengyu 13526652680
 * 2017年5月8日 下午2:45:28
 */
public class TNQContractStatusResp extends RespInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 是否成功开户
	 */
	@JsonProperty
	private Indicator isSuccess;
	
	/**
	 * 合同编号
	 */
	@JsonProperty
	private String contrNo;
	
	/**
	 * 是否有效
	 */
	@JsonProperty
	private String isValid;

	public Indicator getIsSuccess() {
		return isSuccess;
	}

	public void setIsSuccess(Indicator isSuccess) {
		this.isSuccess = isSuccess;
	}

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public String getIsValid() {
		return isValid;
	}

	public void setIsValid(String isValid) {
		this.isValid = isValid;
	}
	
}
