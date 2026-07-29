package cn.caijiajia.lendengine.client.delegator;

import cn.caijiajia.magicquery.constant.CallerStatusEnum;
import cn.caijiajia.magicquery.constant.CallerTypeEnum;
import cn.caijiajia.magicquery.pojo.CallerInfoReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureResultResp;
import cn.caijiajia.magicquery.service.FeatureQueryApiService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 特征查询服务
 *
 * @author 付晓飞
 * @date 2024/11/13 15:00
 */
@Slf4j
@Component
public class FeatureQueryServiceDelegator {

    @Autowired
    private FeatureQueryApiService featureQueryApiService;

    /**
     * 获取特征
     *
     * @param assetProductId   资产id
     * @param key   特征key
     * @return
     */
    public <T> T getFeatureValueAsset(String assetProductId, String key) {
        if (StringUtils.isBlank(key)) {
            return null;
        }
        Map<String, Object> params = new HashMap<>();
        params.put("assetProductId", assetProductId);
        return featureQuery(null, key, params);
    }

    /**
     * 获取特征
     *
     * @param assetProductId   资产id
     * @param keys   特征key
     * @return
     */
    public <T> Map<String, T> getFeatureMapAsset(String assetProductId, List<String> keys) {
        if (CollectionUtils.isEmpty(keys)) {
            return null;
        }
        Map<String, Object> params = new HashMap<>();
        params.put("assetProductId", assetProductId);
        return featureMapQuery(null, keys, params);
    }

    /**
     * 获取特征
     *
     * @param uid   用户id
     * @param key   特征key
     * @return
     */
    public <T> T getFeatureValue(String uid, String key) {
        if (StringUtils.isBlank(key)) {
            return null;
        }
        Map<String, Object> params = new HashMap<>();
        params.put("uid", uid);
        return featureQuery(uid, key, params);
    }

    /**
     * 获取特征
     * @param uid   用户uid
     * @param key       特征key
     * @param params    参数
     * @return
     */
    public <T> T getFeatureValue(String uid, String key, Map<String, Object> params) {
        if (StringUtils.isBlank(key)) {
            return null;
        }
        return featureQuery(uid, key, params);
    }

    /**
     * 获取特征
     * @param uid   用户uid
     * @param keys       特征key
     * @param params    参数
     * @return
     */
    public Map<String, Object> getFeatureMap(String uid, List<String> keys, Map<String, Object> params) {
        if (keys == null || keys.isEmpty()) {
            return new HashMap<>(0);
        }
        return featureMapQuery(uid, keys, params);
    }

    /**
     * 根据卡ID查询资方列表
     * 该方法通过调用魔方查询API，传入卡ID和键，来获取特定魔法值。如果查询成功，返回包含魔法值的Optional对象；
     * 如果查询失败或无结果，则返回空的Optional对象。
     *
     * @param cardId 卡ID，用于查询魔方的标识。
     * @param key    需要查询的魔方值的键，用于从API响应中定位特定魔方值。
     * @return 包含查询到的魔方值的Optional对象，如果未查询到则为空。
     */
    public <T> T getFeatureValueCard(String cardId, String key) {
        // 初始化参数映射，用于存储查询所需的参数。
        Map<String, Object> params = Maps.newHashMap();
        params.put("cardId", cardId);
        return featureQuery(null, key, params);
    }

    private <T> T featureQuery(String uid, String key, Map<String, Object> params) {
        try {
            FetchFeatureReq req = buildReq(uid, Lists.newArrayList(key), params);
            Map<String, FetchFeatureResultResp> respMap = featureQueryApiService.fetchFeatureValues(req);
            FetchFeatureResultResp response = respMap.get(key);
            if (response != null && response.isSuccessInclude21000()) {
                return (T) response.getResult();
            }
        } catch (Exception e) {
            log.warn("调用魔方获取信息失败,key:{}", key, e);
        }
        return null;
    }

    private <T> Map<String, T> featureMapQuery(String uid, List<String> keys, Map<String, Object> params) {
        FetchFeatureReq req = buildReq(uid, keys, params);
        Map<String, FetchFeatureResultResp> respMap = featureQueryApiService.fetchFeatureValues(req);
        Map<String, T> result = new HashMap<>(keys.size());
        respMap.forEach((key, v) -> {
            if (v != null && v.isSuccessInclude21000()) {
                result.put(key, (T) v.getResult());
            }
        });
        return result;
    }

    private static FetchFeatureReq buildReq(String uid, List<String> keys, Map<String, Object> params) {
        FetchFeatureReq req = FetchFeatureReq.builder()
                .callerInfo(CallerInfoReq.builder()
                        .callerType(CallerTypeEnum.SYSTEM)
                        .callerStatus(CallerStatusEnum.NORMAL_RUN)
                        .build())
                .featureKeyList(keys)
                .bizSerial(UUID.randomUUID().toString())
                .param(params)
                .uid(uid)
                .build();
        return req;
    }

}
