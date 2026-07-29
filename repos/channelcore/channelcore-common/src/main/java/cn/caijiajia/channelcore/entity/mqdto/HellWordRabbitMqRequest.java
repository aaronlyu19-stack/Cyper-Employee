package cn.caijiajia.channelcore.entity.mqdto;

import cn.caijiajia.channelcore.entity.RabbitRequestBody;

public class HellWordRabbitMqRequest extends RabbitRequestBody{
	private static final long serialVersionUID = 4907519391812511295L;

	private String name ;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
	
}
