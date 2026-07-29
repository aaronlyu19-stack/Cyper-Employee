package cn.caijiajia.payment.service.paychannel.lianlianpay.client.extra.util;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;

import java.io.UnsupportedEncodingException;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

/**
 * @author liMingLiang
 * @date 2019/8/29
 */
@Slf4j
public class TraderRSAUtils {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private TraderRSAUtils() {
    }

    public static String sign(String priKey, String signStr) {
        try {
            PKCS8EncodedKeySpec priPKCS8 = new PKCS8EncodedKeySpec(LianLianPayBase64.getBytesBASE64(priKey));
            KeyFactory keyf = KeyFactory.getInstance("RSA");
            PrivateKey myPriKey = keyf.generatePrivate(priPKCS8);
            Signature signet = Signature.getInstance("MD5withRSA");
            signet.initSign(myPriKey);
            signet.update(signStr.getBytes("UTF-8"));
            byte[] signed = signet.sign();
            return new String(Base64.encodeBase64(signed));
        } catch (InvalidKeyException | UnsupportedEncodingException | SignatureException | InvalidKeySpecException | NoSuchAlgorithmException e) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.LIANLIAN_SIGN_CREATE_FAILED, signStr + "「" + priKey + "」", e);
        }
    }

    public static boolean checkSign(String pubKeyStr, String oidStr, String signedStr) {
        try {
            X509EncodedKeySpec bobPubKeySpec = new X509EncodedKeySpec(LianLianPayBase64.getBytesBASE64(pubKeyStr));
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            PublicKey pubKey = keyFactory.generatePublic(bobPubKeySpec);
            byte[] signed = LianLianPayBase64.getBytesBASE64(signedStr);
            Signature signCheck = Signature.getInstance("MD5withRSA");
            signCheck.initVerify(pubKey);
            signCheck.update(oidStr.getBytes("UTF-8"));
            return signCheck.verify(signed);
        } catch (Exception var8) {
            PAY_LOG.error(var8, "签名验证异常");
            return false;
        }
    }
}
