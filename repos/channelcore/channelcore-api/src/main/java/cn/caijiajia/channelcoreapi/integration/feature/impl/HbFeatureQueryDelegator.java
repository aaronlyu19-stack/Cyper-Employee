package cn.caijiajia.channelcoreapi.integration.feature.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.feature.IFeatureQueryDelegator;
import cn.caijiajia.magicquery.constant.CallerStatusEnum;
import cn.caijiajia.magicquery.constant.CallerTypeEnum;
import cn.caijiajia.magicquery.pojo.CallerInfoReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureResultResp;
import cn.caijiajia.magicquery.service.FeatureQueryApiService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * <pre>
 * 查询特征平台
 * </pre>
 *
 * @author lianting
 * @date 2025/06/19
 */
@Service
public class HbFeatureQueryDelegator extends BaseHbDelegator implements IFeatureQueryDelegator {

    private static final String UID = "uid";

    @Autowired
    private FeatureQueryApiService featureQueryApiService;


    /**
     * 查询特征平台
     * @param uid 用户uid
     * @param key 标签名
     * @return 查询到的特征值
     */
    @Override
    public String featureQuery(String uid, String key){
        Map<String, Object> params = Maps.newHashMap();
        params.put(UID, uid);
        // 查询特征平台
        FetchFeatureReq req = FetchFeatureReq.builder()
                .callerInfo(CallerInfoReq.builder()
                        .callerType(CallerTypeEnum.SYSTEM)
                        .callerStatus(CallerStatusEnum.NORMAL_RUN)
                        .build())
                .featureKeyList(Lists.newArrayList(key))
                .bizSerial(UUID.randomUUID().toString())
                .param(params)
                .uid(uid)
                .build();
        Map<String, FetchFeatureResultResp> respMap = featureQueryApiService.fetchFeatureValues(req);
        if(Objects.nonNull(respMap) && respMap.containsKey(key)){
            FetchFeatureResultResp resultResp = respMap.get(key);
            if(resultResp.isSuccessInclude21000()){
                return String.valueOf(resultResp.getResult());
            }
        }
        return null;
    }

    @Override
    protected String callError() {
        return CallError.CALL_FEATURE_ERROR.getMsg();
    }
}
