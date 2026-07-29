package cn.caijiajia.channelcore.difference.jingdong.handle;

import cn.caijiajia.card.feignclient.CardUserFeignClient;
import cn.caijiajia.channelcore.constants.FlowNodeConstants;
import cn.caijiajia.channelcore.dal.mybatis.dao.AccessLogMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.AccessLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.access.JingdongAccessResponse;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessExtendRequest;
import cn.caijiajia.channelcore.enums.AccessStepEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.auditcore.AuditApiReq;
import cn.caijiajia.channelcore.integration.http.feign.riskbizcore.RiskBizCoreDelegator;
import cn.caijiajia.channelcore.integration.http.feign.riskbizcore.RiskbizcoreFeignClient;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.common.access.IAccessService;
import cn.caijiajia.channelcore.service.common.gray.CustomerCenterGrayService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.AccessStatusEnum;
import cn.caijiajia.channelcore.service.consts.AccessType;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.defaults.IAccessLogService;
import cn.caijiajia.channelcore.service.defaults.IAccessRecordPushService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.flowNode.FlowNodeUtils;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.personas.common.enums.HashTypeEnum;
import cn.caijiajia.personas.common.req.CustomerInfoListReq;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.common.resp.UserHashResp;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.redis.client.impl.DefaultStringRedisTemplate;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.xiaoleilu.hutool.util.StrUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.DEFAULT_UID;
import static cn.caijiajia.channelcore.service.consts.CommonConsts.IF_ENT_FLG;

@RestFulHandler(name = "jingdongAccess", describe = "【接口】京东撞库接口")
public class JingdongAccessHandlerService extends AbsRestFulHandlerService<AccessExtendRequest, JingdongAccessResponse> {

    @Autowired
    private CardUserFeignClient cardUserFeignClient;
    @Autowired(required=false)
    @Qualifier("redisClientService")
    private RedisClient redisClientService;
    @Autowired
    private RiskbizcoreFeignClient riskbizcoreFeignClient;
    @Resource
    private AccessLogMapper accessLogMapper;
    @Resource(name = "threadPoolTaskExecutorForMarginal")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private List<IAccessService> accessServices;
    @Autowired
    private CustomerCenterGrayService customerCenterGrayService;
    @Autowired
    private UserInfoWrapMapper userInfoWrapMapper;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private IAccessLogService accessLogService;
    @Autowired
    private IAccessRecordPushService accessRecordPushService;

    @Autowired
    private RiskBizCoreDelegator riskBizCoreDelegator;
    @Autowired
    private FlowTraceProxyUtil flowTraceProxyUtil;

    static final Map<String, IAccessService> serviceMap = Maps.newConcurrentMap();

    private static final String REDISKEY_CONSTANT_CHANNEL_MD5_1DAY_LOG = "channelcore:{channel}:{MD5}:{accessStep}:1daylog";

    //京东借钱 用户近30天首次准入撞库时间
    private static final String REDISKEY_CONSTANT_CHANNEL_MD5_30DAY_TIME = "channelcore:{channel}:{MD5}:{accessStep}:30day_time";

    //京东借钱 用户近30天首次准入撞库结果
    private static final String REDISKEY_CONSTANT_CHANNEL_MD5_30DAY_RESULT = "channelcore:{channel}:{MD5}:{accessStep}:30day_result";

    //京东借钱准入撞库环节_渠道从当日凌晨0点至当前时点推送的总量
    private static final String REDISKEY_CONSTANT_CHANNEL_MD5_1DAY_CNT = "channelcore:{channel}:{accessStep}:1day_cnt";

    ///// 渠道MD5最近一次30天撞库结果
    public static final String REDISKEY_CONSTANT_CHANNEL_MD5_30DAY_LOG = "channelcore:{channel}:{MD5}:{accessStep}:30daylog";


    @Override
    public void verifyParameter(AccessExtendRequest request) throws BizException {

    }

