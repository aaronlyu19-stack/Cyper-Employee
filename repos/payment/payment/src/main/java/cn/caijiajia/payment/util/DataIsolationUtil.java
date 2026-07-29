package cn.caijiajia.payment.util;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2019-07-08 15:54
 */
public class DataIsolationUtil {

    public static final String UID_PREFIX = "jxd-%";

    private static final String SHUHE = "shuhe";
    private static final String ZHIHE = "zhihe";

    private DataIsolationUtil() {
    }

    /**
     * ZHIHE SHUHE 都有 返回空
     * ZHIHE 返回 true
     * SHUHE 返回 false
     */
    public static Boolean isNeedDataIsolation(List<String> enterprises) {
        if (CollectionUtils.isEmpty(enterprises)) {
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.ENTERPRISE_NOT_EXIST);
        }
        Boolean isNeedDataIsolation = null;
        if (enterprises.contains(SHUHE)) {
            isNeedDataIsolation = false;
        } else if (enterprises.contains(ZHIHE)) {
            isNeedDataIsolation = true;
        }
        return isNeedDataIsolation;
    }

}
