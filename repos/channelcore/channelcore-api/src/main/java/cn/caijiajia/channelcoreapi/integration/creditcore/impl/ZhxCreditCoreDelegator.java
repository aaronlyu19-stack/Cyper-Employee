package cn.caijiajia.channelcoreapi.integration.creditcore.impl;

import cn.caijiajia.channelcoreapi.config.ShuheVpcEgressConfig;
import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.creditcore.CreditName;
import cn.caijiajia.channelcoreapi.domain.creditcore.CreditDataCollectBO;
import cn.caijiajia.channelcoreapi.domain.creditcore.CreditPushBO;
import cn.caijiajia.channelcoreapi.domain.creditcore.LbsCreditBO;
import cn.caijiajia.channelcoreapi.integration.BaseZhxDelegator;
import cn.caijiajia.channelcoreapi.integration.creditcore.ICreditCoreDelegator;
import cn.caijiajia.channelcoreapi.integration.egressgateway.EgressGwFeignClient;
import cn.caijiajia.creditcore.common.constant.CreditCollectStatusEnum;
import cn.caijiajia.creditcore.common.req.CreditDataCollectReq;
import cn.caijiajia.creditcore.common.req.PushDataReq;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import cn.caijiajia.creditcore.common.resp.PushDataResp;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component
public class ZhxCreditCoreDelegator extends BaseZhxDelegator implements ICreditCoreDelegator {
    @Value("#{${shuhevpc.egress:{}}}")
    private Map<String,Object> shuheVpcConf ;
	@Autowired
	private EgressGwFeignClient egressGwFeignClient;
	
	
	@Override
	public LbsCreditBO lbsCollect(String channel, String uid, LbsCreditBO lbsCreditBO) {
		return null;
	}

	@Override
	public CreditPushBO pushData(String channel, String uid, Map<String, Object> dataMap, String dataId, CreditName creditName) {
	    return super.apply(() -> {
	        CreditPushBO bo = new CreditPushBO();
	    	ShuheVpcEgressConfig config = (ShuheVpcEgressConfig) Optional.ofNullable(shuheVpcConf).map(
	    			conf -> conf.isEmpty()?ShuheVpcEgressConfig.builder().build()
							:BeanUtil.fillBeanWithMap(conf, ShuheVpcEgressConfig.class, true)).orElse(ShuheVpcEgressConfig.builder().build());
			try {
				String resp = egressGwFeignClient.post(config.getEgressAlias(),
						StrUtil.format("{}{}", config.getCreditCore().getPath(), config.getCreditCore().getPushData()),
						new HashMap<>(),
						PushDataReq.builder()
								.uid(uid).dataId(dataId).data(dataMap).creditName(creditName.name())
								.build());
				PushDataResp pushResp = JSON.parseObject(resp, PushDataResp.class);
				if (PushDataResp.success().getCode().equals(pushResp.getCode())) {
					bo.setUid(pushResp.getUid()).setCreditName(pushResp.getCreditName())
							.setDataId(pushResp.getDataId()).setRequestId(pushResp.getRequestId()).setMsg(pushResp.getMsg());
					bo.setCode(ResponseEnum.SUCCESS);
				} else {
					bo.setCode(ResponseEnum.CALL_EXTERNAL_ERROR).setMsg(pushResp.getMsg());
				}
				return bo;
			} catch (Throwable e) {
				log.error("调用资信接口异常", e);
				bo.setCode(ResponseEnum.CALL_EXTERNAL_ERROR);
				bo.setMsg("资信调用异常");
				return bo;
			}
		});
	}
	
	@Override
	public CreditDataCollectBO dataCollectIDnoOCR(String channel, 
			                         String uid, String imgBase64, String supplier, String tokenId, CreditName creditName) {
		return super.apply(() -> {
		    CreditDataCollectBO bo = new CreditDataCollectBO(); 
	    	ShuheVpcEgressConfig config = (ShuheVpcEgressConfig) Optional.ofNullable(shuheVpcConf).map(
	    			conf -> {
	    		return conf.isEmpty()?ShuheVpcEgressConfig.builder().build()
	    				:BeanUtil.fillBeanWithMap(conf, ShuheVpcEgressConfig.class, true);
	    	}).orElse(ShuheVpcEgressConfig.builder().build());
	    	try {
	    		Map<String,String> imgPackage = new HashMap<String, String>();
	    		                   imgPackage.put("imgPackage", imgBase64);
	    		String resp = egressGwFeignClient.post(config.getEgressAlias(), StrUtil.format("{}{}", config.getCreditCore().getPath()
			    			,config.getCreditCore().getDataCollect()), new HashMap<String,String>(), 
	    				CreditDataCollectReq.builder()
			    	    	.uid(uid).tokenId(tokenId)
			    	    	.supplier(supplier).creditName(creditName.getOut())
			    	    	.appChannel(channel)
			    	    	.param(imgPackage)
			    	    	.build());
	    		CreditDataCollectResp collectResp = JSON.parseObject(resp, CreditDataCollectResp.class);
	    		String collectStatus = Optional.ofNullable(collectResp.getCollectStatus()).map(CreditCollectStatusEnum::name).orElse(null);
	    		if (CreditCollectStatusEnum.SUCCESS == collectResp.getCollectStatus() ) {
	    		    bo.setCode(ResponseEnum.SUCCESS).setUid(collectResp.getUid())
	    		    .setDataId(collectResp.getDataId()).setRequestId(collectResp.getRequestId())
	    		    .setCreditName(collectResp.getCreditName()).setSupplier(collectResp.getSupplier())
	    		    .setCollectStatus(collectStatus)
	    		    .setData(collectResp.getData()).setVersion(collectResp.getVersion())
	    		    .setRequestCreditName(collectResp.getRequestCreditName())
	    		    .setNewData(collectResp.getNewData())
	    		    ;
	    		} else {
                    bo.setCode(ResponseEnum.CALL_EXTERNAL_ERROR).setMsg(collectResp.getErrorMsg()).setCollectStatus(collectStatus);
                }
				return bo;
			} catch (Exception e) {
				log.error("调用资信接口异常",e);
				bo.setCode(ResponseEnum.CALL_EXTERNAL_ERROR);
                bo.setMsg("资信调用异常");
				return bo;
			}
		});
	}
	
	@Override
	protected String callError() {
		return CallError.CALL_CREDIT_CORE_ERROR.getMsg();
	}

}
