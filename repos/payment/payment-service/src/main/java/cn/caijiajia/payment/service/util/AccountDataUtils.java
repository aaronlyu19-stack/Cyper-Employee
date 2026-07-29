package cn.caijiajia.payment.service.util;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.lang3.StringUtils;

import cn.caijiajia.payment.common.constant.inner.PaymentConstants;

/**
 * AccountDataUtils
 *
 * @author Chongming Zhou
 */
public class AccountDataUtils {

    /**
     * 提取单据编号
     *
     * @param purpose 交易流水备注
     *
     * @return 单据编号
     */
    public static Optional<String> extractItemNo(String purpose) {
        if (StringUtils.isBlank(purpose)) {
            return Optional.empty();
        }
        Pattern pattern = Pattern.compile(PaymentConstants.ITEM_PAY_NO_PATTERN);
        Matcher matcher = pattern.matcher(purpose);
        if (matcher.find()) {
            return Optional.of(matcher.group());
        }
        return Optional.empty();
    }

}
