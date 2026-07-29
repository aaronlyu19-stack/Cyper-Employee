package cn.caijiajia.hbloandeal.producer;

import cn.caijiajia.hbloandeal.lend.v3.VipInfo;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class VipProducer {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    private static String OPEN_VIP = "hbloandeal.exchange.vipTyingOpen";

    public void sendPayVipMsg(VipInfo vipInfo) {
        try {
            rabbitTemplate.convertAndSend(OPEN_VIP, null, vipInfo);
        } catch (Exception e) {
            log.error("开通会员消息发送失败, 消息内容:{}", JSON.toJSONString(vipInfo), e);
        }

    }
}
