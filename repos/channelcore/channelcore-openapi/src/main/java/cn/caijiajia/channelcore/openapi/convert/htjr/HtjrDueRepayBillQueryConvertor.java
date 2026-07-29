package cn.caijiajia.channelcore.openapi.convert.htjr;

import cn.caijiajia.channelcore.config.conver.CommonConvertor;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.convert.ParamHandleService;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrDueRepayBillQueryRequest;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrDueRepayBillQueryResponse;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 待还款账单查询
 * @author wuxiaoxing
 * @date 2024/6/4 16:29
 */
@Service
public class HtjrDueRepayBillQueryConvertor extends CommonConvertor {

    @Autowired
    private ParamHandleService paramHandleService;

    @Override
    public String scene() {
        return "htjrDueRerBilQuery";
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
        HtjrDueRepayBillQueryRequest htjrDueRepayBillQueryRequest = paramHandleService.requestConvert(requestBody, HtjrDueRepayBillQueryRequest.class);
        // 渠道个性化实现
        final IConvertService convertService = super.getConvertService(channel);
        if (convertService != null) {
            htjrDueRepayBillQueryRequest = (HtjrDueRepayBillQueryRequest) convertService.convertorToRequest(obj, htjrDueRepayBillQueryRequest);
        }
        super.setBizRequest(htjrDueRepayBillQueryRequest);

        return htjrDueRepayBillQueryRequest;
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
        // 检查输入对象是否为HtjrDueRepayBillQueryResponse类型，否则抛出异常
        PreconditionUtil.checkArgument(obj instanceof HtjrDueRepayBillQueryResponse, () -> new ParamCheckException("HtjrDueRepayBillQueryResponse Illegal"));
        HtjrDueRepayBillQueryResponse htjrDueRepayBillQueryResponse = (HtjrDueRepayBillQueryResponse) obj;

        // 配置化参数转换
        Object response = paramHandleService.responseConvert(htjrDueRepayBillQueryResponse);

        // 渠道个性化实现
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        // 根据渠道信息获取相应的转换服务
        final IConvertService convertService = super.getConvertService(channel);
        // 如果当前渠道有特定的转换服务，则使用该服务进行进一步的转换
        if (convertService != null) {
            response = convertService.convertToDto(htjrDueRepayBillQueryResponse, response, super.getBizRequest());
        }

        if(CollectionUtils.isEmpty(htjrDueRepayBillQueryResponse.getOrderInfos())){
            JSONPath.set(response, "$.data", Lists.newArrayList());
        }
        return response;
    }

}
