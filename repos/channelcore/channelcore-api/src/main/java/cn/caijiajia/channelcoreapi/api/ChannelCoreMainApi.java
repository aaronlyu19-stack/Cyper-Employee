package cn.caijiajia.channelcoreapi.api;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.constants.LogMonitorKey;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.LogMonitorBo;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.fundgwcommon.util.GateWayMessageResBuilder;
import cn.caijiajia.fundgwfeign.receive.service.TransmissionReceiveCallBack;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 报文网关回调接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/26
 */
@Component
@Slf4j
public class ChannelCoreMainApi implements TransmissionReceiveCallBack, InitializingBean {

    private Map<String, IApiHandler<? extends BaseReq, ? extends BaseResp>> apiServiceMap;

    @Autowired
    private List<IApiHandler<? extends BaseReq, ? extends BaseResp>> apiServiceList;

    /**
     * 接收报文网关回调
     *
     * @param req       请求参数
     * @param headerMap 请求头参数
     * @return 响应对象
     */
    @Override
    public GateWayMessageResponse receive(GateWayMessageRequest req, Map<String, String> headerMap) {
        String reqMethod = null;
        String channel = null;
        try {
            final BaseReq baseReq = this.fetchBizReq(req);
            if (baseReq == null) {
                return GateWayMessageResBuilder.success(JSON.toJSONString(new BaseResp().setCode(ResponseEnum.SYS_ERROR.getCode()).setMsg(ResponseEnum.SYS_ERROR.getMsg())));
            }
            // 网关参数校验
            if (StringUtils.isNotBlank(baseReq.getParamCheckError())) {
                return GateWayMessageResBuilder.success(JSON.toJSONString(new BaseResp().setCode(ResponseEnum.PARAM_ERROR.getCode()).setMsg(baseReq.getParamCheckError())));
            }
            reqMethod = baseReq.getMethod();
            channel = baseReq.getChannel();
            final IApiHandler<? extends BaseReq, ? extends BaseResp> apiService = apiServiceMap.get(reqMethod);
            final String response = apiService.apply(req.getMessageBody());
            return GateWayMessageResBuilder.success(response);
        } catch (Throwable e) {
            log.error("FundGatewayCallback method sys error", e);
            ResponseEnum error = ResponseEnum.SYS_ERROR;
            if (e instanceof ApiBizException) {
                final int errorCode = ((ApiBizException) e).getErrorCode();
                error = ResponseEnum.getErrorResponseEnum(errorCode);
            }
            this.logError(channel, reqMethod, StringUtils.defaultIfBlank(e.getMessage(), error.getMsg()));
            return GateWayMessageResBuilder.success(JSON.toJSONString(new BaseResp().setCode(error.getCode()).setMsg(StringUtils.defaultIfBlank(e.getMessage(), error.getMsg()))));
        }
    }

    /**
     * 记录日志
     *
     * @param channel 渠道
     * @param method  方法名
     * @param error   异常
     */
    private void logError(String channel, String method, String error) {
        LogMonitorBo logMonitorBo = new LogMonitorBo()
                .setCaller(ParameterThreadLocal.getRequester())
                .setRequestId(ParameterThreadLocal.getRequestId())
                .setBizKey(LogMonitorKey.CHANNEL_GW_CALL_ERROR.getKey())
                .setDesc(LogMonitorKey.CHANNEL_GW_CALL_ERROR.getDesc())
                .setChannel(channel)
                .setMethod(method)
                .setError(error);
        MetricsLogger.logJson(logMonitorBo.getBizKey(), logMonitorBo);
    }

    /**
     * 获取业务请求体
     * 要先获取method,才能拿到method对应的具体实现类的入参和出参
     * 所以这里只能先转成基类BaseReq
     *
     * @param req 请求参数
     * @return 业务请求体
     */
    private BaseReq fetchBizReq(GateWayMessageRequest req) {
        final String messageBody = req.getMessageBody();
        if (StringUtils.isEmpty(messageBody)) {
            this.logError(null, null, ResponseEnum.MESSAGE_BODY_EMPTY.name());
            return null;
        }
        final BaseReq baseReq = JSON.parseObject(messageBody, BaseReq.class);
        if (baseReq == null) {
            this.logError(null, null, ResponseEnum.BASE_REQ_EMPTY.name());
            return null;
        }
        if (StringUtils.isBlank(baseReq.getMethod()) || !apiServiceMap.containsKey(baseReq.getMethod())) {
            this.logError(baseReq.getChannel(), baseReq.getMethod(), ResponseEnum.METHOD_ERROR.name());
            return null;
        }
        if (StringUtils.isBlank(baseReq.getChannel())) {
            this.logError(baseReq.getChannel(), baseReq.getMethod(), ResponseEnum.CHANNEL_ERROR.name());
            return null;
        }
        return baseReq;
    }

    @Override
    public void afterPropertiesSet() {
        apiServiceMap = apiServiceList.stream().collect(Collectors.toMap(IApiHandler::method, service -> service));
    }
}