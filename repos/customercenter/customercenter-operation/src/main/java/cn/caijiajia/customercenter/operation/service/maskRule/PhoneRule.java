package cn.caijiajia.customercenter.operation.service.maskRule;

import org.apache.commons.lang3.StringUtils;

import java.util.regex.Pattern;

/**
 * 功能描述： 对手机号脱敏
 *
 * @Author zhaomengbin
 * @since 2023/6/25
 **/
public class PhoneRule implements IRule {
    /**
     * 手机号，隐藏中间四位。例如：13805830901—>138****0901
     */
    private static final String DEFAULT_PATTERN_STR = "(?<!\\d)(86)?(1[3-9]\\d)\\d{4}(\\d{4})(?!\\d)";
    private final Pattern phonePattern;

    /**
     * 无参构造器
     */
    public PhoneRule() {
        this(DEFAULT_PATTERN_STR);
    }

    /**
     * 构造器
     *
     * @param patterStr 匹配规则
     */
    public PhoneRule(String patterStr) {
        if (StringUtils.isEmpty(patterStr)) {
            patterStr = DEFAULT_PATTERN_STR;
        }
        phonePattern = Pattern.compile(patterStr);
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
            return phonePattern.matcher(input).replaceAll("$1$2****$3");
        } catch (Exception e) {
            return input;
        }
    }
}
