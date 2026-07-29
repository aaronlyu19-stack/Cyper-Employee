package cn.caijiajia.payment.service.common.callback.paygw;

import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.fundgwcommon.bo.MessageResponseHead;
import cn.caijiajia.fundgwcommon.code.CommonCodes;
import cn.caijiajia.fundgwfeign.receive.service.TransmissionReceiveCallBack;
import cn.caijiajia.payment.domain.bo.common.callback.paygw.PayGwCallBackRequest;
import cn.caijiajia.payment.domain.bo.common.callback.paygw.PayGwCallBackResponse;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * paygw 异步回调
 *
 * @date 2021-09-28 11:12
 */
@Slf4j
@Service
public class PayGwCallBackAdaptor implements TransmissionReceiveCallBack {

    @Autowired
    private IPayGwCallBackClient payGwCallBackClient;

    @Override
    public GateWayMessageResponse receive(GateWayMessageRequest gateWayMessageRequest, Map<String, String> map) {
        log.info("PayGwCallBack receive content={}", JSONObject.toJSONString(gateWayMessageRequest));
        // 1、关键参数校验
        String interfaceId = gateWayMessageRequest.getInterfaceId();
        Args.notBlank(interfaceId, "interfaceId");
        String messageBody = gateWayMessageRequest.getMessageBody();
        Args.notBlank(messageBody, "payGwCallBackRequest.messageBody");
        PayGwCallBackRequest.MessageBody messageBodyRequst = JSONObject.parseObject(messageBody, PayGwCallBackRequest.MessageBody.class);
        messageBodyRequst.checkParam();

        // 2、构建业务请求参数
        PayGwCallBackRequest payGwCallBackRequest = PayGwCallBackRequest.builder()
                .interfaceId(gateWayMessageRequest.getInterfaceId())
                .messageBody(messageBodyRequst)
                .build();

        // 3、处理回调
        PayGwCallBackResponse payGwCallBackResponse = payGwCallBackClient.payGwCallBack(payGwCallBackRequest);

        MessageResponseHead head = MessageResponseHead.builder()
                .code(CommonCodes.success.getCode())
                .desc(CommonCodes.success.getMessage()).build();
        return GateWayMessageResponse.builder()
                .head(head)
                .messageBody(JSONObject.toJSONString(payGwCallBackResponse))
                .build();
    }
}
