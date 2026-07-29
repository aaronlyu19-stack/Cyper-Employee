package cn.caijiajia.channelcore.service.common.access.impl;

import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.common.resp.UserCertificateHashResp;
import cn.caijiajia.channelcore.constants.FlowNodeConstants;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.config.AccessConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.AccessStepEnum;
import cn.caijiajia.channelcore.integration.http.feign.auditcore.AuditApiReq;
import cn.caijiajia.channelcore.integration.http.feign.auditcore.AuditApiReq.InputScene;
import cn.caijiajia.channelcore.integration.http.feign.etunnel.EtunnelDelegator;
import cn.caijiajia.channelcore.integration.http.feign.riskbizcore.RiskBizCoreDelegator;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo.PersistentAccessExtInfoJSON;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo.PersistentAccessExtInfoJSON.PersistentAccessExtInfoJSONBuilder;
import cn.caijiajia.channelcore.service.bo.access.AccessStrategyOutBo;
import cn.caijiajia.channelcore.service.common.access.CallLightAccessKit;
import cn.caijiajia.channelcore.service.common.access.CallLightAccessKit.CallLightOutPut;
import cn.caijiajia.channelcore.service.common.access.WarpIAccessService;
import cn.caijiajia.channelcore.service.common.gray.CustomerCenterGrayService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.config.DefaultStrategyRefusedPropertiesConfig;
import cn.caijiajia.channelcore.service.consts.AccessType;
import cn.caijiajia.channelcore.service.consts.AccessTypeStrategy;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.personas.common.enums.HashTypeEnum;
import cn.caijiajia.personas.common.req.CustomerInfoListReq;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.common.resp.UserHashResp;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static cn.caijiajia.channelcore.enums.Md5TypeEnum.MD5_TYPE_MOBILE;
import static cn.caijiajia.channelcore.service.consts.CommonConsts.IF_ENT_FLG;
import static cn.caijiajia.channelcore.service.consts.CommonConsts.IF_LGT_ENT_FLG;

/**
 * 对接：风险策略 http://wiki.caijj.net/pages/viewpage.action?pageId=164569528
 * 新bizflow流程
 */
@Service
public class AuditCoreAccessServiceImpl implements WarpIAccessService{
	protected final Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;
    @Autowired
    private UserInfoWrapMapper userInfoWrapMapper;
    @Autowired(required=false)
    @Qualifier("redisClientService")
    private RedisClient redisClientService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private Configs configs;
    @Resource(name = "threadPoolTaskExecutorForMarginal")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Resource
	private UserApplyWrapMapper userApplyWrapMapper;
	@Autowired
	private RiskBizCoreDelegator riskBizCoreDelegator;
	@Autowired
	private EtunnelDelegator etunnelDelegator;
	@Autowired
	private CustomerCenterGrayService customerCenterGrayService;
	@Autowired
	private RiskAccountService riskAccountService;
	@Autowired
	private FlowTraceProxyUtil flowTraceProxyUtil;
    @Override
    public AccessType accessType() {
        return AccessType.AUDIT_CORE;
    }

