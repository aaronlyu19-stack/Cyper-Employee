package cn.caijiajia.payment.service.paychannel.allinpay.delegator.biz.allinchinapay.creditrepay.encrypt;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;

@Slf4j
public class AllInChinaPayUtils {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private AllInChinaPayUtils() {
    }

    public static String encryptByPrivateKey(String params, String privateKey) {
        try {
            byte[] encodedData = AllinChinaPayRsaUtils.encryptByPrivateKey(params.getBytes(), privateKey);
            return AllInChinaPayBase64Utils.encode(encodedData);
        } catch (NoSuchAlgorithmException | IOException | IllegalBlockSizeException | BadPaddingException | InvalidKeyException | NoSuchPaddingException | InvalidKeySpecException e) {
            PAY_LOG.error(e, LogPayLoad.of(ErrorRspCodeEnum.ALLIN_CHINAPAY_CREDIT_CARD_REPAY_ENCRYPT_ERROR.getMsg() + ", 私钥加密", params));
            throw ExceptionUtils.newServerException(ErrorRspCodeEnum.ALLIN_CHINAPAY_CREDIT_CARD_REPAY_ENCRYPT_ERROR, e);
        }
    }

    public static String decryptByPublicKey(String encodedData, String publicKey) {
        try {
            byte[] decodedData = AllinChinaPayRsaUtils.decryptByPublicKey(AllInChinaPayBase64Utils.decode(encodedData), publicKey);
            return AllInChinaPayBase64Utils.encode(decodedData);
        } catch (NoSuchAlgorithmException | IOException | IllegalBlockSizeException | BadPaddingException | InvalidKeyException | NoSuchPaddingException | InvalidKeySpecException e) {
            PAY_LOG.error(e, LogPayLoad.of(ErrorRspCodeEnum.ALLIN_CHINAPAY_CREDIT_CARD_REPAY_ENCRYPT_ERROR.getMsg() + ", 公钥解密", encodedData));
            throw ExceptionUtils.newServerException(ErrorRspCodeEnum.ALLIN_CHINAPAY_CREDIT_CARD_REPAY_ENCRYPT_ERROR, e);
        }
    }

    public static String sign(String params, String privateKey) {
        try {
            return AllinChinaPayRsaUtils.sign(params.getBytes(), privateKey);
        } catch (NoSuchAlgorithmException | SignatureException | InvalidKeyException | InvalidKeySpecException e) {
            PAY_LOG.error(e, LogPayLoad.of(ErrorRspCodeEnum.ALLIN_CHINAPAY_CREDIT_CARD_REPAY_ENCRYPT_ERROR.getMsg() + ", 私钥签名", params));
            throw ExceptionUtils.newServerException(ErrorRspCodeEnum.ALLIN_CHINAPAY_CREDIT_CARD_REPAY_ENCRYPT_ERROR, e);
        }
    }

    public static boolean verify(String params, String publicKey, String sign) {
        try {
            return AllinChinaPayRsaUtils.verify(params.getBytes(), publicKey, sign);
        } catch (NoSuchAlgorithmException | InvalidKeyException | SignatureException | InvalidKeySpecException e) {
            PAY_LOG.error(e, LogPayLoad.of(ErrorRspCodeEnum.ALLIN_CHINAPAY_CREDIT_CARD_REPAY_ENCRYPT_ERROR.getMsg() + ", 公钥验签", params));
            throw ExceptionUtils.newServerException(ErrorRspCodeEnum.ALLIN_CHINAPAY_CREDIT_CARD_REPAY_ENCRYPT_ERROR, e);
        }
    }
}
