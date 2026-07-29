package cn.caijiajia.payment.service.paychannel.baidupay.client.util;

import cn.caijiajia.payment.util.MD5;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.lang.reflect.Method;

/**
 * @Author: YantaoSha
 * @Description:
 * @Date: Created in 下午5:50 2018/3/21
 */
@Slf4j
public class AESUtils {

    private static final String CHAR_SET = "GBK";

    private AESUtils() {
    }

    /**
     * 将sourceStr根据passwordKey进行加密
     */
    public static String encrypt(String sourceStr, String passwordKey) {
        try {
            // get key
            byte[] md = MD5.md5SrcDigest(passwordKey);
            SecretKeySpec key = new SecretKeySpec(md, "AES");
            // encrypt 加密算法有漏洞，不过不可随意修改
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding"); // NOSONAR
            cipher.init(Cipher.ENCRYPT_MODE, key);
            byte[] result = cipher.doFinal(sourceStr.getBytes(CHAR_SET));

            // base64 encode
            return encodeBase64(result);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 对字节流进行64位编码
     */
    private static String encodeBase64(byte[] input) throws Exception {
        Class cla = Class.forName("com.sun.org.apache.xerces.internal.impl.dv.util.Base64");
        Method mainMethod = cla.getMethod("encode", byte[].class);
        mainMethod.setAccessible(true);
        Object[] objInput = new Object[]{input};
        Object retObj = mainMethod.invoke(null, objInput);
        return (String) retObj;
    }
}
