package cn.caijiajia.payment.service.paychannel.yqb.service.caps.util.encrypt;


import cn.caijiajia.payment.util.PayLog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

/**
 * @author liMingLiang
 * @date 2019-01-09
 */
@Slf4j
public class AESDecoder {

    private static final PayLog PAY_LOG = PayLog.of(log);

    /**
     * 将 BASE64 编码的字符串 s 进行解码
     */
    private static byte[] base64decode(String s) {
        if (s == null) {
            return null;
        }
        return Base64.decodeBase64(s);
    }

    private static byte[] decryptMode(byte[] src, String aesKey) {
        try {
            Cipher cip = Cipher.getInstance("AES");
            cip.init(Cipher.DECRYPT_MODE, CommonUtils.getSecretKey(aesKey));
            return cip.doFinal(src);
        } catch (Exception e3) {
            PAY_LOG.error(e3, "平安壹钱包AESDecoder出错");
        }
        return null;
    }

    /**
     * AES算法解密入口
     */
    public String decrypt4Aes2Str(String contentbase64, String aesKey) {
        String result = null;
        try {
            byte[] dst = decrypt4Aes(contentbase64, aesKey);
            if (null != dst) {
                result = new String(dst, StandardCharsets.UTF_8);
            }
        } catch (Exception e3) {
            PAY_LOG.error(e3, "平安壹钱包AESDecoder出错");
        }
        return result;
    }

    private byte[] decrypt4Aes(String contentbase64, String aesKey) {
        try {
            byte[] src = base64decode(contentbase64);
            //解密
            return decryptMode(src, aesKey);
        } catch (Exception e3) {
            PAY_LOG.error(e3, "平安壹钱包AESDecoder出错");
        }
        return null;

    }

}
