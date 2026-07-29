package cn.caijiajia.fundcore.service.gateway.obtaindata.loantrial;

import cn.caijiajia.fundcore.constant.feature.FeatureKeyConstant;
import cn.caijiajia.fundcore.feign.loan.resp.LoanTrialResp;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.ObtainDataAdaptor;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 获取核心试算分期
 *
 * Created by huangshimin on 2019-06-27.
 */
@Slf4j
@Service
public class ObtainLoanTrialService {

    @Autowired
    private ObtainDataAdaptor obtainDataAdaptor;

    /**
     * 获取loan试算
     *
     * @param uid
     * @return
     */
    public LoanTrialResp getLoanTrial(String uid, Integer principal, Integer totalStage, String bizType, String bank) {
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", uid);
            params.put("principal", principal);
            params.put("businessType", bizType);
            params.put("totalStage", totalStage);
            params.put("bank", bank);
            JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.LOAN_LOAN_TRIAL_KEY, params);
            JSONArray arr = (JSONArray) ((JSONObject) json).get(FeatureKeyConstant.LOAN_LOAN_TRIAL_KEY);
            JSONObject jsonObj = (JSONObject) arr.get(0);
            return JSONObject.parseObject(JSONObject.toJSONString(jsonObj), LoanTrialResp.class);
        } catch (Exception e) {
            log.warn("FeatureQueryApiAdaptor,取数异常,{}", uid, e);
            return null;
        }
    }

}