    @Override
    public JingdongAccessResponse handle(AccessExtendRequest request) throws ServiceException {
        return flowTraceProxyUtil.getBean(this.getClass()).getJingdongAccessResponse(request.getIdNoMd5(), request);
    }

    /**
     * 京东撞库
     * @param idNoMd5 身份证
     * @param request 请求体
     * @return 撞库结果
     */
    @FlowNode(nodeId = FlowNodeConstants.ACCESS_START, contextSourceType = ContextSourceType.METHOD_PARAM)
    public JingdongAccessResponse getJingdongAccessResponse(@FlowNodeBizData(type = ContextBizDataType.NO)String idNoMd5, AccessExtendRequest request) {
        long begin = System.currentTimeMillis();
        String channel= HttpReqContextLocal.getChannel();
        FlowNodeUtils.addChannelInfoTraceContext(channel);
        FlowNodeUtils.addBizSceneInfoTraceContext(AuditApiReq.InputScene.admit.name());

        if (HttpReqContextLocal.getChannel().equals("default")){
            HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,
                    ParameterThreadLocal.getRequestChannel());
        }

        JingdongAccessResponse jingdongAccessResponse=JingdongAccessResponse.builder().build();
        jingdongAccessResponse.setBizCode(RespJingdongSysCode.SUCCESS.getCode());
        jingdongAccessResponse.setBizMsg(RespJingdongSysCode.SUCCESS.getMsg());
        jingdongAccessResponse.setUserId((String) HttpReqContextLocal.getArgs().get("userId"));

        boolean accessResult=false;
        AccessInBo accessInBo = AccessInBo.builder().channel(channel).accessStep(AccessStepEnum.ACCESS)
                .bizSerialNo(UUID.randomUUID().toString())
                .idNoMd5(request.getIdNoMd5())
                .md5(request.getIdNoMd5())
                .md5Type(request.getMd5Type())
                .name(request.getName())
                .userId(request.getUserId())
                .extInfo(new JSONObject())
                .build();

        // 检查重复撞库
        if(BooleanUtils.isTrue(accessLogService.judgeRejectAccessRepeat(accessInBo.getMd5(),accessInBo.getChannel()))){
            jingdongAccessResponse.setStatus("2");
            logger.info("京东准入撞库handle耗时{}",System.currentTimeMillis()-begin);
            return jingdongAccessResponse;
        }

