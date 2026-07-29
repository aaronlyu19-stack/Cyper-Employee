package cn.caijiajia.channelcore.service.util;

import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cglib.beans.BeanMap;

import java.util.*;

public class ParamUtil {
    public static Map<String, String> requestMap2Map(Map<String, String[]> requestMap) {
        Map<String, String> map = new HashMap<String, String>();
        Iterator<Map.Entry<String, String[]>> it = requestMap.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, String[]> entry = (Map.Entry) it.next();
            String[] value = (String[]) entry.getValue();
            if ((value != null) && (value.length > 0)) {
                map.put((String) entry.getKey(), value[0]);
            }
        }
        return map;
    }

    public static <T> Map<String, Object> beanToMap(T bean) {
        Map<String, Object> map = Maps.newHashMap();
        if (bean != null) {
            BeanMap beanMap = BeanMap.create(bean);
            Iterator<Map.Entry<String, Object>> iterator= beanMap.entrySet().iterator() ;
            while (iterator.hasNext()){
                Map.Entry<String, Object> entry=iterator.next();
                map.put(entry.getKey() + "", entry.getValue());
            }
        }
        return map;
    }

    public static <T> Map<String, String> beanToMapStr(T bean) {
        Map<String, String> map = Maps.newHashMap();
        if (bean != null) {
            BeanMap beanMap = BeanMap.create(bean);
            Iterator<Map.Entry<String, Object>> iterator= beanMap.entrySet().iterator() ;
            while (iterator.hasNext()){
                Map.Entry<String, Object> entry=iterator.next();
                if (entry.getValue() != null) {
                    map.put(entry.getKey() + "", String.valueOf(entry.getValue()));
                }
            }
        }
        return map;
    }

    public static String sortContentMap(Map<String, Object> contentMap) {
        if (contentMap == null) {
            return null;
        }
        Set keySet = contentMap.keySet();
        String[] keysArr = (String[]) keySet.toArray(new String[0]);
        Arrays.sort(keysArr);
        StringBuilder signedContent = new StringBuilder();
        String[] arrayOfString1;
        int j = (arrayOfString1 = keysArr).length;
        for (int i = 0; i < j; i++) {
            String key = arrayOfString1[i];
            if ((!key.equals("sign")) && (!key.equals("signed"))) {
                Object object = contentMap.get(key);
                if (object != null) {
                    signedContent.append(key).append("=").append(object).append("&");
                }
            }
        }
        String signedContentStr = signedContent.toString();
        if (signedContentStr.endsWith("&")) {
            signedContentStr = signedContentStr.substring(0, signedContentStr.length() - 1);
        }
        return signedContentStr;
    }

    public static String sortContentMapByValue(Map<String, String> contentMap) {
        if (contentMap == null) {
            return null;
        }
        Collection<String> values = contentMap.values();
        String[] valueArr = (String[]) values.toArray(new String[0]);
        Arrays.sort(valueArr);
        StringBuilder contentBuilder = new StringBuilder();
        String[] arrayOfString1;
        int j = (arrayOfString1 = valueArr).length;
        for (int i = 0; i < j; i++) {
            String value = arrayOfString1[i];
            contentBuilder.append(value);
        }
        return contentBuilder.toString();
    }

    public static String sortContentMapAndRemoveNull(Map<String, Object> contentMap) {
        if (contentMap == null) {
            return null;
        }
        Set<String> keySet = contentMap.keySet();
        String[] keysArr = (String[]) keySet.toArray(new String[0]);
        Arrays.sort(keysArr);
        StringBuilder signedContent = new StringBuilder();
        String[] arrayOfString1;
        int j = (arrayOfString1 = keysArr).length;
        for (int i = 0; i < j; i++) {
            String key = arrayOfString1[i];
            if ((!key.equals("signature")) && (!key.equals("signed"))) {
                Object object = contentMap.get(key);
                if ((object != null) && (StringUtils.isNotEmpty(object.toString()))) {
                    signedContent.append(key).append("=").append(object.toString()).append("&");
                }
            }
        }
        String signedContentStr = signedContent.toString();
        if (signedContentStr.endsWith("&")) {
            signedContentStr = signedContentStr.substring(0, signedContentStr.length() - 1);
        }
        return signedContentStr;
    }

    public static Map<String, Object> getUrlParams(String param) {
        Map<String, Object> map = new HashMap(0);
        if (StringUtils.isBlank(param)) {
            return map;
        }
        String[] params = param.split("&");
        for (int i = 0; i < params.length; i++) {
            String[] p = params[i].split("=");
            if (p.length == 2) {
                map.put(p[0], p[1]);
            }
        }
        return map;
    }

    public static String getUrlParamsByMap(Map<String, Object> map) {
        if (map == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            sb.append( entry.getKey());
            sb.append("=");
            sb.append(entry.getValue());
            sb.append("&");
        }
        String s = sb.toString();
        if (s.endsWith("&")) {
            s = StringUtils.substringBeforeLast(s, "&");
        }
        return s;
    }
}
