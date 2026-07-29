package cn.sunline.cls.base.service.delegator;

import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.fundgwcommon.bo.MessageRequestHead;
import cn.caijiajia.fundgwfeign.send.service.TransmissionSendService;
import cn.caijiajia.loancore.common.resp.IFundGwBaseResponse;
import cn.sunline.cls.base.facility.config.FundGwInterfaceConfig;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * 业务网关相关接口
 *
 * @author wangzhicheng
 **/
@Component
public class FundGwDelegator {

    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;

    @Autowired
    private TransmissionSendService transmissionSendService;

    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 发送请求到网关并接收响应
     * <p>
     * 该方法构建网关请求对象，并发送请求
     * 它还负责将网关响应转换为指定类型的响应对象
     *
     * @param messageBody           请求消息体，包含交易所需的数据
     * @param clazz         响应对象的类类型，用于将网关响应数据转换为具体类型
     * @param <T>           泛型参数，表示响应对象的类型，必须是IGwBaseResponse的子类
     * @return 返回转换后的响应对象，如果通信失败或转换异常则返回null
     */
    public <T extends IFundGwBaseResponse> T sendRequest(String interfaceId,
                                                         String messageBody,
                                                         Class<T> clazz) {
        try {
            FundGwInterfaceConfig config = loanCoreAppConfig.getFundGwInterfaceConfig().get(interfaceId);
            String appId = config.getAppId();

            // 构建网关请求对象
            GateWayMessageRequest gateWayMessageRequest = buildGwReq(
                    interfaceId,
                    appId,
                    messageBody,
                    config.getSendSystem(),
                    config.getReceiveSystem()
            );

            // 记录请求发起时间
            long sendMessageStartTime = System.currentTimeMillis();
            logger.info("网关{}发起请求,请求时间:{}", interfaceId, sendMessageStartTime);

            // 发送请求并接收响应
            GateWayMessageResponse gwResp = transmissionSendService.send(gateWayMessageRequest);

            // 记录响应接收时间
            long sendMessageEndTime = System.currentTimeMillis();
            logger.info("网关{}接受响应,请求时间:{}， 耗时:{}", interfaceId, sendMessageEndTime, (sendMessageEndTime - sendMessageStartTime) / 1000.0);

            // 检查响应是否成功
            if (!gwResp.getHead().isSuccess()) {
                logger.error("网关{},{},{}通信失败", interfaceId, appId, messageBody);
                return null;
            }

            return JSONObject.parseObject(gwResp.getMessageBody(), clazz);
        } catch (Exception e) {
            logger.error("调用网关异常", e);
        }

        return null;
    }


    /**
     * 构建网关消息请求对象
     * @param interfaceId 接口ID，用于标识特定的接口
     * @param appId 应用ID，用于标识消息所属的应用
     * @param messageBody 消息体，包含具体的消息内容
     * @param sendSystem 发送方系统
     * @param receiveSystem 接收方系统
     * @return 返回构建好的GateWayMessageRequest对象
     */
    private GateWayMessageRequest buildGwReq(String interfaceId,
                                             String appId,
                                             String messageBody,
                                             String sendSystem,
                                             String receiveSystem) {
        // 使用构建器模式创建GateWayMessageRequest对象
        return GateWayMessageRequest.builder()
                .appId(appId)
                .head(MessageRequestHead.builder()
                        .msgDirect(0)
                        .sendSystem(sendSystem)
                        .receiveSystem(receiveSystem)
                        .requestMsgId(UUID.randomUUID().toString()).build()
                )
                .messageBody(messageBody)
                .interfaceId(interfaceId).build();
    }
}
