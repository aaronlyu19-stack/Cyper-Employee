package cn.caijiajia.channelcore.difference.zhx.conver.repay;

import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.difference.zhx.conver.ZhxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.repay.ZhxRepayQueryRequest;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.repay.ZhxRepayResultResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import com.alibaba.fastjson.JSON;

@HttpHandlerConvertor(routeName = ZhxSystemConstant.ROUTENAME_CODE_PREFIX, routeKey = "repayQuery")
public class ZhxRepayQueryConvert extends ZhxGroovyHttpConvertor {

	@Override
	public Request convertorToRequest(Object obj) {
		ZhxRepayQueryRequest request = null ;
		if(obj instanceof String) {
			request = JSON.parseObject((String)obj, ZhxRepayQueryRequest.class);
			logger.info("zhx绑卡验证码请求参数:{}", obj);
		} else request = (ZhxRepayQueryRequest)obj;

		return JSON.parseObject(JSON.toJSONString(request), RepayQueryRequest.class);
	}

	@Override
	public Response convertToDto(Object obj) {
		RepayQueryResponse response=(RepayQueryResponse)obj;
		return JSON.parseObject(JSON.toJSONString(response), ZhxRepayResultResponse.class);
	}

}
