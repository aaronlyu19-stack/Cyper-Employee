package cn.caijiajia.lendengine.common.util;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by houjun on 2018-1-19.
 */
public class LendengineCommonUtils {

    public static String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";

    public static final List<String> logExtendFiledS = Lists.newArrayList("bizType","lendSource","assetBank",
            "bank","assetId","assetType","stage","productCd","lendAmount","bizSerial","version");


    private LendengineCommonUtils() {
    }

    public static Date toDate(String dateStr, String... format) {
        Preconditions.checkNotNull(format, "format");
        if (StringUtils.isBlank(dateStr))
            return null;
        try {
            return DateUtils.parseDate(dateStr, format);
        } catch (ParseException e) {
            throw new RuntimeException(String.format("解析时间出错,%s:%s", dateStr, format));
        }
    }

    public static String getDateStr(Date d, String format) {
        if (d == null)
            return null;
        return new SimpleDateFormat(format).format(d);
    }


    public static Map<String, String> toMap(String jsonStr) {
        if (jsonStr == null)
            return null;
        JSONObject jo = JSON.parseObject(jsonStr);
        Map<String, String> map = new HashMap<>();
        for (Map.Entry entry : jo.entrySet()) {
            map.put(String.valueOf(entry.getKey()), String.valueOf(entry.getValue()));
        }
        return map;
    }

    public static <K, V> Map<K, V> asMap(K key, V value) {
        Map<K, V> map = new HashMap();
        map.put(key, value);
        return map;
    }

    public static String addToJson(String jsonStr, String key, Object value) {
        JSONObject jo = new JSONObject();
        if (StringUtils.isNotBlank(jsonStr))
            jo = JSON.parseObject(jsonStr);

        jo.put(key, value);
        return jo.toJSONString();
    }


    public static<T> Map<String,Object> assemblingLogExtend(T t){
        Map<String,Object> map = new HashMap<>(logExtendFiledS.size());
        JSONObject jsonObject = JSON.parseObject(JSONObject.toJSONString(t));
        logExtendFiledS.forEach((s) -> {
            if(jsonObject.containsKey(s)){
                map.put(s,jsonObject.get(s));
            }
        });

        return map;
    }
}