	@Override
	public boolean access(Object... objects) {
		Assert.isTrue((objects != null && objects.length >0 && (objects[0] instanceof AccessInBo)), "入参不合法.");
    	AccessInBo accessInBo = (AccessInBo)objects[0];
		PersistentAccessExtInfoJSONBuilder accessExtInfoJson = PersistentAccessExtInfoJSON.builder();
        JSONObject riskbizCoreResult = new JSONObject();
        JSONObject outPutDate = new JSONObject();
        List<Future<CallLightOutPut>> futures = new ArrayList<>();
        CountDownLatch cdl = asynSubmitCall(futures,accessInBo);
        boolean accessResult = mobMd5ConMobile(riskbizCoreResult,accessExtInfoJson,accessInBo);
		// 根据策略决定是否走重资产撞库
		long costRisk = 0L;
		AuditApiReq req = null;
		if (this.heavyAccessStrategy(accessInBo)) {
			long beginRedisQuer = System.currentTimeMillis();
			// 埋点代理类不能直接调用内部方法
			AuditCoreAccessServiceImpl flowTraceProxyUtilBean = flowTraceProxyUtil.getBean(this.getClass());
			flowTraceProxyUtilBean.argumentAssignmentFredis(accessInBo);
			long costResi = System.currentTimeMillis() - beginRedisQuer ;
			long beginHttpSer = System.currentTimeMillis();
			flowTraceProxyUtilBean.argumentAssignment(accessInBo, accessInBo.getMobile());
			long costHttpSer = System.currentTimeMillis() - beginHttpSer ;
			logger.info(" redisQuer:{} httpSer:{}",costResi,costHttpSer);
			req = AuditApiReq.builder()
					.uid(accessInBo.getUid()).bizSerial(accessInBo.getBizSerialNo())
					.scene(accessInBo.getAccessStep().name().equals(AccessStepEnum.CREDIT_APPLY.name())?InputScene.apply.name():
							InputScene.admit.name()).channel(accessInBo.getChannel()).auditTime(System.currentTimeMillis())
					.facts(accessInBo.getExtInfo())
					.mobile(accessInBo.getMobile()).identificationNo(accessInBo.getIdNo())
					.build();
			long beginRisk = System.currentTimeMillis();
			if(StringUtils.isNotEmpty(accessInBo.getMobile())){
				riskbizCoreResult = riskBizCoreDelegator.auditApiAccess(req);
			}
			costRisk = System.currentTimeMillis() - beginRisk;
			String result = riskbizCoreResult.getString("result");
			if("DEFAULT".equals(result)){
				outPutDate.put(IF_ENT_FLG,accessResult?"1":"0");
				outPutDate.put("if_strategyError_flg", "-1"); // 未执行策略
			}else if ("SUCCESS".equals(result) && riskbizCoreResult.getJSONObject("outs") !=null) {
				outPutDate = riskbizCoreResult.getJSONObject("outs").getJSONObject("OUTPUT")==null
						?riskbizCoreResult.getJSONObject("outs")
						:riskbizCoreResult.getJSONObject("outs").getJSONObject("OUTPUT");
				outPutDate.put("if_strategyError_flg", "0");
			} else {
				outPutDate.put(IF_ENT_FLG, "0");/// 失败默认拒绝
				outPutDate.put("if_strategyError_flg", "1"); // 策略执行异常
			}
			outPutDate.put("bizSerialNo", riskbizCoreResult.getString("bizSerialNo"));
			outPutDate.put("bizType", riskbizCoreResult.getString("bizType"));
			outPutDate.put("desc", riskbizCoreResult.getString("desc"));
			refusedStrategyMap(outPutDate);
		} else {
			logger.warn("channel {} not support heavyAccess by Strategy", accessInBo.getChannel());
		}
		PersistentAccessExtInfoJSON accessExtinfoJson = accessExtInfoJson.costRisk(costRisk)
				.idNoMd5(accessInBo.getIdNoMd5()).inputdata(req).uid(accessInBo.getUid())
				.mobileMd5(accessInBo.getMobileMd5()).name(accessInBo.getName()).userId(accessInBo.getUserId())
				.outputdata(outPutDate).build();
		/////获取轻资产撞库结果
        asynCallLightGet(cdl,futures,accessExtinfoJson, accessInBo);
        accessInBo.setAccessExtinfo(JSON.toJSONString(accessExtinfoJson));
        // 重资产撞库结果
		boolean heavyAccess=StringUtils.isNotBlank(accessExtinfoJson.getOutputdata().getString(IF_ENT_FLG)) &&
				outPutDate.getString(IF_ENT_FLG).equals("1");
		// 轻资产撞库结果
		boolean lightAccess=StringUtils.isNotBlank(accessExtinfoJson.getOutputdata().getString(IF_LGT_ENT_FLG)) &&
				outPutDate.getString(IF_LGT_ENT_FLG).equals("1");
        if (heavyAccess || lightAccess){
			accessResult = true ;
		}
        try {
        	final Boolean redisArgumentAccessResult = accessResult ;
            threadPoolTaskExecutor.execute(() -> {
            	try {
            		redisArgumentProcess(accessInBo,redisArgumentAccessResult);
				} catch (Exception e) {
					logger.warn("异步计算redis异常",e);
				}
            	
			});
		} catch (Exception e) {
			logger.error("异步提交redis计算任务异常",e);
		}
        HttpReqContextLocal.getArgs().put("accessOutPutData",outPutDate);
		return accessResult;
	}

	/**
	 * 重资产撞库策略
	 * 如果未命中策略,默认重资产撞库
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

	@Autowired
	private DefaultStrategyRefusedPropertiesConfig defaultStrategyRefusedPropertiesConfig;
	/**
	 * <strong> 手机号md5转换明文 </strong>
	 * </br>
	 * ① 通过调用etunnel服务转换手机号明文
	 * </br>
	 * ② 如果手机明文不为空无需调用etunnel服务
	 * @param jsonObject 调用撞库服务响应对象
	 * @param accessExtInfoJson 扩展字段持久化对象
	 * @param accessInBo 撞库入参
	 * @return 撞库结果
	 */
    private boolean mobMd5ConMobile(JSONObject jsonObject, PersistentAccessExtInfoJSONBuilder accessExtInfoJson , AccessInBo accessInBo) {
    	String mobile = accessInBo.getMobile();
    	boolean accessResult = false ;
    	if (StringUtils.isBlank(mobile) && StringUtils.isNotEmpty(accessInBo.getMobileMd5())) {
        	long beginEt = System.currentTimeMillis();
        	List<Map<String, String>> etunnelTag = etunnelDelegator
        			.getMobileDecodeData(accessInBo.getMobileMd5().toLowerCase(), "PHN_MD5", "channelcore");
        	accessExtInfoJson.costEtunn(System.currentTimeMillis() - beginEt);
        	/// [{"PHN":"1356***93"}]
        	for (Map<String, String> map : etunnelTag) {
				String phn = map.get("PHN");
				if (StringUtils.isBlank(phn)) continue ;
				mobile = phn ;
			}
        }
        if (StringUtils.isBlank(mobile)) {
            jsonObject.put("result","DEFAULT");
            jsonObject.put("desc","无手机号");
        	logger.info("警告 etunnel channel:{}, mobileMd5:{} 未关联上手机明文",accessInBo.getChannel(),accessInBo.getMobileMd5());
            Object accessResultForNoMobile=configsUtil.getChannelParam(accessInBo.getChannel()).get("accessResultForNoMobile");
			accessResult = (accessResultForNoMobile==null) ?accessResult : (Boolean)accessResultForNoMobile ;
        }
    	//1.是否有明文：手机号，若无，请求etunnel
        accessInBo.setMobile(StringUtils.defaultIfBlank(accessInBo.getMobile(), mobile));
    	return accessResult ;
    }
	
