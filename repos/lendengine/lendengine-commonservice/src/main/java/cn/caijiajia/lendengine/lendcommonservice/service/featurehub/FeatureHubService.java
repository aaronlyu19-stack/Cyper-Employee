package cn.caijiajia.lendengine.lendcommonservice.service.featurehub;

import cn.caijiajia.featurehub.feignclient.FeaturehubApiFeignClient;
import cn.caijiajia.lendengine.common.constant.FeatureHubLabelEnum;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.magicquery.constant.CallerStatusEnum;
import cn.caijiajia.magicquery.constant.CallerTypeEnum;
import cn.caijiajia.magicquery.pojo.CallerInfoReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureResultResp;
import cn.caijiajia.magicquery.service.FeatureQueryApiService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * dataphin 标签服务
 *
 * @author 付晓飞
 * @date 2023/3/1 8:02 下午
 */
@Slf4j
@Service
public class FeatureHubService {

    @Autowired
    private FeaturehubApiFeignClient featurehubApiFeignClient;

    @Autowired
    private FeatureQueryApiService featureQueryApiService;

    @Autowired
    private LcConfigs lcConfigs;

    private final String default_biz_key = "dp-label-query";

    private final int success_code = 0;

    private final static Map<String, String> EMPTY_MAP = new HashMap<>(0);

    /**
     * 获取dp标签值
     * @param featureHubLabelEnum       标签枚举
     * @param req               req
     * @return  标签值
     */
    public Optional<String> getFeatureHub(FeatureHubLabelEnum featureHubLabelEnum, String req) {
        Map<String, String> result = getFeatureHub(Collections.singletonList(featureHubLabelEnum), req, default_biz_key, UUID.randomUUID().toString(), UUID.randomUUID().toString()).orElse(EMPTY_MAP);
        return !CollectionUtils.isEmpty(result) ? Optional.ofNullable(result.get(featureHubLabelEnum.getCode())) : Optional.empty();
    }

    /**
     * 获取dp标签值
     * @param featureHubLabelEnums       标签枚举
     * @param req               req
     * @return  标签值
     */
    public Optional<Map<String, String>> getFeatureHub(List<FeatureHubLabelEnum> featureHubLabelEnums, String req, String bizKey, String taskId, String bizSerial) {
        return Optional.ofNullable(featureQuery(null, featureHubLabelEnums, req, bizSerial));
    }


    /**
     * 获取dp标签值
     * @param featureHubLabelEnums       标签枚举
     * @param identifier               identifier
     * @return  标签值
     */
    private Map<String, String> featureQuery(String uid, List<FeatureHubLabelEnum> featureHubLabelEnums, String identifier, String bizSerial) {
        try {
            Map<String, Object> params = new HashMap<>();
            String paramKey = featureHubLabelEnums.get(0).getIdType().getParamKey();
            params.put(paramKey, identifier);
            List<String> keys = featureHubLabelEnums.stream().map(FeatureHubLabelEnum::getCode).collect(Collectors.toList());
            FetchFeatureReq req = buildReq(uid, keys, params, bizSerial);
            Map<String, FetchFeatureResultResp> respMap = featureQueryApiService.fetchFeatureValues(req);
            Map<String, String> result = new HashMap<>();
            respMap.forEach((key, v) -> {
                if (v != null && v.isSuccessInclude21000() && v.getResult() != null) {
                    result.put(key,  String.valueOf(v.getResult()));
                }
            });
            return result;
        } catch (Exception e) {
            LELog.warn(log, null, () -> LogPayLoad.of("特征标签查询结果异常", featureHubLabelEnums, identifier));

        }
        return null;
    }

    /**
     * 获取dp标签值
     * @param featureHubLabelEnum       标签枚举
     * @param identifier               identifier
     * @return  标签值
     */
    private String featureQuery(String uid, FeatureHubLabelEnum featureHubLabelEnum, String identifier, String bizSerial) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put(featureHubLabelEnum.getIdType().getParamKey(), identifier);
            String key = featureHubLabelEnum.getCode();
            FetchFeatureReq req = buildReq(uid, Lists.newArrayList(key), params, bizSerial);
            Map<String, FetchFeatureResultResp> respMap = featureQueryApiService.fetchFeatureValues(req);
            FetchFeatureResultResp response = respMap.get(key);
            if (response != null && response.isSuccessInclude21000()) {
                return response.getResult() == null ? null : String.valueOf(response.getResult());
            }
        } catch (Exception e) {
            LELog.warn(log, null, () -> LogPayLoad.of("特征标签查询结果为空", featureHubLabelEnum, identifier));
        }
        return null;
    }

    private static FetchFeatureReq buildReq(String uid, List<String> keys, Map<String, Object> params, String bizSerial) {
        return FetchFeatureReq.builder()
                .callerInfo(CallerInfoReq.builder()
                        .callerType(CallerTypeEnum.SYSTEM)
                        .callerStatus(CallerStatusEnum.NORMAL_RUN)
                        .build())
                .featureKeyList(keys)
                .bizSerial(bizSerial)
                .param(params)
                .uid(uid)
                .build();
    }

}
