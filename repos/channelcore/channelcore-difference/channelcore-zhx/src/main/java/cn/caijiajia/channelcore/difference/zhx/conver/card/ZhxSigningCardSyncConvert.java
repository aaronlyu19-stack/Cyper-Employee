package cn.caijiajia.channelcore.difference.zhx.conver.card;

import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.difference.zhx.conver.ZhxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.card.ZhxSigningCardRequest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import com.alibaba.fastjson.JSON;

@HttpHandlerConvertor(routeName = ZhxSystemConstant.ROUTENAME_CODE_PREFIX, routeKey = "signingCardSync")
public class ZhxSigningCardSyncConvert extends ZhxGroovyHttpConvertor {

	@Override
	public Request convertorToRequest(Object obj) {
		ZhxSigningCardRequest request = null ;
		if(obj instanceof String) {
			request = JSON.parseObject((String)obj, ZhxSigningCardRequest.class);
			logger.info("zhx绑卡请求参数:{}", obj);
		} else request = (ZhxSigningCardRequest)obj;

		return JSON.parseObject(JSON.toJSONString(request), SigningCardRequest.class);
	}

	@Override
	public Response convertToDto(Object obj) {
		return (DefaultResponseBody)obj;
	}

}
