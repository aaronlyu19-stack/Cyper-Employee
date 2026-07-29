package cn.caijiajia.channelcore.service.common.access.impl;

import brave.Tracing;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.config.AccessConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.AccessStepEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Md5TypeEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.auditcore.AuditApiReq;
import cn.caijiajia.channelcore.integration.http.feign.auditcore.AuditApiReq.InputScene;
import cn.caijiajia.channelcore.integration.http.feign.etunnel.EtunnelFeignClient;
import cn.caijiajia.channelcore.integration.http.feign.riskbizcore.RiskbizcoreFeignClient;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo.PersistentAccessExtInfoJSON;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo.PersistentAccessExtInfoJSON.PersistentAccessExtInfoJSONBuilder;
import cn.caijiajia.channelcore.service.bo.access.AccessStrategyOutBo;
import cn.caijiajia.channelcore.service.common.access.WarpIAccessService;
import cn.caijiajia.channelcore.service.common.gray.CustomerCenterGrayService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.config.DefaultStrategyRefusedPropertiesConfig;
import cn.caijiajia.channelcore.service.consts.AccessType;
import cn.caijiajia.channelcore.service.consts.AccessTypeStrategy;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.personas.common.enums.HashTypeEnum;
import cn.caijiajia.personas.common.req.CustomerInfoListReq;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.common.resp.UserHashResp;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.redis.client.impl.DefaultStringRedisTemplate;
import cn.hutool.core.convert.Convert;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.xiaoleilu.hutool.date.DateUtil;
import com.xiaoleilu.hutool.util.StrUtil;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static cn.caijiajia.channelcore.service.consts.CommonConsts.IF_ENT_FLG;

/**
 * 仅重资产撞库
 * 对接：风险策略 http://wiki.caijj.net/pages/viewpage.action?pageId=164569528
 *
 * @author wangtaotao
 */
@Service
public class HeavyAccessServiceImpl implements WarpIAccessService, InitializingBean, DisposableBean {

    /**
     * 渠道近一分钟准入撞库次数
     */
    private static final String REDISKEY_CONSTANT_ACESS_CHANNEL_COUNTER_1M = "channelcore:access:{channel}:{MD5}:counter";
    /**
     * MD5近一分钟准入撞库渠道来源
     */
    private static final String REDISKEY_CONSTANT_ACCESS_MD5_COUNTER_SOURCE_1M = "channelcore:access:{MD5}:counter:source";
    /**
     * 渠道MD5最近一次24小时准入撞库结果
     */
    private static final String REDISKEY_CONSTANT_ACCESS_CHANNEL_MD5_RESULT_24H = "channelcore:access:{channel}:{MD5}:result";
    /**
     * 渠道MD5最近一次30天撞库结果
     */
    private static final String REDISKEY_CONSTANT_CHANNEL_MD5_30DAY_LOG = "channelcore:{channel}:{MD5}:{accessStep}:30daylog";
    /**
     * 进件撞库环节_渠道从当日凌晨0点至当前时点推送的总量
     */
    private static final String REDISKEY_CONSTANT_CHANNEL_MD5_1DAY_CNT = "channelcore:{channel}:{accessStep}:1day_cnt";
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    @Value("${channelcore.access.pool.task.executor.corePoolSize:20}")
    private Integer corePoolSize;
    @Value("${channelcore.access.task.executor.maxPoolSize:100}")
    private Integer maxPoolSize;
    @Value("${channelcore.access.task.executor.queueCapacity:3000}")
    private Integer queueCapacity;
    @Value("${channelcore.access.task.executor.keepAliveSeconds:300}")
    private Integer keepAliveSeconds;
    private ThreadPoolTaskExecutor taskExecutor;

    @Autowired
    private EtunnelFeignClient etunnelFeignClient;
    @Autowired
    private RiskbizcoreFeignClient riskbizcoreFeignClient;
    @Autowired
    private PersonasFeignClient personasFeignClient;
    @Autowired
    private UserInfoWrapMapper userInfoWrapMapper;
    @Autowired(required = false)
    @Qualifier("redisClientService")
    private RedisClient redisClientService;
    @Autowired
    private RiskAccountService riskAccountService;
    @Resource(name = "threadPoolTaskExecutorForMarginal")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private CustomerCenterGrayService customerCenterGrayService;
    @Autowired
    private DefaultStrategyRefusedPropertiesConfig defaultStrategyRefusedPropertiesConfig;
    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public AccessType accessType() {
        return AccessType.HEAVY_ACCESS;
    }

