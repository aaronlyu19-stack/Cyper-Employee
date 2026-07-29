package cn.caijiajia.hbloandeal.producer;

import cn.caijiajia.hbloandeal.bo.RepayMsgBo;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

@Service
@Slf4j
public class RepaySmsProducer {

    public static final String EXCHANGE_PACK_REPAYMENT = "loanproduct.exchange.packRepayment";

    public static final String EXCHANGE_PACK_REPAYMENT_HUGE_LOAN_ALONE = "loanproduct.exchange.packRepayHugeAlone";

    public static final String EXCHANGE_PACK_REPAYMENT_ALONE = "loanproduct.exchange.packRepaymentAlone";

    public static final String EXCHANGE_PACK_REPAYMENT_THREE = "loanproduct.exchange.packRepaymentThree";


    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;


    public void sendRepayMsg(RepayMsgBo repayMsgBo) {
        try {
            rabbitTemplate.convertAndSend(EXCHANGE_PACK_REPAYMENT, null, repayMsgBo);
        } catch (Exception e) {
            log.error("Failed to send sendPackRepayment msg into queue: " + JSON.toJSONString(repayMsgBo), e);
        }
    }

    public void sendEnjoyPayMsg(Map<String, Object> params) {
        try {
            rabbitTemplate.convertAndSend(EXCHANGE_PACK_REPAYMENT, null, params);
        } catch (Exception e) {
            log.error("Failed to send sendPackRepayment msg into queue: " + JSON.toJSONString(params), e);
        }
    }



}
