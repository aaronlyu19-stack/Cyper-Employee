package cn.caijiajia.fundcore.service.sensorsdata;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.bankgateway.common.req.StageOrderTrialReq;
import cn.caijiajia.fundcore.bo.common.*;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.EventTrackingProducer;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import com.alibaba.fastjson.JSON;
import com.ctrip.framework.apollo.core.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

import static cn.caijiajia.fundcore.enums.TransCodeEnum.CONFIRM_BIND_CARD;


/**
 * 用于发送神策消息
 * Created by huangshimin on 2022-04-01.
 */
@Service
@Slf4j
public class SensorsDataService {

    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private Configs configs;
    @Autowired
    private EventTrackingProducer eventTrackingProducer;


    /**
     * 借款试算失败发送神策消息
     *
     * @param trialReq StageOrderTrialReq
     * @param retMsg LendTrialResult
     * @param standardCodeBo StandardErrorCodeBo
     */
    public void sendLoanTrialFailedMsg(StageOrderTrialReq trialReq, String retMsg, StandardErrorCodeBo standardCodeBo) {
        SensorsDataMsgBo sensorsDataMsgBo = SensorsDataMsgBo.builder()
                .bankName(trialReq.getBank())
                .uid(trialReq.getUid())
                .assetAttribute(getAssetAttribute(trialReq.getBank()))
                .applyTime(new Date())
                .transCodeEnum(TransCodeEnum.LEND_TRIAL.name())
                .stage(trialReq.getStage())
                .lendAmount(trialReq.getAmount())
                .message(StringUtils.isBlank(retMsg) ? "资方未返回借款试算失败原因" : retMsg)
                .assetId(trialReq.getAssetId())
                //标准错误码-api码值,商务码值,码值含义
                .apiStandardErrorCode(standardCodeBo.getApiStandardErrorCode())
                .businessStandardErrorCode(standardCodeBo.getBusinessStandardCode())
                .businessStandardMsg(standardCodeBo.getBusinessStandardMsg())
                .build();
        sendEventTrackingMsg(TransCodeEnum.LEND_TRIAL, sensorsDataMsgBo);
    }

    /**
     * 绑卡申请失败发送神策消息
     *
     * @param tryBindCardReq    尝试 Bind Card Req
     * @param tryBindCardResult 尝试绑定卡结果
     */
    public void sendTryBindCardFailedMsg(TryBindCardReq tryBindCardReq, TryBindCardResult tryBindCardResult) {
        SensorsDataMsgBo sensorsDataMsgBo = SensorsDataMsgBo.builder()
                .bankName(tryBindCardReq.getBank())
                .uid(tryBindCardReq.getUid())
                .assetAttribute(getAssetAttribute(tryBindCardReq.getBank()))
                .applyTime(new Date())
                .cardName(tryBindCardReq.getOpenBank())
                .transCodeEnum(TransCodeEnum.TRY_BIND_CARD.name())
                .message(tryBindCardResult == null ? "资方未返回绑卡申请失败原因" : tryBindCardResult.getRetMsg())
                .build();
        sendEventTrackingMsg(TransCodeEnum.TRY_BIND_CARD, sensorsDataMsgBo);

    }

    /**
     * 确认绑卡失败发送神策消息
     *
     * @param confirmBindCardReq 确认绑定卡请求
     * @param result             结果
     */
    public void sendConfirmBindCardFailedMsg(ConfirmBindCardReq confirmBindCardReq, ConfirmBindCardResult result) {
        SensorsDataMsgBo sensorsDataMsgBo = SensorsDataMsgBo.builder()
                .bankName(confirmBindCardReq.getBank())
                .uid(confirmBindCardReq.getUid())
                .assetAttribute(getAssetAttribute(confirmBindCardReq.getBank()))
                .applyTime(new Date())
                .cardName(confirmBindCardReq.getOpenBank())
                .transCodeEnum(CONFIRM_BIND_CARD.name())
                .message(result == null ? "资方未返回确认绑卡失败原因" : result.getRetMsg())
                .build();
        sendEventTrackingMsg(CONFIRM_BIND_CARD, sensorsDataMsgBo);
    }

    /**
     * 发送事件埋点消息
     *
     * @param transCodeEnum    枚举
     * @param sensorsDataMsgBo 数据bo
     */
    public void sendEventTrackingMsg(TransCodeEnum transCodeEnum, SensorsDataMsgBo sensorsDataMsgBo) {

        try {
            switch (transCodeEnum) {
                case CONFIRM_BIND_CARD:
                    //绑卡验证失败
                    eventTrackingProducer.sendConfirmBindCardFailedMsg(sensorsDataMsgBo);
                    break;
                case TRY_BIND_CARD:
                    //绑卡申请失败
                    eventTrackingProducer.sendTryBindCardFailedMsg(sensorsDataMsgBo);
                    break;
                case LEND_TRIAL:
                    //借款试算失败
                    eventTrackingProducer.sendLoanTrialFailedMsg(sensorsDataMsgBo);
                    break;
                default:
                    break;
            }
        } catch (Exception e) {
            log.warn("sendEventTrackingMsg {}发送事件埋点消息异常，数据内容：{}", transCodeEnum.getBizName(), JSON.toJSONString(sensorsDataMsgBo), e);
        }
    }

    /**
     * 转换资产属性
     *
     * @param bank 资方
     * @return 字符串
     */
    private String getAssetAttribute(String bank) {
        return configs.getSupportLoanTrial().contains(bank) ? "轻资产" : "重资产";
    }
}
