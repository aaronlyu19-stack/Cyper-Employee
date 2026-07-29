package cn.caijiajia.channelcore.openapi.convert.dxm.credit;

import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmUserInfoChangeRequest;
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
public class DxmUserInfoChangeConvertor extends CommonConvertor {


    @Autowired
    private ParamHandleService paramHandleService;

    @Override
    public String scene() {
        return "dxmUserInfoChange";
    }

    @Override
    public Request convertorToRequest(Object obj) {
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        String requestBody = obj.toString();
        // 配置化参数转换
        DxmUserInfoChangeRequest dxmUserInfoChangeRequest = paramHandleService.requestConvert(requestBody, DxmUserInfoChangeRequest.class);
        // 渠道个性化实现
        final IConvertService convertService = super.getConvertService(channel);
        if (convertService != null) {
            dxmUserInfoChangeRequest = (DxmUserInfoChangeRequest) convertService.convertorToRequest(obj, dxmUserInfoChangeRequest);
        }
        super.setBizRequest(dxmUserInfoChangeRequest);

        return dxmUserInfoChangeRequest;
    }

    @Override
    public Object convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof DefaultResponseBody, () -> new ParamCheckException("DefaultResponseBody Illegal"));
        DefaultResponseBody defaultResponseBody = (DefaultResponseBody) obj;

        // 配置化参数转换
        Object response = paramHandleService.responseConvert(defaultResponseBody);
        // 渠道个性化实现
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        final IConvertService convertService = super.getConvertService(channel);
        if (convertService != null) {
            response = convertService.convertToDto(defaultResponseBody, response, super.getBizRequest());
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
