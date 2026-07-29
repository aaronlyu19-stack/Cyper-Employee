package cn.caijiajia.channelcore.difference.zhx.conver.repay;

import com.alibaba.fastjson.JSON;

import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.difference.zhx.conver.ZhxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.repay.ZhxRepayPlansReponse;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.repay.ZhxRepayPlansRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;

@HttpHandlerConvertor(routeName = ZhxSystemConstant.ROUTENAME_CODE_PREFIX, routeKey = "zhxRepayPlans")
public class ZhxRepayPlansConvert extends ZhxGroovyHttpConvertor {

	@Override
	public Request convertorToRequest(Object var1) {
		ZhxRepayPlansRequest request = null ;
		if(var1 instanceof String) {
			request = JSON.parseObject((String)var1, ZhxRepayPlansRequest.class);
			logger.info("zhx批量查询借据还款计划请求参数:{}", var1);
		} else request = (ZhxRepayPlansRequest)var1;
		return request;
	}

	@Override
	public Response convertToDto(Object var1) {
	    ////二次绑卡接口属于ZHX模块下无需转换直接返回
		ZhxRepayPlansReponse response = (ZhxRepayPlansReponse)var1;
		return response;
	}

}
