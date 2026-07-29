package cn.caijiajia.channelcore.difference.didi.conver.lend;

import cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant;
import cn.caijiajia.channelcore.difference.didi.conver.DidiGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.DidiOutDTO;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendQueryRequest;
import cn.caijiajia.channelcore.difference.didi.enums.RespDidiSysCode;
import cn.caijiajia.channelcore.difference.didi.service.DidiLendInfoService;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.Validator;

@HttpHandlerConvertor(routeName = DidiSystemConstant.RouteName_Code, routeKey = "lendQuery")
public class DidiLendQueryConvert extends DidiGroovyHttpConvertor {
	@Autowired
    private Validator validator;
	@Autowired
	private DidiLendInfoService didiLendInfoService;

	
	@Override
	public Request convertorToRequest(Object obj) {
		DidiLendQueryRequest didiLendQueryRequest = JSONObject
				             .parseObject(obj.toString(), DidiLendQueryRequest.class);
		ValidateUtil.validate(validator,didiLendQueryRequest);
		return LendQueryRequest.builder()
				.userId(didiLendQueryRequest.getLoanOrderId())
				.thirdOrderNo(didiLendQueryRequest.getLoanOrderId())
				.build();
	}

	@Override
	public Response convertToDto(Object obj) {
		LendQueryResponse resp = (LendQueryResponse)obj;
		return didiLendInfoService.getLendInfo();
	}


	@Override
	public Response exceptionConvert(Throwable throwable) {
		if (throwable instanceof ServiceException) {
			ServiceException e = (ServiceException)throwable;
			if (ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode().equals(e.getErrorCode())){
				return DidiOutDTO.failure(null,RespDidiSysCode.ORDER_NOT_EXIST.getCode(),RespDidiSysCode.ORDER_NOT_EXIST.getMsg());
			}
		}
		return DidiOutDTO.failure(null,throwable.getMessage());
	}


}
