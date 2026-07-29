package cn.caijiajia.customercenter.operation.service.maskRule;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

/**
 * 功能描述：公司名称脱敏处理
 *
 * @author 刘豪
 * @date 2025/12/10
 */
@Slf4j
public class CompanyRule implements IRule {

    /**
     * 对给定的公司名称执行脱敏操作。
     * 规则：保留前1位和后4位，中间全部加*；如果小于6位，则全部为*
     *
     * @param input 待处理的字符串。
     * @return 处理后的字符串。
     */
    @Override
    public String execute(String input) {
        try {
            if (StringUtils.isEmpty(input)) {
                return input;
            }

            int length = input.length();

            // 如果小于6位，全部替换为*
            if (length < 6) {
                return StringUtils.repeat("*", length);
            }

            // 保留前1位和后4位，中间全部加*
            String prefix = input.substring(0, 1);
            String suffix = input.substring(length - 4);
            int maskLength = length - 5;
            String mask = StringUtils.repeat("*", maskLength);

            return prefix + mask + suffix;
        } catch (Exception e) {
            log.error("公司名称脱敏处理异常", e);
            return input;
        }
    }
}
