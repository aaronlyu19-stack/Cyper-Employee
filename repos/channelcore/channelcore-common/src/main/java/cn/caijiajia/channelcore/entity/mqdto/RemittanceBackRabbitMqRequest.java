package cn.caijiajia.channelcore.entity.mqdto;

import cn.caijiajia.channelcore.entity.RabbitRequestBody;

public class RemittanceBackRabbitMqRequest extends RabbitRequestBody{
	private static final long serialVersionUID = -7231826671450345112L;
	/** uid **/
	private String uid ;
	/** 订单号 **/
	private String orderNo ;
	/** 渠道 **/
	private String channel ;
	
	public String getUid() {
		return uid;
	}
	public void setUid(String uid) {
		this.uid = uid;
	}
	public String getOrderNo() {
		return orderNo;
	}
	public void setOrderNo(String orderNo) {
		this.orderNo = orderNo;
	}
	public String getChannel() {
		return channel;
	}
	public void setChannel(String channel) {
		this.channel = channel;
	}
	
	
}