    /**
     * <strong> 异步提交访问 </strong>
     * @param futures
     * @param accessInBo
     * @return
     */
    private CountDownLatch asynSubmitCall(List<Future<CallLightOutPut>> futures , AccessInBo accessInBo) {
    	Map<String,List<String>> channelLightAccessList = configs.getChannelcoreChannelLightAccess();
    	List<String> lightAccessList = channelLightAccessList.get(accessInBo.getChannel());
    	if (lightAccessList == null || lightAccessList.isEmpty()) {
    		logger.warn("渠道未配置轻资产准入列表");
    		return null ;
    	}
        CountDownLatch cdl = new CountDownLatch(lightAccessList.size());
        try {
        	for (String accessChannel : lightAccessList) {
				if (!this.lightAccessStrategy(accessInBo, accessChannel)) {
					logger.warn("accessChannel {} not support lightAccess by Strategy", accessChannel);
					continue;
				}
        		Date submitDate = new Date();
        		futures.add(threadPoolTaskExecutor
        				.submit(new CallLightAccessKit(accessChannel, cdl, submitDate, accessInBo, bankGatewayProxyService)));
			}
		} catch (Exception e) {
			logger.error("访问异常" , e);
			return null ;
		}
    	return cdl ;
    }

	/**
	 * 轻资产撞库策略
	 * 如果未命中策略,默认重资产撞库
	 * @param accessInBo
	 * @return
	 */
	private boolean lightAccessStrategy(AccessInBo accessInBo, String fundName) {
		AccessStrategyOutBo accessStrategyOutBo = accessInBo.getAccessStrategyOutBo();
		if (accessStrategyOutBo != null && CollectionUtils.isNotEmpty(accessStrategyOutBo.getAccessModes())) {
			AccessStrategyOutBo.AccessMode mode = accessStrategyOutBo.getAccessModes().stream()
					.filter(accessMode -> AccessTypeStrategy.LIGHT_ACCESS.getCode().equals(accessMode.getAccessType()))
					.filter(accessMode -> fundName.equals(accessMode.getFundName()))
					.findFirst().orElse(null);
			if (mode == null) {
				return false;
			}
		}
		return true;
	}
    
    private void asynCallLightGet (CountDownLatch cdl, List<Future<CallLightOutPut>> futures, PersistentAccessExtInfoJSON accessExtInfoJson, AccessInBo accessInBo) {
    	final String callLightErrorKey = "if_callLightError_flg";
    	JSONObject outPutDate = (accessExtInfoJson.getOutputdata() == null)? new JSONObject():accessExtInfoJson.getOutputdata();
        List<String> passLightAccess = new ArrayList<>();
        long beginLightTime = System.currentTimeMillis() ;
		ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(accessInBo.getChannel());
		AccessConfig accessConfig = channelConfig.getAccessConfig();
		Integer accessTimeOut = accessConfig.getAccessTimeOut();
		try {
        	do {
				if (cdl == null) break ;
				long awaitTime = accessExtInfoJson.getCostRisk() > accessTimeOut ? 100
	        			: (accessTimeOut - accessExtInfoJson.getCostRisk());   ///总撞库耗时控制在 1500毫秒
	 		    boolean awaitLock = cdl.await(awaitTime, TimeUnit.MILLISECONDS);
	 		    if (!awaitLock) {
	 				outPutDate.put(callLightErrorKey, "1");
	 				logger.warn("调用时间超过 {} 毫秒 idmd5:{}",awaitTime , accessExtInfoJson.getMobileMd5());
	 		    } else outPutDate.put(callLightErrorKey, "0");
	 		    buildAsynCallLightReult(futures, passLightAccess, awaitLock);
			} while (false);
 		} catch (Exception e) {
 			outPutDate.put(callLightErrorKey, "1");
 			logger.error("任务被终止." ,e);
 		}
        if (passLightAccess.isEmpty()) {
        	outPutDate.put(IF_LGT_ENT_FLG, "0");
        } else outPutDate.put(IF_LGT_ENT_FLG, "1");
        try {//////// 轻资产校验是否实名，避免存量交易用户覆盖
        	if(!passLightAccess.isEmpty()) {/// 轻资产通过
        		UserCertificateHashResp userCertificateResp = customerCenterGrayService.getUserCertificateHashByMd5(
        				accessInBo.getChannel(),accessExtInfoJson.getIdNoMd5(), "certificateNo",accessInBo.getUid());
        		if (userCertificateResp == null && StringUtils.isNotBlank(accessExtInfoJson.getMobileMd5())) 
        			userCertificateResp = customerCenterGrayService.getUserCertificateHashByMd5(accessInBo.getChannel(),accessExtInfoJson.getMobileMd5(), "mobile",accessInBo.getUid());
            	if (userCertificateResp != null) {
            		outPutDate.put("if_lgt_ent_flg", "0");
            		outPutDate.put("if_real_name", "1");
            		if ( StringUtils.isNotBlank(accessExtInfoJson.getMobileMd5() ) 
            				&& !userCertificateResp.getMobileHash().equals(accessExtInfoJson.getMobileMd5() )) 
            			logger.info("警告,还呗实名信息手机号于渠道传入不一致  c_m:{} h_m:{} " , accessExtInfoJson.getMobileMd5() ,userCertificateResp.getMobileHash());
            		if ( StringUtils.isNotBlank(accessExtInfoJson.getIdNoMd5() ) 
            				&& !userCertificateResp.getCertificateNoHash().equals(accessExtInfoJson.getIdNoMd5() )) 
            			logger.info("警告,还呗实名信息身份证于渠道传入不一致  c_idcard:{} h_idcard:{} " , accessExtInfoJson.getIdNoMd5() ,userCertificateResp.getCertificateNoHash());
            	}
        	}
        } catch (Exception e) {
            logger.warn("card#getUserCertificateHashByMd5异常.idNoMd5={}",accessExtInfoJson.getIdNoMd5(), e);
        }
        outPutDate.put("lightList", passLightAccess);
        accessExtInfoJson.setOutputdata(outPutDate);
        accessExtInfoJson.setCostLight(System.currentTimeMillis() - beginLightTime);
    }

