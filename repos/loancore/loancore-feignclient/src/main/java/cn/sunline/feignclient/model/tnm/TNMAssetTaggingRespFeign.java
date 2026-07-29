package cn.sunline.feignclient.model.tnm;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;


/**
 * 资产打标返回体
 * 
 * @author gaomeiling
 */
public class TNMAssetTaggingRespFeign extends RespInfo {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 * 借据号
	 */
	@JsonProperty
	private String billNo;

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}
	
	
	
}
