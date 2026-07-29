package cn.caijiajia.channelcore.difference.ppd.entity.webvo;

import cn.caijiajia.channelcore.facade.Response;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Tolerate;

@Data
public class PPdNotifOutDTO implements Response{

	private int code ;
	
	private String msg ;
	
	@Tolerate
	public PPdNotifOutDTO() {
	}

	@Builder(builderMethodName="builderPPdNotifOutDTO")
	public PPdNotifOutDTO(int code, String msg) {
		super();
		this.code = code;
		this.msg = msg;
	} ;
	
	
}
