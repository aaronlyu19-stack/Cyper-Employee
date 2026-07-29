package cn.caijiajia.channelcore.service.defaults.impl;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.channelcore.constants.EventCode;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.AccessLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.AccessLog;
import cn.caijiajia.channelcore.enums.AccessStepEnum;
import cn.caijiajia.channelcore.service.common.logmonitor.LogMonitorService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.LogMonitorKey;
import cn.caijiajia.channelcore.service.defaults.IAccessRecordPushService;
import cn.caijiajia.channelcore.utilities.json.JsonPathBuildUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.DEFAULT_UID;

/**
 * <pre>
 * 撞库记录推送服务
 * </pre>
 *
 * @author YR
 * @date 2025/10/23 18:01
 */
@Slf4j
@Service
public class AccessRecordPushServiceImpl implements IAccessRecordPushService {
    @Autowired
    private EventProducer eventProducer;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private AccessLogWrapMapper accessLogWrapMapper;
    @Autowired
    private LogMonitorService logMonitorService;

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
     * @param accessLog 撞库记录
     */
    @Override
    public void pushAccessRecord(AccessLog accessLog) {
        if (accessLog == null) {
            log.warn("pushAccessRecord: accessLog为空");
            return;
        }
        //灰度判断
        if (!isGray(accessLog.getChannel(), accessLog.getMd5())) return;
        // 只处理 ACCESS 类型的撞库记录
        if (!AccessStepEnum.ACCESS.name().equals(accessLog.getProductId())) {
            return;
        }
        try {
            String uid = null;
            String mobileMd5 = null;
            if (StringUtils.isNotEmpty(accessLog.getExtInfo())) {
                uid = JsonPathBuildUtils.read(accessLog.getExtInfo(), "uid", "");
                mobileMd5 = JsonPathBuildUtils.read(accessLog.getExtInfo(), "mobileMd5", "");
            }
            if (StringUtils.isEmpty(uid) || DEFAULT_UID.equals(uid)) {
                return;
            }
            pushMessage(accessLog.getChannel(), uid, buildMessage(accessLog, uid, mobileMd5));
            markPushed(accessLog);
        } catch (Exception e) {
            log.warn("同步推送撞库记录异常. accessLogId={}, channel={}, md5={}",
                    accessLog.getId(), accessLog.getChannel(), accessLog.getMd5(), e);
            logMonitorService.logMonitor(LogMonitorKey.ACCESS_RECORD_SEND_EVENT_ERROR);
        }
    }

    /**
     * 标记为已推送
     *
     * @param accessLog 撞库记录
     */
    @Override
    public void markPushed(AccessLog accessLog) {
        JSONObject extJson = JSON.parseObject(StringUtils.defaultIfBlank(accessLog.getExtInfo(), "{}"));
        extJson.put(PUSHED_FLAG, RECORD_PUSHED_VALUE);
        accessLog.setExtInfo(extJson.toJSONString());
        accessLogWrapMapper.updateByPrimaryKeySelective(accessLog);
    }

    /**
     * 判断记录是否已推送
     *
     * @param accessLog 待判断的记录
     * @return true=已推送，false=未推送
     */
    @Override
    public boolean isPushed(AccessLog accessLog) {
        String extInfo = accessLog.getExtInfo();
        if (StringUtils.isEmpty(extInfo)) {
            return false;
        }
        try {
            String flag = JsonPathBuildUtils.read(extInfo, PUSHED_FLAG, "0");
            return RECORD_PUSHED_VALUE.equals(flag);
        } catch (Exception e) {
            return false;
        }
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
        return configsUtil.commonInGray(CommonGraySwitch.ACCESS_RECORD_SYNC_EVENT, channel, md5);
    }

    /**
     * 构造消息
     *
     * @param accessLog 撞库记录
     * @param uid       用户id
     * @param mobileMd5 手机号md5
     * @return 构造的消息
     */
    protected Map<String, Object> buildMessage(AccessLog accessLog, String uid, String mobileMd5) {
        Map<String, Object> message = new HashMap<>();
        message.put("channel", accessLog.getChannel());
        message.put("idNoMd5", accessLog.getMd5());
        message.put("uid", uid);
        message.put("mobileMd5", mobileMd5);
        message.put("createdAt", accessLog.getCreatedAt().getTime());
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

