package cn.caijiajia.fundcore.util.substitutor;

import org.apache.commons.lang.time.DateUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @author chenlong
 * @title: SubstitutorLookupWrap
 * @date 2019-04-28 09:56
 */
public class SubstitutorLookupWrap {

    public static String lookup(String key, Map<String, Object> map) {
        Object ret = null;
        if (key.contains("#")) {
            String[] tmp = key.split("#", 2);
            String trueKey = tmp[0];
            Object value = map.get(trueKey);
            if (tmp.length > 1) {
                ret = getMappedValue(trueKey, value, tmp[1], map);
            } else {
                ret = value;
            }
        } else {
            ret = map.get(key);
        }
        return ret == null ? "" : ret.toString();
    }

    /**
     * 根据mapType把value进行转换.
     *
     * @param value
     * @param mapType
     * @return
     */
    public static Object getMappedValue(String key, Object value, String mapType, Map<String, Object> map) {
        String[] data = mapType.split(":", 2);
        WrapType wrapType = WrapType.valueOf(data[0].toUpperCase());
        if (null == wrapType) {
            return value;
        }
        String wrapFormat = data[1];
        Object ret = null;
        switch (wrapType) {
            case DATE:
                String[] split = wrapFormat.split("\\|", 2);
                int shift = 0;
                if (split.length > 1) {
                    shift = Integer.parseInt(split[1].trim());
                }
                if (value instanceof Date) {
                    Date value1 = (Date) value;
                    Date date = DateUtils.addDays(value1, shift);
                    ret = DateFormatUtil.formatDateTime(split[0], date);
                    Date callbackValue = DateFormatUtil.parse(split[0], ret.toString());
                    map.put(Var.LOOKUP_VAL_PREFIX + key, callbackValue);
                } else {
                    throw new RuntimeException("DATE，需要时间格式value");
                }

                break;
            case RE:
                // 匹配正则,匹配后加(),成为正则group
                ret = "(" + wrapFormat + ")";
                break;
            default:
                ret = value;
        }
        return ret;
    }

    public static void main(String[] args) {
        Map<String, Object> map = new HashMap<>(4);
        map.put(Var.CURR_DATE, new Date());
        map.put("abc", "ABC");
//        String str = "CURR_DATE#DATE:yyyyMMdd| +3 ";
        String str = "#RE2:\\d\\d";

        System.err.println(str.split("\\|", 2)[0]);
        String test = SubstitutorLookupWrap.lookup(str, map);
        System.err.println(test);
    }
}
