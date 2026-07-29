package cn.caijiajia.user.utils;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


public class StrUtils extends StringUtils {
    private static final String COMMA = ",";
    private static final String[] EMPTY_STRING_ARRAY = {};
    private static final String SPLIT_CHAR = COMMA;
    private static final String JOIN_CHAR = COMMA;

    /**
     * string 转 数组
     * @param str
     * @param splitChar
     * @return
     */
    public static String[] toArray(String str, String splitChar) {
        if (isNotEmpty(str) && isNotEmpty(splitChar)){
            return str.split(splitChar);
        }else {
            return EMPTY_STRING_ARRAY;
        }
    }

    /**
     * string 转 数组
     *
     * @param str 字符串
     * @return {@link String[]}
     */
    public static String[] toArray(String str) {
        return toArray(str, StrUtils.SPLIT_CHAR);
    }

    /**
     * string 转 list
     * @param str
     * @param splitChar
     * @return
     */
    public static List<String> toList(String str, String splitChar) {
        return Arrays.stream(toArray(str, splitChar))
                .collect(Collectors.toList());
    }

    /**
     * string 转 list
     *
     * @param str 字符串
     * @return {@link List}<{@link String}>
     */
    public static List<String> toList(String str) {
        return toList(str, StrUtils.SPLIT_CHAR);
    }

    /**
     * string 转 数组
     * @param stringArray
     * @param joinChar
     * @return
     */
    public static String join(String[] stringArray, String joinChar) {
        return String.join(joinChar, stringArray);
    }

    public static String join(String[] stringArray) {
        return join(stringArray, StrUtils.JOIN_CHAR);
    }


    /**
     * 获取安全手机号
     */
    public static String getSafeMobile(String mobile) {
        if (isBlank(mobile)) {
            return null;
        }
        return mobile.replaceAll("(.{3}).*(.{4})", "$1****$2");
    }

    /**
     * 获取安全姓名
     */
    public static String getSafeName(String name) {
        if (isBlank(name)) {
            return null;
        }
        name = name.trim();
        if (name.length() == 1){
            return name;
        }
        if (name.length() == 2){
            return name.replaceAll("(.{1}).*", "$1*");
        }
        return name.replaceAll("(.{1}).*(.{1})", "$1*$2");
    }
    /**
     * SQL {@code LIKE} function.
     **/
    public static boolean like(String s, String pattern){
        if (Objects.isNull(s)){
            return false;
        }
        final String regex = sqlToRegexLike(pattern);
        return Pattern.matches(regex, s);
    }
    /**
     * Translates a SQL LIKE pattern to Java regex pattern
     * */
    private static String sqlToRegexLike(String sqlPattern) {
        int i;
        final int len = sqlPattern.length();
        final StringBuilder javaPattern = new StringBuilder(len + len);
        for (i = 0; i < len; i++) {
            char c = sqlPattern.charAt(i);
            // 对java正则特殊字符进行转义
            if ("[](){}.*+?$^|#\\".indexOf(c) >= 0) {
                javaPattern.append('\\');
            }
            if (c == '_') {
                javaPattern.append('.');
            } else if (c == '%') {
                javaPattern.append("(?s:.*)");
            } else {
                javaPattern.append(c);
            }
        }
        return javaPattern.toString();
    }


}
