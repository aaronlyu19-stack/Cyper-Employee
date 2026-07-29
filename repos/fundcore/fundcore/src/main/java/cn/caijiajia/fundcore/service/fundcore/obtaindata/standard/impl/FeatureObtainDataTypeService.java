package cn.caijiajia.fundcore.service.fundcore.obtaindata.standard.impl;

import cn.caijiajia.fundcore.bo.obtaindata.DynamicObtainDataBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainParamBo;
import cn.caijiajia.fundcore.constant.feature.FeatureKeyConstant;
import cn.caijiajia.fundcore.enums.obtaindata.ObtainTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.standard.AbstractObtainDataTypeService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Map;

/**
 * FEATURE类型取数服务实现
 *
 * @author 黄士民
 * @date 2025/11/22
 */
@Slf4j
@Service
public class FeatureObtainDataTypeService extends AbstractObtainDataTypeService {

    @Override
    public String supportType() {
        return ObtainTypeEnum.FEATURE.name();
    }

    @Override
    protected Object doObtainData(DynamicObtainDataBo dynamicObtainDataBo, ObtainParamBo obtainParamBo, String uid, String bank) {
        Map<String, Object> params = JSONObject.parseObject(
                JSONObject.toJSONString(obtainParamBo),
                new TypeReference<Map<String, Object>>() {
                });
        String featureKey = dynamicObtainDataBo.getFeatureKey();
        JSON data = featureQueryApiAdaptor.obtainData(Collections.singletonList(featureKey), params);
        if (data == null) {
            log.error("{}获取{}失败", uid, featureKey);
            return null;
        }
        JSONObject dataJson = (JSONObject) data;
        Object obj = dataJson.get(featureKey);
        // 返回D#999默认失败
        if (obj == null || FeatureKeyConstant.EMPTY_VALUE.equals(obj) || StringUtils.isBlank(obj.toString().trim())) {
            log.warn("{}获取{}失败", uid, featureKey);
            return null;
        }
        return obj;
    }
}