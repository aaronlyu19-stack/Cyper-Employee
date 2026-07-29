package cn.caijiajia.payment.service.repository.translog.util;

import cn.caijiajia.payment.repository.dto.PaymentTrans;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

/**
 * @author liMingLiang
 * @date 2019/9/25
 */
@Slf4j
public class PaymentTransUtils {

    private PaymentTransUtils() {
    }

    /**
     * cn.caijiajia.payment.common.constant.ExtendKeyCode
     */
    public static boolean fetchBooleanOfExtend(PaymentTrans paymentTrans, String key) {
        JSONObject extend = fetchTransLogExtend(paymentTrans);
        return extend.getBooleanValue(key);
    }


    public static JSONObject fetchTransLogExtend(PaymentTrans paymentTrans) {
        JSONObject extend;
        if (StringUtils.isNotBlank(paymentTrans.getExtend())) {
            extend = JSON.parseObject(paymentTrans.getExtend());
        } else {
            extend = new JSONObject();
        }
        return extend;
    }

    /**
     * cn.caijiajia.payment.common.constant.ExtendKeyCode
     */
    public static void putExtend(PaymentTrans paymentTrans, String key, String value) {
        JSONObject extend = fetchTransLogExtend(paymentTrans);
        extend.put(key, value);
        paymentTrans.setExtend(extend.toJSONString());
    }

}
