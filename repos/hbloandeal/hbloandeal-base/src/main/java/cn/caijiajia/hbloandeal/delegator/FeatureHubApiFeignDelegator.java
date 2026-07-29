package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.featurehub.common.constant.ResultCodeConstant;
import cn.caijiajia.featurehub.common.req.FeatureValueReq;
import cn.caijiajia.featurehub.common.resp.FeatureValueResp;
import cn.caijiajia.featurehub.feignclient.FeaturehubApiFeignClient;
import cn.caijiajia.hbloandeal.bo.CommonConstant;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.lendv3.FeatureHubLendService;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 标签平台包装类
 *
 * @author weiguangshuai
 * @date 2023/7/13
 */
@Slf4j
@Service
public class FeatureHubApiFeignDelegator {
    /**
     * 命中标签
     */
    private static final String HIT_KEY = "1";

    @Autowired
    private FeaturehubApiFeignClient featurehubApiFeignClient;

    @Autowired
    private FeatureHubLendService hubLendService;

    @Autowired
    private Configs configs;


    /**
     * 判断是否命中一个标签
     *
     * @param uid               uid
     * @param featureHubKeyList 标签列表
     * @return true：命中单个标签 false：没有命中标签
     */
    public boolean matchAnyKey(String uid, List<String> featureHubKeyList) {
        if (CollectionUtils.isEmpty(featureHubKeyList)) {
            return false;
        }
        Map<String, String> featureHubValue = featureHubValue(uid, featureHubKeyList);
        for (String key : featureHubKeyList) {
            String value = featureHubValue.get(key);
            if (StringUtils.isNotBlank(value) && HIT_KEY.equals(value)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取标签返回结果
     *
     * @param uid               用户uid
     * @param featureHubKeyList 标签key列表
     * @return 标签结果map
     */
    public Map<String, String> featureHubValue(String uid, List<String> featureHubKeyList) {
        if (1 == configs.getMagicQueryGrayConfig()){
            Map<String, String> result = featureHubValueV2(uid, featureHubKeyList);
            log.info("FeatureHubApiFeignDelegator featureHubValue:{}", JSON.toJSONString(result));
            return result;
        }
        if (CollectionUtils.isEmpty(featureHubKeyList)) {
            return Maps.newHashMap();
        }
        String featureHubKeys = Joiner.on(CommonConstant.COMMA).join(featureHubKeyList);
        try {
            FeatureValueReq req = new FeatureValueReq();
            req.setIdentifier(uid);
            req.setFeatureList(featureHubKeys);
            req.setIdType("UID");
            FeatureValueResp featureValueResp = featurehubApiFeignClient.getFeatureValueByApi(req);
            if (featureValueResp == null || ResultCodeConstant.CODE_SUCCESS != featureValueResp.getCode()
                    || CollectionUtils.isEmpty(featureValueResp.getData())) {
                log.error("featurehubApiFeignClient invoke error,uid:{},key:{}", uid, featureHubKeys);
                return Maps.newHashMap();
            }
            Map<String, String> featureHubMap = Maps.newHashMap();
            for (String key : featureHubKeyList) {
                featureValueResp.getData().forEach(o -> {
                    if (o.containsKey(key)) {
                        featureHubMap.put(key, o.get(key));
                    }
                });
            }
            return featureHubMap;
        } catch (Exception e) {
            log.error("featurehubApiFeignClient invoke error,uid:{},key:{}", uid, featureHubKeys, e);
            return Maps.newHashMap();
        }
    }

    /**
     * 根据用户ID和特征中心的键列表获取对应的值
     * 此方法用于从特征中心获取与给定键相关联的值，为用户提供个性化的服务或信息
     *
     * @param uid               用户ID，用于标识请求的用户
     * @param featureHubKeyList 特征中心的键列表，用于指定需要获取值的特征
     * @return 返回一个映射，其中包含特征中心键与对应值的映射关系
     */
    private Map<String, String> featureHubValueV2(String uid, List<String> featureHubKeyList) {
        // 检查传入的特征中心键列表是否为空，如果为空则直接返回一个空的映射
        if (CollectionUtils.isEmpty(featureHubKeyList)) {
            return Maps.newHashMap();
        }
        try {
            // 调用服务获取特征值列表，此处忽略了可能的异常，应确保调用的安全性
            List<Map<String, String>> featureValuesV2 =
                    hubLendService.getFeatureValuesV2(uid, featureHubKeyList, null);
            // 初始化一个空的映射，用于存储最终的特征中心键值对
            Map<String, String> featureHubMap = Maps.newHashMap();
            // 遍历特征中心键列表，以获取每个键对应的值
            for (String key : featureHubKeyList) {
                featureValuesV2.forEach(o -> {
                    // 如果当前映射包含当前键，则将键值对添加到最终的映射中
                    if (o.containsKey(key)) {
                        featureHubMap.put(key, o.get(key));
                    }
                });
            }
            // 返回填充好的特征中心映射
            return featureHubMap;
        } catch (Exception e) {
            // 在处理过程中遇到异常时记录错误日志，包括用户ID和特征中心键列表信息
            log.error("[升级] featureHubValueV2 error,uid:{},key:{}", uid, JSON.toJSONString(featureHubKeyList), e);
        }
        // 如果发生异常，返回一个空的映射
        return Maps.newHashMap();
    }


}