    @Override
    public boolean access(Object... objects) {
        Assert.isTrue((objects != null && objects.length > 0 && (objects[0] instanceof AccessInBo)), "入参不合法.");
        AccessInBo accessInBo = (AccessInBo) objects[0];

        JSONObject riskBizCoreResult = null;
        // 根据策略决定是否走重资产撞库
        boolean accessStrategy = this.heavyAccessStrategy(accessInBo);
        if (!accessStrategy) {
            riskBizCoreResult = new JSONObject();
            riskBizCoreResult.put("result", "DEFAULT");
            riskBizCoreResult.put("desc", "策略拒绝重资产撞库");
        }
        PersistentAccessExtInfoJSONBuilder accessExtInfoJson = PersistentAccessExtInfoJSON.builder();
        // 存量用户检查
        this.fillUserAccessInfo(accessExtInfoJson, accessInBo);
        // redis输入项
        this.argumentAssignmentFromRedis(accessExtInfoJson, accessInBo);
        // 撞库扩展输入项
        this.argumentAssignment(accessExtInfoJson, accessInBo);
        // 风险撞库
        riskBizCoreResult = this.auditApiAccess(accessExtInfoJson, accessInBo, riskBizCoreResult);

        JSONObject outPutDate = new JSONObject();
        String result = riskBizCoreResult.getString("result");
        JSONObject outs = riskBizCoreResult.getJSONObject("outs");
        if ("DEFAULT".equals(result)) {
            outPutDate.put(IF_ENT_FLG, "0");
            // 未执行风险策略
            outPutDate.put("if_strategyError_flg", "-1");
        } else if ("SUCCESS".equals(result) && outs != null) {
            // 风险调用成功
            outPutDate = outs.getJSONObject("OUTPUT");
            if (outPutDate == null) {
                outPutDate = outs;
            }
            outPutDate.put("if_strategyError_flg", "0");
            outPutDate.put("bizSerialNo", riskBizCoreResult.getString("bizSerialNo"));
            outPutDate.put("bizType", riskBizCoreResult.getString("bizType"));
            outPutDate.put("desc", riskBizCoreResult.getString("desc"));
        } else {
            outPutDate.put(IF_ENT_FLG, "0");
            // 风险策略执行异常
            outPutDate.put("if_strategyError_flg", "1");
        }
        // 撞库拒绝映射
        this.refusedStrategyMap(outPutDate);
        // 撞库扩展参数
        PersistentAccessExtInfoJSON accessExtinfoJson = accessExtInfoJson
                .idNoMd5(accessInBo.getIdNoMd5())
                .uid(accessInBo.getUid())
                .mobileMd5(accessInBo.getMobileMd5())
                .name(accessInBo.getName())
                .userId(accessInBo.getUserId())
                .outputdata(outPutDate).build();
        accessInBo.setAccessExtinfo(JSON.toJSONString(accessExtinfoJson));
        // 重资产撞库结果
        boolean accessResult = StringUtils.isNotBlank(accessExtinfoJson.getOutputdata().getString(IF_ENT_FLG)) && outPutDate.getString(IF_ENT_FLG).equals(CommonConsts.ACCESS_ACCEPTED);
        // 异步统计撞库指标
        this.redisArgumentProcessAsync(accessInBo, accessResult);
        HttpReqContextLocal.getArgs().put("accessOutPutData", outPutDate);
        return accessResult;
    }

    /**
     * 风险撞库
     *
     * @param accessExtInfoJson
     * @param accessInBo
     * @param riskBizCoreResult
     * @return
     */
    private JSONObject auditApiAccess(PersistentAccessExtInfoJSONBuilder accessExtInfoJson, AccessInBo accessInBo, JSONObject riskBizCoreResult) {
        AuditApiReq req = AuditApiReq.builder()
                .uid(accessInBo.getUid())
                .bizSerial(accessInBo.getBizSerialNo())
                .scene(accessInBo.getAccessStep().name().equals(AccessStepEnum.CREDIT_APPLY.name()) ? InputScene.apply.name() : InputScene.admit.name())
                .channel(accessInBo.getChannel())
                .auditTime(System.currentTimeMillis())
                .facts(accessInBo.getExtInfo())
                .mobile(accessInBo.getMobile())
                .identificationNo(accessInBo.getIdNo())
                .build();
        accessExtInfoJson.inputdata(req);
        long beginRisk = System.currentTimeMillis();
        if (riskBizCoreResult == null) {
            ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(accessInBo.getChannel());
            AccessConfig accessConfig = channelConfig.getAccessConfig();
            Integer accessTimeOut = accessConfig.getAccessTimeOut();
            final Future<JSONObject> submit = taskExecutor.submit(Tracing.current().currentTraceContext().wrap(() -> riskbizcoreFeignClient.auditApiAccess(req)));
            try {
                logger.info("auditApiAccess request bizSerial {} and md5 {}", req.getBizSerial(), accessInBo.getMd5());
                riskBizCoreResult = submit.get(accessTimeOut, TimeUnit.MILLISECONDS);
            } catch (TimeoutException e) {
                logger.warn("auditApiAccess handle timeout", e);
                riskBizCoreResult = new JSONObject();
                riskBizCoreResult.put("result", "ERROR");
                riskBizCoreResult.put("desc", "风险撞库超时");
            } catch (Exception e) {
                logger.warn("auditApiAccess handle error", e);
                riskBizCoreResult = new JSONObject();
                riskBizCoreResult.put("result", "ERROR");
                riskBizCoreResult.put("desc", "风险撞库异常");
            }
        }
        accessExtInfoJson.costRisk(System.currentTimeMillis() - beginRisk);
        return riskBizCoreResult;
    }

