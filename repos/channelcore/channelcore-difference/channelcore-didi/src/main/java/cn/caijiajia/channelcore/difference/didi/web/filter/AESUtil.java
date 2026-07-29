package cn.caijiajia.channelcore.difference.didi.web.filter;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.util.Base64;

public class AESUtil {
    private static final String AES = "AES";

    private static final String AES_TYPE = "AES/ECB/PKCS5Padding";

    public static String encrypt(String keyStr, String originData) throws Exception {
        Key keySpec = new SecretKeySpec(keyStr.getBytes(), "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(1, keySpec);
        byte[] dataByte = cipher.doFinal(originData.getBytes());
        String s = Base64.getEncoder().encodeToString(dataByte);
        return s.replace("\n", "").replace("\r", "");
    }

    public static String decrypt(String keyStr, String data) throws Exception {
        Base64.Decoder decoder = Base64.getDecoder();
        Key keySpec = new SecretKeySpec(keyStr.getBytes(), "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(2, keySpec);
        byte[] dataByte = cipher.doFinal(decoder.decode(data));
        return new String(dataByte);
    }
}
