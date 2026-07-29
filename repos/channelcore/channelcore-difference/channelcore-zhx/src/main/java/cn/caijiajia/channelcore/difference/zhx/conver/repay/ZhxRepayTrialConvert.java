package cn.caijiajia.channelcore.difference.zhx.conver.repay;

import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.difference.zhx.conver.ZhxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.repay.ZhxRepayTrialRequest;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.repay.ZhxRepayTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import com.alibaba.fastjson.JSON;

@HttpHandlerConvertor(routeName = ZhxSystemConstant.ROUTENAME_CODE_PREFIX, routeKey = "repayTrial")
public class ZhxRepayTrialConvert extends ZhxGroovyHttpConvertor {

	@Override
	public Request convertorToRequest(Object obj) {
		ZhxRepayTrialRequest request = null ;
		if(obj instanceof String) {
			request = JSON.parseObject((String)obj, ZhxRepayTrialRequest.class);
			logger.info("zhx绑卡验证码请求参数:{}", obj);
		} else request = (ZhxRepayTrialRequest)obj;

		return JSON.parseObject(JSON.toJSONString(request), RepayTrialRequest.class);
	}

	@Override
	public Response convertToDto(Object obj) {
		RepayTrialResponse response=(RepayTrialResponse)obj;
		return JSON.parseObject(JSON.toJSONString(response), ZhxRepayTrialResponse.class);
	}

}
