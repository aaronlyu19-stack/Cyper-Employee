package cn.caijiajia.fundcore.service.gateway.obtaindata.base;

import cn.caijiajia.featurehub.common.req.FeatureValueReq;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.magicquery.constant.CallerStatusEnum;
import cn.caijiajia.magicquery.constant.CallerTypeEnum;
import cn.caijiajia.magicquery.pojo.CallerInfoReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureResultResp;
import cn.caijiajia.magicquery.service.FeatureIdTypeService;
import cn.caijiajia.magicquery.service.FeatureQueryApiService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @desc ： 特征查询 适配器
 * @auth ：majc
 * @date ：2024/11/1
 **/
@Slf4j
@Component
public class FeatureQueryApiAdaptor {

    @Autowired
    private FeatureQueryApiService featureQueryApiService;
    @Autowired
    private CommonConfigs commonConfigs;


    /**
     * 通过体系化取数获取参数信息
     *
     * @param tmplIds
     * @param params
     * @return
     */
    public JSON obtainData(List<String> tmplIds, Map<String, Object> params) {
        try {
//            log.info("FeatureQueryApiAdaptor,通过体系化取数:{},参数:{}", JSONObject.toJSONString(tmplIds), JSONObject.toJSONString(params));
            String identifier = params.containsKey("uid") ? params.get("uid").toString() : UUID.randomUUID().toString();

            FetchFeatureReq req = FetchFeatureReq.builder()
                    .callerInfo(CallerInfoReq.builder()
                            .callerType(CallerTypeEnum.SYSTEM)
                            .callerStatus(CallerStatusEnum.NORMAL_RUN)
                            .build())
                    .featureKeyList(tmplIds)
                    .bizSerial(UUID.randomUUID().toString())
                    .param(params)
                    .uid(identifier)
                    .build();
            Map<String, FetchFeatureResultResp> respMap = featureQueryApiService.fetchFeatureValues(req);
//            log.info("FeatureQueryApiAdaptor,体系化取数返回:{},参数:{}", JSONObject.toJSONString(tmplIds), JSONObject.toJSONString(respMap));

            JSONObject result = new JSONObject();
            respMap.keySet().forEach(v -> {
                FetchFeatureResultResp resultResp = respMap.get(v);
                if (resultResp.isSuccessInclude21000() && resultResp.getResult() != null) {
                    Object data = resultResp.getResult();
                    if (data instanceof Map) {
                        result.put(v, JSONObject.parseObject(JSONObject.toJSONString(data)));
                    } else if (data instanceof List) {
                        result.put(v, JSONArray.parseArray(JSONObject.toJSONString(data)));
                    } else {
                        result.put(v, data);
                    }
                }
            });
            if (result.isEmpty()) {
                return null;
            }
            return result;
        } catch (Exception e) {
            log.warn("FeatureQueryApiAdaptor,取数异常:{},{}", JSONObject.toJSONString(tmplIds), JSONObject.toJSONString(params), e);
            throw new RuntimeException("FeatureQueryApiAdaptor取数异常");
        }

    }


    @Autowired
    private FeatureIdTypeService featureIdTypeService;

    /**
     * 通过标签平台取数
     *
     * @param idType      索引字段。
     * @param identifier  索引字段的值
     * @param featureList 标签值
     * @return
     */
    public List<Map<String, String>> listObtainDataByFeaturehub(String idType, String identifier, String featureList) {

        try {
            FeatureValueReq featureValueReq = new FeatureValueReq();
            featureValueReq.setIdType(idType);
            featureValueReq.setIdentifier(identifier);
            featureValueReq.setFeatureList(featureList);
//            log.info("FeatureQueryApiAdaptor,通过体系化取数:{},参数:{}", featureList, JSONObject.toJSONString(featureValueReq));

            // 新逻辑
            Map<String, Object> param = Maps.newHashMap();
            param.put(featureIdTypeService.valueOf(idType).getObtainField(), identifier);
            FetchFeatureReq req = FetchFeatureReq.builder()
                    .callerInfo(CallerInfoReq.builder()
                            .callerType(CallerTypeEnum.SYSTEM)
                            .callerStatus(CallerStatusEnum.NORMAL_RUN)
                            .build())
                    .featureKeyList(Lists.newArrayList(featureList))
                    .bizSerial(UUID.randomUUID().toString())
                    .param(param)
                    .build();
            Map<String, FetchFeatureResultResp> respMap = featureQueryApiService.fetchFeatureValues(req);
//            log.info("FeatureQueryApiAdaptor,体系化取数返回:{},参数:{}", featureList, JSONObject.toJSONString(respMap));
            List<Map<String, String>> result = new ArrayList<>();
            respMap.keySet().forEach(v -> {
                FetchFeatureResultResp resultResp = respMap.get(v);
                if (resultResp.isSuccessInclude21000() && resultResp.getResult() != null) {
                    Map<String, String> map = new HashMap<>();
                    Object data = resultResp.getResult();
                    map.put(v, data == null ? null : String.valueOf(data));
                    result.add(map);
                }
            });
            if (result.isEmpty()) {
                return null;
            }
            return result;
        } catch (Exception e) {
            log.warn("FeatureQueryApiAdaptor,取数异常:{},{}", idType, featureList, e);
            throw new RuntimeException("FeatureQueryApiAdaptor取数异常");
        }
    }


    /**
     * 计算后的返回值，无需在网关脚本做计算
     *
     * @param idType
     * @param identifier
     * @param label
     * @return
     */
    public String getObtainDataByFeaturehub(String idType, String identifier, String label) {
        List<Map<String, String>> maps = listObtainDataByFeaturehub(idType, identifier, label);
        return covertLabel(maps, label);
    }

    private String covertLabel(List<Map<String, String>> labelList, String label) {
        return CollectionUtils.isNotEmpty(labelList) && !Strings.isNullOrEmpty(labelList.get(0).get(label)) ? labelList.get(0).get(label) : "";
    }

    public boolean checkGray(String uid, List<String> tmplIds) {
        if (CollectionUtils.isEmpty(tmplIds)) {
            return false;
        }
        return tmplIds.stream().allMatch(v -> checkGray(uid, v));
    }

    private static final String GRAY_ALL = "ALL";

    public boolean checkGray(String uid, String tmplId) {
        Map<String, Map<String, List<String>>> grayFeatureApiMap = commonConfigs.getGrayFeatureApiMap();
        if (grayFeatureApiMap.containsKey(GRAY_ALL)) {
            return true;
        }
        String bankThreadLocal = DbKeyThreadlocalStore.getBankThreadLocal();
        if (StringUtils.isEmpty(bankThreadLocal)) {
            return false;
        }
        if (grayFeatureApiMap.containsKey(bankThreadLocal)) {
            Map<String, List<String>> tmplId2Uids = grayFeatureApiMap.get(bankThreadLocal);
            if (!tmplId2Uids.containsKey(GRAY_ALL) && !tmplId2Uids.containsKey(tmplId)) {
                return false;
            }
            List<String> uids = tmplId2Uids.containsKey(GRAY_ALL) ? tmplId2Uids.get(GRAY_ALL) : tmplId2Uids.get(tmplId);
            return CollectionUtils.isEmpty(uids) || uids.stream().anyMatch(v -> uid.startsWith(v));
        }
        return false;
    }

}
