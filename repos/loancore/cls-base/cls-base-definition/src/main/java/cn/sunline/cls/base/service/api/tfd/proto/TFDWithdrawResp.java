package cn.sunline.cls.base.service.api.tfd.proto;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 提款提货响应
 * 
 * @author yuyang
 */
@ApiModel(value="提款提货响应")
public class TFDWithdrawResp extends RespInfo {
	private static final long serialVersionUID = 1L;

	/**
	 * 客户唯一标识
	 */
	@ApiModelProperty(value="客户唯一标识")
	@JsonProperty
	private String uid;
	
	/**
	 * 合同编号
	 */
	@ApiModelProperty(value="合同编号")
	@JsonProperty
	private String contrNo;

	/**
	 * 借据编号
	 */
	@ApiModelProperty(value="借据编号")
	@JsonProperty
	private String billNo;
	
	/**
	 * 外部业务订单号
	 */
	@ApiModelProperty(value="外部业务订单号")
	@JsonProperty
	private String exBizOrderId;

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public String getExBizOrderId() {
		return exBizOrderId;
	}

	public void setExBizOrderId(String exBizOrderId) {
		this.exBizOrderId = exBizOrderId;
	}

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}
}
