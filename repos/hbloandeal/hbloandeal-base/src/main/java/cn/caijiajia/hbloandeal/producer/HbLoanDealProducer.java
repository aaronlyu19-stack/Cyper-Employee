package cn.caijiajia.hbloandeal.producer;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.constants.MsgTopic;
import cn.caijiajia.hbloandeal.common.msg.*;
import cn.caijiajia.hbloandeal.configuration.EventSdkSwitchConfigs;
import cn.caijiajia.hbloandeal.constants.HbloandealEventSdkEnum;
import cn.caijiajia.hbloandeal.repay.msg.RepayV2ResultMsg;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Map;

/**
 * @author shehong
 * @date 2019/7/23
 */
@Slf4j
@Service
public class HbLoanDealProducer {

    @Autowired
    private EventProducer eventProducer;

    @Autowired
    private EventSdkSwitchConfigs eventSdkSwitchConfigs;

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    public static final String EXCHANGE_PRE_PACK_REPAYMENT = "loanproduct.exchange.prePackRepayment";

    public static final String EXCHANGE_HBLOANDEAL_REPAY_MSG_WITH_SCENE = "hbloandeal.exchange.repayMsgWithScene";

    public static final String EXCHANGE_NOTICE_REPAY_RESULT = "hbloandeal.exchange.noticeRepayResult";

    public static final String EXCHANGE_HBLOANDEAL_PAY_NOTIFY = "hbloandeal.exchange.payNotify";

    //计算年化率失败
    public static final String EXCHANGE_CALCULATE_ANNUAL_RATE_FAILED = "hbloandeal.exchange.calcuAnnualRateFail";

    //年化率超过最大年化
    public static final String EXCHANGE_MORETHAN_MAX_ANNUAL_RATE = "hbloandeal.exchange.moreThanMaxAnnualRate";

    public void sendPreSplitRepayInfo(PreSplitMsg preSplitMsg) {
        try {
            rabbitTemplate.convertAndSend(EXCHANGE_PRE_PACK_REPAYMENT, null, preSplitMsg);
        } catch (Exception e) {
            log.error("Failed to send pre split msg into queue: " + JSON.toJSONString(preSplitMsg), e);
        }
    }

    public void sendMoreThanMaxAnnualRateMsg(BeyondMaxFeeRateMsg beyondMaxFeeRateMsg) {
        try {
            rabbitTemplate.convertAndSend(EXCHANGE_MORETHAN_MAX_ANNUAL_RATE, null, beyondMaxFeeRateMsg);
        } catch (Exception e) {
            log.error("Failed to send more than max annual rate msg into queue: " + beyondMaxFeeRateMsg, e);
        }
    }

    public void sendCalcuAnnualRateFailMsg(CalcuAnnualRateFailMsg calcuAnnualRateFailMsg) {
        try {
            rabbitTemplate.convertAndSend(EXCHANGE_CALCULATE_ANNUAL_RATE_FAILED, null, calcuAnnualRateFailMsg);
        } catch (Exception e) {
            log.error("Failed to send calculate annual rate fail msg into queue: " + calcuAnnualRateFailMsg, e);
        }
    }

    public void sendRepayResultInfo(RepayResultMsg repayResultMsg) {
        try {
            rabbitTemplate.convertAndSend(EXCHANGE_NOTICE_REPAY_RESULT, null, repayResultMsg);
        } catch (Exception e) {
            log.error("Failed to send repay result msg into queue: " + JSON.toJSONString(repayResultMsg), e);
        }
    }

    public void sendRepayV2ResultMsg(RepayV2ResultMsg repayV2ResultMsg) {
        try {
            rabbitTemplate.convertAndSend(MsgTopic.EXCHANGE_REPAY_V2_RESULT_MSG, null, repayV2ResultMsg);
        } catch (Exception e) {
            log.error("Failed to send repay result msg into queue: " + JSON.toJSONString(repayV2ResultMsg), e);
        }
    }

    public void sendSettleCertificate(Map<String, Object> messageMap) {
        try {
            rabbitTemplate.convertAndSend(MsgTopic.EXCHANGE_SETTLE_CERTIFICATE, "", messageMap);
        } catch (Exception e) {
            log.error("Failed to send settle certificate msg into queue: " + JSON.toJSONString(messageMap), e);
        }
    }

    public void sendRepayMsgWithScene(RepayResultWithSceneMsg messageMap) {
        try {
            ParameterThreadLocal.setUid(messageMap.getUid());
            if (1 == eventSdkSwitchConfigs.getRepayMsgEventSwitch()) {
                log.info("hbloandeal.exchange.repayMsgWithScene send event is {}", JSON.toJSONString(messageMap));
                eventProducer.send(HbloandealEventSdkEnum.usr_rpy_act_rpy.name(), (new Date()).getTime(), messageMap.getUid(), messageMap);
            } else {
                log.info("hbloandeal.exchange.repayMsgWithScene send mq is {}", JSON.toJSONString(messageMap));
                rabbitTemplate.convertAndSend(EXCHANGE_HBLOANDEAL_REPAY_MSG_WITH_SCENE, null, messageMap);
            }
         } catch (Exception e) {
            log.error("Failed to send exchange.repay msg withScene into queue : " + JSON.toJSONString(messageMap), e);
        }
    }

    public void sendSettleCertificateToCustomerService(Map<String, Object> messageMap) {
        try {
            rabbitTemplate.convertAndSend(MsgTopic.EXCHANGE_SETTLE_CERTIFICATE_CUSTOMER_SERVICE, "", messageMap);
        } catch (Exception e) {
            log.error("Failed to send settle certificate  to customer service msg into queue: " + JSON.toJSONString(messageMap), e);
        }
    }

    public void sendSettleCertificateSensor(Map<String, Object> messageMap) {
        try {
            rabbitTemplate.convertAndSend(MsgTopic.EXCHANGE_SETTLE_CERTIFICATE_SENSOR, "", messageMap);
        } catch (Exception e) {
            log.error("Failed to send settle certificate sensor msg into queue: " + JSON.toJSONString(messageMap), e);
        }
    }

    public void sendRepayCancelOrder(Map<String, Object> messageMap) {
        try {
            rabbitTemplate.convertAndSend(EXCHANGE_HBLOANDEAL_PAY_NOTIFY, "", messageMap);
        } catch (Exception e) {
            log.error("Failed to send cancel order msg into queue: " + JSON.toJSONString(messageMap), e);
        }
    }


}
