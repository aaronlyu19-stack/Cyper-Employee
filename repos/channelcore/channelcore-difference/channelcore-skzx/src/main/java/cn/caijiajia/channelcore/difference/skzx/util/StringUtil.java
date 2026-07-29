package cn.caijiajia.channelcore.difference.skzx.util;


import java.util.Optional;

/**
 * <pre>
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/14
 */
public class StringUtil {

    public static String amtParseStr(Integer amt) {
        return Optional.ofNullable(amt).map(it -> it/100).map(String::valueOf).orElse("0");
    }

    public static String amtParseStr(Integer amt, String defaultValue) {
        return Optional.ofNullable(amt).map(it -> it/100).map(String::valueOf).orElse(defaultValue);
    }

    public static String parseStr(Float amt) {
        return Optional.ofNullable(amt).map(String::valueOf).orElse("0");
    }

    public static String parseStr(Float amt, String defaultValue) {
        return Optional.ofNullable(amt).map(String::valueOf).orElse(defaultValue);
    }
}
