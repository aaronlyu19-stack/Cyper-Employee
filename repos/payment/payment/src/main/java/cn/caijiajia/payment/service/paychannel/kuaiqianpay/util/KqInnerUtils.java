package cn.caijiajia.payment.service.paychannel.kuaiqianpay.util;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.util.PayExceptionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import java.math.BigDecimal;

/**
 * @author liMingLiang
 * @date 2019-05-15
 */
public class KqInnerUtils {

    private static final int UID_COMPRESSED_LENGTH = 32;
    private static final String JXD_UID_PREFIX = "jxd";

    private KqInnerUtils() {
    }

    public static String compressUid(String uidRaw) {
        String uid = StringUtils.replace(uidRaw, "-", "");
        if (StringUtils.length(uid) > UID_COMPRESSED_LENGTH && uid.startsWith(JXD_UID_PREFIX)) {
            uid = StringUtils.removeStart(uid, JXD_UID_PREFIX);
        }
        if (StringUtils.length(uid) != UID_COMPRESSED_LENGTH) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.KUAIQIAN_REQUEST_PARAM_UID_ERROR, "uid:" + uidRaw);
        }
        return uid;
    }

    public static String fenLong2YuanStr(Long fen) {
        return fenLong2YuanBigDecimal(fen).toString();
    }

    /**
     * 元转成分类型
     * "10.00" 转成 1000分
     * "10" 转成 1000分
     */
    public static Long yuanStr2FenLong(String yuan) {
        if (yuan == null) {
            return null;
        }
        if (yuan.contains(".")) {
            BigDecimal dy = new BigDecimal(yuan);
            return dy.multiply(new BigDecimal(100)).longValue();
        }
        return Long.parseLong(yuan) * 100;
    }

    private static BigDecimal fenLong2YuanBigDecimal(long fen) {
        return NumberUtils.createBigDecimal(Long.toString(fen))
                .setScale(2, BigDecimal.ROUND_HALF_UP)
                .divide(new BigDecimal(100), BigDecimal.ROUND_HALF_UP);
    }
}
