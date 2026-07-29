package cn.caijiajia.channelcore.difference.zhx.conver.repay;

import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.difference.zhx.conver.ZhxGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.repay.ZhxRepaySubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import com.alibaba.fastjson.JSON;

@HttpHandlerConvertor(routeName = ZhxSystemConstant.ROUTENAME_CODE_PREFIX, routeKey = "repaySubmit")
public class ZhxRepaySubmitConvert extends ZhxGroovyHttpConvertor {


	@Override
	public Request convertorToRequest(Object obj) {
		ZhxRepaySubmitRequest request = null ;
		if(obj instanceof String) {
			request = JSON.parseObject((String)obj, ZhxRepaySubmitRequest.class);
			logger.info("zhx绑卡验证码请求参数:{}", obj);
		} else request = (ZhxRepaySubmitRequest)obj;

		return JSON.parseObject(JSON.toJSONString(request), RepaySubmitRequest.class);
	}

	@Override
	public Response convertToDto(Object obj) {
		return (DefaultResponseBody)obj;
	}


}
