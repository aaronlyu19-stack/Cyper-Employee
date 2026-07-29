package cn.caijiajia.payment.util;

import cn.caijiajia.payment.common.enums.NowPayChannel;
import cn.caijiajia.payment.common.req.ThirdPayParamsForm;
import org.apache.commons.lang3.StringUtils;

/**
 * @author liMingLiang
 * @date 2019/9/6
 */
public class NowPayUtils {

    private NowPayUtils() {
    }

    public static String calcPayChannelType(ThirdPayParamsForm paramsForm) {
        if (StringUtils.isNotBlank(paramsForm.getNowPayChannelType())) {
            return paramsForm.getNowPayChannelType();
        }
        return NowPayChannel.ALI_PAY.getType();
    }

}
