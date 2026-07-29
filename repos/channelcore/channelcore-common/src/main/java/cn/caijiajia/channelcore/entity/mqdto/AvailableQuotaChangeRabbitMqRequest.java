package cn.caijiajia.channelcore.entity.mqdto;

import cn.caijiajia.channelcore.entity.RabbitRequestBody;

public class AvailableQuotaChangeRabbitMqRequest extends RabbitRequestBody{
	private static final long serialVersionUID = 2305669501717581406L;
	/** 用户id **/
	private String uid ;
	/** 渠道 **/
	private String channel ;
	/** 其它信息 **/
	private Object otherAffiliate ;
	//新调额消息
	private AdjustLimitList adjustLimitList;
	//新调价消息
	private AdjustPriceList adjustPriceList;
	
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
	public Object getOtherAffiliate() {
		return otherAffiliate;
	}
	public void setOtherAffiliate(Object otherAffiliate) {
		this.otherAffiliate = otherAffiliate;
	}

	public AdjustLimitList getAdjustLimitList() {
		return adjustLimitList;
	}

	public void setAdjustLimitList(AdjustLimitList adjustLimitList) {
		this.adjustLimitList = adjustLimitList;
	}

	public AdjustPriceList getAdjustPriceList() {
		return adjustPriceList;
	}

	public void setAdjustPriceList(AdjustPriceList adjustPriceList) {
		this.adjustPriceList = adjustPriceList;
	}
}
