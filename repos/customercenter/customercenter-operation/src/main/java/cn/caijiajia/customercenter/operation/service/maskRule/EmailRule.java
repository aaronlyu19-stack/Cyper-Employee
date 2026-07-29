package cn.caijiajia.customercenter.operation.service.maskRule;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class EmailRule implements IRule {

    /**
     * 电子邮箱地址，@符号前只保前 2 位和最后 1 位，@符号 前低于 4 位的仅保留首字母，@符号后的全部保留。如：abcdefg@16 3.com—>ab****g@163.com；abc@163.com—>a**@163.com；a@163. com—>a@163.com
     **/
    private static final String DEFAULT_PATTERN_STR = "([a-zA-Z0-9._-]+)(@(?:[a-zA-Z0-9-]{2,20}(?:\\.[a-zA-Z0-9-]{2,20}){0,2}\\.[a-zA-Z]{2,6}))(?![\\w.])";
    private Pattern emailPattern;
    private static final  int AND1023 = (1 << 10) - 1;


    public EmailRule() {
        this(DEFAULT_PATTERN_STR);
    }

    public EmailRule(String patterStr) {
        if (StringUtils.isEmpty(patterStr)) {
            patterStr = DEFAULT_PATTERN_STR;
        }
        emailPattern =  Pattern.compile(patterStr);
    }

    @Override
    public String execute(String input) {
        if (!StringUtils.contains(input, "@")) {
            return input;
        }
        try {
            Matcher emailMatcher = emailPattern.matcher(input);
            String prefix;
            StringBuffer output = new StringBuffer();

            while (emailMatcher.find()) {
                prefix = getEmailMaskPrefix(emailMatcher.group(1));
                emailMatcher.appendReplacement(output, prefix + "$2");
            }

            return emailMatcher.appendTail(output).toString();
        } catch (Exception e) {
            if (log.isDebugEnabled() && (System.currentTimeMillis() & AND1023) == 0) {
                log.warn(input);
            }
            return input;
        }
    }

    private String getEmailMaskPrefix(String prefix) {
        if (StringUtils.length(prefix) > 3) {
            prefix = prefix.substring(0, 2) + "***" + prefix.charAt(prefix.length() - 1);
        } else if (StringUtils.length(prefix) == 3) {
            prefix = prefix.charAt(0) + "**";
        } else if (StringUtils.length(prefix) == 2) {
            prefix = prefix.charAt(0) + "*";
        }
        return prefix;
    }
}

