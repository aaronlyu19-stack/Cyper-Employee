package cn.caijiajia.customercenter.base.util;

import org.apache.commons.lang3.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 邮箱的工具类
 *
 * @author 林选伟
 * @date 2024-04-15
 */
public class EmailUtil {

    private static final String REGEX_EMAIL = "^[0-9a-zA-Z_]{0,19}@[0-9a-zA-Z]{1,13}(\\.(com|cn|net)){1,3}$";
    private static final String REGEX_LETTER = ".*[a-zA-Z]+.*";
    private static final Pattern PATTERN_EMAIL;
    private static final Pattern PATTERN_LETTER;

    static {
        PATTERN_EMAIL = Pattern.compile(REGEX_EMAIL);
        PATTERN_LETTER = Pattern.compile(REGEX_LETTER);
    }

    /**
     * 校验邮箱是否合理
     *
     * @param email 邮箱
     * @return 是否匹配规则
     */
    public static boolean checkEmail(String email) {
        if (StringUtils.isEmpty(email)) {
            return false;
        }
        Matcher match = PATTERN_EMAIL.matcher(email);


        return match.matches();
    }

    public static boolean judgeContainsStr(String str) {
        Matcher m = PATTERN_LETTER.matcher(str);
        return m.matches();
    }

}
