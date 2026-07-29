package cn.caijiajia.channelcore.service.common.access.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.AccessLogMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.SensitiveCusMobWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.AccessLog;
import cn.caijiajia.channelcore.dal.mybatis.model.SensitiveCusMob;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.AccessStepEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.access.AccessStrategyInBo;
import cn.caijiajia.channelcore.service.bo.access.AccessStrategyOutBo;
import cn.caijiajia.channelcore.service.common.access.AccessExecutorService;
import cn.caijiajia.channelcore.service.common.access.IAccessService;
import cn.caijiajia.channelcore.service.common.access.WarpIAccessService;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.logmonitor.LogMonitorService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.AccessStatusEnum;
import cn.caijiajia.channelcore.service.consts.LogMonitorKey;
import cn.caijiajia.channelcore.service.defaults.IAccessRecordPushService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

@Service
@Slf4j
public class AccessExecutorServiceImpl implements AccessExecutorService, InitializingBean {
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    static final Map<String, IAccessService> serviceMap = Maps.newConcurrentMap();
    @Autowired
    private List<IAccessService> accessServices;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired(required = false)
    @Qualifier("redisClientService")
    private RedisClient redisClientService;
    @Autowired
    private BizFlowExeService bizFlowExeService;
    @Resource
    private Configs configs;
    @Autowired
    private LogMonitorService logMonitorService;
    @Autowired
    private SensitiveCusMobWrapMapper sensitiveCusMobWrapMapper;
    @Autowired
    private IAccessRecordPushService accessRecordPushService;

