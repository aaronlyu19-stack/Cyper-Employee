package cn.caijiajia.customercenter.operation.service.maskRule;

import org.apache.commons.lang3.StringUtils;

import java.util.regex.Pattern;

/**
 * 功能描述：对银行卡号脱敏
 * <p>
 * 16~19
 *
 * @Author zhaomengbin
 * @since 2023/6/25
 **/
public class BankCardRule implements IRule {
    /**
     * 1、银行卡号，隐藏要求是只保留前 4 位和末 4 位。如： 6214850235384578—>6214********4578
     * 2、目前银行卡没有统一的规范，有16，17，18，19位。这里取16、19位来脱敏
     */
    private static final String DEFAULT_PATTERN_STR = "(?<!\\d)(\\d{4})\\d{8,11}([\\d]{4})(?!\\d)";

    private Pattern bankCardPattern;

    public BankCardRule() {
        this(DEFAULT_PATTERN_STR);
    }

    public BankCardRule(String patterStr) {
        if (StringUtils.isEmpty(patterStr)) {
            patterStr = DEFAULT_PATTERN_STR;
        }
        bankCardPattern = Pattern.compile(patterStr);
    }

    @Override
    public String execute(String input) {
        try {
            return bankCardPattern.matcher(input).replaceAll("$1***$2");
        } catch (Exception e) {
            return input;
        }
    }

}
