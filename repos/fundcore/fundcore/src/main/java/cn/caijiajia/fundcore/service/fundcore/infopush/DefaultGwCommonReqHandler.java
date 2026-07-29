package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

import static cn.caijiajia.fundcore.service.fundcore.infopush.SerialInpushGenerator.COMMON_SERIAL_KEY;

@Order
@Service
public class DefaultGwCommonReqHandler implements  FullGwCommonReqHandle{
    @Override
    public Object fullCommonPushReq(CommonInfoPushBo commonInfoPushBo, JSONObject extendData) {
        Map<Object, Object> reqMap = Maps.newHashMap();
        reqMap.put(COMMON_SERIAL_KEY,commonInfoPushBo.getAttch(COMMON_SERIAL_KEY,String.class));
        reqMap.put("data",extendData);
        return reqMap;
    }
}