	private void buildAsynCallLightReult(List<Future<CallLightOutPut>> futures, List<String> passLightAccess,
			boolean awaitLock) {
		for (Future<CallLightOutPut> future : futures) {
			CallLightOutPut output = null ;
			try {
				if (!awaitLock)
				     output = future.get(10 , TimeUnit.MILLISECONDS);
				else output = future.get();
			} catch (Exception e) {
				logger.warn("当前任务未处理完成,已超时忽略." , e);
				continue ;
			}
			if (output.getAccessResult()) 
				passLightAccess.add(output.getLightBank());
		}
	}
    
	private void refusedStrategyMap (JSONObject outputdata) {
		if (outputdata == null) return;
		if (StringUtils.isBlank(outputdata.getString("if_ent_flg"))) return ;
		String ifentflg = outputdata.getString("if_ent_flg") ;
		if ("1".equals(ifentflg)) return ;
		String addcode = outputdata.getString("add_code");
		if (StringUtils.isBlank(addcode))return ;
		/////提取配置表
		List<String> strategyRefused = defaultStrategyRefusedPropertiesConfig.getAddcode();
		List<String> addcodeList = Arrays.asList(addcode.split(","));
		String outPutCode = "";
		for (int i = 0 ; (addcodeList != null && i < addcodeList.size()) ; i++)
		{
			String addCodeStr = addcodeList.get(i);
			if (addCodeStr.lastIndexOf("DAPI") >= 0) {
				outPutCode = addCodeStr ;
				break ;
			}
		}
		////
		String strategyRefusedKeyMsg = null ;
		for (int i = 0 ; (strategyRefused != null && i < strategyRefused.size()) ; i++)
		{
			if (StringUtils.isNotBlank(strategyRefusedKeyMsg)) 
				break ; 
			String strategyRefusedList = strategyRefused.get(i);
			String strategyRefusedKey = strategyRefusedList.split("\\|")[0];
			String strategyRefusedValue = strategyRefusedList.split("\\|")[1];
			List<String> strategyReusedMap = Arrays.asList(strategyRefusedValue.split(","));
			for(int index = 0 ; (strategyReusedMap != null && index < strategyReusedMap.size()) ; index++) {
				String strategy = strategyReusedMap.get(index);
				if (outPutCode.equals(strategy)) {
					strategyRefusedKeyMsg = strategyRefusedKey;
					break;
				}
			}
		}
		if (StringUtils.isBlank(strategyRefusedKeyMsg)) 
			logger.info("当前 addcode:{} 未匹配到 map:{}" ,addcode,JSON.toJSONString(strategyRefused));
		outputdata.put("refusedMsg", strategyRefusedKeyMsg);
		HttpReqContextLocal contextLocal = HttpReqContextLocal.get();
		if (contextLocal != null) {
			contextLocal.refreshArgument("refusedMsg", strategyRefusedKeyMsg);
		}
	}
	///// 渠道近一分钟准入撞库次数
	public static final String REDISKEY_CONSTANT_ACESS_CHANNEL_COUNTER_1M = "channelcore:access:{channel}:{MD5}:counter";
	///// MD5近一分钟准入撞库渠道来源
	public static final String REDISKEY_CONSTANT_ACCESS_MD5_COUNTER_SOURCE_1M = "channelcore:access:{MD5}:counter:source";
	///// 渠道MD5最近一次24小时准入撞库结果
	public static final String REDISKEY_CONSTANT_ACCESS_CHANNEL_MD5_RESULT_24H = "channelcore:access:{channel}:{MD5}:result";
	///// 渠道MD5最近一次30天撞库结果
	public static final String REDISKEY_CONSTANT_CHANNEL_MD5_30DAY_LOG = "channelcore:{channel}:{MD5}:{accessStep}:30daylog";
    //进件撞库环节_渠道从当日凌晨0点至当前时点推送的总量
    private static final String REDISKEY_CONSTANT_CHANNEL_MD5_1DAY_CNT = "channelcore:{channel}:{accessStep}:1day_cnt";

