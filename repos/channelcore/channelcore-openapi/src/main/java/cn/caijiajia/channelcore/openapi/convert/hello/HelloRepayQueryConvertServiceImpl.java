package cn.caijiajia.channelcore.openapi.convert.hello;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.config.vo.ConfigRespVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.facade.Request;
import com.alibaba.fastjson.JSONPath;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * HELLO 还款查询
 */
@Service
public class HelloRepayQueryConvertServiceImpl implements IConvertService {

    @Override
    public String scene() {
        return RouteKey.REPAY_QUERY;
    }

    /**
     * 将接收到的对象转换为Request对象
     * 此方法主要用于将API的输入参数转换为标准的Request格式，以便后续处理
     *
     * @param req 接收到的原始请求对象，类型为Object，表示可以是任意类型的数据
     * @param requestBody 通过RestFul方式接收到的请求体，已经是一个Request类型的对象
     * @return 直接返回restFulRequestBody作为Request对象，因为二者在当前上下文中视为等价
     */
    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    /**
     * 将响应数据转换为DTO（数据传输对象）
     * 此方法旨在将后端服务的响应数据转换为适合前端服务消费的DTO
     * 在当前实现中，它简单地返回传入的响应数据对象而没有进行转换
     *
     * @param responseBody 响应体对象，包含响应数据
     * @param resp 响应数据对象，此方法将直接返回此对象
     * @param request 请求对象，用于提供转换上下文信息
     * @return 返回转换后的DTO对象，在当前实现中，直接返回传入的resp对象
     */
    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        return resp;
    }

    /**
     * 将响应对象转换为DTO V2版本
     * 此方法主要用于根据配置响应对象和通用响应对象，以及请求信息，转换并处理响应数据
     * 特别处理了还款查询响应中成功金额大于0的情况，这种情况下，将结果数据设置为0
     *
     * @param configRespVo 包含配置信息的响应对象，期望从中获取还款查询响应
     * @param resp 通用响应对象，类型为Object，方法将对此对象进行处理
     * @param request 请求信息对象，本方法中未使用此参数，但可能用于支持扩展或处理请求相关的逻辑
     * @return 返回处理后的通用响应对象
     */
    @Override
    public Object convertToDtoV2(ConfigRespVo configRespVo, Object resp, Request request) {
        // 从配置响应对象中获取还款查询响应
        RepayQueryResponse repayQueryResponse = (RepayQueryResponse) configRespVo.getResp();
        // 检查还款查询响应中的成功金额是否非空且大于0
        if (Objects.nonNull(repayQueryResponse.getSuccessAmount()) && repayQueryResponse.getSuccessAmount() > 0) {
            // 如果条件满足，将响应对象中的特定数据设置为0
            JSONPath.set(resp, "$.data.result", 0);
        }
        // 返回处理后的响应对象
        return resp;
    }

    @Override
    public String channel() {
        return SystemConstant.HELLO_ROUTENAME;
    }
}
