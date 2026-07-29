package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;

public class DefaultRestFulRequestBody extends RestFulRequestBody {
	private static final long serialVersionUID = 8369704629996368871L;
	private String jsonBody ;
	public String getJsonBody() {
		return jsonBody;
	} ;
	public void setJsonBody(String jsonBody) {
		this.jsonBody = jsonBody;
	} ;
}
