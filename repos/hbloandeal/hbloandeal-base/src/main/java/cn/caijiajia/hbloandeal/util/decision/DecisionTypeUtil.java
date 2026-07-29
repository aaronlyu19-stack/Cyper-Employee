package cn.caijiajia.hbloandeal.util.decision;

import com.alibaba.fastjson.JSONObject;

import java.util.Map;

public interface DecisionTypeUtil {
    boolean getResult(Map<String, Object> map, JSONObject jsonObject);
}
