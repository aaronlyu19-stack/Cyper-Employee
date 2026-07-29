package cn.caijiajia.channelcore.service.common.access.impl;

import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.common.resp.UserCertificateHashResp;
import cn.caijiajia.channelcore.service.common.gray.CustomerCenterGrayService;
import cn.caijiajia.channelcore.entity.config.AccessConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo.PersistentAccessExtInfoJSON;
import cn.caijiajia.channelcore.service.bo.access.AccessStrategyOutBo;
import cn.caijiajia.channelcore.service.common.access.CallLightAccessKit;
import cn.caijiajia.channelcore.service.common.access.CallLightAccessKit.CallLightOutPut;
import cn.caijiajia.channelcore.service.common.access.WarpIAccessService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.AccessType;
import cn.caijiajia.channelcore.service.consts.AccessTypeStrategy;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@Service
public class LightAccessServiceImpl implements WarpIAccessService {
	protected final Logger logger = LoggerFactory.getLogger(getClass());
	public static final Long ZERO = 0l;
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;
    @Resource
    private Configs configs;
    @Resource(name = "threadPoolTaskExecutorForMarginal")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
	@Autowired
    private CustomerCenterGrayService customerCenterGrayService;
	@Autowired
	private ConfigsUtil configsUtil;
    
	@Override
	public AccessType accessType() {
		return AccessType.LIGHT_ACCESS;
	}

	@Override
	public boolean access(Object... objects) {
		boolean accessResult = false ;
		Assert.isTrue( ( objects != null && objects.length >0 && (objects[0] instanceof AccessInBo)), "入参不合法.");
    	AccessInBo accessInBo = (AccessInBo) objects[0];
    	Map<String,List<String>> channelLightAccessList = configs.getChannelcoreChannelLightAccess();
    	List<String> lightAccessList = channelLightAccessList.get(accessInBo.getChannel());
    	if (lightAccessList == null || lightAccessList.isEmpty()) {
    		logger.error("警告,渠道未配置轻资产准入列表");
    		return false ;
    	}
        CountDownLatch cdl = new CountDownLatch(lightAccessList.size());
        List<Future<CallLightOutPut>> futures = new ArrayList<>();
        JSONObject outPutDate = new JSONObject();
        outPutDate.put("if_ent_flg","0");outPutDate.put("if_strategyError_flg","-1");
        outPutDate.put("if_lgt_ent_flg","0");outPutDate.put("add_code","");outPutDate.put("refusedMsg","资质不符");
        try {
        	for (String accessChannel : lightAccessList) {
				if (!this.lightAccessStrategy(accessInBo, accessChannel)) {
					logger.warn("accessChannel {} not support lightAccess by Strategy", accessChannel);
					continue;
				}
        		Date submitDate = new Date();
        		futures.add(threadPoolTaskExecutor
        				.submit(new CallLightAccessKit(accessChannel,cdl,submitDate,accessInBo,bankGatewayProxyService)));
			}
		} catch (Exception e) {
			logger.error("访问异常" , e);
			return false ;
		}
        long beginLightTime = System.currentTimeMillis() ;
        List<String> passLightAccess = new ArrayList<>();
        try {
			ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(accessInBo.getChannel());
			AccessConfig accessConfig = channelConfig.getAccessConfig();
			boolean awaitLock = cdl.await(accessConfig.getAccessTimeOut(),TimeUnit.MILLISECONDS);
			if (!awaitLock) {
				outPutDate.put("if_callLightError_flg", "1");
				logger.warn("调用时间超过1500毫秒 {} idmd5:{}",accessInBo.getChannel(),accessInBo.getIdNoMd5());
			}
			accessResult = buildResult(accessResult, futures, passLightAccess, awaitLock); 
		} catch (Exception e) {
			outPutDate.put("if_callLightError_flg", "1");
			logger.error("任务被终止." ,e);
		}
        outPutDate.put("lightList", passLightAccess);
        if (accessResult) {
        	outPutDate.put("if_lgt_ent_flg", "1");
        	outPutDate.remove("refusedMsg");
        } 
        try {//////// 轻资产校验是否实名，避免存量交易用户覆盖
        	if(accessResult) {/// 轻资产通过
        		UserCertificateHashResp userCertificateResp = customerCenterGrayService.getUserCertificateHashByMd5(
                        accessInBo.getChannel(),accessInBo.getIdNoMd5(), "certificateNo", accessInBo.getUid());
        		if (userCertificateResp == null && StringUtils.isNotBlank(accessInBo.getMobileMd5())) 
        			userCertificateResp = customerCenterGrayService.getUserCertificateHashByMd5(accessInBo.getChannel(),accessInBo.getMobileMd5(), "mobile",accessInBo.getUid());
        		
            	if (userCertificateResp != null) {
            		outPutDate.put("if_lgt_ent_flg", "0");
            		outPutDate.put("refusedMsg", "资质不符");
            		outPutDate.put("if_real_name", "1");
            		accessResult = false ;
            		if ( StringUtils.isNotBlank(accessInBo.getMobileMd5() ) 
            				&& !userCertificateResp.getMobileHash().equals(accessInBo.getMobileMd5())) 
            			logger.info("警告,还呗实名信息手机号于渠道传入不一致  c_m:{} h_m:{} " , accessInBo.getMobileMd5(),userCertificateResp.getMobileHash());
            		if ( StringUtils.isNotBlank(accessInBo.getIdNoMd5() ) 
            				&& !userCertificateResp.getCertificateNoHash().equals(accessInBo.getIdNoMd5() )) 
            			logger.info("警告,还呗实名信息身份证于渠道传入不一致  c_idcard:{} h_idcard:{} " , accessInBo.getIdNoMd5() ,userCertificateResp.getCertificateNoHash());
            		accessInBo.setUid(StringUtils.defaultIfBlank(accessInBo.getUid(), userCertificateResp.getUid()));
            	}
        	}
        } catch (Exception e) {
            logger.warn("card#getUserCertificateHashByMd5异常.idNoMd5={}",accessInBo.getIdNoMd5(), e);
        }
        HttpReqContextLocal contextLocal = HttpReqContextLocal.get();
		if (contextLocal != null) {
			if(!accessResult) contextLocal.refreshArgument("refusedMsg", outPutDate.getString("refusedMsg"));
			HttpReqContextLocal.getArgs().put("accessOutPutData",outPutDate);
		}
        PersistentAccessExtInfoJSON accessExtInfoJson = PersistentAccessExtInfoJSON.builder().costEtunn(ZERO).costRisk(ZERO)
                .idNoMd5(accessInBo.getIdNoMd5()).inputdata(null).uid(accessInBo.getUid()).costLight(System.currentTimeMillis() - beginLightTime)
                .mobileMd5(accessInBo.getMobileMd5()).name(accessInBo.getName()).userId(accessInBo.getUserId())
                .outputdata(outPutDate).build();
        accessInBo.setAccessExtinfo(JSON.toJSONString(accessExtInfoJson));
		return accessResult;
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

	private boolean buildResult(boolean accessResult, List<Future<CallLightOutPut>> futures,
			List<String> passLightAccess, boolean awaitLock) {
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
			///只要有一个轻资产渠道撞库通过就通过
			if (output.getAccessResult() && !accessResult)
				accessResult = true;
			if (output.getAccessResult()) 
				passLightAccess.add(output.getLightBank());
		}
		return accessResult;
	}
	
}
