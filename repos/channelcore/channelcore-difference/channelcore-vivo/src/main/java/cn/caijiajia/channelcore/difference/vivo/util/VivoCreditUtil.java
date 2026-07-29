package cn.caijiajia.channelcore.difference.vivo.util;

import cn.caijiajia.channelcore.utils.DateUtil;
import org.joda.time.DateTime;

import java.util.Date;

/**
 * <pre>
 * vivo授信相关工具类
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/7/5
 */
public class VivoCreditUtil {

    public static final String VALIDATE_TIME = "20990101 000000";

    /**
     * 获取授信过期时间
     * 因资方要求,需要兼容处理减去1s后再返回
     *
     * @param expiryTime
     * @return
     */
    public static String getCreditExpireDate(Date expiryTime) {
        if (expiryTime == null) {
            return VALIDATE_TIME;
        }
        final DateTime dateTime = new DateTime(expiryTime).minusSeconds(1);
        return DateUtil.convert2Str(dateTime.toDate(), DateUtil.SIMPLE_DATE_TIME_FORMAT);
    }

    /**
     * 获取授信额度状态
     * 1. 正常
     * 2. 过期
     * @param expiryTime
     * @return
     */
    public static String getLimitStatus(Date expiryTime) {
        if (expiryTime != null && expiryTime.before(new Date())) {
            return "2";
        }
        return "1";
    }
}
