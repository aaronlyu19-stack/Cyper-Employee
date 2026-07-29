package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;

public class DefaultRestFulResponseBody extends RestFulResponseBody {
	private static final long serialVersionUID = -3303099167548826519L;
	private Object result ;
	public Object getResult() {
		return result;
	}
	public void setResult(Object result) {
		this.result = result;
	}
}
