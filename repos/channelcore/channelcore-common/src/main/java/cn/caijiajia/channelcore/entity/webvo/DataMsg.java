package cn.caijiajia.channelcore.entity.webvo;

import cn.caijiajia.channelcore.facade.AbstractSerializable;
import cn.caijiajia.channelcore.facade.Response;

public abstract class DataMsg extends AbstractSerializable implements Response{
	private static final long serialVersionUID = -8584206597731570728L;

	private String code;
	
	private String message;

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}
	
	
}