    /**
     * 重资产撞库策略
     * 如果未命中策略,默认重资产撞库
     *
     * @param accessInBo
     * @return
     */
    private boolean heavyAccessStrategy(AccessInBo accessInBo) {
        AccessStrategyOutBo accessStrategyOutBo = accessInBo.getAccessStrategyOutBo();
        if (accessStrategyOutBo != null && CollectionUtils.isNotEmpty(accessStrategyOutBo.getAccessModes())) {
            AccessStrategyOutBo.AccessMode mode = accessStrategyOutBo.getAccessModes().stream()
                    .filter(accessMode -> AccessTypeStrategy.HEAVY_ACCESS.getCode().equals(accessMode.getAccessType()))
                    .findFirst().orElse(null);
            if (mode == null) {
                return false;
            }
        }
        return true;
    }

    /**
     * 存量用户检查,补充用户信息
     *
     * @param accessExtInfoJson 扩展字段持久化对象
     * @param accessInBo        撞库入参
     * @return 撞库结果
     */
    private void fillUserAccessInfo(PersistentAccessExtInfoJSONBuilder accessExtInfoJson, AccessInBo accessInBo) {
        final String md5 = accessInBo.getMd5();
        String mobile = accessInBo.getMobile();
        final String mobileMd5 = accessInBo.getMobileMd5();
        final String idNoMd5 = accessInBo.getIdNoMd5();
        final Md5TypeEnum md5Type = accessInBo.getMd5Type();

        // 通过etunnel转换手机号明文
        if (StringUtils.isBlank(mobile) && StringUtils.isNotEmpty(mobileMd5)) {
            mobile = this.getMobileFromEtunnel(accessExtInfoJson, accessInBo, mobileMd5);
            accessInBo.setMobile(mobile);
        }
        // 准入撞库查询personas实名信息
        if (accessInBo.getAccessStep().name().equals(AccessStepEnum.ACCESS.name())) {
            switch (md5Type) {
                case MD5_TYPE_CERTIFICATENO:
                    if (StringUtils.isBlank(idNoMd5)) {
                        accessInBo.setIdNoMd5(md5);
                    }
                    if (StringUtils.isAnyBlank(mobile, accessInBo.getIdNo())) {
                        final UserHashResp userHashByMd5 = this.getUserHash(accessExtInfoJson, md5, HashTypeEnum.CERTIFICATE_NO_MD5.getType(),accessInBo.getChannel());
                        if (userHashByMd5 != null) {
                            accessInBo.setUid(userHashByMd5.getUid());
                            accessInBo.setIdNo(userHashByMd5.getCertificateNo());
                            accessInBo.setMobile(userHashByMd5.getMobile());
                            accessInBo.setName(userHashByMd5.getName());
                        }
                    }
                    break;
                case MD5_TYPE_MOBILECERTIFICATENO:
                    if (StringUtils.isAnyBlank(mobile, accessInBo.getIdNo())) {
                        final UserHashResp userHashByMd5 = this.getUserHash(accessExtInfoJson, md5, HashTypeEnum.MOBILE_CERTIFICATE_NO_MD5.getType(),accessInBo.getChannel());
                        if (userHashByMd5 != null) {
                            accessInBo.setUid(userHashByMd5.getUid());
                            accessInBo.setIdNo(userHashByMd5.getCertificateNo());
                            accessInBo.setMobile(userHashByMd5.getMobile());
                            accessInBo.setName(userHashByMd5.getName());
                        }
                    }
                    break;
                default:
                    throw new ServiceException(ChannelBusinessErrorEnum.ACCESS_ERROR.getCode(), "不支持的md5类型");
            }
        }

    }

    /**
     * 嗲用personas获取历史实名信息
     *
     * @param accessExtInfoJson
     * @param md5
     * @param type
     * @return
     */
    private UserHashResp getUserHash(PersistentAccessExtInfoJSONBuilder accessExtInfoJson, String md5, String type,String channel) {
        long beginPersonas = System.currentTimeMillis();
        final UserHashResp userHashByMd5 = customerCenterGrayService.getUserHashByMd5(channel,md5, type,null);
        accessExtInfoJson.costPersonas(System.currentTimeMillis() - beginPersonas);
        return userHashByMd5;
    }

