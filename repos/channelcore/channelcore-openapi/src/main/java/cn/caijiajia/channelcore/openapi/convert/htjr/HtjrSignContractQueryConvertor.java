package cn.caijiajia.channelcore.openapi.convert.htjr;

import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrSignContractRequest;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrSignContractResponse;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 签章协议查询
 * @author wuxiaoxing
 * @date 2024/6/4 16:29
 */
@Service
public class HtjrSignContractQueryConvertor extends CommonConvertor {

    @Autowired
    private ParamHandleService paramHandleService;

    @Override
    public String scene() {
        return "htjrSignContractQuery";
    }

    /**
     * 将给定的对象转换为请求对象。
     * 此方法主要用于将接收到的业务对象转换为特定渠道的请求格式，以供外部系统调用。
     *
     * @param obj 需要转换的业务对象，它应该是一个字符串表示的请求体。
     * @return 转换后的请求对象，这个对象符合特定渠道的请求格式。
     */
    @Override
    public Request convertorToRequest(Object obj) {
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        String requestBody = obj.toString();
        // 配置化参数转换
        HtjrSignContractRequest htjrSignContractRequest = paramHandleService.requestConvert(requestBody, HtjrSignContractRequest.class);
        // 渠道个性化实现
        final IConvertService convertService = super.getConvertService(channel);
        if (convertService != null) {
            htjrSignContractRequest = (HtjrSignContractRequest) convertService.convertorToRequest(obj, htjrSignContractRequest);
        }
        super.setBizRequest(htjrSignContractRequest);

        return htjrSignContractRequest;
    }

    /**
     * 将业务对象转换为DTO（数据传输对象），用于绑定银行卡接口的响应数据处理。
     * 该方法主要负责根据请求中的用户ID和银行卡信息，查询已绑定的银行卡详情，并将银行卡ID和银行名称回填到响应数据中。
     * @return 返回处理后的响应对象。
     */
    @Override
    public Object convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof DefaultResponseBody, () -> new ParamCheckException("HtjrSignContractResponse Illegal"));
        HtjrSignContractResponse htjrSignContractResponse = (HtjrSignContractResponse) obj;

        // 配置化参数转换
        Object response = paramHandleService.responseConvert(htjrSignContractResponse);
        // 渠道个性化实现
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        final IConvertService convertService = super.getConvertService(channel);
        if (convertService != null) {
            response = convertService.convertToDto(htjrSignContractResponse, response, super.getBizRequest());
        }
        return response;
    }

}
