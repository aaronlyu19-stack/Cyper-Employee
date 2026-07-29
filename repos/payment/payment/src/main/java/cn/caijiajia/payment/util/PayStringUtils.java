package cn.caijiajia.payment.util;

import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;

/**
 * @author liMingLiang
 * @date 2019/11/25
 */
public class PayStringUtils {

    private PayStringUtils() {
    }

    public static String toJsonStringOrNull(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof String) {
            return (String) obj;
        }
        return JSON.toJSONString(obj);
    }

    public static String selectMsgOrNull(String mainMsg, String subMsg) {
        if (StringUtils.isNotBlank(mainMsg)) {
            return StringUtils.trimToNull(mainMsg);
        }
        return StringUtils.trimToNull(subMsg);
    }

    public static String concatRetMsg(String retMsg1, String retMsg2) {
        if (StringUtils.isBlank(retMsg1)) {
            return StringUtils.trimToEmpty(retMsg2);
        }
        if (StringUtils.isBlank(retMsg2)) {
            return StringUtils.trimToEmpty(retMsg1);
        }
        return retMsg1 + "_" + retMsg2;
    }
}
