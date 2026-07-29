package cn.caijiajia.fundcore.util;

/**
 * @author MJC
 * @create 2021/7/14
 * @desc 字符串转换类
 **/
public class StringConvertUtils {

    public static String firstUpper(String filed) {
        char[] chars = filed.toCharArray();
        chars[0] -= 32;
        return String.valueOf(chars);

    }

    public static String firstLower(String filed) {
        char[] chars = filed.toCharArray();
        chars[0] += 32;
        return String.valueOf(chars);

    }


}
