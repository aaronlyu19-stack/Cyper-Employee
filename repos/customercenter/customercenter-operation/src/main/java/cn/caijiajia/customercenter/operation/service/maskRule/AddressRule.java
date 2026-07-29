package cn.caijiajia.customercenter.operation.service.maskRule;


import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.BitSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 功能描述：对地址脱敏
 *
 * @Author zhaomengbin
 * @since 2023/6/25
 **/
@Slf4j
public class AddressRule implements IRule {
    //    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AddressRule.class)
    // 必须包含 县|区|市|镇|乡|街道

    private static final String DEFAULT_PATTERN_STR = "(?:[\\u4E00-\\u9FA5]{2,6}(?:省|自治区|特别行政区))?(?:[\\u4E00-\\u9FA5]{2,10}(?:市|自治州|地区))?(?:[\\u4E00-\\u9FA5]{1,10}(?:县|区|市|镇|乡|街|道|盟))(?:[\\u4E00-\\u9FA5\\w-]{1,10}(?:路|巷|村|府|队|楼|户|层|号|室|座|房|单元|桥|旗|栋|组|园|社|屋|幢)){1,4}[\\d+-]*";
    private Pattern addressPattern;
    private static final BitSet bitSet = new BitSet();
    private static final int PREFIX_LENGTH = 6;
    private static final int SUFFIX_LENGTH = 2;
    private static final int AND1023 = (1 << 10) - 1;

    static {
        Arrays.asList('市', '县', '区', '镇', '乡', '街', '道', '盟')
                .forEach(s -> bitSet.set(s));
    }

    /**
     * 无参构造器
     */
    public AddressRule() {
        this(DEFAULT_PATTERN_STR);
    }

    /**
     * 构造器
     * @param patterStr 匹配规则
     */
    public AddressRule(String patterStr) {
        if (StringUtils.isEmpty(patterStr)) {
            patterStr = DEFAULT_PATTERN_STR;
        }
        addressPattern = Pattern.compile(patterStr);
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
        if (!containsAddressKeyword(input)) {
            return input;
        }
        try {
            return maskByPattern(input);
        } catch (Exception e) {
            if (log.isDebugEnabled() && (System.currentTimeMillis() & AND1023) == 0) {
                log.warn(input);
            }
            return input;
        }
    }

    private String maskByPattern(String input) {
        Matcher matcher = addressPattern.matcher(input);
        StringBuffer stringBuffer = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(stringBuffer, maskAddr(matcher.group()));
        }
        matcher.appendTail(stringBuffer);
        return stringBuffer.toString();
    }

    private String maskAddr(String addr) {
        StringBuilder sb = new StringBuilder();
        if (StringUtils.length(addr) > PREFIX_LENGTH + SUFFIX_LENGTH) {
            sb.append(addr, 0, PREFIX_LENGTH).append("***").append(addr, addr.length() - SUFFIX_LENGTH, addr.length());
        } else if (StringUtils.length(addr) > 3) {
            sb.append(addr, 0, StringUtils.length(addr) - 3).append("***");
        } else {
            return addr;
        }
        return sb.toString();
    }

    private boolean containsAddressKeyword(String input) {
        for (int i = 0; i < input.length(); i++) {
            if (bitSet.get(input.charAt(i))) {
                return true;
            }
        }
        return false;
    }
}