    /**
     * 通过etunnel转换手机号明文
     *
     * @param accessExtInfoJson
     * @param accessInBo
     * @param mobileMd5
     * @return
     */
    private String getMobileFromEtunnel(PersistentAccessExtInfoJSONBuilder accessExtInfoJson, AccessInBo accessInBo, String mobileMd5) {
        long beginEt = System.currentTimeMillis();
        List<Map<String, String>> etunnelTag = etunnelFeignClient.getDecodeData(mobileMd5.toLowerCase(), "PHN_MD5", "channelcore");
        accessExtInfoJson.costEtunn(System.currentTimeMillis() - beginEt);
        // [{"PHN":"1356***93"}]
        for (Map<String, String> map : etunnelTag) {
            String phn = map.get("PHN");
            if (StringUtils.isBlank(phn)) {
                continue;
            }
            return phn;
        }
        logger.info("警告 etunnel channel:{}, mobileMd5:{} 未关联上手机明文", accessInBo.getChannel(), mobileMd5);
        return null;
    }

    /**
     * 策略拒绝话术映射
     *
     * @param outputdata
     */
    private void refusedStrategyMap(JSONObject outputdata) {
        if (outputdata == null || StringUtils.isBlank(outputdata.getString(CommonConsts.IF_ENT_FLG))) {
            return;
        }

        String ifentflg = outputdata.getString(CommonConsts.IF_ENT_FLG);
        if (CommonConsts.ACCESS_ACCEPTED.equals(ifentflg)) {
            return;
        }
        String addCode = outputdata.getString("add_code");
        if (StringUtils.isBlank(addCode)) {
            return;
        }
        // 提取配置表
        List<String> strategyRefused = defaultStrategyRefusedPropertiesConfig.getAddcode();
        List<String> addCodeList = Arrays.asList(addCode.split(","));
        String outPutCode = "";
        for (int i = 0; (CollectionUtils.isNotEmpty(addCodeList) && i < addCodeList.size()); i++) {
            String addCodeStr = addCodeList.get(i);
            if (addCodeStr.lastIndexOf("DAPI") >= 0) {
                outPutCode = addCodeStr;
                break;
            }
        }
        //
        String strategyRefusedKeyMsg = null;
        for (int i = 0; (strategyRefused != null && i < strategyRefused.size()); i++) {
            if (StringUtils.isNotBlank(strategyRefusedKeyMsg)) {
                break;
            }
            String strategyRefusedList = strategyRefused.get(i);
            String strategyRefusedKey = strategyRefusedList.split("\\|")[0];
            String strategyRefusedValue = strategyRefusedList.split("\\|")[1];
            List<String> strategyReusedMap = Arrays.asList(strategyRefusedValue.split(","));
            for (int index = 0; index < strategyReusedMap.size(); index++) {
                String strategy = strategyReusedMap.get(index);
                if (outPutCode.equals(strategy)) {
                    strategyRefusedKeyMsg = strategyRefusedKey;
                    break;
                }
            }
        }
        if (StringUtils.isBlank(strategyRefusedKeyMsg)) {
            logger.info("当前 addcode:{} 未匹配到 map:{}", addCode, JSON.toJSONString(strategyRefused));
        }
        outputdata.put("refusedMsg", strategyRefusedKeyMsg);
        HttpReqContextLocal contextLocal = HttpReqContextLocal.get();
        if (contextLocal != null) {
            contextLocal.refreshArgument("refusedMsg", strategyRefusedKeyMsg);
        }
    }

    /**
     * 异步统计撞库指标
     *
     * @param accessInBo
     * @param redisArgumentAccessResult
     */
    private void redisArgumentProcessAsync(AccessInBo accessInBo, boolean redisArgumentAccessResult) {
        try {
            threadPoolTaskExecutor.execute(() -> {
                try {
                    redisArgumentProcess(accessInBo, redisArgumentAccessResult);
                } catch (Exception e) {
                    logger.warn("异步计算redis异常", e);
                }
            });
        } catch (Exception e) {
            logger.error("异步提交redis计算任务异常", e);
        }
    }

