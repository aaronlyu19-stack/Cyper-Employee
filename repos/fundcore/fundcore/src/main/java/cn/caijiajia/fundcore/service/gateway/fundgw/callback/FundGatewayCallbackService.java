package cn.caijiajia.fundcore.service.gateway.fundgw.callback;

import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;

import java.util.Map;

import static cn.caijiajia.fundcore.constant.CommonConstant.SUCCESS_RESP;

/**
 * @author 胡彪
 * @date 2019-10-25
 */
public interface FundGatewayCallbackService {

    String handle(GateWayMessageRequest request, Map<String, String> headerMap);

    boolean canHandle(GateWayMessageRequest request);

    default String defaultHandle(GateWayMessageRequest request, Map<String, String> headerMap) {
        return SUCCESS_RESP;
    }
}
