package cn.caijiajia.fundcore.service.gateway.obtaindata.user;

import cn.caijiajia.fundcore.constant.feature.FeatureKeyConstant;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.ObtainDataAdaptor;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 客户等级信息获取
 *
 * @author liuchenglong
 * @date 2021/09/28 下午3:09
 */
@Slf4j
@Service
public class ObtainCustomerLevelService {

    @Autowired
    private ObtainDataAdaptor obtainDataAdaptor;

    public String getCustomerLevel(String uid) {
        Map<String, Object> params = Maps.newHashMap();
        params.put("uid", uid);
        params.put("scene", "homePage");
        JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.CUSTOMER_LEVEL_TMPL_ID, params);
        String result = (String) ((JSONObject) json).get(FeatureKeyConstant.CUSTOMER_LEVEL_TMPL_ID);
        return result;
    }

    public String getCustomerRiskQualityLevel(String uid) {
        Map<String, Object> params = Maps.newHashMap();
        params.put("uid", uid);
        JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.CUSTOMER_RIST_QUALITY_LEVEL, params);
        String result = (String) ((JSONObject) json).get(FeatureKeyConstant.CUSTOMER_RIST_QUALITY_LEVEL);
        return result;
    }

    /**
     * 优质导流用户客群类别
     *
     * @param uid 用户id
     * @return 优质导流用户客群类别
     */
    public String getCustomerDivertedCategory(String uid) {
        Map<String, Object> params = Maps.newHashMap();
        params.put("uid", uid);
        JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.CUSTOMER_PREMIUM_DIVERTED_CATEGORY, params);
        String result = (String) ((JSONObject) json).get(FeatureKeyConstant.CUSTOMER_PREMIUM_DIVERTED_CATEGORY);
        return result;
    }
}
