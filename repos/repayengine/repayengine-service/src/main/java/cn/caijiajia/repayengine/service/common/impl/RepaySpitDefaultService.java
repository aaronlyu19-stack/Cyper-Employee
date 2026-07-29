package cn.caijiajia.repayengine.service.common.impl;

import cn.caijiajia.repayengine.service.common.ReturnProcessService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @desc：TODO
 * @date：2019-07-23 10:48
 * @author：lujie
 */
@Component("repaySpitDefault")
public class RepaySpitDefaultService implements ReturnProcessService {
    private static final int PROPERTY_SIZE = 3;


    @Override
    public String getResult(Map<String, Object> map, JSONObject jsonObject) {
        List<Integer> amountList = Lists.newArrayList();
        Integer deductAmount = (Integer) map.get("deductAmount");
        amountList.add(deductAmount);
        return JSONObject.toJSONString(amountList);
    }
}
