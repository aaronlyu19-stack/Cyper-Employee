package cn.caijiajia.payment.client.feign.paygw;

import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.fundgwcommon.bo.MessageRequestHead;
import cn.caijiajia.fundgwfeign.send.service.TransmissionSendService;
import cn.caijiajia.payment.client.wrapper.paygw.BaseGateWayRequest;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import cn.caijiajia.payment.util.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.constraints.NotNull;
import java.util.Map;
import java.util.UUID;

/**
 * 网关适配器
 *
 * @Version 1.0
 **/
@Slf4j
@Component
public class PayGatewayAdaptor {

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private TransmissionSendService transmissionSendService;

    /**
     * 0 往报；1来报
     */
    private static final Integer MSG_DIRECT = 0;

    /**
     * 版本默认 "1.0"
     */
    private static final String VERSION = "1.0";

    /**
     * 接收系统名
     */
    private static final String RECEIVE_SYSTEM = "paygw";

    /**
     * 发送系统名
     */
    private static final String PAY_GW_SYSTEM_ID = "payment";

    /**
     * gw配置key连接符
     */
    public static final String KEY_JOIN = "_";

    /**
     * 网关接口id
     */
    private static final String GW_INTERFACE_ID = "interfaceId";

    /**
     * 网关appId
     */
    private static final String GW_APP_ID = "appId";

    /**
     * 网关客户端发送报文
     *
     * @param payChannelCode 资方code
     * @param bizTypeEnumV2  业务类型
     * @param req            报文请求
     * @return <K> 网关返回需要转换的类
     */
    public <T extends IBaseResult> T sendMsg(@NotNull(message = "渠道方信息不能为空") String payChannelCode, BizTypeEnumV2 bizTypeEnumV2, String req, Class<T> clazz) {
        try {
            Map<String, String> payGwMapping = paymentConfigs.getPayGwMapping();
            if (MapUtils.isEmpty(payGwMapping)) {
                log.error("网关请求参数:{},{},找不到对应的gw映射", payChannelCode, bizTypeEnumV2);
                return null;
            }
            JSONObject fundGwConfig = JSON.parseObject(payGwMapping.get(payChannelCode + KEY_JOIN + bizTypeEnumV2.name()));
            String interfaceId = (String) fundGwConfig.get(GW_INTERFACE_ID);
            String appId = (String) fundGwConfig.get(GW_APP_ID);
            if (Strings.isNullOrEmpty(interfaceId) || Strings.isNullOrEmpty(appId)) {
                log.error("网关请求参数:{},{},gw配置参数为空", payChannelCode, bizTypeEnumV2);
                return null;
            }

            GateWayMessageRequest gateWayMessageRequest = buildGwReq(interfaceId, appId, req);
            GateWayMessageResponse gwResp = transmissionSendService.send(gateWayMessageRequest);

            if (!gwResp.getHead().isSuccess()) {
                log.warn("网关{},{},{}通信失败", interfaceId, appId, req);
                return null;
            }
            try {
                T resp = JSONObject.parseObject(gwResp.getMessageBody(), clazz);
                return resp;
            } catch (Exception e) {
                log.warn("{} message转换返回类异常,exception:{}", gwResp.getMessageBody(), e.getMessage());
            }
        } catch (Exception e) {
            log.error(String.format("%s,%s调用网关异常", payChannelCode, bizTypeEnumV2), e);
        }

        return null;
    }

    /**
     * 网关客户端发送报文
     *
     * @param baseGateWayRequest
     * @param respClazz
     * @param <T>
     * @return
     */
    public <T extends IBaseResult> T sendMsgV2(BaseGateWayRequest baseGateWayRequest, Class<T> respClazz) {

        String appId = baseGateWayRequest.getAppId();
        String interfaceId = baseGateWayRequest.getInterfaceId();
        String reqJsonStr = baseGateWayRequest.getReqJsonStr();

        // 参数校验
        Args.notBlank(appId, "appId");
        Args.notBlank(interfaceId, "interfaceId");
        Args.notBlank(reqJsonStr, "reqJsonStr");
        Args.notNull(respClazz, "respClazz");

        try {
            GateWayMessageRequest gateWayMessageRequest = buildGwReq(interfaceId, appId, reqJsonStr);
            GateWayMessageResponse gwResp = transmissionSendService.send(gateWayMessageRequest);

            if (!gwResp.getHead().isSuccess()) {
                log.warn("网关{},{},{}通信失败", interfaceId, appId, reqJsonStr);
                return null;
            }
            try {
                T resp = JSONObject.parseObject(gwResp.getMessageBody(), respClazz);
                return resp;
            } catch (Exception e) {
                log.warn("{} message转换返回类异常,exception:{}", gwResp.getMessageBody(), e.getMessage());
            }
        } catch (Exception e) {
            log.error(String.format("%s,%s调用网关异常", appId, interfaceId), e);
        }

        return null;
    }

    /**
     * 封装网关请求报文
     *
     * @param interfaceId
     * @param appId
     * @param messageBody
     * @return
     */
    private GateWayMessageRequest buildGwReq(String interfaceId, String appId, String messageBody) {
        return GateWayMessageRequest.builder()
                .appId(appId)
                .head(MessageRequestHead.builder()
                        .createDate(DateUtil.getNow(DateUtil.ALL))
                        .msgDirect(MSG_DIRECT)
                        .version(VERSION)
                        .uid(UUID.randomUUID().toString())
                        .receiveSystem(RECEIVE_SYSTEM)
                        .sendSystem(PAY_GW_SYSTEM_ID)
                        .requestMsgId(UUID.randomUUID().toString())
                        .build())
                .messageBody(messageBody)
                .interfaceId(interfaceId)
                .build();
    }

}
