package cn.caijiajia.hbloandeal.util;

import com.alibaba.fastjson.JSONObject;

public class BeanCopyUtil {
    public static <T> T deepCopy(Object obj, Class<T> targetType) {
        if (obj == null) {
            return null;
        }
        String jsonString = JSONObject.toJSONString(obj);
        return JSONObject.parseObject(jsonString, targetType);
    }
}

