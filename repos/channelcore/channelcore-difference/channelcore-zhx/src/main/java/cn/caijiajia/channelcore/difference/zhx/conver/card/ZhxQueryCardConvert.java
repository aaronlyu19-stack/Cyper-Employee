package cn.caijiajia.channelcore.difference.zhx.conver.card;

import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.difference.zhx.conver.ZhxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.card.ZhxQueryCardRequest;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.card.ZhxQueryCardResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import com.alibaba.fastjson.JSON;

@HttpHandlerConvertor(routeName = ZhxSystemConstant.ROUTENAME_CODE_PREFIX, routeKey = "queryCard")
public class ZhxQueryCardConvert extends ZhxGroovyHttpConvertor {

	@Override
	public Request convertorToRequest(Object obj) {
		ZhxQueryCardRequest request = null ;
		if(obj instanceof String) {
			request = JSON.parseObject((String)obj, ZhxQueryCardRequest.class);
			logger.info("zhx查询卡列表请求参数:{}", obj);
		} else request = (ZhxQueryCardRequest)obj;

		return JSON.parseObject(JSON.toJSONString(request), QueryCardRequest.class);
	}

	@Override
	public Response convertToDto(Object obj) {
		QueryCardResponse response=(QueryCardResponse)obj;
		return JSON.parseObject(JSON.toJSONString(response), ZhxQueryCardResponse.class);
	}

}
