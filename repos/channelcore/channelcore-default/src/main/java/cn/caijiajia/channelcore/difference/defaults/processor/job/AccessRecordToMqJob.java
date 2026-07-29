package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.channelcore.constants.ChannelcoreExchangeConstants;
import cn.caijiajia.channelcore.constants.EventCode;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.AccessLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.AccessLog;
import cn.caijiajia.channelcore.enums.AccessStepEnum;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.defaults.IAccessRecordPushService;
import cn.caijiajia.channelcore.utilities.json.JsonPathBuildUtils;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.redis.client.impl.DefaultStringRedisTemplate;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.DEFAULT_UID;

/**
 * 准入撞库结果发送Mq
 */
@JobInfo
@Slf4j
public class AccessRecordToMqJob extends JobExecutor {
    protected Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;
    @Resource
    private AccessLogWrapMapper accessLogWrapMapper;
    @Autowired(required = false)
    @Qualifier("redisClientService")
    private RedisClient redisClientService;
    @Autowired
    private EventProducer eventProducer;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private IAccessRecordPushService accessRecordPushService;

    private static final String ACCESS_RECORD_TO_MQ_REDIS_KEY = "channelcore:accessRecordToMq:beginId";


    @Override
    public JobResult execute(String externalData) {
        log.info("AccessRecordToMqJob executing...externalData:{}", externalData);
        DefaultStringRedisTemplate redisTemp = (DefaultStringRedisTemplate) redisClientService.getRedisOps();
        String accessType = AccessStepEnum.ACCESS.name();
        Date beginTime = null;
        Date endTime = null;
        Long beginId = null;
        Long endId = null;
        if (StringUtils.isNotEmpty(externalData)) {
            JSONObject params = JSONObject.parseObject(externalData);
            beginTime = params.getDate("beginTime");
            endTime = params.getDate("endTime");
            beginId = params.getLong("beginId");
            endId = params.getLong("endId");
        } else {
            if (StringUtils.isNotEmpty(redisTemp.opsForValue().get(ACCESS_RECORD_TO_MQ_REDIS_KEY))) {
                beginId = Long.valueOf(redisTemp.opsForValue().get(ACCESS_RECORD_TO_MQ_REDIS_KEY));
            } else {
                beginTime = DateUtil.getNewDate();
            }
        }

        List<AccessLog> accessLogs = accessLogWrapMapper.findAllByChannelOrCreatedTimeOrId(accessType, beginTime, endTime, beginId, endId);
        log.info("AccessRecordToMqJob accessLogs,accessType:{},beginTime:{},endTime:{},beginId:{},endId:{},size:{}", accessType, beginTime, endTime,
                beginId, endId, CollectionUtils.size(accessLogs));
        if (CollectionUtils.isNotEmpty(accessLogs)) {
            redisTemp.opsForValue().set(ACCESS_RECORD_TO_MQ_REDIS_KEY, accessLogs.get(accessLogs.size() - 1).getId().toString());
            for (AccessLog accessLog : accessLogs) {
                try {
                    if (accessRecordPushService.isPushed(accessLog)) {
                        log.info("跳过已推送的记录. accessLogId={}, channel={}, md5前缀={}",
                                accessLog.getId(), accessLog.getChannel(),
                                StringUtils.substring(accessLog.getMd5(), 0, 2));
                        continue;
                    }
                    String uid = null;
                    String mobileMd5 = null;
                    if (StringUtils.isNotEmpty(accessLog.getExtInfo())) {
                        uid = JsonPathBuildUtils.read(accessLog.getExtInfo(), "uid", "");
                        mobileMd5 = JsonPathBuildUtils.read(accessLog.getExtInfo(), "mobileMd5", "");
                    }
                    if (StringUtils.isEmpty(uid) || DEFAULT_UID.equals(uid)) {
                        continue;
                    }
                    Map<String, Object> map = new HashMap();
                    map.put("channel", accessLog.getChannel());
                    map.put("idNoMd5", accessLog.getMd5());
                    map.put("uid", uid);
                    map.put("mobileMd5", mobileMd5);
                    map.put("createdAt", accessLog.getCreatedAt().getTime());
                    log.info("AccessRecordToMqJob convertAndSend mq.....msg:{}", map);

                    if (configsUtil.sendEvent(accessLog.getChannel())) {
                        log.info("{} send by bizevent ：{}", ChannelcoreExchangeConstants.ACCESS_RECORD_EXCHANGE, JSON.toJSONString(map));
                        eventProducer.send(EventCode.USR_API_CLK_ACC, (new Date()).getTime(), uid, map);
                    } else {
                        log.info("{} send by mq ：{}", ChannelcoreExchangeConstants.ACCESS_RECORD_EXCHANGE, JSON.toJSONString(map));
                        rabbitTemplate.convertAndSend(ChannelcoreExchangeConstants.ACCESS_RECORD_EXCHANGE, null, map);
                    }
                    accessRecordPushService.markPushed(accessLog);
                } catch (Exception e) {
                    log.error("API准入撞库记录转发MQ异常.accessLog:{}", JSONObject.toJSON(accessLog), e);
                }
            }
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE
                , JobCodeMessages.SUCCESS_MESSAGE);
    }
}
