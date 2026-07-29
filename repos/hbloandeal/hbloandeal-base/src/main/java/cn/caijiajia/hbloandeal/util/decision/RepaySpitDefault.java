package cn.caijiajia.hbloandeal.util.decision;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class RepaySpitDefault implements ReturnProcessUtil {

    @Override
    public String getResult(Map<String, Object> map, JSONObject jsonObject) {
        List<Integer> amountList = Lists.newArrayList();
        Integer deductAmount = (Integer) map.get("deductAmount");
        amountList.add(deductAmount);
        return JSONObject.toJSONString(amountList);
    }
}
