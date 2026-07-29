package cn.caijiajia.hbloandeal.service.thirdpay;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.req.PrePayReq;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class WeChatEnjoyPayServiceImpl implements IThirdPayService {

    @Override
    public Map<String, Object> getPayParam(PrePayReq prePayReq) {
        Map<String, String> passbackParams = new HashMap<>();
        passbackParams.put("uid", ParameterThreadLocal.getUid());
        passbackParams.put("bizCode", "ENJOY_FOCUS_LOAN");
        passbackParams.put("productType", cn.caijiajia.cardengine.common.constant.BizTypeCode.ENJOY_PAY.name());
        Map<String, Object> resultMap = Maps.newHashMap();
        resultMap.put(PARAM_KEY_PRINCIPAL, prePayReq.getRepayAmount());
        resultMap.put(PARAM_KEY_PASS_BACK_PARAM, passbackParams);
        resultMap.put(PARAM_KEY_BODY, "还呗-还享花-还款");
        resultMap.put(PARAM_CLIENT_IP, prePayReq.getClientIp());
        resultMap.put(PARAM_BIZ_CODE, "ENJOY_FOCUS_LOAN");
        return resultMap;
    }
}
