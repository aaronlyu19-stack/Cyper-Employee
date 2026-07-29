package cn.caijiajia.channelcore.difference.defaults.conver;

import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;

import cn.caijiajia.channelcore.entity.webvo.defaults.HellWordHandleRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.HellWordHandleResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.GroovyHttpConvertor;
import cn.caijiajia.channelcore.module.remoting.rpc.restful.RestFullHandlerService;

@Service(value = RestFullHandlerService.CONVER_PREFIX + "httpHellWordHandle")
public class HellWordHandleConvertor extends GroovyHttpConvertor {

	@Override
	public Request convertorToRequest(Object obj) {
		return JSON.parseObject(obj.toString(),HellWordHandleRequest.class);
	}

	@Override
	public Response convertToDto(Object obj) {
		if (!(obj instanceof HellWordHandleResponse)) {
			logger.error("非法的响应对象");
			throw new RuntimeException("返回的格式非法.");
		} ;
		HellWordHandleResponse resp = new HellWordHandleResponse();
		resp.setResult(String.format("‘我加工参数’这是我Convertor层额外添加的参数 %s"
				, ((HellWordHandleResponse)obj).getResult()));
		return resp;
	} ;

	@Override
	public Response exceptionConvert(Throwable throwable) {
		if (throwable instanceof BizException) {
			BizException e = (BizException)throwable;
			HellWordHandleResponse resp = new HellWordHandleResponse();
			resp.setResult(String.format("%s_%s", e.getErrorCode() , e.getErrorMessage()));
			return resp ;
		} ;
		return super.exceptionConvert(throwable);
	}
}