        //  白名单
        List<String> jsonArray = new ArrayList<>(Arrays.asList("LOCAL_WHITELIST"));
        for(Object accessType : jsonArray) {
            IAccessService accessService = serviceMap.get(accessType);
            accessResult = accessService.access(request.getIdNoMd5(), null, request.getUserId());
            if (accessResult){
                break;
            }
        }
        JSONObject outPutDate = new JSONObject();
        long costRisk=0L;
        AuditApiReq req=new AuditApiReq();
        if(accessResult){
            outPutDate.put(IF_ENT_FLG,accessResult?"1":"0");
            // 未执行策略
            outPutDate.put("if_strategyError_flg", "-1");
        }else {
            try {
                long beginCard = System.currentTimeMillis();
                UserHashResp userHashByMd5 = customerCenterGrayService.getUserHashByMd5(HttpReqContextLocal.getChannel(),accessInBo.getIdNoMd5(), HashTypeEnum.CERTIFICATE_NO_MD5.getType(),null);
                logger.info("调用personas实名接口耗时{}",System.currentTimeMillis()-beginCard);
                if (userHashByMd5 != null) {
                    accessInBo.setUid(userHashByMd5.getUid());
                    accessInBo.setIdNo(userHashByMd5.getCertificateNo());
                    accessInBo.setMobile(userHashByMd5.getMobile());
                    accessInBo.getExtInfo().put("mobileMd5",userHashByMd5.getMobileHash());
                }
            } catch (Exception e) {
                logger.warn("JDJQ perosonas#getUserHashByMd5异常.idNoMd5={}", request.getIdNoMd5(), e);
            }
            accessInBo.getExtInfo().put("idNoMd5", StringUtils.defaultIfBlank(request.getIdNoMd5(), ""));
            accessInBo.getExtInfo().put("userName", StringUtils.defaultIfBlank(request.getName(), ""));
            accessInBo.getExtInfo().put("userNameLength", StringUtils.isEmpty(request.getName()) ? "0" : String.valueOf(request.getName().length()));
            //读取redis参数
            flowTraceProxyUtil.getBean(this.getClass()).redisArgumentRead(accessInBo);
            String uid=StringUtils.defaultIfBlank(accessInBo.getUid(), DEFAULT_UID);
            String mobile=StringUtils.defaultIfBlank(accessInBo.getMobile(), "");
            String idNo=StringUtils.defaultIfBlank(accessInBo.getIdNo(), "");
            // 风险输入项
            flowTraceProxyUtil.getBean(this.getClass()).fillRiskInput(request.getIdNoMd5(), accessInBo);
            req = AuditApiReq.builder()
                    .uid(uid)
                    .mobile(mobile)
                    .identificationNo(idNo)
                    .scene(accessInBo.getAccessStep().name().equals(AccessStepEnum.CREDIT_APPLY.name())? AuditApiReq.InputScene.apply.name():
                            AuditApiReq.InputScene.admit.name())
                    .channel(accessInBo.getChannel())
                    .auditTime(System.currentTimeMillis())
                    .facts(accessInBo.getExtInfo())
                    .bizSerial(accessInBo.getBizSerialNo())
                    .build();
            long beginRisk = System.currentTimeMillis();
            //调用风控包
            JSONObject jsonObject = riskBizCoreDelegator.auditApiAccess(req);
            String result = jsonObject.getString("result");
            if ("SUCCESS".equals(result) && jsonObject.getJSONObject("outs") !=null) {
                outPutDate = jsonObject.getJSONObject("outs").getJSONObject("OUTPUT")==null
                        ?jsonObject.getJSONObject("outs")
                        :jsonObject.getJSONObject("outs").getJSONObject("OUTPUT");
                outPutDate.put("if_strategyError_flg", "0");
            } else {
                outPutDate.put(IF_ENT_FLG, "0");/// 失败默认拒绝
                outPutDate.put("if_strategyError_flg", "1"); // 策略执行异常
            }
            // 重资产撞库结果
            accessResult=StringUtils.isNotBlank(outPutDate.getString(IF_ENT_FLG)) &&
                    outPutDate.getString(IF_ENT_FLG).equals("1");
            jsonArray.add(AccessType.AUDIT_CORE.name());
            costRisk = System.currentTimeMillis() - beginRisk;
            logger.info("调用riskbizcore接口耗时{}",costRisk);

        }

        //redis参数异步计算
        try {
            final Boolean redisArgumentAccessResult = accessResult ;
            threadPoolTaskExecutor.execute(() -> {
                try {
                    redisArgumentWrite(accessInBo,redisArgumentAccessResult);
                } catch (Exception e) {
                    logger.warn("异步计算redis异常",e);
                }

            });
        } catch (Exception e) {
            logger.error("JDJQ异步提交redis计算任务异常",e);
        }

