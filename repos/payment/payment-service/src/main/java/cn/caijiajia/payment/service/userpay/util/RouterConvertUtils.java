package cn.caijiajia.payment.service.userpay.util;

import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;

public class RouterConvertUtils {

    public static String parseFact(Object obj) {
        if (obj == null) {
            return null;
        }
        return StringUtils.trimToNull(obj.toString());
    }

    public static String toStr(Object obj) {
        if (obj == null) {
            return null;
        }
        return obj.toString();
    }

    public static Boolean toBoolean(Object obj) {
        return BooleanUtils.toBooleanObject(obj == null ? null : obj.toString());
    }

    public static Boolean toBoolean(String str) {
        return BooleanUtils.toBooleanObject(str);
    }

    public static Integer toInteger(String str) {
        if (str == null) {
            return null;
        }
        double val = Double.parseDouble(str);
        return (int) val;
    }
}