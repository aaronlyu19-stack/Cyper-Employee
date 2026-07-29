package cn.sunline.cls.base.service.api.tnq.proto;

import javax.validation.constraints.NotBlank;

import cn.sunline.rpc.common.txn.process.ReqInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 合同状态查询
 * @author chenpengyu 13526652680
 * 2017年5月8日 上午11:27:57
 */
public class TNQContractStatusReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 申请单编号
	 */
	@NotBlank(message="申请单编号不能为空")
	@JsonProperty
	private String applyNo;

	public String getApplyNo() {
		return applyNo;
	}

	public void setApplyNo(String applyNo) {
		this.applyNo = applyNo;
	}
	
}
