package cn.caijiajia.channelcore.difference.skzx.crypt.util;

import org.apache.commons.codec.binary.Base64;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * aes秘钥生成器
 *
 * @author wangtaotao
 */
public class AesKeyBuilder {

    /**
     * 生产随机AES秘钥
     * @return
     */
    public static String initKey() {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
            keyGenerator.init(128, new SecureRandom(KeyBuilderUtils.randomPsd(8).getBytes()));
            SecretKey secretKey = keyGenerator.generateKey();
            return Base64.encodeBase64String(secretKey.getEncoded());
        } catch (NoSuchAlgorithmException e) {
            // 不会抛出此异常
            return null;
        }
    }
}
