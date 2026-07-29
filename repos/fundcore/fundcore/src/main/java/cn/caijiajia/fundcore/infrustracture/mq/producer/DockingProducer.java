package cn.caijiajia.fundcore.infrustracture.mq.producer;

import cn.caijiajia.bankgateway.common.bo.StageOrderTrialInfoBo;
import cn.caijiajia.fundcore.bo.common.SensorsDataMsgBo;
import cn.caijiajia.fundcore.constant.MsgTopic;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Map;

/**
 * @author xubiao
 * @Date 2019.01.22
 */
@Component
@Slf4j
public class DockingProducer {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    /**
     * 发送借款失败的消息
     *
     * @param lendDate
     * @param failReason
     * @param bank
     * @param amount
     * @param uid
     * @param stageOrderNo
     * @param assetId
     */
    public void sendLendFailReason(Date lendDate, String failReason, String bank, Integer amount,
                                   String uid, String stageOrderNo, String assetId, String applyNo) {
        Map<String, Object> msg = Maps.newHashMap();
        msg.put("lendDate", lendDate);
        msg.put("failReason", failReason);
        msg.put("bank", bank);
        msg.put("uid", uid);
        msg.put("amount", amount);
        msg.put("stageOrderNo", stageOrderNo);
        msg.put("assetId", assetId);
        msg.put("lendApplyNo", applyNo);
        try {
            rabbitTemplate.convertAndSend(MsgTopic.EXCHANGE_LEND_FAIL_REASON, null, msg);
        } catch (Exception e) {
            log.warn("Failed to send lend fail reason msg into queue: " + JSON.toJSONString(msg), e);
        }
    }

    /**
     * 发送借款试算的消息
     *
     * @param stageOrderTrialInfo
     */
    public void sendLendTrialSuccessInfo(StageOrderTrialInfoBo stageOrderTrialInfo) {
        try {
            if (null != stageOrderTrialInfo) {
                rabbitTemplate.convertAndSend(MsgTopic.LEND_EXCHAGE_TRIALINFO, null, stageOrderTrialInfo);
            }
        } catch (Exception e) {
            log.warn("Failed to push exceed repay remind msg into queue,uid: " + stageOrderTrialInfo.getUid(), e);
        }
    }

    /**
     * 二次回签
     *
     * @param map
     */
    public void sendDotsa(Map<String, Object> map) {

        try {
            rabbitTemplate.convertAndSend(MsgTopic.EXCHANGE_DOTSA, null, map);
        } catch (Exception e) {
            log.warn("Failed to send lend fail reason msg into queue: " + JSON.toJSONString(map), e);
        }
    }

    /**
     * 发送借款成功消息
     * @param map
     */
    public void sendLendSuccess(Map<String, Object> map,long delayMillis) {
        try {
            log.info("lendSuccess delay 2 s send msg: {}", JSON.toJSONString(map));
            rabbitTemplate.convertAndSend(MsgTopic.EXCHANGE_LEND_SUCCESS, null, map, delayMillis);
        } catch (Exception e) {
            log.warn("Failed to send lendSuccess into queue:  " + JSON.toJSONString(map), e);
        }
    }

    /**
     * 发送结清证明消息
     * @param map
     */
    public void sendSettleCertSuccessMsg(Map<String, String> map){
        try {
            rabbitTemplate.convertAndSend(MsgTopic.SETTLE_CERT, null, map);
        } catch (Exception e) {
            log.warn("Failed to send settleCertMsg into queue:  " + JSON.toJSONString(map), e);
        }
    }

    /**
     * 发送给神策消息
     * @param sensorsDataMsgBo
     */
    public void sendSensorsDataMsg(SensorsDataMsgBo sensorsDataMsgBo){
        try {
            rabbitTemplate.convertAndSend(MsgTopic.SENSORSDATA_FUNDCORE, null, sensorsDataMsgBo);
        } catch (Exception e) {
            log.warn("Failed to send settleCertMsg into queue:  " + JSON.toJSONString(sensorsDataMsgBo), e);
        }
    }
}
