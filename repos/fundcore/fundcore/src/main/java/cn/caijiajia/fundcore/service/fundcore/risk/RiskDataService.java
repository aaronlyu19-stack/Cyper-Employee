package cn.caijiajia.fundcore.service.fundcore.risk;

import cn.caijiajia.fundcore.constant.feature.FeatureKeyConstant;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.ObtainDataAdaptor;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class RiskDataService {
    @Autowired
    protected ObtainDataAdaptor obtainDataAdaptor;

    // 中邮风控参数获取
    public JSONObject getRiskData(String uid) {
        String riskData = FeatureKeyConstant.BANK_APPLY_YEAR_SUM;
        JSONObject jsonObject = new JSONObject();
        try {
            JSONObject json = (JSONObject) obtainDataAdaptor.obtainData(riskData, getParams(uid));
            if (json != null) {
                jsonObject.put("bankApplyYearSum", json.get(riskData));
                jsonObject.put("finalDebtSum", "0");
                jsonObject.put("maxOverdueYearSum", "0");
                jsonObject.put("overdueYearSum", "0");
                return jsonObject;
            }
        } catch (Exception e) {
            log.warn("uid={},用户获取风控参数：{}异常：", uid, riskData, e);
        }
        return jsonObject;
    }

    public Map<String, Object> getParams(String uid) {
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("uid", uid);
        return paramsMap;
    }

    public JSONObject obtainData(String uid, String key) {
        JSONObject dataInfo = (JSONObject) obtainDataAdaptor.obtainData(key, getParams(uid));
        if (dataInfo != null && dataInfo.containsKey(key)) {
            return (JSONObject) dataInfo.get(key);
        } else {
            return null;
        }
    }
}