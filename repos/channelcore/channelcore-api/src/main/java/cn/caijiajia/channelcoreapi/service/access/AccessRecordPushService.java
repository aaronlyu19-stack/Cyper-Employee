package cn.caijiajia.channelcoreapi.service.access;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.channelcore.constants.EventCode;
import cn.caijiajia.channelcore.enums.AccessStepEnum;
import cn.caijiajia.channelcoreapi.constants.CommonGraySwitch;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.repository.AccessRepository;
import cn.caijiajia.channelcoreapi.repository.po.AccessRecord;
import cn.caijiajia.channelcoreapi.util.ConfigUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.DEFAULT_UID;

/**
 * <p>
 * Copyright (C) 2025/10/28 Shanghai Shuhe.Co.Ltd. All rights reserved.
 * create date: 2025/10/28 16:37
 * <p>
 *
 * @author YR
 * @version V1.0.0
 * @desc 撞库记录事件上报
 * @datetime 2025/10/28 16:37
 **/
@Slf4j
@Service
public class AccessRecordPushService {
    @Autowired
    private EventProducer eventProducer;
    @Autowired
    private AccessRepository accessRepository;
    @Autowired
    private ConfigUtil configUtil;
    /**
     * extInfo中推送标记key
     */
    private static final String PUSHED_FLAG = "if_record_pushed_flag";
    /**
     * 已推送标记value
     */
    private static final String RECORD_PUSHED_VALUE = "1";

    /**
     * 同步推送撞库记录
     *
     * @param accessBo 撞库业务对象
     *
     */
    public void pushAccessRecord(AccessBO accessBo) {
        if (accessBo == null) {
            return;
        }
        //灰度判断
        if (!isGray(accessBo.getChannel(), accessBo.getIdNoMd5())) return;
        // 只处理 ACCESS 类型的撞库记录
        if (!AccessStepEnum.ACCESS.name().equals(accessBo.getAccessScene().name())) {
            return;
        }
        try {
            String uid = accessBo.getUid();
            if (StringUtils.isEmpty(uid) || DEFAULT_UID.equals(uid)) {
                return;
            }
            AccessRecord accessRecord = accessRepository.findByChannelAndRequestSerialWithoutNull(accessBo.getChannel(), accessBo.getChannelAccessSerial());
            pushMessage(accessRecord.getChannel(), uid, buildMessage(accessRecord, uid));
            markPushed(accessRecord);
        } catch (Exception e) {
            log.warn("同步推送撞库记录异常. channel={}, md5={}", accessBo.getChannel(), accessBo.getIdNoMd5(), e);
        }
    }

    /**
     * 标记为已推送
     *
     * @param accessRecord 撞库记录
     */
    public void markPushed(AccessRecord accessRecord) {
        JSONObject extJson = JSON.parseObject(StringUtils.defaultIfBlank(accessRecord.getAccessInfo(), "{}"));
        extJson.put(PUSHED_FLAG, RECORD_PUSHED_VALUE);
        accessRecord.setAccessInfo(extJson.toJSONString());
        accessRepository.update(accessRecord);
    }

    /**
     * 判断是否需要实时推送（灰度控制）
     *
     * @param channel 渠道
     * @param md5     md5（用于按前缀灰度）
     * @return 是否需要实时推送
     */
    protected boolean isGray(String channel, String md5) {
        if (md5 == null) return false;
        return configUtil.commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, channel, md5);
    }

    /**
     * 构造消息
     *
     * @param accessRecord 撞库记录
     * @param uid          用户id
     * @return 构造的消息
     */
    protected Map<String, Object> buildMessage(AccessRecord accessRecord, String uid) {
        Map<String, Object> message = new HashMap<>();
        message.put("channel", accessRecord.getChannel());
        message.put("idNoMd5", accessRecord.getIdNoMd5());
        message.put("uid", uid);
        message.put("mobileMd5", accessRecord.getMobileMd5());
        message.put("createdAt", accessRecord.getCreatedAt()
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli());
        return message;
    }

    /**
     * 推送消息
     *
     * @param channel 渠道
     * @param uid     用户id
     * @param message 消息
     */
    protected void pushMessage(String channel, String uid, Map<String, Object> message) {
        log.info("实时推送撞库记录到bizevent. channel={}, msg={}", channel, JSON.toJSONString(message));
        eventProducer.send(EventCode.USR_API_CLK_ACC, (new Date()).getTime(), uid, message);
    }
}
