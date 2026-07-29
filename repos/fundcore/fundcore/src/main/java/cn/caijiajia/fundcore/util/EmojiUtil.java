package cn.caijiajia.fundcore.util;

import org.apache.commons.lang3.StringUtils;

public class EmojiUtil {

    private EmojiUtil() {}

    public static String filter(String str) {
        if (StringUtils.isBlank(str)) {
            return "";
        }
        return str.replaceAll("[^(a-zA-Z0-9\\u4e00-\\u9fa5)]", "");
    }
}
