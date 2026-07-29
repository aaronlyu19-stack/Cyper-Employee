package cn.caijiajia.channelcore.difference.skzx.crypt.util;

import cn.caijiajia.channelcore.difference.skzx.crypt.enums.EncryptEnum;
import org.apache.commons.codec.binary.Base64;

import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;


/**
 * des秘钥生成器
 *
 * @author wangtaotao
 */
public class DesKeyBuilder {

    /**
     * 生产随机DES秘钥
     *
     * @return
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeySpecException
     * @throws InvalidKeyException
     */
    public static String initKey() throws NoSuchAlgorithmException, InvalidKeySpecException, InvalidKeyException {
        return initKey(KeyBuilderUtils.randomPsd(8));
    }

    private static String initKey(String password) throws NoSuchAlgorithmException, InvalidKeySpecException, InvalidKeyException {
        DESKeySpec desKeySpec = new DESKeySpec(password.getBytes(StandardCharsets.UTF_8));
        SecretKeyFactory secretKeyFactory = SecretKeyFactory.getInstance(EncryptEnum.DES.getCode());
        SecretKey secretKey = secretKeyFactory.generateSecret(desKeySpec);
        return Base64.encodeBase64String(secretKey.getEncoded());
    }
}
