package cn.caijiajia.fundcore.service.gateway.fundgw.callback;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.fundgwcommon.util.GateWayMessageResBuilder;
import cn.caijiajia.fundgwfeign.receive.service.TransmissionReceiveCallBack;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * @author 胡彪
 * @date 2019-10-25
 */
@Component
@Slf4j
public class FundGatewayCallback implements TransmissionReceiveCallBack {

    @Autowired
    private List<FundGatewayCallbackService> callbackServices;
    @Autowired
    private DefaultGwCallbackService defaultGwCallbackService;

    /**
     * 接收报文网关回调
     *
     * @param req
     * @param headerMap
     * @return
     */
    @Override
    public GateWayMessageResponse receive(GateWayMessageRequest req, Map<String, String> headerMap) {
        try {
            log.info("FundGatewayCallback.receive() req:{}", JSON.toJSONString(req));
            FundGatewayCallbackService callbackService = callbackServices.stream()
                    .filter(service -> service.canHandle(req))
                    .min(Comparator.comparing(service -> service.getClass().getAnnotation(Order.class).value()))
                    .orElse(defaultGwCallbackService);
            log.info("FundGatewayCallback.receive() choose callbackService:{}", callbackService.getClass().getName());
            String handle = callbackService.handle(req, headerMap);
            return GateWayMessageResBuilder.success(handle);
        } catch (Exception e) {
            if (e instanceof CjjClientException) {
                CjjClientException ex = (CjjClientException) e;
                return GateWayMessageResBuilder.error(ex.getMessage(), ex.getCode());
            }
            return GateWayMessageResBuilder.error(ErrorResponse.SYSTEM_ERROR_MSG, ErrorResponse.SYSTEM_ERROR_CODE);
        }
    }
}
