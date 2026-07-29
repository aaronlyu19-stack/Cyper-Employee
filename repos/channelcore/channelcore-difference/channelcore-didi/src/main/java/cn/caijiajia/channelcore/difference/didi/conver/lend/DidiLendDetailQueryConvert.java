package cn.caijiajia.channelcore.difference.didi.conver.lend;

import cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant;
import cn.caijiajia.channelcore.difference.didi.conver.DidiGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.DidiOutDTO;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.*;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.Validator;

@HttpHandlerConvertor(routeName = DidiSystemConstant.RouteName_Code, routeKey = "lendDetailQuery")
public class DidiLendDetailQueryConvert extends DidiGroovyHttpConvertor {
	@Autowired
    private Validator validator;
	
	@Override
	public Request convertorToRequest(Object obj) {
		DidiLendDetailQueryRequest didiLendQueryRequest = JSONObject
				             .parseObject(obj.toString(), DidiLendDetailQueryRequest.class);
		ValidateUtil.validate(validator,didiLendQueryRequest);
		return didiLendQueryRequest;
	}

	@Override
	public Response convertToDto(Object obj) {
		return (DidiLendDetailQueryResponse)obj;
	}


	@Override
	public Response exceptionConvert(Throwable throwable) {

		return DidiOutDTO.failure(null,throwable.getMessage());
	}


}