	/**
	 * <strong> redis参数计算 </strong>
	 * @param accessInBo
	 * @param accessResult
	 */
	private void redisArgumentProcess(AccessInBo accessInBo , boolean accessResult) {
		Map<String,Object> costMapLog = new HashMap<>();
		long totalCost = System.currentTimeMillis();
		DefaultStringRedisTemplate redisTemp = (DefaultStringRedisTemplate)
        		                              redisClientService.getRedisOps();
		if(accessInBo.getAccessStep().name().equals(AccessStepEnum.ACCESS.name())
				&& !isAccessInputOfflineGrayChannel(accessInBo.getChannel())) {
			//////// 渠道近一分钟准入撞库次数
			long beginRediscounterKey = System.currentTimeMillis();
			String channelCounterkey = StrUtil.format(REDISKEY_CONSTANT_ACESS_CHANNEL_COUNTER_1M, ImmutableMap.of("channel"
					, accessInBo.getChannel(),"MD5",accessInBo.getMd5()));
			if(!redisTemp.hasKey(channelCounterkey).booleanValue()) {
				redisTemp.boundValueOps(channelCounterkey).set("1", 60, TimeUnit.SECONDS);
			} else redisTemp.boundValueOps(channelCounterkey).increment(1);
			costMapLog.put("channelCounterkey", System.currentTimeMillis() - beginRediscounterKey);
			//////// MD5最近一分钟准入撞库渠道来源
			long beginRediscounterMd5key = System.currentTimeMillis();
			String channelCounterMd5key = StrUtil.format(REDISKEY_CONSTANT_ACCESS_MD5_COUNTER_SOURCE_1M, ImmutableMap.of("MD5"
					, accessInBo.getMd5()));
			String channelCounterMd5Value = redisTemp.boundValueOps(channelCounterMd5key).get();
			List<String> channelCounterMd5ValueList = Convert.toList(String.class,channelCounterMd5Value);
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
					, accessInBo.getChannel(),"MD5",accessInBo.getMd5()));
			long expireChannelMD5resultkey = redisTemp.boundValueOps(channelMD5resultkey).getExpire();
			redisTemp.boundValueOps(channelMD5resultkey).set((accessResult)?"ACCEPTED":"REJECT" ,
					(expireChannelMD5resultkey < 1) ? 60 * 60 * 24 : expireChannelMD5resultkey, TimeUnit.SECONDS);
			costMapLog.put("mD5resultkey", System.currentTimeMillis() - beginRedisMD5resultkey);
		}

		//进件环节参数加工
        if(AccessStepEnum.CREDIT_APPLY.name().equals(accessInBo.getAccessStep().name())) {
            //渠道当日进件推送的总量
            String redisKeyForCreditCnt= StrUtil.format(REDISKEY_CONSTANT_CHANNEL_MD5_1DAY_CNT, ImmutableMap.of("channel"
                    , accessInBo.getChannel(),"accessStep","CREDIT_APPLY"));
            if(StringUtils.isEmpty(redisTemp.opsForValue().get(redisKeyForCreditCnt))){
                int seconds= cn.caijiajia.channelcore.utils.DateUtil.getRemainSecondsOneDay(cn.caijiajia.channelcore.utils.DateUtil.getNewDate());
                redisTemp.opsForValue().set(redisKeyForCreditCnt,"0",seconds, TimeUnit.SECONDS);
            }
            redisTemp.opsForValue().increment(redisKeyForCreditCnt,1);
        }

		////////////渠道MD5最近一次30天撞库结果
		long beginJsonPathAnalysis = System.currentTimeMillis();
		String addCode = Optional.ofNullable(JSONUtil.getByPath(JSONUtil.parse(accessInBo.getAccessExtinfo()), "$.outputdata.add_code"))
		                          .map(Object::toString).orElse("");
		costMapLog.put("jsonPathAnalysis", System.currentTimeMillis() - beginJsonPathAnalysis);
		
		long beginRedisMD5day30LogKey = System.currentTimeMillis();
		String channelMD5day30LogKey = StrUtil.format(REDISKEY_CONSTANT_CHANNEL_MD5_30DAY_LOG, ImmutableMap.of("channel"
				, accessInBo.getChannel(),"MD5",accessInBo.getMd5(),"accessStep",accessInBo.getAccessStep()));
		long expirechannelMD5day30LogKey = redisTemp.boundValueOps(channelMD5day30LogKey).getExpire();
		String value = StrUtil.format("{}_{}_{}", DateUtil.format(DateUtil.date(), "yyyyMMdd") ,
				(accessResult ? "1" : "0"), addCode);
		redisTemp.boundValueOps(channelMD5day30LogKey).set(value, 
				(expirechannelMD5day30LogKey < 1) ? 60 * 60 * 24 * 30 : expirechannelMD5day30LogKey, TimeUnit.SECONDS);
		costMapLog.put("mD5day30LogKey", System.currentTimeMillis() - beginRedisMD5day30LogKey);
		String strJson = JSON.toJSONString(costMapLog) ;
		logger.info("总耗时:{} , {}",System.currentTimeMillis() - totalCost , strJson);
	}

	/**
	 * 补充redis相关输入项
	 * @param accessInBo 撞库输入项
	 */
	@FlowNode(nodeId = FlowNodeConstants.ACCESS_REDIS, contextSourceType = ContextSourceType.METHOD_PARAM)
	public void argumentAssignmentFredis(AccessInBo accessInBo) {
		Map<String,Object> costMapLog = new HashMap<>();
		DefaultStringRedisTemplate redisTemp = (DefaultStringRedisTemplate)
                                                  redisClientService.getRedisOps();
		//11-21灰度下线一批撞库输入项
		if(!isAccessInputOfflineGrayChannel(accessInBo.getChannel())){
			//// 渠道24小时最新准入撞库结果
			long beginRedisMD5resultkey = System.currentTimeMillis();
			String channelMD5resultkey = StrUtil.format(REDISKEY_CONSTANT_ACCESS_CHANNEL_MD5_RESULT_24H, ImmutableMap.of("channel"
					, accessInBo.getChannel(),"MD5",accessInBo.getMd5()));
			String accessResult = redisTemp.boundValueOps(channelMD5resultkey).get();
			putFacts(accessInBo.getExtInfo(),"api_appen_audit_access_admin_newresult24h", StringUtils.defaultIfBlank(accessResult, ""),accessInBo.getChannel());
			costMapLog.put("channelMD5resultkey", System.currentTimeMillis() - beginRedisMD5resultkey);
			//// 渠道近一分钟准入撞库次数
			long beginRedisCounterkey = System.currentTimeMillis();
			String channelCounterkey = StrUtil.format(REDISKEY_CONSTANT_ACESS_CHANNEL_COUNTER_1M, ImmutableMap.of("channel"
					, accessInBo.getChannel(),"MD5",accessInBo.getMd5()));
			String increment = redisTemp.boundValueOps(channelCounterkey).get();
			putFacts(accessInBo.getExtInfo(),"api_appen_audit_access_admin_current_counter1m", StringUtils.defaultIfBlank(increment, "0"),accessInBo.getChannel());
			costMapLog.put("channelCounterkey", System.currentTimeMillis() - beginRedisCounterkey);
			//// MD5最近一分钟准入撞库渠道来源（排除当前渠道）
			long beginRedisCounterMd5key = System.currentTimeMillis();
			String channelCounterMd5key = StrUtil.format(REDISKEY_CONSTANT_ACCESS_MD5_COUNTER_SOURCE_1M, ImmutableMap.of("MD5"
					, accessInBo.getMd5()));
			String channelCounterMd5Value = redisTemp.boundValueOps(channelCounterMd5key).get();
			List<String> channelCounterMd5ValueList = Convert.toList(String.class,channelCounterMd5Value);
			channelCounterMd5ValueList.remove(accessInBo.getChannel());
			putFacts(accessInBo.getExtInfo(),"api_appen_audit_access_admin_counter_source1m", StringUtils
					.defaultIfBlank(StringUtils.join(channelCounterMd5ValueList,","), ""),accessInBo.getChannel());
			costMapLog.put("channelCounterMd5key", System.currentTimeMillis() - beginRedisCounterMd5key);
		}

		//////////////////////////////渠道MD5最近一次30天撞库结果
		/////渠道MD5最近一次30天撞库结果[ 准入撞库]
		long beginRedisMD5day30LogAccessKey = System.currentTimeMillis();
		String channelMD5day30LogAccessKey = StrUtil.format(REDISKEY_CONSTANT_CHANNEL_MD5_30DAY_LOG, ImmutableMap.of("channel"
				, accessInBo.getChannel(),"MD5",accessInBo.getMd5(),"accessStep","ACCESS"));
		String channelMD5day30LogAccessValue = StringUtils.defaultIfBlank(redisTemp.boundValueOps(channelMD5day30LogAccessKey).get()," _ _ ");
		String[] cm30lav = channelMD5day30LogAccessValue.split("_") ;
		String channelMD5day30LogAccessValueTime = cm30lav.length > 0 ? cm30lav[0]:null;
		accessInBo.getExtInfo().put("api_appen_audit_access_admin_lastime30days", StringUtils.defaultIfBlank(channelMD5day30LogAccessValueTime, ""));
		String channelMD5day30LogAccessValueResult = cm30lav.length > 1 ? cm30lav[1]:null; 
		accessInBo.getExtInfo().put("api_appen_audit_access_admin_lastresult30days", StringUtils.defaultIfBlank(channelMD5day30LogAccessValueResult, ""));
		String channelMD5day30LogAccessValueReason = cm30lav.length > 2 ? cm30lav[2]:null;
		putFacts(accessInBo.getExtInfo(),"api_appen_audit_access_admin_lastreason30days", StringUtils.defaultIfBlank(channelMD5day30LogAccessValueReason, ""),accessInBo.getChannel());
		costMapLog.put("channelMD5day30LogAccessKey", System.currentTimeMillis() - beginRedisMD5day30LogAccessKey);
		/////渠道MD5最近一次30天撞库结果[ 进件撞库]
		long beginRedisMD5day30LogCreditKey = System.currentTimeMillis();
		String channelMD5day30LogCreditKey = StrUtil.format(REDISKEY_CONSTANT_CHANNEL_MD5_30DAY_LOG, ImmutableMap.of("channel"
				, accessInBo.getChannel(),"MD5",accessInBo.getMd5(),"accessStep","CREDIT_APPLY"));
		String channelMD5day30LogCreditValue = StringUtils.defaultIfBlank(redisTemp.boundValueOps(channelMD5day30LogCreditKey).get()," _ _ ");
		String[] cm30lcv = channelMD5day30LogCreditValue.split("_") ;
		String channelMD5day30LogCreditTime = cm30lcv.length > 0 ? cm30lcv[0]:null;
		accessInBo.getExtInfo().put("api_appen_audit_apply_admin_lasttime30days", StringUtils.defaultIfBlank(channelMD5day30LogCreditTime, ""));
		String channelMD5day30LogCreditValueResult = cm30lcv.length > 1 ? cm30lcv[1]:null;
		putFacts(accessInBo.getExtInfo(),"api_appen_audit_apply_admin_lastresult30days", StringUtils.defaultIfBlank(channelMD5day30LogCreditValueResult, ""),accessInBo.getChannel());
		String channelMD5day30LogCreditValueReason = cm30lcv.length > 2 ? cm30lcv[2]:null;
		putFacts(accessInBo.getExtInfo(),"api_appen_audit_apply_admin_lastreason30days", StringUtils.defaultIfBlank(channelMD5day30LogCreditValueReason, ""),accessInBo.getChannel());
		costMapLog.put("channelMD5day30LogCreditKey", System.currentTimeMillis() - beginRedisMD5day30LogCreditKey);
		String strJson = JSON.toJSONString(costMapLog) ;
		logger.info("{}",strJson);
	}
	
	/**
	 * <strong>参数赋值</strong>
	 * 
	 * @param accessInBo 访问入参
	 * @param mobile 手机号
	 */
	@FlowNode(nodeId = FlowNodeConstants.ACCESS_INPUT, contextSourceType = ContextSourceType.METHOD_PARAM)
	public void argumentAssignment(AccessInBo accessInBo, String mobile) {
        List<CustomerInfoRes> infoResList =null;
        if(StringUtils.isNotEmpty(mobile)){
            CustomerInfoListReq infoReq = CustomerInfoListReq.builder()
                    .mobiles(Lists.newArrayList(mobile)).queryAllStatus(true).build();
            infoResList = customerCenterGrayService.queryCustomerInfoList(accessInBo.getChannel(),infoReq);
        }
		String uidTOidNo = "";
		String userClosed = "0";
		String userName = accessInBo.getName();
		String hbUserName="";
		String uidUserBlock = "0";
		String apiUserApplyDatetime="";
		CustomerInfoRes infoRes = null;
		for (int index = 0 ;(infoResList != null && index < infoResList.size()); index++) {
			CustomerInfoRes customerinfo = infoResList.get(index);
			logger.info(" uid:{} cid:{} id:{} cm:{} mobile:{} cname:{} name:{} status:{}", customerinfo.getUid(),
					accessInBo.getIdNo(), customerinfo.getIdentificationNo(), mobile, customerinfo.getMobile()
					, accessInBo.getName(), customerinfo.getName(), customerinfo.getStatus());
			if("CLOSED".equals(customerinfo.getStatus())){
				userClosed = "1";// 手机号有过注销记录
			}else{
				infoRes = customerinfo;
			}
		}
		if (infoRes != null) {
			uidTOidNo = infoRes.getIdentificationNo();
			accessInBo.setUid(infoRes.getUid());
			hbUserName = infoRes.getName();
		}
        UserInfo userInfo =null;
		if(StringUtils.isNotEmpty(mobile)){
            userInfo = userInfoWrapMapper.queryByMobile(mobile);
            if(userInfo!=null){
				accessInBo.setUid(userInfo.getUid());
				//根据 API uid 查询审完时间
				UserApply userApply=userApplyWrapMapper.getUserApplyByUid(userInfo.getUid());
				if(userApply!=null && userApply.getCreatedAt()!=null){
					apiUserApplyDatetime= DateUtil.format(userApply.getCreatedAt(),"yyyy-MM-dd HH:mm:ss");
				}
			}
        }
		//用户API审完时间
		accessInBo.getExtInfo().put("api_user_apply_datetime", apiUserApplyDatetime);
		///// 用户是否被管制
		if (StringUtils.isNotBlank(accessInBo.getUid())) {
			List<RiskAccountBlockCodeBO> blockCodeBOList = riskAccountService.queryRiskAccountBlockCodeList(accessInBo.getUid());
			uidUserBlock = CollectionUtils.isNotEmpty(blockCodeBOList) ? "1" : "0";
		}
		// 0:未注册   1:已注册
		String registered = (userInfo == null) ? "0" : "1";
		//用户注销标签
		accessInBo.getExtInfo().put("if_userClosed_flg", userClosed);
		//通过手机号查询还呗对应身份证号
		putFacts(accessInBo.getExtInfo(),"uidTOidNo", StringUtils.defaultIfBlank(uidTOidNo, ""),accessInBo.getChannel());
		//添加渠道方身份证md5
		accessInBo.getExtInfo().put("idNoMd5", StringUtils.defaultIfBlank(accessInBo.getIdNoMd5(), ""));
		//用户注册标签
		accessInBo.getExtInfo().put("if_userRegistered_flg", registered);
		//用户姓名
        if("PPD".equals(accessInBo.getChannel()) && StringUtils.isEmpty(userName)){
            userName=hbUserName;
        }
		accessInBo.getExtInfo().put("userName", StringUtils.defaultIfBlank(userName, ""));
		//用户姓名长度
		accessInBo.getExtInfo().put("userNameLength", StringUtils.isEmpty(userName) ? "0" : String.valueOf(userName.length()));
		// [手机号Md5] 可为空 默认""
		accessInBo.getExtInfo().put("mobileMd5",StringUtils.isEmpty(mobile)?"":MD5Util.md5Hex(mobile));
		//[还呗注册的姓名] 可为空 默认“”
		accessInBo.getExtInfo().put("huanbeiUserName", StringUtils.defaultIfBlank(hbUserName, ""));
		// 身份证有效期开始日期
		accessInBo.getExtInfo().put("idCardStartDate", accessInBo.getExtInfo().get("idCardStartDate")==null?"":accessInBo.getExtInfo().get("idCardStartDate"));
		// 身份证有效期结束日期
		accessInBo.getExtInfo().put("idCardEndDate", accessInBo.getExtInfo().get("idCardEndDate")==null?"":accessInBo.getExtInfo().get("idCardEndDate"));
		// [百融]二级渠道id
		putFacts(accessInBo.getExtInfo(),"agentId",accessInBo.getExtInfo().get("agentId")==null?"":accessInBo.getExtInfo().get("agentId"),accessInBo.getChannel());
		// [百融]二级渠道名称
		accessInBo.getExtInfo().put("agentName",accessInBo.getExtInfo().get("agentName")==null?"":accessInBo.getExtInfo().get("agentName"));
		//手机品牌
		putFacts(accessInBo.getExtInfo(),"mobileBrand",accessInBo.getExtInfo().get("mobileBrand")==null?"":accessInBo.getExtInfo().get("mobileBrand"),accessInBo.getChannel());
		//手机型号
		putFacts(accessInBo.getExtInfo(),"mobileModel",accessInBo.getExtInfo().get("mobileModel")==null?"":accessInBo.getExtInfo().get("mobileModel"),accessInBo.getChannel());
		//教育
		putFacts(accessInBo.getExtInfo(),"education",accessInBo.getExtInfo().get("education")==null?"":accessInBo.getExtInfo().get("education"),accessInBo.getChannel());
		//婚姻
		putFacts(accessInBo.getExtInfo(),"marriage",accessInBo.getExtInfo().get("marriage")==null?"":accessInBo.getExtInfo().get("marriage"),accessInBo.getChannel());
		//百融 pid
		accessInBo.getExtInfo().put("api_appen_audit_bryc_pid",accessInBo.getExtInfo().get("api_appen_audit_bryc_pid")==null?"":accessInBo.getExtInfo().get("api_appen_audit_bryc_pid") );
        //uid是否被管制
		accessInBo.getExtInfo().put("api_appen_audit_uid_userBlock", StringUtils.defaultIfBlank(uidUserBlock, ""));
		///// 通过身份证md5获取实名信息
		if (accessInBo.getAccessStep().name().equals(AccessStepEnum.ACCESS.name())) {
            UserCertificateHashResp userCertificateResp = null;
			UserHashResp userHashResp= null;
            String idNoMd5=accessInBo.getIdNoMd5();
            try {
            	if(configsUtil.ifSwitch("personas_getUserHashByMd5",StringUtils.isEmpty(idNoMd5)?null:idNoMd5.substring(idNoMd5.length()-1))){
					// 身份证MD5不为空，使用身份证MD5查询
					if(StringUtils.isNotBlank(idNoMd5)){
						userHashResp = customerCenterGrayService.getUserHashByMd5(accessInBo.getChannel(),idNoMd5, HashTypeEnum.CERTIFICATE_NO_MD5.getType(),null);
					}else {
						// 身份证MD5为空，使用手机后MD5查询
						userHashResp = customerCenterGrayService.getUserHashByMd5(accessInBo.getChannel(),accessInBo.getMobileMd5(),MD5_TYPE_MOBILE.getCode(),null);
					}
				}
            } catch (Exception e) {
                logger.warn("personas#getUserHashByMd5异常.idNoMd5={}",idNoMd5, e);
            }
            if(userHashResp != null){
                accessInBo.setIdNo(userHashResp.getCertificateNo());
            }else {
                try {
					// 身份证MD5不为空，使用身份证MD5查询
					if(StringUtils.isNotBlank(idNoMd5)){
						userCertificateResp = customerCenterGrayService.getUserCertificateHashByMd5(
								accessInBo.getChannel(),accessInBo.getIdNoMd5(), "certificateNo",accessInBo.getUid());
					}else{
						// 身份证MD5为空，使用手机后MD5查询
						userCertificateResp = customerCenterGrayService.getUserCertificateHashByMd5(
								accessInBo.getChannel(),accessInBo.getMobileMd5(), MD5_TYPE_MOBILE.getCode(),accessInBo.getUid());
					}
                } catch (Exception e) {
                    logger.warn("card#getUserCertificateHashByMd5异常.idNoMd5={}",idNoMd5, e);
                }
                if (userCertificateResp != null) {
                    accessInBo.setIdNo(userCertificateResp.getCertificateNo());
                    if (StringUtils.isNotBlank(accessInBo.getMobile())&&!accessInBo.getMobile().equals(userCertificateResp.getMobile()))
                        logger.info("警告!身份证已实名 uid:{} cm:{} mobile:{} idNoMd5:{}", accessInBo.getUid(), accessInBo.getMobile(),
                                userCertificateResp.getMobile(), idNoMd5);
                }
            }
        }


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
