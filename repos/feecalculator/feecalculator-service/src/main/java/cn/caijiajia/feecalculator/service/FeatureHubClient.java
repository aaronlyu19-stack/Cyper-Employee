package cn.caijiajia.feecalculator.service;

import cn.caijiajia.featurehub.common.req.FeatureValueReq;
import cn.caijiajia.featurehub.common.resp.FeatureValueResp;
import cn.caijiajia.feecalculator.common.bo.config.TacEarlySettleConfig;
import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 对接特征平台
 * （摩卡-数据平台-特征列表）
 * -示例- {"code":0,"data":[{"off_usr_grp_ds_fst_lon_val":"1"}],"message":"OK"}
 * </pre>
 * Created by maxinyu on 2021-09-17.
 */
@Component
@Slf4j
public class FeatureHubClient {

    @Autowired
    private HttpClientServiceTemplate httpClientServiceTemplate;

    @Autowired
    private Configs configs;

    public String getValue(String identifier) {
        TacEarlySettleConfig tacConfig = configs.getTacEarlySettleConfig();
        String featureKey = tacConfig.getFeatureKey();
        String idType = tacConfig.getIdType();
        try {
            FeatureValueReq featureValueReq = new FeatureValueReq();
            featureValueReq.setFeatureList(featureKey);
            featureValueReq.setIdentifier(identifier);
            featureValueReq.setIdType(idType);
            String result = httpClientServiceTemplate.doPostJson("featurehub", "/featurehub/feature-values", JSON.toJSONString(featureValueReq), null, null);

            //打印离线标签请求日志
            if(tacConfig.isQueryTacFeatureLog()) {
                log.info("直销离线标签请求记录:{},respBoday:{}", JSON.toJSONString(featureValueReq), result);
            }

            if (StringUtils.isBlank(result)) {
                log.warn("获取标签平台输入项未返回：req：{}, resp：{}", JSON.toJSONString(featureValueReq), result);
                return null;
            }
            FeatureValueResp featureValueResp = JSON.parseObject(result, FeatureValueResp.class);

            if (featureValueResp == null || (featureValueResp.getCode() != null && featureValueResp.getCode() != 0)) {
                log.warn("获取标签平台输入项异常：req：{}, resp：{}", JSON.toJSONString(featureValueReq), result);
                return null;
            }

            if (featureValueResp.getData() != null && featureValueResp.getData().size() > 0) {
                List<Map<String, String>> dataMapList = featureValueResp.getData();
                Map<String, Object> featureDataMap = Maps.newHashMap();
                for (Map map : dataMapList) {
                    featureDataMap.putAll(map);
                }
                Object value = featureDataMap.get(featureKey);
                if (value != null && StringUtils.isNotBlank(value.toString())) {
                    return value.toString();
                }
            }
        } catch (Exception e) {
            log.warn("获取标签平台输入项异常：identifier：{}, featureKey：{}", identifier, featureKey, e);
        }
        return null;
    }
}
