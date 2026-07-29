package cn.caijiajia.lendengine.service.impl.lendtrans;

import cn.caijiajia.lendengine.service.lendtrans.LendTransExtend;
import com.google.common.collect.Maps;

import java.util.Map;

public class LendTransServiceImpl {

    public static Map<String, Object> buildLendTransExtend(LendTransExtend extend) {
        Map<String, Object> param = Maps.newHashMap();
        param.put("extendFlag", "lendengine");
        Map<String, String> data = Maps.newHashMap();
        data.put("transLogId", extend.getLendTransId());
        data.put("orderDes", "lendengine");
        data.put("key", extend.getKey());
        data.put("value", extend.getValue());
        param.put("data", data);
        return param;
    }
}
