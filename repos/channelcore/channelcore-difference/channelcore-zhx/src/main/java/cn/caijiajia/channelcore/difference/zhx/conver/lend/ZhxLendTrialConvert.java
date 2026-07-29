package cn.caijiajia.channelcore.difference.zhx.conver.lend;

import cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant;
import cn.caijiajia.channelcore.difference.zhx.conver.ZhxGroovyHttpConvertor;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;

@HttpHandlerConvertor(routeName = ZhxSystemConstant.ROUTENAME_CODE_PREFIX, routeKey = "lendTrial")
public class ZhxLendTrialConvert extends ZhxGroovyHttpConvertor {

	@Override
	public Request convertorToRequest(Object var1) {
		return null;
	}

	@Override
	public Response convertToDto(Object var1) {
		return null;
	}

}