    @Override
    public boolean accessRoute(AccessInBo accessInBo) {
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(accessInBo.getChannel());
        String productId = channelConfig.getChannelBaseConfig().getProductId();
        String channel = channelConfig.getChannel();
        List<String> jsonArray = channelConfig.getAccessConfig().getAccessTypeList();

        accessInBo.setProductId(productId);
        if (StringUtils.isBlank(channel)) {
            logger.warn("撞库->渠道未配置:{}。。", accessInBo.getChannel());
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR);
        }
        if (CollectionUtils.isEmpty(jsonArray)) {
            logger.warn("撞库->渠道accessTypeList未配置:{}。。", accessInBo.getChannel());
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR);
        }

        if (StringUtils.isNotBlank(accessInBo.getMobileMd5()) && configsUtil.checkSensitive()) {
            logger.info("撞库->公检法名单前筛拦截校验 channel:{}，mobileMd5:{}", accessInBo.getChannel(), accessInBo.getMobileMd5());
            SensitiveCusMob sensitiveCusMob = sensitiveCusMobWrapMapper.queryByMobMd5(accessInBo.getMobileMd5());
            if (Objects.nonNull(sensitiveCusMob)) {
                logger.warn("撞库->公检法名单前筛拦截，channel:{}，mobileMd5:{}", accessInBo.getChannel(), accessInBo.getMobileMd5());
                return false;
            }
        }

        // TODO: 2024/8/27 ACCESS_CHECK,老流程没有单独的校验方法,跟撞库耦合在一起

        ////// JOB 触发单独过滤
        if ((StringUtils.isBlank(HttpReqContextLocal.getChannel()) && ParameterThreadLocal.getRequestChannel() == null)
                || StringUtils.isNotBlank(accessInBo.getExtInfo().getString("if_gray_run"))) {
            jsonArray = new ArrayList<String>();
            jsonArray.add("AUDIT_CORE");
        }
        JSONObject jsonextinfo = new JSONObject();
        boolean isAccess = false;
        jsonextinfo.put("if_cache", 0);
        jsonextinfo.put("accessStep", accessInBo.getAccessStep().name());
        // 获取Sparkling撞库策略
        this.fetchAccessStrategy(accessInBo);
        for (Object accessType : jsonArray) {
            if (accessInBo.getAccessStep() == AccessStepEnum.CREDIT_APPLY
                    && accessType.equals("BIZFLOW")) {
                logger.info("提醒 channel:{} 渠道进件环境撞库未下线 CREDIT_APPLY", accessInBo.getChannel());
                accessType = "AUDIT_CORE"; //进件撞库 强制把 ‘CREDIT_APPLY’ 替换  ‘AUDIT_CORE’
            }

            IAccessService accessService = serviceMap.get(accessType);
            if (null == accessService) {
                logger.error("警告 accessType:{} 未定义", accessType);
                continue;
            }
            try {
                if (accessService instanceof WarpIAccessService) {
                    WarpIAccessService warpIA = (WarpIAccessService) accessService;
                    isAccess = warpIA.access(accessInBo);
                } else {
                    isAccess = accessService.access(accessInBo.getMd5(), productId, accessInBo.getUserId());
                }
                if (isAccess) break;
            } catch (TerminationException e) {
                logger.error("终止返回 撞库结果: {} ", e.getResponse());
                return (Boolean) e.getResponse();
            } catch (Exception e) {
                logger.error("AccessExecutor accessRoute exception.accessType={},md5={}", accessType, accessInBo.getMd5(), e);
            }

        }

        try {
            ////// JOB 触发单独过滤 
            if ((StringUtils.isBlank(HttpReqContextLocal.getChannel()) && ParameterThreadLocal.getRequestChannel() == null)
                    || StringUtils.isNotBlank(accessInBo.getExtInfo().getString("if_gray_run"))) {
                return isAccess;
            }
            insertAccessLog(jsonArray, accessInBo, isAccess, jsonextinfo);
        } catch (Exception e) {
            logger.error("插入撞库记录异常", e);
        }
        return isAccess;
    }

    /**
     * 调用bizflow执行sparkling策略,获取策略返回
     *
     * @param accessInBo
     */
    private void fetchAccessStrategy(AccessInBo accessInBo) {
        if (accessInBo == null) {
            return;
        }
        try {
            AccessStrategyInBo accessStrategyInBo = new AccessStrategyInBo();
            accessStrategyInBo.setChannel(accessInBo.getChannel());
            accessStrategyInBo.setAccessStage(Optional.ofNullable(accessInBo.getAccessStep()).map(AccessStepEnum::toString).orElse(null));
            accessStrategyInBo.setName(accessInBo.getName());
            accessStrategyInBo.setIdNoMD5(accessInBo.getMd5());
            accessStrategyInBo.setPhoneNoMD5(accessInBo.getMobileMd5());
            Map<String, List<String>> channelLightAccessList = configs.getChannelcoreChannelLightAccess();
            List<String> lightAccessList = channelLightAccessList.get(accessInBo.getChannel());
            accessStrategyInBo.setFundList(lightAccessList);
            AccessStrategyOutBo accessStrategyOutBo = bizFlowExeService.runAccessStrategy(accessInBo.getMd5(), UUID.randomUUID().toString(), accessStrategyInBo);
            accessInBo.setAccessStrategyOutBo(accessStrategyOutBo);
        } catch (Exception e) {
            logger.error("fetchAccessStrategy error", e);
            logMonitorService.logMonitor(LogMonitorKey.FETCH_ACCESS_STRATEGY_ERROR);
        }
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        accessServices.forEach(item -> serviceMap.put(item.accessType().name(), item));
    }

    @Resource
    private AccessLogMapper accessLogMapper;

    private AccessLog insertAccessLog(List<String> type, AccessInBo accessInBo, boolean hasAccess, JSONObject extJsonObject) {
        extJsonObject.putAll(
                JSON.parseObject(
                        StringUtils.defaultIfBlank(accessInBo.getAccessExtinfo(), "{}")));
        AccessLog al = new AccessLog();
        AccessStatusEnum statusEnum = hasAccess ? AccessStatusEnum.ACCEPTED
                : AccessStatusEnum.REJECT;
        al.setSerial(accessInBo.getUserId());
        al.setBizSerialNo(accessInBo.getBizSerialNo());
        al.setChannel(accessInBo.getChannel());
        al.setMobile(accessInBo.getMobile());
        al.setIdNo(accessInBo.getIdNo());
        al.setType(JSON.toJSONString(type));
        al.setMd5(accessInBo.getMd5());
        al.setProductId(accessInBo.getAccessStep().name());
        al.setStatus(statusEnum.name());
        al.setMessage(statusEnum.getDesc());
        al.setExtInfo(extJsonObject.toJSONString());
        al.setCreatedAt(new Date());
        al.setUpdatedAt(al.getCreatedAt());
        al.setAccessWay(accessInBo.getAccessWay());
        accessLogMapper.insertSelective(al);
        //实时推送
        accessRecordPushService.pushAccessRecord(al);
        return al;
    }

}	
	
