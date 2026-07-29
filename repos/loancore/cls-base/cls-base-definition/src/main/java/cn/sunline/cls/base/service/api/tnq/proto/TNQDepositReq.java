package cn.sunline.cls.base.service.api.tnq.proto;

import javax.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 溢缴款查询请求体
 * 
 * @author gaomeiling
 *
 */
@ApiModel("溢缴款查询请求对象")
public class TNQDepositReq extends ReqInfo {
	private static final long serialVersionUID = 6551306829813418149L;

	/**
	 * 客户唯一标识
	 */
	@ApiModelProperty("客户唯一标识")
	@NotBlank(message = "客户唯一标识不能为空")
	@JsonProperty
	private String uid;

	/**
	 * 溢缴款账户号
	 */
	@ApiModelProperty("溢缴款账户号")
	@JsonProperty
	private String acctNo;

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public String getAcctNo() {
		return acctNo;
	}

	public void setAcctNo(String acctNo) {
		this.acctNo = acctNo;
	}

}
