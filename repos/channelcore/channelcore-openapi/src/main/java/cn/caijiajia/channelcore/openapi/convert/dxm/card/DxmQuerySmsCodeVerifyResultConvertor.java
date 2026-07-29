package cn.caijiajia.channelcore.openapi.convert.dxm.card;

import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmQuerySmsCodeVerifyResultRequest;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmQuerySmsCodeVerifyResultResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author wuxiaoxing
 * @date 2023/5/23 13:46
 */
@Component
public class DxmQuerySmsCodeVerifyResultConvertor extends CommonConvertor {

    @Autowired
    private ParamHandleService paramHandleService;

    @Override
    public String scene() {
        return "smsCodeVerifyResult";
    }

    @Override
    protected Request convertorToRequest(Object req) {
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        // 配置化参数转换
        DxmQuerySmsCodeVerifyResultRequest dxmQuerySmsCodeVerifyResultRequest = paramHandleService.requestConvert(req.toString(), DxmQuerySmsCodeVerifyResultRequest.class);

        // 渠道个性化实现
        final IConvertService convertService = super.getConvertService(channel);
        if (convertService != null) {
            dxmQuerySmsCodeVerifyResultRequest = (DxmQuerySmsCodeVerifyResultRequest) convertService.convertorToRequest(req, dxmQuerySmsCodeVerifyResultRequest);
        }
        super.setBizRequest(dxmQuerySmsCodeVerifyResultRequest);
        return dxmQuerySmsCodeVerifyResultRequest;
    }

    @Override
    protected Object convertToDto(Object resp) {
        Object response = paramHandleService.responseConvert((DxmQuerySmsCodeVerifyResultResponse) resp);
        // 渠道个性化实现
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        final IConvertService convertService = super.getConvertService(channel);
        if (convertService != null) {
            response = convertService.convertToDto((DxmQuerySmsCodeVerifyResultResponse)resp,response, super.getBizRequest());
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
