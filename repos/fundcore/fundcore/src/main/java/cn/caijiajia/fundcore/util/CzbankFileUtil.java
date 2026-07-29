package cn.caijiajia.fundcore.util;

import java.util.ArrayList;
import java.util.List;

/**
 * 稠州文件工具类
 *
 * @author liuchenglong
 * @date 2022/01/18/12:02 下午
 */
public class CzbankFileUtil {

    /**
     * 文件截取
     *
     * @param lengths 每行数据，各个字段长度集合
     * @param text    原始每行数据
     * @return 对应的字段值，组成的集合
     */
    public static List<String> substring(List<Integer> lengths, String text) {
        // text 判空
        List<String> list = new ArrayList<>();
        int start = 0;
        int end;
        for (Integer length : lengths) {
            end = start + length;
            String substring = text.substring(start, end);
            // 字符串实际长度，大于字符串直接获取的长度，则字符串包含汉字
            if (length(substring) > substring.length()) {
                // 长度差，差了几位，就说明多截取的几位，则减去长度差，重新截取一次
                end = end - (length(substring) - substring.length());
                substring = text.substring(start, end);
            }
            list.add(substring.trim());
            start = end;
        }
        return list;
    }

    /**
     * 字符串实际长度，一个中文占两个字节
     *
     * @param value 字符串
     * @return 字符串长度
     */
    public static int length(String value) {
        int valueLength = 0;
        String chinese = "[\u0391-\uFFE5]";
        /* 获取字段值的长度，如果含中文字符，则每个中文字符长度为2，否则为1 */
        for (int i = 0; i < value.length(); i++) {
            /* 获取一个字符 */
            String temp = value.substring(i, i + 1);
            /* 判断是否为中文字符 */
            if (temp.matches(chinese)) {
                /* 中文字符长度为2 */
                valueLength += 2;
            } else {
                /* 其他字符长度为1 */
                valueLength += 1;
            }
        }
        return valueLength;
    }
}