    /**
     * <strong> redis参数计算 </strong>
     *
     * @param accessInBo
     * @param accessResult
     */
    private void redisArgumentProcess(AccessInBo accessInBo, boolean accessResult) {
        Map<String, Object> costMapLog = new HashMap<>();
        long totalCost = System.currentTimeMillis();
        DefaultStringRedisTemplate redisTemp = (DefaultStringRedisTemplate)
                redisClientService.getRedisOps();
        if (accessInBo.getAccessStep().name().equals(AccessStepEnum.ACCESS.name()) && !isAccessInputOfflineGrayChannel(accessInBo.getChannel())) {
            //////// 渠道近一分钟准入撞库次数
            long beginRediscounterKey = System.currentTimeMillis();
            String channelCounterkey = StrUtil.format(REDISKEY_CONSTANT_ACESS_CHANNEL_COUNTER_1M, ImmutableMap.of("channel"
                    , accessInBo.getChannel(), "MD5", accessInBo.getMd5()));
            if (!redisTemp.hasKey(channelCounterkey).booleanValue()) {
                redisTemp.boundValueOps(channelCounterkey).set("1", 60, TimeUnit.SECONDS);
            } else redisTemp.boundValueOps(channelCounterkey).increment(1);
            costMapLog.put("channelCounterkey", System.currentTimeMillis() - beginRediscounterKey);
            //////// MD5最近一分钟准入撞库渠道来源
            long beginRediscounterMd5key = System.currentTimeMillis();
            String channelCounterMd5key = StrUtil.format(REDISKEY_CONSTANT_ACCESS_MD5_COUNTER_SOURCE_1M, ImmutableMap.of("MD5"
                    , accessInBo.getMd5()));
            String channelCounterMd5Value = redisTemp.boundValueOps(channelCounterMd5key).get();
            List<String> channelCounterMd5ValueList = Convert.toList(String.class, channelCounterMd5Value);
            if (!channelCounterMd5ValueList.contains(accessInBo.getChannel())) {
                channelCounterMd5ValueList.add(accessInBo.getChannel());
                long expireChannelCounterMd5key = redisTemp.boundValueOps(channelCounterMd5key).getExpire();
                redisTemp.boundValueOps(channelCounterMd5key).set(Convert.toStr(channelCounterMd5ValueList),
                        (expireChannelCounterMd5key < 1) ? 60 : expireChannelCounterMd5key, TimeUnit.SECONDS);
            }
            costMapLog.put("counterMd5key", System.currentTimeMillis() - beginRediscounterMd5key);
            /////// 渠道MD5最近24小时准入撞库结果
            long beginRedisMD5resultkey = System.currentTimeMillis();
            String channelMD5resultkey = StrUtil.format(REDISKEY_CONSTANT_ACCESS_CHANNEL_MD5_RESULT_24H, ImmutableMap.of("channel"
                    , accessInBo.getChannel(), "MD5", accessInBo.getMd5()));
            long expireChannelMD5resultkey = redisTemp.boundValueOps(channelMD5resultkey).getExpire();
            redisTemp.boundValueOps(channelMD5resultkey).set((accessResult) ? "ACCEPTED" : "REJECT",
                    (expireChannelMD5resultkey < 1) ? 60 * 60 * 24 : expireChannelMD5resultkey, TimeUnit.SECONDS);
            costMapLog.put("mD5resultkey", System.currentTimeMillis() - beginRedisMD5resultkey);
        }

        //进件环节参数加工
        if (AccessStepEnum.CREDIT_APPLY.name().equals(accessInBo.getAccessStep().name())) {
            //渠道当日进件推送的总量
            String redisKeyForCreditCnt = StrUtil.format(REDISKEY_CONSTANT_CHANNEL_MD5_1DAY_CNT, ImmutableMap.of("channel"
                    , accessInBo.getChannel(), "accessStep", "CREDIT_APPLY"));
            if (StringUtils.isEmpty(redisTemp.opsForValue().get(redisKeyForCreditCnt))) {
                int seconds = cn.caijiajia.channelcore.utils.DateUtil.getRemainSecondsOneDay(cn.caijiajia.channelcore.utils.DateUtil.getNewDate());
                redisTemp.opsForValue().set(redisKeyForCreditCnt, "0", seconds, TimeUnit.SECONDS);
            }
            redisTemp.opsForValue().increment(redisKeyForCreditCnt, 1);
        }

        ////////////渠道MD5最近一次30天撞库结果
        long beginJsonPathAnalysis = System.currentTimeMillis();
        String addCode = Optional.ofNullable(JSONUtil.getByPath(JSONUtil.parse(accessInBo.getAccessExtinfo()), "$.outputdata.add_code"))
                .map(Object::toString).orElse("");
        costMapLog.put("jsonPathAnalysis", System.currentTimeMillis() - beginJsonPathAnalysis);

        long beginRedisMD5day30LogKey = System.currentTimeMillis();
        String channelMD5day30LogKey = StrUtil.format(REDISKEY_CONSTANT_CHANNEL_MD5_30DAY_LOG, ImmutableMap.of("channel"
                , accessInBo.getChannel(), "MD5", accessInBo.getMd5(), "accessStep", accessInBo.getAccessStep()));
        long expirechannelMD5day30LogKey = redisTemp.boundValueOps(channelMD5day30LogKey).getExpire();
        String value = StrUtil.format("{}_{}_{}", DateUtil.format(DateUtil.date(), "yyyyMMdd"),
                (accessResult ? "1" : "0"), addCode);
        redisTemp.boundValueOps(channelMD5day30LogKey).set(value,
                (expirechannelMD5day30LogKey < 1) ? 60 * 60 * 24 * 30 : expirechannelMD5day30LogKey, TimeUnit.SECONDS);
        costMapLog.put("mD5day30LogKey", System.currentTimeMillis() - beginRedisMD5day30LogKey);
        String strJson = JSON.toJSONString(costMapLog);
        logger.info("总耗时:{} , {}", System.currentTimeMillis() - totalCost, strJson);
    }

