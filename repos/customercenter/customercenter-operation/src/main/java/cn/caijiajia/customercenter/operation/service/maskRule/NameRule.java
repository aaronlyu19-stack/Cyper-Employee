package cn.caijiajia.customercenter.operation.service.maskRule;

import org.apache.commons.lang3.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 功能描述：姓名脱敏处理
 *
 * @author 刘豪
 * @date 2024/6/25 20:01
 */
public class NameRule implements IRule {
    /**
     * 姓名处理：只处理2-15位中文
     */
    private static final String DEFAULT_PATTERN_STR = "(?:[\\u4E00-\\u9FA5]{2,15})";
    private final Pattern namePattern;
    /**
     * 无参构造器
     */
    public NameRule() {
        this(DEFAULT_PATTERN_STR);
    }

    /**
     * 构造器
     * @param patterStr 匹配规则
     */
    public NameRule(String patterStr) {
        if (StringUtils.isEmpty(patterStr)) {
            patterStr = DEFAULT_PATTERN_STR;
        }
        namePattern = Pattern.compile(patterStr);
    }

    /**
     * 对给定的字符串执行脱敏操作。
     * 如果输入字符串为空或不匹配任何脱敏规则，则直接返回原字符串。
     * 使用正则表达式匹配需要脱敏的部分，并通过自定义规则对其进行脱敏处理。
     *
     * @param input 待处理的字符串。
     * @return 处理后的字符串。
     */
    @Override
    public String execute(String input) {

        try {
            // 姓名脱敏
            if (StringUtils.isEmpty(input)) {
                return input;
            }
            Matcher tokenMatcher = namePattern.matcher(input);
            // 初始化一个StringBuffer对象，用于存储处理后的输出字符串
            StringBuffer output = new StringBuffer();

            // 当Matcher对象找到与正则表达式匹配的部分时，进行循环处理
            while (tokenMatcher.find()) {
                // 从匹配到的子串中提取第3个组，并通过getToken方法获取掩码值
                String mask = buildNameStr(tokenMatcher.group(0));

                // 将原始匹配到的token替换为掩码值，并添加到输出字符串中
                tokenMatcher.appendReplacement(output, mask);
            }

            // 添加剩余未处理部分到输出字符串，并返回最终处理完成的结果字符串
            return tokenMatcher.appendTail(output).toString();
        } catch (Exception e) {
            return input;
        }
    }

    private String buildNameStr(String group) {
        if (group.length() == 2) {
            return group.charAt(0)+ "*";
        }
        return group.charAt(0) + "*" + group.charAt(group.length() - 1);
    }
}
