package cn.caijiajia.payment.service.paychannel.kuaiqianpay.util;

import cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.exception.KqRespErrorMsg;
import org.apache.commons.lang3.StringUtils;

/**
 * @author liMingLiang
 * @date 2019/9/11
 */
public class KqRespDealUtils {

    /**
     * 通用错误码，待详细定义
     */
    private static final String ERROR_CODE = "B.MGW.0170";


    private KqRespDealUtils() {
    }

    /**
     * 判断是否为交易未找到
     */
    public static boolean tradeNotFound(KqRespErrorMsg errorMsg) {
        return tradeNotFound(errorMsg.getErrorCode(), errorMsg.getErrorMessage());
    }

    private static boolean tradeNotFound(String errorCode, String errorMsg) {
        if (!StringUtils.equalsIgnoreCase(errorCode, ERROR_CODE)) {
            return false;
        }
        if (StringUtils.isBlank(errorMsg)) {
            return false;
        }
        if (StringUtils.startsWithIgnoreCase(errorMsg, "No transaction") && StringUtils.endsWithIgnoreCase(errorMsg, "exists!")) {
            return true;
        }
        return false;
    }
}
