package cn.caijiajia.channelcore.difference.defaults.handle.access;

import cn.caijiajia.channelcore.constants.FlowNodeConstants;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessExtendRequest;
import cn.caijiajia.channelcore.enums.AccessStepEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.common.access.impl.AccessExecutorServiceImpl;
import cn.caijiajia.channelcore.service.common.feature.FeatureService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.defaults.IAccessHandlerService;
import cn.caijiajia.channelcore.service.defaults.IAccessLogService;
import cn.caijiajia.channelcore.utils.flowNode.FlowNodeUtils;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.redis.client.impl.DefaultStringRedisTemplate;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.Setter;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import javax.annotation.Resource;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * @author xun.wang
 * @description AccessHandlerService
 * @date 2020/7/14 3:36 下午
 */
@RestFulHandler(name = "access", describe = "【接口】准入接口")
@Setter
public class AccessHandlerService extends AbsRestFulHandlerService<AccessExtendRequest, DefaultResponseBody> {
    @Autowired
    private AccessExecutorServiceImpl accessExecutorServiceImpl;
    @Resource
    private FeatureService featureService;
    @Autowired
    private IAccessHandlerService accessHandlerService;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired(required = false)
    @Qualifier("redisClientService")
    private RedisClient redisClientService;

    @Autowired
    private FlowTraceProxyUtil proxyUtil;
    @Autowired
    private IAccessLogService accessLogService;
    @Autowired
    private FlowNodeUtils flowNodeUtils;

    private static final String API_APPEND_AUDIT_BRYC_PID = "api_appen_audit_bryc_pid";
    private static final String API_APPEN_AUDIT_WYD_STOCK = "api_appen_audit_wyd_stock";

    @Override
    public void verifyParameter(AccessExtendRequest accessExtendRequest) throws BizException {
    }

    @Override
    public DefaultResponseBody handle(@FlowNodeBizData(type = ContextBizDataType.PROXY) AccessExtendRequest accessExtendRequest) throws ServiceException {
        return proxyUtil.getBean(this.getClass()).accessStart(accessExtendRequest.getMobileMd5(), accessExtendRequest);
    }

    /**
     * <strong>参数赋值</strong>
     *
     * @param bizNo               bizNo
     * @param accessExtendRequest accessExtendRequest
     * @return DefaultResponseBody
     */
    @FlowNode(nodeId = FlowNodeConstants.ACCESS_START, contextSourceType = ContextSourceType.METHOD_PARAM)
    public DefaultResponseBody accessStart(@FlowNodeBizData(type = ContextBizDataType.NO)String bizNo, AccessExtendRequest accessExtendRequest) {
        String channel = HttpReqContextLocal.getChannel();
        FlowNodeUtils.addChannelInfoTraceContext(channel);
        //撞库开始埋点
        flowNodeUtils.accessStart(bizNo,accessExtendRequest);
        final boolean concurrentGray = configsUtil.commonInGray(CommonGraySwitch.ACCESS_CONCURRENCY, channel, accessExtendRequest.getMd5());
        if (concurrentGray) {
            return accessConcurrency(accessExtendRequest);
        } else {
            return access(accessExtendRequest);
        }
    }
    /**
     * 撞库(并发控制)
     *
     * @param accessExtendRequest accessExtendRequest
     * @return DefaultResponseBody
     */
    public DefaultResponseBody accessConcurrency(AccessExtendRequest accessExtendRequest) throws ServiceException {
        String channel = HttpReqContextLocal.getChannel();
        String key = "CC:UA:access:" + accessExtendRequest.getMd5() + channel;
        try {
            boolean tryLock = distributedLock.tryLock(key, 3000, 120000);
            if (!tryLock) {
                logger.info("{} get lock failed : ", key);
                throw new ServiceException("获取分布式锁失败");
            }
            DefaultStringRedisTemplate redisTemp = (DefaultStringRedisTemplate) redisClientService.getRedisOps();
            final boolean cacheGray = configsUtil.commonInGray(CommonGraySwitch.ACCESS_RESULT_CACHE, channel, accessExtendRequest.getMd5());
            if (cacheGray) {
                final String cacheValue = redisTemp.opsForValue().get(key);
                if (StringUtils.isNotBlank(cacheValue)) {
                    logger.info("key {} access result from cache : ", key);
                    return JSON.parseObject(cacheValue, DefaultResponseBody.class);
                }
            }
            logger.info("######撞库:" + key);
            final DefaultResponseBody responseBody = this.access(accessExtendRequest);
            if (cacheGray && responseBody != null) {
                redisTemp.opsForValue().set(key, JSON.toJSONString(responseBody), 60000, TimeUnit.MILLISECONDS);
            }
            return responseBody;
        } catch (InterruptedException e) {
            logger.error("处理发生错误:access:" + key, e);
            throw new ServiceException("access并发中断异常");
        } catch (Exception e) {
            logger.error("处理发生错误:access:" + key, e);
            throw e;
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 撞库
     *
     * @param accessExtendRequest accessExtendRequest
     * @return DefaultResponseBody
     */
    public DefaultResponseBody access(AccessExtendRequest accessExtendRequest) throws ServiceException {
        String channel = HttpReqContextLocal.getChannel();
        if (SystemChannel.contain(channel)) {
            return accessHandlerService.handle(accessExtendRequest);
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
                Optional.ofNullable(accessExtendRequest).map(AccessExtendRequest::getMd5).orElse(""));
        JSONObject extInfo = new JSONObject();
        extInfo.put(API_APPEND_AUDIT_BRYC_PID, accessExtendRequest.getExtJsonObject().get(API_APPEND_AUDIT_BRYC_PID));
        extInfo.put(API_APPEN_AUDIT_WYD_STOCK, accessExtendRequest.getExtJsonObject().get(API_APPEN_AUDIT_WYD_STOCK));
        extInfo.putAll((JSONObject) featureService.getFeature(null, channel, SceneCodeEnum.FUSE_STEP.name(), null));

        AccessInBo accessInBo = AccessInBo.builder().channel(channel).accessStep(AccessStepEnum.ACCESS)
                .idNo(accessExtendRequest.getIdNo()).idNoMd5(accessExtendRequest.getIdNoMd5()).md5(accessExtendRequest.getMd5())
                .md5Type(accessExtendRequest.getMd5Type()).mobile(accessExtendRequest.getMobile()).mobileMd5(accessExtendRequest.getMobileMd5())
                .name(accessExtendRequest.getName()).userId(accessExtendRequest.getUserId()).productId(accessExtendRequest.getProductId())
                .extInfo(extInfo).accessWay(accessExtendRequest.getAccessWay())
                .build();

        // 检查重复撞库
        if(BooleanUtils.isTrue(accessLogService.judgeRejectAccessRepeat(accessInBo.getMd5(),accessInBo.getChannel()))){
            return DefaultResponseBody.failure(ChannelBusinessErrorEnum.ACCESS_REPEATED);
        }

        boolean hasAccess = accessExecutorServiceImpl.accessRoute(accessInBo);
        DefaultResponseBody response = DefaultResponseBody.success();
        if (!hasAccess) {
            Object refusedMsg = HttpReqContextLocal.getArgs().get("refusedMsg");
            response = (refusedMsg != null) ? DefaultResponseBody.failure(ChannelBusinessErrorEnum.ACCESS_USER_EXIST.getCode(), (String) refusedMsg
            ) : DefaultResponseBody.failure(ChannelBusinessErrorEnum.ACCESS_USER_EXIST);
        }
        return response;
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object o) {
        return null;
    }
}