package cn.caijiajia.channelcore.difference.zhx.conver.card;

import com.alibaba.fastjson.JSON;
import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.difference.zhx.conver.ZhxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.card.ZhxBindCardAccessRequest;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.card.ZhxBindCardAccessResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;

@HttpHandlerConvertor(routeName = ZhxSystemConstant.ROUTENAME_CODE_PREFIX, routeKey = "zhxBindCardAccess")
public class ZhxBindCardAccessConvert extends ZhxGroovyHttpConvertor{

	@Override
	public Request convertorToRequest(Object var1) {
		ZhxBindCardAccessRequest request = null ;
		if(var1 instanceof String) {
			request = JSON.parseObject((String)var1, ZhxBindCardAccessRequest.class);
			logger.info("zhx二次绑卡请求参数:{}", var1);
		} else request = (ZhxBindCardAccessRequest)var1;
		return request;
	}

	@Override
	public Response convertToDto(Object var1) {
		////二次绑卡接口属于ZHX模块下无需转换直接返回
		ZhxBindCardAccessResponse response = (ZhxBindCardAccessResponse)var1;
		return response;
	}

}
