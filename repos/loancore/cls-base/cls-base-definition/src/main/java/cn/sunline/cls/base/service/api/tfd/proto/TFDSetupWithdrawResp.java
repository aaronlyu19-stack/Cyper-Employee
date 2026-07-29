package cn.sunline.cls.base.service.api.tfd.proto;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 开户放款响应
 * 
 * @author yuyang
 */
@ApiModel("开户放款响应对象")
public class TFDSetupWithdrawResp extends RespInfo {
	private static final long serialVersionUID = 1L;

	/**
	 * 客户唯一标识
	 */
	@ApiModelProperty("客户唯一标识")
	@JsonProperty
	private String uid;
	
	/**
	 * 合同编号
	 */
	@ApiModelProperty("合同编号")
	@JsonProperty
	private String contrNo;

	/**
	 * 借据编号

	 */
	@ApiModelProperty("借据编号")
	@JsonProperty
	private String billNo;
	
	/**
	 * 外部业务订单号
	 */
	@ApiModelProperty("外部业务订单号")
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
