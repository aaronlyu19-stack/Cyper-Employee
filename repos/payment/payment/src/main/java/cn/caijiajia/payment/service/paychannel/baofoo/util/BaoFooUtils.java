package cn.caijiajia.payment.service.paychannel.baofoo.util;

import cn.caijiajia.payment.common.constant.PayStatus;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.util.PayUtils;

import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019/10/22
 */
public class BaoFooUtils {


    private BaoFooUtils() {
    }

    public static PayStatus overTimeForPayStatus(Date launchTime) {
        return overTimeForPayStatus(launchTime, PayUtils.DEFAULT_MAKE_FAILURE_MINUTE);
    }

    public static TransResultStatus overTimeForTransResultStatus(Date launchTime) {
        return Enum.valueOf(TransResultStatus.class, overTimeForPayStatus(launchTime, PayUtils.DEFAULT_MAKE_FAILURE_MINUTE).name());
    }

    public static PayStatus overTimeForPayStatus(Date launchTime, int minutes) {
        if (PayUtils.overtime(launchTime, minutes)) {
            return PayStatus.FAILED;
        }
        return PayStatus.UNKNOWN;
    }
}
