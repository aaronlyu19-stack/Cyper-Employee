package cn.caijiajia.channelcore.service.common.track.action;

import cn.caijiajia.channelcore.constants.ChannelcoreExchangeConstants;
import cn.caijiajia.channelcore.entity.mqdto.ApplyContractCompleteMsg;
import cn.caijiajia.channelcore.entity.mqdto.UploadTdActionData;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Map;

/**
 * @Classname TrackActionUpload
 * @Description 归因行为上报
 * @Date 2020/11/3 19:20
 * @Created by LZB
 */
@Slf4j
@Service
public class TrackActionUploadService {
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;
    @Resource
    private Configs configs;

    public void uploadAction(String uid, String mobile, UploadTdActionData.Type type) {
        String channel = HttpReqContextLocal.getChannel();
        //如果归因需要转换渠道，则替换渠道名称
        Map<String,String> channelTrackNameMapping=configs.getChannelTrackNameMapping();
        if(channelTrackNameMapping.get(channel)!=null){
            channel=channelTrackNameMapping.get(channel);
        }
        UploadTdActionData actionData = UploadTdActionData.builder().uid(uid).channel(channel).mobile(mobile)
                .appName(channel).actionTime(new Date()).action(type).build();
        String jsonData = JSON.toJSONString(actionData);
        try {
            log.info("发送行为数据：{}", jsonData);
            rabbitTemplate.convertAndSend(ChannelcoreExchangeConstants.EXCHANGE_TRACK_ACTION_UPLOAD, null, actionData);
        } catch (Exception e) {
            log.error("上报归因行为失败: " + jsonData, e);
        }

    }

    public void uploadApplyComplete(String uid, String lawId, String name) {
        ApplyContractCompleteMsg applyCompleteMsg = ApplyContractCompleteMsg.builder().uid(uid).lawId(lawId).eventTime(System.currentTimeMillis()).name(name).build();

        String jsonData = JSON.toJSONString(applyCompleteMsg);
        try {
            log.info("发送授信协议通知：{}", jsonData);
            rabbitTemplate.convertAndSend(ChannelcoreExchangeConstants.CONTRACT_EXCHANGE_APPLYCOMPLETE, null, applyCompleteMsg);
        } catch (Exception e) {
            log.error("发送授信协议通知失败: " + jsonData, e);
        }

    }

    //归因上报
    public void applyCompleteUpload(String uid,String lawId, CreditApplyRequest applyRequest) {
        String mobile = applyRequest.getUserBaseInfoBO().getMobile();
        uploadAction(uid, mobile, UploadTdActionData.Type.IDENTITY_AUTH_COUNTS);
        uploadAction(uid, mobile, UploadTdActionData.Type.AFR_COUNTS);
        //存在信用卡节点，发送卡信息行为
        if (applyRequest.getCreditCardInfoBO() != null) {
            uploadAction(uid, mobile, UploadTdActionData.Type.CARD_COUNTS);
        }
        uploadAction(uid, mobile, UploadTdActionData.Type.PEOPLE_INFO_COUNTS);
        uploadAction(uid, mobile, UploadTdActionData.Type.AUTO_AUDIT_COUNTS);

        //发送授信协议
        uploadApplyComplete(uid, lawId, applyRequest.getUserBaseInfoBO().getName());
    }
}
