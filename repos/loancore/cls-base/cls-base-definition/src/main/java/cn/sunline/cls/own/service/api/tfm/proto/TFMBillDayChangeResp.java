package cn.sunline.cls.own.service.api.tfm.proto;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 账单日修改响应体
 * @author gaomeiling
 *
 */
@ApiModel("账单日修改响应对象")
public class TFMBillDayChangeResp extends RespInfo {
	private static final long serialVersionUID = 1L;
	/**
	 * 合同号
	 */
	@ApiModelProperty(value = "合同号")
	@JsonProperty
	private String contrNo;
	public String getContrNo() {
		return contrNo;
	}
	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	
}
