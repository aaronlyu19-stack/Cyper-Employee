package cn.caijiajia.customercenter.operation.service.maskRule;

import org.apache.commons.lang3.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 功能描述：对身份证号脱敏
 *
 * @Author zhaomengbin
 * @since 2023/6/25
 **/
public class IdCardRule implements IRule {
    /**
     * 身份证号码，最低要求是隐藏中间生日字段部分，当不影 响数据使用效果时要求仅保留身份证号码前 4 位。 如:421127198908087813—>4211******7813—>4211**********
     **/
    private static final String DEFAULT_PATTERN_STR = "(?<!\\d)(\\d{4})\\d{10}([\\d]{3}[\\dXx])(?!\\d)";
    private Pattern idCardPattern;
    /**
     * 无参构造器
     */
    public IdCardRule() {
        this(DEFAULT_PATTERN_STR);
    }

    /**
     * 构造器
     * @param patterStr 匹配规则
     */
    public IdCardRule(String patterStr) {
        if (StringUtils.isEmpty(patterStr)) {
            patterStr = DEFAULT_PATTERN_STR;
        }
        idCardPattern = Pattern.compile(patterStr);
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
            Matcher matcher = idCardPattern.matcher(input);
            return matcher.replaceAll("$1******$2");
        } catch (Exception e) {
            return input;
        }
    }

}