        JSONObject jsonextinfo = new JSONObject();
        jsonextinfo.put("if_cache", 0);
        jsonextinfo.put("accessStep", accessInBo.getAccessStep().name());
        AccessInBo.PersistentAccessExtInfoJSON accessExtInfoJson = AccessInBo.PersistentAccessExtInfoJSON.builder()
                .costEtunn(0L)
                .costRisk(costRisk)
                .idNoMd5(accessInBo.getIdNoMd5())
                .inputdata(req)
                .uid(accessInBo.getUid())
                .mobileMd5(accessInBo.getMobileMd5())
                .name(accessInBo.getName())
                .userId(accessInBo.getUserId())
                .outputdata(outPutDate)
                .build();
        accessInBo.setAccessExtinfo(JSON.toJSONString(accessExtInfoJson));
        final boolean accessFlag=accessResult;
        threadPoolTaskExecutor.execute(() -> {
            try {
                insertAccessLog (jsonArray , accessInBo , accessFlag , jsonextinfo);
            } catch (Exception e) {
                logger.warn("异步写入撞库log异常",e);
            }

        });
        // 正常:1   黑户:2    其他:3
        String status=accessResult?"1":"2";
        jingdongAccessResponse.setStatus(status);
        logger.info("京东准入撞库handle耗时{}",System.currentTimeMillis()-begin);
        return jingdongAccessResponse;
    }

    /**
     * 风险撞库输入项
     *
     * @param md5 md5
     * @param accessInBo accessInBo
     */
    @FlowNode(nodeId = FlowNodeConstants.ACCESS_REDIS, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void fillRiskInput(String md5, AccessInBo accessInBo) {
        if (StringUtils.isBlank(md5)) {
            return;
        }
        String registered = "0";
        String userClosed = "0";
        String apiUserApplyDatetime = "";
        String apiUserApplySuccessDatetime = "";
        // 京东撞库没有传手机号，只能通过身份证md5关联查询历史uid，如果用户换了手机号，可能不准，跟风险确认过，可以忽略这部分场景
        final UserInfo userInfo = userInfoWrapMapper.queryByMd5(md5);
        if (userInfo != null) {
            registered = "1";
            //根据 API uid 查询审完时间
            UserApply userApply = userApplyWrapMapper.getUserApplyByUid(userInfo.getUid());
            if (userApply != null && userApply.getCreatedAt() != null) {
                apiUserApplyDatetime = com.xiaoleilu.hutool.date.DateUtil.format(userApply.getCreatedAt(), "yyyy-MM-dd HH:mm:ss");
                // 授信成功且未失效
                if (CreditStatusEnum.ACCEPTED.name().equals(userApply.getStatus())
                        && (userApply.getAssetAccountExpireDate() == null || userApply.getAssetAccountExpireDate().after(new Date()))) {
                    apiUserApplySuccessDatetime = com.xiaoleilu.hutool.date.DateUtil.format(userApply.getCreatedAt(), "yyyy-MM-dd HH:mm:ss");
                }
            }
            // 查询客户信息
            CustomerInfoListReq infoReq = CustomerInfoListReq.builder().mobiles(Lists.newArrayList(userInfo.getMobile())).queryAllStatus(true).build();
            List<CustomerInfoRes> infoResList = customerCenterGrayService.queryCustomerInfoList(accessInBo.getChannel(),infoReq);
            // 手机号有过注销记录
            if (CollectionUtils.isNotEmpty(infoResList)) {
                final boolean match = infoResList.stream().anyMatch(customerinfo -> "CLOSED".equals(customerinfo.getStatus()));
                if (match) {
                    userClosed = "1";
                }
            }
        }
        //用户注册标签
        accessInBo.getExtInfo().put("if_userRegistered_flg", registered);
        //用户API审完时间
        accessInBo.getExtInfo().put("api_user_apply_datetime", apiUserApplyDatetime);
        accessInBo.getExtInfo().put("api_user_apply_success_datetime", apiUserApplySuccessDatetime);
        //用户注销标签
        accessInBo.getExtInfo().put("if_userClosed_flg", userClosed);
    }

    /**
     * <strong> redis参数读取 </strong>
     * @param accessInBo a
     */
    @FlowNode(nodeId = FlowNodeConstants.ACCESS_REDIS, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void redisArgumentRead(AccessInBo accessInBo){
        long begin= System.currentTimeMillis();
        DefaultStringRedisTemplate redisTemp = (DefaultStringRedisTemplate) redisClientService.getRedisOps();
        //同渠道同一用户当天是否多次撞库 0否； 1是
        String redisKeyForSecond= StrUtil.format(REDISKEY_CONSTANT_CHANNEL_MD5_1DAY_LOG, ImmutableMap.of("channel"
                , accessInBo.getChannel(),"MD5",accessInBo.getMd5(),"accessStep","ACCESS"));
        int cnt=StringUtils.isEmpty(redisTemp.opsForValue().get(redisKeyForSecond))?1:2;

        //京东借钱 用户近30天首次准入撞库时间
        String redisKeyForAccessTime= StrUtil.format(REDISKEY_CONSTANT_CHANNEL_MD5_30DAY_TIME, ImmutableMap.of("channel"
                , accessInBo.getChannel(),"MD5",accessInBo.getMd5(),"accessStep","ACCESS"));
        String firstAccessDate=StringUtils.defaultIfBlank(redisTemp.opsForValue().get(redisKeyForAccessTime),"");

        //渠道当日准入推送的总量
        String redisKeyForAccessCnt= StrUtil.format(REDISKEY_CONSTANT_CHANNEL_MD5_1DAY_CNT, ImmutableMap.of("channel"
                , accessInBo.getChannel(),"accessStep","ACCESS"));
        Integer cntBychn=StringUtils.isEmpty(redisTemp.opsForValue().get(redisKeyForAccessCnt))?0:Integer.valueOf(redisTemp.opsForValue().get(redisKeyForAccessCnt));

        //京东借钱 用户近30天首次准入撞库结果
        String redisKeyForAccessResult= StrUtil.format(REDISKEY_CONSTANT_CHANNEL_MD5_30DAY_RESULT, ImmutableMap.of("channel"
                , accessInBo.getChannel(),"MD5",accessInBo.getMd5(),"accessStep","ACCESS"));
        String firstAccessResult=StringUtils.defaultIfBlank(redisTemp.opsForValue().get(redisKeyForAccessResult),"");

        //京东借钱用户近30天准入撞库时间
        accessInBo.getExtInfo().put("api_appen_audit_access_admin_lastime30days",firstAccessDate);

        //京东借钱用户近30天准入撞库结果
        accessInBo.getExtInfo().put("api_appen_audit_access_admin_lastresult30days",firstAccessResult);

        //京东借钱准入撞库环节_渠道从当日凌晨0点至当前时点_推送的总量
        accessInBo.getExtInfo().put("acq_api_access_0h", cntBychn);

        //同渠道同一用户当天是否多次撞库 0否； 1是
        accessInBo.getExtInfo().put("api_appen_access_cnt_by_chn_md5", cnt);

        String channelMD5day30LogCreditKey = StrUtil.format(REDISKEY_CONSTANT_CHANNEL_MD5_30DAY_LOG, ImmutableMap.of("channel"
                , accessInBo.getChannel(),"MD5",accessInBo.getMd5(),"accessStep","CREDIT_APPLY"));
        String channelMD5day30LogCreditValue = StringUtils.defaultIfBlank(redisTemp.boundValueOps(channelMD5day30LogCreditKey).get()," _ _ ");
        String[] cm30lcv = channelMD5day30LogCreditValue.split("_") ;
        //京东用户近30天进件撞库时间
        String channelMD5day30LogCreditTime = cm30lcv.length > 0 ? cm30lcv[0]:null;
        accessInBo.getExtInfo().put("api_appen_audit_apply_admin_lasttime30days", StringUtils.defaultIfBlank(channelMD5day30LogCreditTime, ""));

        //渠道当日进件推送的总量
        String redisKeyForCreditCnt= StrUtil.format(REDISKEY_CONSTANT_CHANNEL_MD5_1DAY_CNT, ImmutableMap.of("channel"
                , accessInBo.getChannel(),"accessStep","CREDIT_APPLY"));
        Integer creditCnt=StringUtils.isEmpty(redisTemp.opsForValue().get(redisKeyForCreditCnt))?0:Integer.valueOf(redisTemp.opsForValue().get(redisKeyForCreditCnt));
        accessInBo.getExtInfo().put("acq_api_creditAccess_0h", creditCnt);
        logger.info("撞库输入项获取耗时{}",System.currentTimeMillis()-begin);

    }


    /**
     * <strong> redis参数计算 </strong>
     * @param accessInBo
     * @param accessResult
     */
    private void redisArgumentWrite(AccessInBo accessInBo , boolean accessResult) {
        DefaultStringRedisTemplate redisTemp = (DefaultStringRedisTemplate) redisClientService.getRedisOps();
        //同渠道同一用户当天是否多次撞库 0否； 1是
        String redisKeyForSecond= StrUtil.format(REDISKEY_CONSTANT_CHANNEL_MD5_1DAY_LOG, ImmutableMap.of("channel"
                , accessInBo.getChannel(),"MD5",accessInBo.getMd5(),"accessStep","ACCESS"));
        if(StringUtils.isEmpty(redisTemp.opsForValue().get(redisKeyForSecond))){
            int seconds= DateUtil.getRemainSecondsOneDay(DateUtil.getNewDate());
            redisTemp.opsForValue().set(redisKeyForSecond,"0",seconds, TimeUnit.SECONDS);
        }
        //京东借钱 用户近30天首次准入撞库时间
        String redisKeyForAccessTime= StrUtil.format(REDISKEY_CONSTANT_CHANNEL_MD5_30DAY_TIME, ImmutableMap.of("channel"
                , accessInBo.getChannel(),"MD5",accessInBo.getMd5(),"accessStep","ACCESS"));
        if(StringUtils.isEmpty(redisTemp.opsForValue().get(redisKeyForAccessTime))){
            redisTemp.opsForValue().set(redisKeyForAccessTime,DateUtil.formatDate(DateUtil.getNewDate(),"yyyyMMdd"),30*24*60*60, TimeUnit.SECONDS);
        }
        //渠道当日准入推送的总量
        String redisKeyForAccessCnt= StrUtil.format(REDISKEY_CONSTANT_CHANNEL_MD5_1DAY_CNT, ImmutableMap.of("channel"
                , accessInBo.getChannel(),"accessStep","ACCESS"));
        if(StringUtils.isEmpty(redisTemp.opsForValue().get(redisKeyForAccessCnt))){
            int seconds= DateUtil.getRemainSecondsOneDay(DateUtil.getNewDate());
            redisTemp.opsForValue().set(redisKeyForAccessCnt,"0",seconds, TimeUnit.SECONDS);
        }
        redisTemp.opsForValue().increment(redisKeyForAccessCnt,1);

        //京东借钱 用户近30天首次准入撞库结果
        String redisKeyForAccessResult= StrUtil.format(REDISKEY_CONSTANT_CHANNEL_MD5_30DAY_RESULT, ImmutableMap.of("channel"
                , accessInBo.getChannel(),"MD5",accessInBo.getMd5(),"accessStep","ACCESS"));
        if(StringUtils.isEmpty(redisTemp.opsForValue().get(redisKeyForAccessResult))){
            redisTemp.opsForValue().set(redisKeyForAccessResult,accessResult?"1":"0",30*24*60*60, TimeUnit.SECONDS);
        }

    }


    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }


    private AccessLog insertAccessLog(List<String> type, AccessInBo accessInBo , boolean hasAccess , JSONObject extJsonObject){
        extJsonObject.putAll(
                JSON.parseObject(
                        StringUtils.defaultIfBlank(accessInBo.getAccessExtinfo(), "{}")));
        AccessLog al=new AccessLog();
        AccessStatusEnum statusEnum = hasAccess? AccessStatusEnum.ACCEPTED
                :AccessStatusEnum.REJECT;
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
        accessRecordPushService.pushAccessRecord(al);
        return al ;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        accessServices.forEach(item-> serviceMap.put(item.accessType().name(), item));
    }


}
