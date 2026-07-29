package cn.caijiajia.channelcore.openapi.convert.dxm.lend;

import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmQueryPayResultRequest;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmQueryPayResultResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author lianting
 * @date 2025/07/15 16:50
 */
@Component
public class DxmQueryPayResultConvertor extends CommonConvertor {

    @Autowired
    private ParamHandleService paramHandleService;


    @Override
    public String scene() {
        return "dxmQueryPayResult";
    }

    @Override
    protected Request convertorToRequest(Object req) {
        // 配置化参数转换
        DxmQueryPayResultRequest dxmQueryPayResultRequest = paramHandleService.requestConvert(req.toString(), DxmQueryPayResultRequest.class);
        super.setBizRequest(dxmQueryPayResultRequest);
        return dxmQueryPayResultRequest;
    }

    @Override
    protected Object convertToDto(Object resp) {
        Object response = paramHandleService.responseConvert((DxmQueryPayResultResponse) resp);
        // 渠道个性化实现
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        final IConvertService convertService = super.getConvertService(channel);
        if (convertService != null) {
            response = convertService.convertToDto((DxmQueryPayResultResponse)resp,response, super.getBizRequest());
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
