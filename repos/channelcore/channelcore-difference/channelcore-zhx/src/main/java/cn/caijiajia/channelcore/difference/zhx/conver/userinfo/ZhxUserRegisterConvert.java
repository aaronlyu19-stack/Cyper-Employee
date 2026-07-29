package cn.caijiajia.channelcore.difference.zhx.conver.userinfo;

import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.difference.zhx.conver.ZhxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.userinfo.ZhxUserRegisterRequest;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.userinfo.ZhxUserRegisterResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;

@HttpHandlerConvertor(routeName = ZhxSystemConstant.ROUTENAME_CODE_PREFIX, routeKey = "zhxUserRegister")
public class ZhxUserRegisterConvert  extends ZhxGroovyHttpConvertor {

	@Override
	public Request convertorToRequest(Object obj) {
		String requestBody=obj.toString();
		logger.info("zhx注册请求参数:{}",requestBody);
		ZhxUserRegisterRequest zhxUserRegisterRequest= JSONObject.parseObject(requestBody, ZhxUserRegisterRequest.class);
		ValidateUtil.validate(zhxUserRegisterRequest);
		return zhxUserRegisterRequest;
	}

	@Override
	public Response convertToDto(Object obj) {
		ZhxUserRegisterResponse zhxUserRegisterResponse=(ZhxUserRegisterResponse)obj;
		return zhxUserRegisterResponse;
	}

}
