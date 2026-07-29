package cn.sunline.cls.base.service.api.tnm.proto;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 资产打标返回体
 * 
 * @author gaomeiling
 */
@ApiModel("资产打标响应对象")
public class TNMAssetTaggingResp extends RespInfo {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 * 借据号
	 */
	@ApiModelProperty(value = "借据号，固定长度 32 位")
	@JsonProperty
	private String billNo;

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}
	
	
	
}
