package cn.caijiajia.hbloandeal.util.decision;

import com.alibaba.fastjson.JSONObject;

import java.util.Map;

public interface ReturnProcessUtil {
    String getResult(Map<String, Object> map, JSONObject jsonObject);
}