    /**
     * Redis统计相关输入项
     *
     * @param accessExtInfoJson
     * @param accessInBo
     * @return
     */
    private void argumentAssignmentFromRedis(PersistentAccessExtInfoJSONBuilder accessExtInfoJson, AccessInBo accessInBo) {
        long beginRedisQuer = System.currentTimeMillis();
        Map<String, Object> costMapLog = new HashMap<>();
        DefaultStringRedisTemplate redisTemp = (DefaultStringRedisTemplate) redisClientService.getRedisOps();

        if(!isAccessInputOfflineGrayChannel(accessInBo.getChannel())){
            // 渠道24小时最新准入撞库结果
            long beginRedisResultKeyMd5 = System.currentTimeMillis();
            String channelResultKeyMd5 = StrUtil.format(REDISKEY_CONSTANT_ACCESS_CHANNEL_MD5_RESULT_24H, ImmutableMap.of(
                    "channel", accessInBo.getChannel(),
                    "MD5", accessInBo.getMd5()));
            String accessResult = redisTemp.boundValueOps(channelResultKeyMd5).get();
            putFacts(accessInBo.getExtInfo(),"api_appen_audit_access_admin_newresult24h", StringUtils.defaultIfBlank(accessResult, ""),accessInBo.getChannel());
            costMapLog.put("channelMD5resultkey", System.currentTimeMillis() - beginRedisResultKeyMd5);

            // 渠道近一分钟准入撞库次数
            long beginRedisCounterkey = System.currentTimeMillis();
            String channelCounterkey = StrUtil.format(REDISKEY_CONSTANT_ACESS_CHANNEL_COUNTER_1M, ImmutableMap.of(
                    "channel", accessInBo.getChannel(),
                    "MD5", accessInBo.getMd5()));
            String increment = redisTemp.boundValueOps(channelCounterkey).get();
            putFacts(accessInBo.getExtInfo(),"api_appen_audit_access_admin_current_counter1m", StringUtils.defaultIfBlank(increment, "0"),accessInBo.getChannel());
            costMapLog.put("channelCounterkey", System.currentTimeMillis() - beginRedisCounterkey);

            // MD5最近一分钟准入撞库渠道来源（排除当前渠道）
            long beginRedisCounterMd5key = System.currentTimeMillis();
            String channelCounterMd5key = StrUtil.format(REDISKEY_CONSTANT_ACCESS_MD5_COUNTER_SOURCE_1M, ImmutableMap.of(
                    "MD5", accessInBo.getMd5()));
            String channelCounterMd5Value = redisTemp.boundValueOps(channelCounterMd5key).get();
            List<String> channelCounterMd5ValueList = Convert.toList(String.class, channelCounterMd5Value);
            channelCounterMd5ValueList.remove(accessInBo.getChannel());
            putFacts(accessInBo.getExtInfo(),"api_appen_audit_access_admin_counter_source1m", StringUtils
                    .defaultIfBlank(StringUtils.join(channelCounterMd5ValueList, ","), ""),accessInBo.getChannel());
            costMapLog.put("channelCounterMd5key", System.currentTimeMillis() - beginRedisCounterMd5key);

        }

        // 渠道MD5最近一次30天撞库结果[ 准入撞库]
        long beginRedisLogAccessKeyMd5Day30 = System.currentTimeMillis();
        String channelMd5Day30LogAccessKey = StrUtil.format(REDISKEY_CONSTANT_CHANNEL_MD5_30DAY_LOG, ImmutableMap.of(
                "channel", accessInBo.getChannel(),
                "MD5", accessInBo.getMd5(),
                "accessStep", "ACCESS"));
        String channelMd5Day30LogAccessValue = StringUtils.defaultIfBlank(redisTemp.boundValueOps(channelMd5Day30LogAccessKey).get(), " _ _ ");
        String[] cm30lav = channelMd5Day30LogAccessValue.split("_");
        String channelMd5Day30LogAccessValueTime = cm30lav.length > 0 ? cm30lav[0] : null;
        accessInBo.getExtInfo().put("api_appen_audit_access_admin_lastime30days", StringUtils.defaultIfBlank(channelMd5Day30LogAccessValueTime, ""));
        String channelMD5day30LogAccessValueResult = cm30lav.length > 1 ? cm30lav[1] : null;
        accessInBo.getExtInfo().put("api_appen_audit_access_admin_lastresult30days", StringUtils.defaultIfBlank(channelMD5day30LogAccessValueResult, ""));
        String channelMD5day30LogAccessValueReason = cm30lav.length > 2 ? cm30lav[2] : null;
        putFacts(accessInBo.getExtInfo(),"api_appen_audit_access_admin_lastreason30days", StringUtils.defaultIfBlank(channelMD5day30LogAccessValueReason, ""),accessInBo.getChannel());
        costMapLog.put("channelMD5day30LogAccessKey", System.currentTimeMillis() - beginRedisLogAccessKeyMd5Day30);

        // 渠道MD5最近一次30天撞库结果[ 进件撞库]
        long beginRedisMD5day30LogCreditKey = System.currentTimeMillis();
        String channelMD5day30LogCreditKey = StrUtil.format(REDISKEY_CONSTANT_CHANNEL_MD5_30DAY_LOG, ImmutableMap.of(
                "channel", accessInBo.getChannel(),
                "MD5", accessInBo.getMd5(),
                "accessStep", "CREDIT_APPLY"));
        String channelMD5day30LogCreditValue = StringUtils.defaultIfBlank(redisTemp.boundValueOps(channelMD5day30LogCreditKey).get(), " _ _ ");
        String[] cm30lcv = channelMD5day30LogCreditValue.split("_");
        String channelMD5day30LogCreditTime = cm30lcv.length > 0 ? cm30lcv[0] : null;
        accessInBo.getExtInfo().put("api_appen_audit_apply_admin_lasttime30days", StringUtils.defaultIfBlank(channelMD5day30LogCreditTime, ""));
        String channelMD5day30LogCreditValueResult = cm30lcv.length > 1 ? cm30lcv[1] : null;
        putFacts(accessInBo.getExtInfo(),"api_appen_audit_apply_admin_lastresult30days", StringUtils.defaultIfBlank(channelMD5day30LogCreditValueResult, ""),accessInBo.getChannel());
        String channelMD5day30LogCreditValueReason = cm30lcv.length > 2 ? cm30lcv[2] : null;
        putFacts(accessInBo.getExtInfo(),"api_appen_audit_apply_admin_lastreason30days", StringUtils.defaultIfBlank(channelMD5day30LogCreditValueReason, ""),accessInBo.getChannel());
        costMapLog.put("channelMD5day30LogCreditKey", System.currentTimeMillis() - beginRedisMD5day30LogCreditKey);
        long costResi = System.currentTimeMillis() - beginRedisQuer;
        costMapLog.put("costResi", costResi);
        String strJson = JSON.toJSONString(costMapLog);
        logger.info("{}", strJson);
        accessExtInfoJson.costRedis(costResi);
    }

