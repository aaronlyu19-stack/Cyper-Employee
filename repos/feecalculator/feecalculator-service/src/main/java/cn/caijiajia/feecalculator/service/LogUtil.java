package cn.caijiajia.feecalculator.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.collect.Maps;
import org.apache.commons.compress.utils.Lists;
import org.slf4j.Logger;
import org.springframework.util.Base64Utils;

import java.util.List;
import java.util.Map;

public class LogUtil {
  public static void log(Logger logger, Boolean flag, String msgKey, Object object) {
    if (flag != null && flag) {
      logger.info("key={} data=【{}】", msgKey, JSON.toJSONString(object, SerializerFeature.WriteDateUseDateFormat));
    }
  }

  public static void logBase64(Logger logger, Boolean flag, String msgKey, Object object) {
    if (flag != null && flag) {
      logger.info("key={} data=【{}】", msgKey, Base64Utils.encodeToString(JSON.toJSONBytes(object, SerializerFeature.WriteDateUseDateFormat)));
    }
  }

  public static void logBase64(Logger logger, Boolean flag, String msgKey, Object stand, Object bizflow) {
    if (flag != null && flag) {
      Map<String, Object> comMap = Maps.newHashMap();
      comMap.put("stand",stand);
      comMap.put("bizflow",bizflow);
      logger.info("key=bizFlowValidateError:{} data=【{}】", msgKey, Base64Utils.encodeToString(JSON.toJSONBytes(comMap, SerializerFeature.WriteDateUseDateFormat)));
    }
  }

  public static String logKey(String prefix,String logId){
    StringBuilder builder = new StringBuilder();
    if(prefix != null){
      builder.append(prefix);
      builder.append(" ");
    }
    if(logId != null){
      builder.append(logId);
    }
    return builder.toString();
  }

  public static List<Map<String, Map<String, Object>>> buildSparkingIn(String key, Object object) {
    Map<String, Object> subMap = Maps.newHashMap();
    subMap.put(key, object);
    Map<String, Map<String, Object>> map = Maps.newHashMap();
    map.put("INPUT", subMap);
    List<Map<String, Map<String, Object>>> list = Lists.newArrayList();
    list.add(map);
    return list;

  }
}
