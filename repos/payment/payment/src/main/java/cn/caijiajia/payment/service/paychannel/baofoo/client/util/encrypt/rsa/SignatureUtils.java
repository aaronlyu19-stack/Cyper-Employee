package cn.caijiajia.payment.service.paychannel.baofoo.client.util.encrypt.rsa;

import cn.caijiajia.payment.service.paychannel.baofoo.client.util.encrypt.FormatUtil;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

/**
 * @author BF100400
 * @date 2017/4/17
 */
public class SignatureUtils {

    /**
     * 加密算法RSA
     */
    private static final String KEY_ALGORITHM = "RSA";
    /**
     * 签名算法
     */
    private static final String SIGNATURE_ALGORITHM = "SHA1withRSA";

    private SignatureUtils() {
    }

    /**
     * 验签
     *
     * @param encryptStr 摘要
     * @param signature  签名
     * @param pubCerPath 公钥路径
     */
    public static boolean verifySignature(Path pubCerPath, String encryptStr, String signature) throws NoSuchAlgorithmException, InvalidKeySpecException, InvalidKeyException, SignatureException {
        PublicKey publicKey = RsaReadUtil.getPublicKeyFromFile(pubCerPath);
        return verify(encryptStr.getBytes(StandardCharsets.UTF_8), publicKey.getEncoded(), signature);
    }

    /**
     * 签名
     *
     * @param encryptStr 摘要
     * @param pfxPath    pfx证书路径
     * @param priKeyPass 私钥
     */
    public static String encryptByRsa(String encryptStr, Path pfxPath, String priKeyPass) throws InvalidKeySpecException, NoSuchAlgorithmException, InvalidKeyException, SignatureException {
        PrivateKey privateKey = RsaReadUtil.getPrivateKeyFromFile(pfxPath, priKeyPass);
        return sign(encryptStr.getBytes(StandardCharsets.UTF_8), privateKey.getEncoded());
    }

    /**
     * 校验数字签名
     *
     * @param data     已加密数据
     * @param keyBytes 公钥
     * @param sign     数字签名
     */
    private static boolean verify(byte[] data, byte[] keyBytes, String sign) throws InvalidKeySpecException, NoSuchAlgorithmException, InvalidKeyException, SignatureException {
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
        PublicKey publicKey = keyFactory.generatePublic(keySpec);
        Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
        signature.initVerify(publicKey);
        signature.update(data);
        return signature.verify(FormatUtil.hex2Bytes(sign));
    }

    /**
     * 用私钥对信息生成数字签名
     *
     * @param data 已加密数据
     */
    private static String sign(byte[] data, byte[] keyBytes) throws NoSuchAlgorithmException, InvalidKeySpecException, SignatureException, InvalidKeyException {
        PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
        PrivateKey privateKey = keyFactory.generatePrivate(pkcs8KeySpec);
        Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
        signature.initSign(privateKey);
        signature.update(data);
        return FormatUtil.byte2Hex(signature.sign());
    }

}
