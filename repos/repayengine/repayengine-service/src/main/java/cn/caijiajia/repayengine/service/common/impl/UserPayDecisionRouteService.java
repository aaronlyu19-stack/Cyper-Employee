package cn.caijiajia.repayengine.service.common.impl;

import cn.caijiajia.repayengine.common.enums.DecisionRouteEnum;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @desc：TODO
 * @date：2019-07-23 11:00
 * @author：lujie
 */
@Component("userPayUtil")
public class UserPayDecisionRouteService extends ComparedDecisionRouteService {

    private final static Integer INTERVAL_SIZE = 2;

    @Override
    public boolean getResult(Map<String, Object> map, JSONObject jsonObject) {
        if (super.getResult(map, jsonObject)) {
            JSONArray intervalList = jsonObject.getJSONArray("intervalList");
            Integer amount = (Integer) map.get("amount");
            for (Object object : intervalList) {
                JSONObject json = (JSONObject) JSONObject.toJSON(object);
                List<Integer> iList = (List<Integer>) json.get("interval");
                if (iList != null && iList.size() == INTERVAL_SIZE) {
                    if (iList.get(0) <= amount && amount <= iList.get(1)) {
                        //给节点value赋值
                        jsonObject.put(DecisionRouteEnum.VALUE.getValue(), json.get("channels").toString());
                        return true;
                    }
                }
            }
        }
        return false;
    }

}
