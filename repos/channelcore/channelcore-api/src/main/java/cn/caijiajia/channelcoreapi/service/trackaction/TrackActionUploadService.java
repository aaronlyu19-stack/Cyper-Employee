package cn.caijiajia.channelcoreapi.service.trackaction;

import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.constants.trackaction.UploadTdActionType;
import cn.caijiajia.channelcoreapi.domain.trackaction.ApplyContractCompleteMsg;
import cn.caijiajia.channelcoreapi.domain.trackaction.UploadTdActionData;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Map;

/**
 * 渠道归因上报
 *
 * @author wangtaotao
 */
@Slf4j
@Service("apiTrackActionUploadService")
public class TrackActionUploadService {

    private static final String EXCHANGE_TRACK_ACTION_UPLOAD = "productbase.exchange.channelTrackActionUpload";
    private static final String CONTRACT_EXCHANGE_APPLYCOMPLETE = "contract.exchange.applyComplete";

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;
    @Resource
    private ChannelApiConfigs channelApiConfigs;

    /**
     * 渠道归因上报
     *
     * @param channel 渠道
     * @param uid     用户id
     * @param mobile  手机号
     * @param type    类型
     */
    public void uploadAction(String channel, String uid, String mobile, UploadTdActionType type) {
        //如果归因需要转换渠道，则替换渠道名称
        Map<String, String> channelTrackNameMapping = channelApiConfigs.getChannelTrackNameMapping();
        if (channelTrackNameMapping.get(channel) != null) {
            channel = channelTrackNameMapping.get(channel);
        }
        UploadTdActionData actionData = UploadTdActionData.builder()
                .uid(uid)
                .channel(channel)
                .mobile(mobile)
                .appName(channel)
                .actionTime(new Date())
                .action(type)
                .build();
        String jsonData = JSON.toJSONString(actionData);
        try {
            log.info("发送行为数据：{}", jsonData);
            rabbitTemplate.convertAndSend(EXCHANGE_TRACK_ACTION_UPLOAD, null, actionData);
        } catch (Exception e) {
            log.error("上报归因行为失败: " + jsonData, e);
        }

    }

    /**
     * 授信协议通知
     *
     * @param uid   用户id
     * @param lawId 进件流水号
     * @param name  姓名
     */
    public void uploadApplyComplete(String uid, String lawId, String name) {
        ApplyContractCompleteMsg applyCompleteMsg = ApplyContractCompleteMsg.builder()
                .uid(uid)
                .lawId(lawId)
                .eventTime(System.currentTimeMillis())
                .name(name)
                .msgSource("channelcore")
                .build();
        String jsonData = JSON.toJSONString(applyCompleteMsg);
        try {
            log.info("发送授信协议通知：{}", jsonData);
            rabbitTemplate.convertAndSend(CONTRACT_EXCHANGE_APPLYCOMPLETE, null, applyCompleteMsg);
        } catch (Exception e) {
            log.error("发送授信协议通知失败: " + jsonData, e);
        }

    }
}
