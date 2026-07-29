package cn.caijiajia.channelcore.openapi.convert.htjr;

import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrVerifyTypeQueryRequest;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrVerifyTypeQueryResponse;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 鉴权方式查询
 * @author wuxiaoxing
 * @date 2024/6/4 16:29
 */
@Service
public class HtjrVerifyTypeQueryConvertor extends CommonConvertor {

    @Autowired
    private ParamHandleService paramHandleService;

    @Override
    public String scene() {
        return "htjrVerifyTypeQuery";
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
        HtjrVerifyTypeQueryRequest htjrVerifyTypeQueryRequest = paramHandleService.requestConvert(requestBody, HtjrVerifyTypeQueryRequest.class);
        // 渠道个性化实现
        final IConvertService convertService = super.getConvertService(channel);
        if (convertService != null) {
            htjrVerifyTypeQueryRequest = (HtjrVerifyTypeQueryRequest) convertService.convertorToRequest(obj, htjrVerifyTypeQueryRequest);
        }
        super.setBizRequest(htjrVerifyTypeQueryRequest);

        return htjrVerifyTypeQueryRequest;
    }

    /**
     * 将业务对象转换为DTO对象。
     * 此方法主要用于处理HtjrDueRepayBillQueryResponse对象到DTO对象的转换，以满足不同渠道的个性化需求。
     *
     * @param obj 需要转换的业务对象，预期是HtjrDueRepayBillQueryResponse类型的实例。
     * @return 转换后的DTO对象。
     * @throws ParamCheckException 如果输入对象不是HtjrDueRepayBillQueryResponse类型，则抛出参数检查异常。
     */
    @Override
    public Object convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof DefaultResponseBody, () -> new ParamCheckException("HtjrVerifyTypeQueryResponse Illegal"));
        HtjrVerifyTypeQueryResponse htjrVerifyTypeQueryResponse = (HtjrVerifyTypeQueryResponse) obj;

        // 配置化参数转换
        Object response = paramHandleService.responseConvert(htjrVerifyTypeQueryResponse);
        // 渠道个性化实现
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        final IConvertService convertService = super.getConvertService(channel);
        if (convertService != null) {
            response = convertService.convertToDto(htjrVerifyTypeQueryResponse, response, super.getBizRequest());
        }
        return response;
    }

}
