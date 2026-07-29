package cn.caijiajia.channelcore.openapi.util.dxm;

import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;

import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

/**
 * @author wuxiaoxing
 * @date 2023/7/25 15:34
 */
public class DxmKeyUtil {

    public static PublicKey toPublicKey(String algorithm, byte[] pubKey) {
        try {
            algorithm = transform(algorithm);
            KeyFactory factory = KeyFactory.getInstance(algorithm);
            X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(pubKey);
            return factory.generatePublic(x509KeySpec);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new ServiceException(ChannelBusinessErrorEnum.KEY_ERROR);
        }
    }

    public static PrivateKey toPrivateKey(String algorithm, byte[] priKey) {
        try {
            algorithm = transform(algorithm);
            KeyFactory factory = KeyFactory.getInstance(algorithm);
            PKCS8EncodedKeySpec pkcs8EncodedKeySpec = new PKCS8EncodedKeySpec(priKey);
            return factory.generatePrivate(pkcs8EncodedKeySpec);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new ServiceException(ChannelBusinessErrorEnum.KEY_ERROR);
        }
    }

    private static String transform(String algorithm) {
        if ("SM2".equalsIgnoreCase(algorithm)) {
            return "EC";
        } else {
            int i = algorithm.indexOf("/");
            return i > 0 ? algorithm.substring(0, i) : algorithm;
        }
    }

}
