/*
package cn.caijiajia.accountingoperation.service.impl.abs;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.net.util.Base64;
import org.apache.hadoop.hive.ql.exec.UDF;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.NoSuchAlgorithmException;


*/
/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2020/02/07 14:45
 *//*

public class AesForAbsUtil extends UDF{
    private static Cipher cipher;
    private final static String cryptTpye = "AES";

    private static final Logger LOG = LoggerFactory.getLogger(AesForAbsUtil.class);

    public static void Decrypt() {
        try {
            cipher = Cipher.getInstance("AES");
        } catch (NoSuchAlgorithmException e) {
            LOG.error("NoSuchAlgorithmException", e);
        } catch (NoSuchPaddingException e) {
            LOG.error("NoSuchPaddingException", e);
        }
    }

    */
/**
     * 得到密钥key
     *//*

    public static String getRawKey() {

        try {
            KeyGenerator kgen = KeyGenerator.getInstance(cryptTpye);// 获取密匙生成器
            kgen.init(128); // 192 and 256 bits may not be available
            SecretKey skey = kgen.generateKey();// 生成密匙，可用多种方法来保存密匙
            byte[] raw = skey.getEncoded();
            return asHex(raw);
        } catch (Exception e) {
            return "";
        }
    }

    */
/**
     * 转为十六进制
     *//*

    private static String asHex(byte buf[]) {
        StringBuffer strbuf = new StringBuffer(buf.length * 2);
        int i;

        for (i = 0; i < buf.length; i++) {
            if (((int) buf[i] & 0xff) < 0x10)
                strbuf.append("0");
            strbuf.append(Long.toString((int) buf[i] & 0xff, 16));
        }
        return strbuf.toString();
    }



    public static String EnEvaluate(String input, String pwd) {
        try {
            if(StringUtils.isBlank(input)){
                return input;
            }
            Decrypt();
            String passwordStr = pwd == null ? "LatteDataSecrets" : pwd;
            byte[] password = passwordStr.getBytes();
            // The password need to be 8, 16, 32 or 64 characters long to be used in AES encryption
            SecretKeySpec keySpec = new SecretKeySpec(password, "AES");
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);
            String output = Base64.encodeBase64String(cipher.doFinal(input.getBytes()));
            if (input != null) {
                if (input.length() > 4) {
                    return output.trim() + input.substring(input.length() - 4);
                } else {
                    return output.trim() + "****";
                }
            }
            return output;

        } catch (Exception e) {
              LOG.error("Encrypt the input string '{}' failed with message '{}'.", input, e);
        }
        return input;
    }



    public static String evaluate(String input, String pwd) {
        try {
            Decrypt();
            input = input.substring(0, input.length() - 4);
            String passwordStr = pwd == null ? "LatteDataSecrets" : pwd;
            byte[] password = passwordStr.getBytes();
            // The password need to be 8, 16, 32 or 64 characters long to be used in AES encryption. It should also be the same which is used while encryption.
            SecretKeySpec keySpec = new SecretKeySpec(password, "AES");
            cipher.init(Cipher.DECRYPT_MODE, keySpec);
            String output = new String(cipher.doFinal(Base64.decodeBase64(input)));
            return output.trim();

        } catch (Exception e) {
            LOG.error("Decrypt the input string '{}' failed with message '{}'.", input, e);
        }
        return input;
    }
*/
/*
    public static void main(String[] args){
        String testStr = "你好，2020!";
        // String pwd = "b4450bdee63089a2b6190066692cdc5b";
        String pwd = "61e81b722e0fc456";//getRawKey();
        String enStr =  EnEvaluate(testStr, pwd);
       // String enStr = "PhrZ6PuPXn6a8NhDiS88vA==****";
       //  String pwd = "8888888888888888";

        String afterString = evaluate(enStr,pwd);
        System.out.println("-----"+afterString);

    }*//*

}
*/
