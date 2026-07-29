package cn.caijiajia.channelcore.entity.mqdto;

import com.alibaba.fastjson.JSONArray;

import cn.caijiajia.channelcore.entity.RabbitRequestBody;

public class RiskFeeAdjustSmsRabbitMqRequest extends RabbitRequestBody{
	private static final long serialVersionUID = 556899380950549086L;
	/** UID **/
	private String uid;
	/** 渠道 **/
	private String channel;
	/** 产品 **/
	private String productCd;
	/** 费率列表 **/
	private JSONArray feeList;
	
	public String getUid() {
		return uid;
	}
	public void setUid(String uid) {
		this.uid = uid;
	}
	public String getChannel() {
		return channel;
	}
	public void setChannel(String channel) {
		this.channel = channel;
	}
	public String getProductCd() {
		return productCd;
	}
	public void setProductCd(String productCd) {
		this.productCd = productCd;
	}
	public JSONArray getFeeList() {
		return feeList;
	}
	public void setFeeList(JSONArray feeList) {
		this.feeList = feeList;
	}
	
	
}
