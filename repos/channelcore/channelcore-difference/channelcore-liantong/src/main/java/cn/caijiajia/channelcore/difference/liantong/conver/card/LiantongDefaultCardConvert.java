package cn.caijiajia.channelcore.difference.liantong.conver.card;


import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.conver.LiantongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongOutDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.card.LiantongDefaultCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.DefaultCardRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;

@HttpHandlerConvertor(routeName = LiantongSystemConstant.RouteName_Code, routeKey = "defaultCard")
public class LiantongDefaultCardConvert extends LiantongGroovyHttpConvertor {

    @Override
    public Request convertorToRequest(Object obj) {
        LiantongDefaultCardRequest liantongDefaultCardRequest = JSONObject.parseObject(obj.toString(), LiantongDefaultCardRequest.class);
        ValidateUtil.validate(liantongDefaultCardRequest);
        return DefaultCardRequest.builder()
                .bankCard(liantongDefaultCardRequest.getBankCard())
                .bankCode(liantongDefaultCardRequest.getBankCode())
                .bankMobile(liantongDefaultCardRequest.getBankMobile())
                .bankName(liantongDefaultCardRequest.getBankName())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        logger.info("WYD defaultCard Response={}",JSONObject.toJSON(obj));
        return LiantongOutDTO.success(null);
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("异常", throwable);
        return LiantongOutDTO.failure(null);
    }

}
