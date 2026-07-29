package cn.caijiajia.payment.service.paychannel.allinpay.delegator.biz.allinchinapay.creditrepay.encrypt;


import org.apache.commons.codec.binary.Base64;

public class AllInChinaPayBase64Utils {

    private AllInChinaPayBase64Utils() {
    }

    /**
     * <p>
     * BASE64字符串解码为二进制数据
     * </p>
     */
    public static byte[] decode(String base64Str) {
        return new Base64().decode(base64Str);
    }

    /**
     * <p>
     * 二进制数据编码为BASE64字符串
     * </p>
     */
    public static String encode(byte[] bytes) {
        return new Base64().encodeToString(bytes);
    }
}
