package cn.caijiajia.hbloandeal.producer;

import cn.caijiajia.hbloandeal.bo.vcode.ThirdPayShenCe;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeShenCe;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
@Slf4j
public class CardProducer {
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    public static final String EXCHANGE_VCODE_SHENCE_INFO = "hbloandeal.exchange.vCodeShenCeInfo";

    public void sendLendStepMsg(VCodeShenCe vCodeShenCe) {
        try {
            rabbitTemplate.convertAndSend(EXCHANGE_VCODE_SHENCE_INFO, null, vCodeShenCe);
        } catch (Exception e) {
            log.error("Failed to send msg for VCodeShenCeInfo,message content is:{}: " + JSON.toJSONString(vCodeShenCe), e);
        }
    }

    /**
     * 支付宝相关参数
     *
     * @param thirdPayShenCe
     */
    public void sendThirdPayStepMsg(ThirdPayShenCe thirdPayShenCe) {
        try {
            rabbitTemplate.convertAndSend(EXCHANGE_VCODE_SHENCE_INFO, null, thirdPayShenCe);
        } catch (Exception e) {
            log.error("Failed to send msg for VCodeShenCeInfo,message content is:{}: " + JSON.toJSONString(thirdPayShenCe), e);
        }
    }
}
