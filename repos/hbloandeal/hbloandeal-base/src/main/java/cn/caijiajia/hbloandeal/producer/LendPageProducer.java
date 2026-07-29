package cn.caijiajia.hbloandeal.producer;

import cn.caijiajia.hbloandeal.bo.EnterLendPageBo;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author gyk
 * @desc 成功进到借款页面后发的消息
 */
@Service
@Slf4j
public class LendPageProducer {
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    public static final String EXCHANGE_ENTER_LEND_PAGE = "hbloandeal.exchange.enterLendPage";

    public void sendEnterLendPage(EnterLendPageBo enterLendPageBo) {
        try {
            rabbitTemplate.convertAndSend(EXCHANGE_ENTER_LEND_PAGE, null, enterLendPageBo);
        } catch (Exception e) {
            log.error("Failed to send msg for sendEnterLendPage,message content is:{}: " + JSON.toJSONString(enterLendPageBo), e);
        }
    }
}
