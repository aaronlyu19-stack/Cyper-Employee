package cn.caijiajia.payment.service.paychannel.lianlianpay.client.extra.util;

import org.apache.commons.codec.binary.Base64;

/**
 * @author liMingLiang
 * @date 2019/8/29
 */
class LianLianPayBase64 {

    private LianLianPayBase64() {
    }

    static byte[] getBytesBASE64(String s) {
        if (s == null) {
            return null;
        } else {
            try {
                byte[] b = Base64.decodeBase64(s.getBytes("UTF-8"));
                return b;
            } catch (Exception var2) {
                return null;
            }
        }
    }
}