    /**
     * <strong>扩展参数赋值</strong>
     *
     * @param accessInBo
     * @param accessExtInfoJson
     */
    private void argumentAssignment(PersistentAccessExtInfoJSONBuilder accessExtInfoJson, AccessInBo accessInBo) {
        long beginExtendSer = System.currentTimeMillis();
        final String mobile = accessInBo.getMobile();
        String userName = accessInBo.getName();
        String uidToIdNo = "";
        String hbUserName = "";
        String userClosed = "0";
        String apiUserApplyDatetime = "";
        UserInfo userInfo = null;
        if (StringUtils.isNotEmpty(mobile)) {
            // 查询客户实名信息
            CustomerInfoListReq infoReq = CustomerInfoListReq.builder().mobiles(Lists.newArrayList(mobile)).queryAllStatus(true).build();
            List<CustomerInfoRes> infoResList = personasFeignClient.queryCustomerInfoList(infoReq);
            if (CollectionUtils.isNotEmpty(infoResList)) {
                for (int index = 0; index < infoResList.size(); index++) {
                    CustomerInfoRes customerInfo = infoResList.get(index);
                    logger.info("uid:{} cid:{} id:{} cm:{} mobile:{} cname:{} name:{} status:{}", customerInfo.getUid(),
                            accessInBo.getIdNo(), customerInfo.getIdentificationNo(), mobile, customerInfo.getMobile()
                            , accessInBo.getName(), customerInfo.getName(), customerInfo.getStatus());
                    // 手机号有过注销记录
                    if ("CLOSED".equals(customerInfo.getStatus())) {
                        userClosed = "1";
                    }
                    // 补充实名信息
                    if (StringUtils.isBlank(customerInfo.getStatus())) {
                        uidToIdNo = customerInfo.getIdentificationNo();
                        hbUserName = customerInfo.getName();
                        accessInBo.setUid(customerInfo.getUid());
                    }
                }
            }
            // 查询本地实名信息
            userInfo = userInfoWrapMapper.queryByMobile(mobile);
            if (userInfo != null) {
                accessInBo.setUid(userInfo.getUid());
                //根据 API uid 查询审完时间
                UserApply userApply = userApplyWrapMapper.getUserApplyByUid(userInfo.getUid());
                if (userApply != null && userApply.getCreatedAt() != null) {
                    apiUserApplyDatetime = DateUtil.format(userApply.getCreatedAt(), "yyyy-MM-dd HH:mm:ss");
                }
            }
        }
        // 用户是否被管制
        String uidUserBlock = "0";
        if (StringUtils.isNotBlank(accessInBo.getUid())) {
            List<RiskAccountBlockCodeBO> blockCodeBOList = riskAccountService.queryRiskAccountBlockCodeList(accessInBo.getUid());
            uidUserBlock = CollectionUtils.isNotEmpty(blockCodeBOList) ? "1" : "0";
        }


        //用户API审完时间
        accessInBo.getExtInfo().put("api_user_apply_datetime", apiUserApplyDatetime);
        // 0:未注册   1:已注册
        String registered = (userInfo == null) ? "0" : "1";
        //用户注销标签
        accessInBo.getExtInfo().put("if_userClosed_flg", userClosed);
        //通过手机号查询还呗对应身份证号
        putFacts(accessInBo.getExtInfo(),"uidTOidNo", StringUtils.defaultIfBlank(uidToIdNo, ""),accessInBo.getChannel());
        //添加渠道方身份证md5
        accessInBo.getExtInfo().put("idNoMd5", StringUtils.defaultIfBlank(accessInBo.getIdNoMd5(), ""));
        //用户注册标签
        accessInBo.getExtInfo().put("if_userRegistered_flg", registered);
        //用户姓名
        if ("PPD".equals(accessInBo.getChannel()) && StringUtils.isEmpty(userName)) {
            userName = hbUserName;
        }
        accessInBo.getExtInfo().put("userName", StringUtils.defaultIfBlank(userName, ""));
        //用户姓名长度
        accessInBo.getExtInfo().put("userNameLength", StringUtils.isEmpty(userName) ? "0" : String.valueOf(userName.length()));
        // [手机号Md5] 可为空 默认""
        accessInBo.getExtInfo().put("mobileMd5", StringUtils.isEmpty(mobile) ? "" : MD5Util.md5Hex(mobile));
        //[还呗注册的姓名] 可为空 默认“”
        accessInBo.getExtInfo().put("huanbeiUserName", StringUtils.defaultIfBlank(hbUserName, ""));
        // 身份证有效期开始日期
        accessInBo.getExtInfo().put("idCardStartDate", accessInBo.getExtInfo().get("idCardStartDate") == null ? "" : accessInBo.getExtInfo().get("idCardStartDate"));
        // 身份证有效期结束日期
        accessInBo.getExtInfo().put("idCardEndDate", accessInBo.getExtInfo().get("idCardEndDate") == null ? "" : accessInBo.getExtInfo().get("idCardEndDate"));
        // [百融]二级渠道id
        putFacts(accessInBo.getExtInfo(),"agentId", accessInBo.getExtInfo().get("agentId") == null ? "" : accessInBo.getExtInfo().get("agentId"),accessInBo.getChannel());
        // [百融]二级渠道名称
        accessInBo.getExtInfo().put("agentName", accessInBo.getExtInfo().get("agentName") == null ? "" : accessInBo.getExtInfo().get("agentName"));
        //手机品牌
        putFacts(accessInBo.getExtInfo(),"mobileBrand", accessInBo.getExtInfo().get("mobileBrand") == null ? "" : accessInBo.getExtInfo().get("mobileBrand"),accessInBo.getChannel());
        //手机型号
        putFacts(accessInBo.getExtInfo(),"mobileModel", accessInBo.getExtInfo().get("mobileModel") == null ? "" : accessInBo.getExtInfo().get("mobileModel"),accessInBo.getChannel());
        //教育
        putFacts(accessInBo.getExtInfo(),"education", accessInBo.getExtInfo().get("education") == null ? "" : accessInBo.getExtInfo().get("education"),accessInBo.getChannel());
        //婚姻
        putFacts(accessInBo.getExtInfo(),"marriage", accessInBo.getExtInfo().get("marriage") == null ? "" : accessInBo.getExtInfo().get("marriage"),accessInBo.getChannel());
        //百融 pid
        accessInBo.getExtInfo().put("api_appen_audit_bryc_pid", accessInBo.getExtInfo().get("api_appen_audit_bryc_pid") == null ? "" : accessInBo.getExtInfo().get("api_appen_audit_bryc_pid"));
        //uid是否被管制
        accessInBo.getExtInfo().put("api_appen_audit_uid_userBlock", StringUtils.defaultIfBlank(uidUserBlock, ""));
        accessExtInfoJson.costExtend(System.currentTimeMillis() - beginExtendSer);
    }

    @Override
    public void destroy() throws Exception {
        this.taskExecutor.shutdown();
        logger.info("access taskExecutor shutdown");
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setQueueCapacity(queueCapacity);
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setKeepAliveSeconds(keepAliveSeconds);
        executor.setThreadNamePrefix("Access-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        logger.info("access taskExecutor initialize");
        this.taskExecutor = executor;
    }

    private void putFacts(JSONObject json,String key,Object value,String channel){
        if(configsUtil.isOffLineInput(key) && isAccessInputOfflineGrayChannel(channel)){
            return;
        }
        json.put(key,value);
    }

    private boolean isAccessInputOfflineGrayChannel(String channel){
        return configsUtil.commonInGray(CommonGraySwitch.OFFLINE_INPUT,channel,null);
    }
}
