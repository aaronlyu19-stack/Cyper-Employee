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
public class AESEncoder {

    private static final PayLog PAY_LOG = PayLog.of(log);

    /**
     * 将 s 进行 BASE64 编码
     */
    private static String base64encode(byte[] src) {
        if (src == null) {
            return null;
        }
        return Base64.encodeBase64String(src);
    }

    /**
     * AES加密实现
     *
     * @param src 加密前数据字节
     */
    private static byte[] encryptMode(byte[] src, String aesKey) {
        try {
            Cipher cip = Cipher.getInstance("AES");
            cip.init(Cipher.ENCRYPT_MODE, CommonUtils.getSecretKey(aesKey));
            return cip.doFinal(src);
        } catch (Exception e3) {
            PAY_LOG.error(e3, "平安壹钱包AESEncoder出错");
        }
        return null;
    }

    /**
     * AES加密算法入口
     *
     * @param content 加密前数据
     */
    public String encrypt4Aes(String content, String aesKey) {
        try {
            byte[] src = content.getBytes(StandardCharsets.UTF_8);
            //加密
            byte[] bytOut = encryptMode(src, aesKey);
            return base64encode(bytOut);
        } catch (Exception e3) {
            PAY_LOG.error(e3, "平安壹钱包AESEncoder出错");
        }
        return null;
    }
}

