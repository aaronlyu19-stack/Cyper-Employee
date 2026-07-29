package cn.caijiajia.channelcore.entity.mqdto;

import cn.caijiajia.channelcore.entity.RabbitRequestBody;
import cn.caijiajia.channelcore.enums.LimitChangeEnum;

import java.util.ArrayList;
import java.util.List;

public class LoanAccrualRabbitMqRequest extends RabbitRequestBody {
	private static final long serialVersionUID = -6773828297249993504L;
    /** 借据号 **/
	private List<String> orderNos = new ArrayList<String>();
	/** 渠道 **/
	private String channel ;

	//uid
	private String uid;

	//额度变更类型
	private LimitChangeEnum limitChangeType;

	public List<String> getOrderNos() {
		return orderNos;
	}
	public void setOrderNos(List<String> orderNos) {
		this.orderNos = orderNos;
	}
	public String getChannel() {
		return channel;
	}
	public void setChannel(String channel) {
		this.channel = channel;
	}

	public LimitChangeEnum getLimitChangeType() {
		return limitChangeType;
	}

	public void setLimitChangeType(LimitChangeEnum limitChangeType) {
		this.limitChangeType = limitChangeType;
	}

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}
}
