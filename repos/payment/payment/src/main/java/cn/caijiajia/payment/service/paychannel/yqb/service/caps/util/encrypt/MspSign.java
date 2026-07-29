package cn.caijiajia.payment.service.paychannel.yqb.service.caps.util.encrypt;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.util.PayExceptionUtils;
import org.apache.commons.codec.binary.Base64;

import java.nio.charset.Charset;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;


/**
 * @author limingliang
 */
public class MspSign {
    /**
     * 算法名称
     */
    private static final String ALGORITHM = "RSA";

    private MspSign() {
    }

    /**
     * 签名入口
     */
    public static String sign(String originText, String rsaPrivateKey) {
        try {
            // 用base64解码
            byte[] privKeyByte = Base64.decodeBase64(rsaPrivateKey);
            // 私钥需要使用pkcs8格式的
            PKCS8EncodedKeySpec privateKeySpec = new PKCS8EncodedKeySpec(privKeyByte);
            KeyFactory kf = KeyFactory.getInstance(ALGORITHM);
            PrivateKey privateKey = kf.generatePrivate(privateKeySpec);
            // 加签
            return Base64.encodeBase64String(signBase(originText.getBytes(Charset.forName("UTF-8")), privateKey, "SHA1WithRSA"));
        } catch (Exception e) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.YQB_CAPS_RSA_SIGNITURE_SIGN_ERROR, "originText:" + originText + ", rsaPrivateKey:" + rsaPrivateKey);
        }
    }

    /**
     * 验证签名
     *
     * @param strPubKey  签名方法类型
     * @param signature  签名
     * @param originText 待签原文
     */
    public static void verifySign(String strPubKey, String signature, String originText) {
        try {
            byte[] pubKeyByte = Base64.decodeBase64(strPubKey);
            // 公钥使用x509格式的
            X509EncodedKeySpec pubKeySpec = new X509EncodedKeySpec(pubKeyByte);
            KeyFactory kf = KeyFactory.getInstance(ALGORITHM);
            PublicKey pubKey = kf.generatePublic(pubKeySpec);
            boolean verified = verifySignBase(originText.getBytes(Charset.forName("UTF-8")), hexStr2Bytes(signature), pubKey, "SHA1WithRSA");
            if (!verified) {
                throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.YQB_CAPS_RSA_SIGNITURE_VERIFY_ERROR, "strPubKey:" + strPubKey + ", signature:" + signature + ", originText:" + originText);
            }
        } catch (Exception e) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.YQB_CAPS_RSA_SIGNITURE_VERIFY_ERROR, "strPubKey:" + strPubKey + ", signature:" + signature + ", originText:" + originText);
        }
    }

    /**
     * ***********************************************************************************************
     * ** 用openssl产生的私钥签名
     *
     * @param text         用于签名数据
     * @param key          openssl产生的私钥
     * @param instanceType 签名实例类型
     * @return Encrypted 签名
     */

    private static byte[] signBase(byte[] text, PrivateKey key, String instanceType) throws NoSuchAlgorithmException, InvalidKeyException, SignatureException {
        byte[] signatureText;
        final Signature signature = Signature.getInstance(instanceType);
        signature.initSign(key);
        signature.update(text);
        signatureText = signature.sign();
        return signatureText;
    }

    private static byte[] hexStr2Bytes(String src) {
        // 对输入值进行规范化整理
        src = src.trim().replace(" ", "").toUpperCase();
        // 处理值初始化
        int m;
        int n;
        // 计算长度
        int iLen = src.length() / 2;
        // 分配存储空间
        byte[] ret = new byte[iLen];

        for (int i = 0; i < iLen; i++) {
            m = i * 2 + 1;
            n = m + 1;
            ret[i] = (byte) (Integer.decode("0x" + src.substring(i * 2, m) + src.substring(m, n)) & 0xFF);
        }
        return ret;
    }

    /**
     * ***********************************************************************************************
     * ** 用加密机产生的公钥验证签名
     *
     * @param text         用于签名数据
     * @param signMessage  签名
     * @param key          加密机产生的公钥
     * @param instanceType 签名实例类型
     * @return verifyResult 是否通过验证
     */
    private static boolean verifySignBase(byte[] text, byte[] signMessage, PublicKey key, String instanceType) throws InvalidKeyException, SignatureException, NoSuchAlgorithmException {
        final Signature signature = Signature.getInstance(instanceType);
        signature.initVerify(key);
        signature.update(text);
        return signature.verify(signMessage);
    }
}
