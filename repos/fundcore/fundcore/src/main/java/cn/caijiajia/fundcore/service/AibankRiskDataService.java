package cn.caijiajia.fundcore.service;

import cn.caijiajia.fundcore.constant.feature.FeatureKeyConstant;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.ObtainDataAdaptor;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @Description TODO
 * @Author zhuangyusong
 * @Date 2019/11/27 9:30 PM
 **/

@Slf4j
@Service
public class AibankRiskDataService {

    @Autowired
    private ObtainDataAdaptor obtainDataAdaptor;

    // 百信风控参数获取
    public JSONObject getRiskData(String uid) {
        String isOlderUser = FeatureKeyConstant.IS_OLDER_USER;
        JSONObject jsonObject = new JSONObject();
        try {
            JSONObject json = (JSONObject) obtainDataAdaptor.obtainData(isOlderUser, getParams(uid));
            if (json != null) {
                jsonObject.put("isOlderUser", json.get(isOlderUser));
                return jsonObject;
            }
        } catch (Exception e) {
            log.warn("uid={},用户获取风控参数：{}异常：", uid, isOlderUser, e);
        }
        return jsonObject;
    }

    private Map<String, Object> getParams(String uid) {
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("uid", uid);
        return paramsMap;
    }
}
