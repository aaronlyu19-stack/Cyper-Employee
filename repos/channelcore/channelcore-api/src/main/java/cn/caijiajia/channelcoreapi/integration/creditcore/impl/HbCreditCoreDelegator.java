package cn.caijiajia.channelcoreapi.integration.creditcore.impl;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.creditcore.CreditName;
import cn.caijiajia.channelcoreapi.domain.creditcore.CreditDataCollectBO;
import cn.caijiajia.channelcoreapi.domain.creditcore.CreditPushBO;
import cn.caijiajia.channelcoreapi.domain.creditcore.LbsCreditBO;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.creditcore.ICreditCoreDelegator;
import cn.caijiajia.creditcore.common.constant.CreditCollectStatusEnum;
import cn.caijiajia.creditcore.common.req.CreditDataCollectReq;
import cn.caijiajia.creditcore.common.resp.CreditDataCollectResp;
import cn.caijiajia.creditcore.feignclient.CreditcoreFeignClient;
import lombok.extern.slf4j.Slf4j;

/**
 * <pre>
 * 调用CreditCore应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
@Slf4j
@Component
public class HbCreditCoreDelegator extends BaseHbDelegator implements ICreditCoreDelegator {

    @Autowired
    private CreditcoreFeignClient creditcoreFeignClient;

    @Value("${creditcore.tokenId}")
    private String creditCoreTokenId;

    /**
     * 资信获取经纬度
     *
     * @param channel     渠道
     * @param uid         内部用户id
     * @param lbsCreditBO lbs业务对象
     * @return LbsCreditBO
     */
    @Override
    public LbsCreditBO lbsCollect(String channel, String uid, LbsCreditBO lbsCreditBO) {
        return super.apply(() -> {
            final Map<String, Object> data = this.dataCollect(channel, uid, CreditName.LBS_GEO, lbsCreditBO);
            if (data.containsKey(CreditName.LBS_GEO.getOut())) {
                //设置经纬度
                JSONObject lbsGetGeo = JSONObject.parseObject(data.get(CreditName.LBS_GEO.getOut()).toString());
                lbsCreditBO.setMeridian(lbsGetGeo.getString("meridian"));
                lbsCreditBO.setParallel(lbsGetGeo.getString("parallel"));
            }
            return lbsCreditBO;
        });
    }
    
    @Override
    public CreditPushBO pushData(String channel, String uid, Map<String, Object> dataMap, String dataId, CreditName creditName) {
    	return null;
    }
    
    @Override
    public CreditDataCollectBO dataCollectIDnoOCR(String channel, String uid, String imgBase64, String supplier,
    		String tokenId, CreditName creditName) {
        CreditDataCollectBO bo = new CreditDataCollectBO(); 
        try {
            Map<String,String> imgPackage = new HashMap<String, String>();
            imgPackage.put("imgPackage", imgBase64);
            CreditDataCollectResp collectResp = creditcoreFeignClient.dataCollect(
                    CreditDataCollectReq.builder()
                                        .uid(uid).tokenId(tokenId)
                                        .supplier(supplier).creditName(creditName.getOut())
                                        .appChannel(channel)
                                        .param(imgPackage)
                                        .build()
            );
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
            log.warn("dataCollect error", e);
            bo.setCode(ResponseEnum.CALL_EXTERNAL_ERROR);
            bo.setMsg("资信调用异常");
            return bo;
        }
    }

    /**
     * 调用CreditCore数据采集接口
     *
     * @param channel    渠道
     * @param uid        内部用户id
     * @param creditName 资信名称
     * @param t          业务对象
     * @param <T>        业务对象类型
     * @return 资信结果
     */
    private <T> Map<String, Object> dataCollect(String channel, String uid, CreditName creditName, T t) {
        try {
            CreditDataCollectReq<T> infoReq = new CreditDataCollectReq<>();
            infoReq.setUid(uid);
            infoReq.setCreditName(creditName.name());
            infoReq.setTokenId(creditCoreTokenId);
            infoReq.setParam(t);
            CreditDataCollectResp infoResp = creditcoreFeignClient.dataCollect(infoReq);
            if (infoResp != null && CreditCollectStatusEnum.SUCCESS.equals(infoResp.getCollectStatus())) {
                return infoResp.getData();
            }
        } catch (Exception e) {
            log.warn("dataCollect error", e);
        }
        return Maps.newHashMap();
    }

    @Override
    protected String callError() {
        return CallError.CALL_CREDIT_CORE_ERROR.getMsg();
    }
}
