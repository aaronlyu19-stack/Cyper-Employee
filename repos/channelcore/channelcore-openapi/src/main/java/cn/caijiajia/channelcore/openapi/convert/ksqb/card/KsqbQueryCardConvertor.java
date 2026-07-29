package cn.caijiajia.channelcore.openapi.convert.ksqb.card;

import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbQueryCardRequest;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbQueryCardResponse;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


/**
 * 用户信息变更参数转换
 *
 * @author wangtaotao
 */
@Slf4j
@Component
public class KsqbQueryCardConvertor extends CommonConvertor {


    @Autowired
    private ParamHandleService paramHandleService;

    @Override
    public String scene() {
        return "ksqbQueryCard";
    }

    @Override
    public Request convertorToRequest(Object obj) {
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        String requestBody = obj.toString();
        // 配置化参数转换
        KsqbQueryCardRequest ksqbQueryCardRequest = paramHandleService.requestConvert(requestBody, KsqbQueryCardRequest.class);
        ksqbQueryCardRequest.setChannel(channel);
        // 渠道个性化实现
        final IConvertService convertService = super.getConvertService(channel);
        if (convertService != null) {
            ksqbQueryCardRequest = (KsqbQueryCardRequest) convertService.convertorToRequest(obj, ksqbQueryCardRequest);
        }
        super.setBizRequest(ksqbQueryCardRequest);

        return ksqbQueryCardRequest;
    }

    @Override
    public Object convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof KsqbQueryCardResponse, () -> new ParamCheckException("QueryCardResponse Illegal"));
        KsqbQueryCardResponse ksqbQueryCardResponse = (KsqbQueryCardResponse) obj;

        // 配置化参数转换
        Object response = paramHandleService.responseConvert(ksqbQueryCardResponse);
        // 渠道个性化实现
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        final IConvertService convertService = super.getConvertService(channel);
        if (convertService != null) {
            response = convertService.convertToDto(ksqbQueryCardResponse, response, super.getBizRequest());
        }
        return response;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        // 渠道个性化实现
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        final IConvertService convertService = super.getConvertService(channel);
        if (convertService != null) {
            return convertService.exceptionConvert(throwable, super.getBizRequest());
        }
        return super.exceptionConvert(throwable);
    }
}
