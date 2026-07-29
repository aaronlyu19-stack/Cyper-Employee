package cn.caijiajia.customercenter.customer.producer;

import cn.caijiajia.customercenter.base.bo.ContactInfoMsg;
import cn.caijiajia.customercenter.base.resp.CustomerEventDto;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 客户中心消息产出
 */
@Slf4j
@Component
public class CustomerProducer {

    static final String USER_INFO_UPDATE_EXCHANGE = "customer.exchange.userInfoUpdate";

    static final String CONTACT_COLLECTION_EXCHANGE = "customer.exchange.contactCollection";

    static final String XD_CUSTOMER_CLONE_EXCHANGE = "xdcustomer.exchange.closeAction";

    @Autowired
    private CjjRabbitTemplate rabbitTemplate;

    /**
     * 发送号码变更信息
     *
     * @param msgs 变更的号码列表
     */
    public void sendContactInfo(List<ContactInfoMsg> msgs) {
        try {
            rabbitTemplate.convertAndSend(CONTACT_COLLECTION_EXCHANGE, null, msgs);
            log.info("号码信息发送成功：其中一个为{}", JSON.toJSONString(msgs.get(0)));
        } catch (Exception e) {
            log.error("failed to push msg, sendContactInfo:{}", JSON.toJSONString(msgs.get(0)), e);
        }
    }

    /**
     * 用户信息修改，发送消息通知
     *
     * @param eventDto      客户信息变更事件
     */
    public void customerEvent(CustomerEventDto eventDto) {
        if (eventDto == null) {
            log.warn("客户信息变更事件为空");
            return;
        }
        // 设置消息ID
        eventDto.setMsgId(UUID.randomUUID().toString());
        String text = JSON.toJSONString(eventDto);
        try {
            rabbitTemplate.convertAndSend(USER_INFO_UPDATE_EXCHANGE, null, JSON.parse(text));
            log.info("用户信息修改消息发送成功：{}", text);
        } catch (Exception e) {
            log.error("客户变更事件发送异常:{}",text, e);
        }
    }

    /**
     * 发送注销消息 --给小贷使用
     *
     * @param uid 客户uid
     */
    public void sendCustomerCloseActionMsg(String uid) {
        try {
            Map<String, Object> msg = new HashMap<>();
            msg.put("uid", uid);
            rabbitTemplate.convertAndSend(XD_CUSTOMER_CLONE_EXCHANGE, null, msg);
        } catch (Exception e) {
            log.error("failed to sendCustomerCloseActionMsg:" + uid, e);
        }
    }

}
