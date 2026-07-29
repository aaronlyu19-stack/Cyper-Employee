package cn.caijiajia.channelcore.difference.zhx.entity.webvo.userinfo;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

@Builder(builderMethodName = "ZhxUserRegisterResponseBuilder")
@NoArgsConstructor
@AllArgsConstructor
public class ZhxUserRegisterResponse extends DefaultResponseBody{
	private static final long serialVersionUID = 1L;
	/** 数禾内部UID **/
	private String uid ;
	
	public String getUid() {
		return uid;
	}
	public void setUid(String uid) {
		this.uid = uid;
	}
}
