package cn.caijiajia.channelcore.difference.vivo.web.filter;

import java.util.Arrays;

public class StringUtil {
    public StringUtil() {
    }

    public static String fixStringLen(String str, char fillChar, int length) {
        int strLen = str.length();
        if (strLen < length) {
            char[] chars = new char[length];
            Arrays.fill(chars, 0, length - strLen, fillChar);
            System.arraycopy(str.toCharArray(), 0, chars, length - strLen, strLen);
            return new String(chars);
        } else {
            if (strLen > length) {
                str = str.substring(strLen - length);
            }

            return str;
        }
    }

    public static String trim(String str) {
        if (str != null && str.length() != 0) {
            str = str.trim();
            return str.length() == 0 ? null : str;
        } else {
            return null;
        }
    }

    public static boolean isEmpty(String str) {
        return str == null || str.trim().equals("");
    }

    public static String nullToEmpty(Object str) {
        if (str == null) {
            return "";
        }
        if (str instanceof String) {
            return (String) str;
        } else {
            return str.toString();
        }
    }
}
