package cn.caijiajia.channelcore.openapi.convert.dxm.lend;

import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRightRecommendRequest;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRightRecommendResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author lianting
 * @date 2025/07/16 14:30
 */
@Component
@Slf4j
public class DxmPrimeRecommendConvertor extends CommonConvertor {
    @Autowired
    private ParamHandleService paramHandleService;
    @Override
    public String scene() {
        return "dxmPrimeRecommend";
    }

    @Override
    protected Request convertorToRequest(Object req) {
        DxmRightRecommendRequest dxmQueryRightOrderRequest = paramHandleService.requestConvert(req.toString(), DxmRightRecommendRequest.class);
        // 配置化参数转换
        super.setBizRequest(dxmQueryRightOrderRequest);
        return dxmQueryRightOrderRequest;
    }

    @Override
    protected Object convertToDto(Object resp) {
        Object response = paramHandleService.responseConvert((DxmRightRecommendResponse) resp);
        // 渠道个性化实现
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        final IConvertService convertService = super.getConvertService(channel);
        if (convertService != null) {
            response = convertService.convertToDto((DxmRightRecommendResponse)resp,response, super.getBizRequest());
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
