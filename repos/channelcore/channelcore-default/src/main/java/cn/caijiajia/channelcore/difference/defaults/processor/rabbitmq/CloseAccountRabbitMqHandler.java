package cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq;

import cn.caijiajia.channelcore.service.common.user.CloseAccountService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * 用户注销
 */
@Slf4j
@Component
public class CloseAccountRabbitMqHandler {

    @Autowired
    private CloseAccountService closeAccountService;

    /**
     * 处理关闭账户消息
     * 当接收到支付宝或微信等第三方平台发送的用户注销消息时，此方法将根据消息内容
     * 查询并处理相关用户的申请信息，以确保用户在第三方平台上的账户被正确关闭
     *
     * @param message 包含需要关闭账户的用户信息列表，每个元素包含用户在第三方平台的唯一标识等信息
     */
    public void closeAccountHandle(@Payload String message) {
        closeAccountService.closeAccountHandle(message);
    }


}
