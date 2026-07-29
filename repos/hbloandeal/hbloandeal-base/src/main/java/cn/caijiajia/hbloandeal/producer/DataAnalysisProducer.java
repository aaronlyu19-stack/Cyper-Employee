package cn.caijiajia.hbloandeal.producer;

import cn.caijiajia.hbloandeal.common.msg.LendExceptionMsg;
import cn.caijiajia.loanproduct.common.constant.MsgTopic;
import cn.caijiajia.loanproduct.common.msg.IntervalMsg;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

/**
 * Created by wangyang on 2018/7/6.
 */
@Component
@Slf4j
public class DataAnalysisProducer {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    public static final String EXCHANGE_SUCCESS_RATE_RESULT = "hbloandeal.exchange.successRateResult";


    public void sendIntervalMsg(String uid,String cjjId,String targetMethod,Long interval){
        IntervalMsg intervalMsg = null;
        try {
            intervalMsg = IntervalMsg.builder()
                    .uid(uid)
                    .cjjid(cjjId)
                    .targetMethod(targetMethod)
                    .responseInterval(interval)
                    .build();
            rabbitTemplate.convertAndSend(MsgTopic.EXCHANGE_LOANPRODUCT_INTERVAL, null, intervalMsg);
        } catch (Exception e) {
            log.error("sendIntervalMsg消息发送失败, 消息内容: " + JSON.toJSONString(intervalMsg),e);
        }
    }

    /**
     * 神策 ：借款异常消息推送
     */
    public void sendLendExceptionMsg(LendExceptionMsg lendExceptionMsg) {
        try {
            rabbitTemplate.convertAndSend(MsgTopic.EXCHANGE_LOANPRODUCT_LEND_EXCEPTION, null, lendExceptionMsg);
            MetricsLogger.logJson("lendExceptionMsg", JSON.toJSONString(lendExceptionMsg));
        } catch (Exception e) {
            log.error("sendLendExceptionMsg消息发送失败, 消息内容: " + JSON.toJSONString(lendExceptionMsg), e);
        }
    }

    /**
     * 10分钟内还款成功率消息告警
     * @param successRate
     * @param uid
     * @param paySuccessNum
     * @param successRate
     */
    public void sendRepaymentRuccessRateMsg(double successRate, String uid, int paySuccessNum, double processingNum){
        Map<String, Object> params = Maps.newHashMap();
        params.put("successRate", successRate);
        params.put("uid",uid);
        params.put("paySuccessNum",paySuccessNum);
        params.put("processingNum",processingNum);
        try {
            rabbitTemplate.convertAndSend(EXCHANGE_SUCCESS_RATE_RESULT,null,params);
        }catch (Exception e){
            log.error("sendRepaymentRuccessRateMsg消息发送失败, 消息内容: " + JSON.toJSONString(params), e);
        }
    }
}
