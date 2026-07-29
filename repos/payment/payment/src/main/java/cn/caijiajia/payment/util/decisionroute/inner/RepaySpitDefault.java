package cn.caijiajia.payment.util.decisionroute.inner;

import cn.caijiajia.payment.util.decisionroute.ReturnProcessUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Created by xuhualong on 2017/1/22.
 */
@Component
public class RepaySpitDefault implements ReturnProcessUtil {
    private static final int PROPERTY_SIZE = 3;


    @Override
    public String getResult(Map<String, Object> map, JSONObject jsonObject) {
        List<Integer> amountList = Lists.newArrayList();
        Integer deductAmount = (Integer) map.get("deductAmount");
        amountList.add(deductAmount);
        return JSONObject.toJSONString(amountList);
    }
}
