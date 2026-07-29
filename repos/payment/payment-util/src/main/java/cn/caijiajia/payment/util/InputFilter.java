package cn.caijiajia.payment.util;

/**
 * InputFilter
 *
 * @author Chongming Zhou
 */
public class InputFilter {

    // 过滤特殊字符的正则表达式
    private static final String SPECIAL_CHARACTERS_REGEX = "['\";\\-\\-/*%()]";

    /**
     * 过滤特殊字符
     *
     * @param input 输入字符串
     * @return 过滤后的字符串
     */
    public static String filterSpecialCharacters(String input) {
        if (input == null) {
            return null;
        }

        // 使用正则表达式替换特殊字符为空字符串
        return input.replaceAll(SPECIAL_CHARACTERS_REGEX, "");
    }

}
