package cn.caijiajia.channelcore.components.common.sign;

import cn.caijiajia.channelcore.constants.channelfront.SignTypeEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.repository.entity.EncryptDecryptConfig;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONPath;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.parser.Feature;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringSubstitutor;
import org.jolokia.util.Base64Util;
import org.springframework.stereotype.Service;

import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/4/18 15:58
 */
@Slf4j
@Service
public class RsaSignService implements ISignService {
    private static final String RSA_ALGORITHM = "RSA";

    @Override
    public String getSignType() {
        return SignTypeEnum.RSA.name();
    }

    @Override
    public String sign(String param, EncryptDecryptConfig encryptDecryptConfig) {
        try {
        Map<String, String> paramsMap = JSON.parseObject(param, new TypeReference<Map<String, String>>() {
        }, Feature.OrderedField);
        StringSubstitutor stringSubstitutor = new StringSubstitutor(paramsMap);
        Signature signature = Signature.getInstance(encryptDecryptConfig.getSignAlgorithm());

        //通过PKCS#8编码的Key指令获得私钥对象
        PKCS8EncodedKeySpec pkcs8KeySpec =
                new PKCS8EncodedKeySpec(Base64Util.decode(encryptDecryptConfig.getInnerPrk()));
        KeyFactory keyFactory = KeyFactory.getInstance(encryptDecryptConfig.getSignType());
        PrivateKey privateKey = keyFactory.generatePrivate(pkcs8KeySpec);
        signature.initSign(privateKey);
        signature.update(stringSubstitutor.replace(encryptDecryptConfig.getSignFields()).getBytes());
        byte[] signData = signature.sign();
        return Base64Util.encode(signData);
        } catch (Exception e) {
            log.error("rsa sign error", e);
            throw new ServiceException(ChannelBusinessErrorEnum.SIGN_ERROR.getCode(), "验签失败, sign: " + JSONPath.read(param, encryptDecryptConfig.getSignFieldPath()));
        }
    }

    @Override
    public void verifySign(String param, EncryptDecryptConfig encryptDecryptConfig) {
        try {
            Map<String, String> paramsMap = JSON.parseObject(param, new TypeReference<Map<String, String>>() {
            }, Feature.OrderedField);
            StringSubstitutor stringSubstitutor = new StringSubstitutor(paramsMap);
            final String signature = (String) JSONPath.read(param, encryptDecryptConfig.getSignFieldPath());
            String plainText = stringSubstitutor.replace(encryptDecryptConfig.getSignFields());
            Signature publicSignature = Signature.getInstance(encryptDecryptConfig.getSignAlgorithm());
            publicSignature.initVerify(loadRsaPublicKey(encryptDecryptConfig.getOuterPuk()));
            publicSignature.update(plainText.getBytes(encryptDecryptConfig.getSignEncoding()));
            byte[] signatureBytes = Base64.getDecoder().decode(signature);
            if (!publicSignature.verify(signatureBytes)) {
                log.info("验签失败:" + param);
                throw new ServiceException("验签失败, sign: " + JSONPath.read(param, encryptDecryptConfig.getSignFieldPath()) );
            }
        } catch (Exception e) {
            log.error("rsa verify error", e);
            throw new ServiceException(ChannelBusinessErrorEnum.SIGN_CHECK_ERROR.getCode(), "验签失败, sign: " + JSONPath.read(param, encryptDecryptConfig.getSignFieldPath()));
        }
    }

    private static RSAPublicKey loadRsaPublicKey(String pubKeyText) throws InvalidKeySpecException, NoSuchAlgorithmException {
        byte[] keyBytes = Base64.getMimeDecoder().decode(pubKeyText);
        KeyFactory kf = KeyFactory.getInstance(RSA_ALGORITHM);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
        return (RSAPublicKey) kf.generatePublic(keySpec);
    }


}
