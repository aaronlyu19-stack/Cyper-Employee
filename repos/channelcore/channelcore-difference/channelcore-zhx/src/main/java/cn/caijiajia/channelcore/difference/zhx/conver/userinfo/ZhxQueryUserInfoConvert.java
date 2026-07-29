package cn.caijiajia.channelcore.difference.zhx.conver.userinfo;

import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.difference.zhx.conver.ZhxGroovyHttpConvertor;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import com.alibaba.fastjson.JSON;

@HttpHandlerConvertor(routeName = ZhxSystemConstant.ROUTENAME_CODE_PREFIX, routeKey = "queryUserInfo")
public class ZhxQueryUserInfoConvert extends ZhxGroovyHttpConvertor{

	@Override
	public Request convertorToRequest(Object obj) {
		QueryUserInfoRequest request = null ;
		if(obj instanceof String) {
			request = JSON.parseObject((String)obj, QueryUserInfoRequest.class);
			logger.info("zhx额度查询请求参数:{}", obj);
		} else request = (QueryUserInfoRequest)obj;
		return request;
	}

	@Override
	public Response convertToDto(Object var1) {
		return (QueryUserInfoResponse) var1;
	}
}
