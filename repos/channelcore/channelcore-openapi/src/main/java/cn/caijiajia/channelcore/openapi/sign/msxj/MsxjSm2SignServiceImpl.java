package cn.caijiajia.channelcore.openapi.sign.msxj;

import cn.caijiajia.channelcore.config.constants.SignTypeEnum;
import cn.caijiajia.channelcore.config.service.sign.ISignService;
import cn.caijiajia.channelcore.dal.mybatis.model.EncryptDecryptConfigWithBLOBs;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONPath;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.text.StringSubstitutor;
import org.bouncycastle.asn1.*;
import org.bouncycastle.crypto.params.ECDomainParameters;
import org.bouncycastle.crypto.params.ECPrivateKeyParameters;
import org.bouncycastle.crypto.params.ECPublicKeyParameters;
import org.bouncycastle.crypto.params.ParametersWithID;
import org.bouncycastle.crypto.signers.SM2Signer;
import org.bouncycastle.jce.ECNamedCurveTable;
import org.bouncycastle.jce.spec.ECParameterSpec;
import org.bouncycastle.math.ec.ECPoint;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.math.BigInteger;
import java.nio.charset.Charset;
import java.util.Enumeration;
import java.util.Map;

/**
 * 马上消金 SM2 加签
 *
 * @author wuxiaoxing
 * @date 2023/4/18 15:56
 */
@Slf4j
@Service
public class MsxjSm2SignServiceImpl implements ISignService {

    @Override
    public String getSignType() {
        return SignTypeEnum.MSXJ_SM2.name();
    }

    /**
     * 根据配置信息对参数进行签名。
     *
     * 此方法通过使用加密解密配置中的私钥、初始化向量和指定的编码对参数进行签名。
     * 它首先从加密解密配置的扩展信息中提取初始化向量，然后解析参数字符串为Map，
     * 使用这些参数替换签名字段中的占位符，最后对处理后的签名内容进行签名操作。
     *
     * @param param 待签名的参数字符串。
     * @param encryptDecryptConfig 加密解密配置，包含签名所需的私钥、初始化向量、签名字段和编码信息。
     * @return 签名后的字符串。
     * @throws ServiceException 如果签名过程中发生错误，则抛出服务异常。
     */
    @Override
    public String sign(String param, EncryptDecryptConfigWithBLOBs encryptDecryptConfig) {
        try {
            // 从加密解密配置的扩展信息中提取初始化向量
            String iv = (String) JSONPath.read(encryptDecryptConfig.getExtInfo(), "$.iv");
            // 将参数字符串解析为Map格式
            Map<String, String> paramsMap = JSON.parseObject(param, new TypeReference<Map<String, String>>() {});
            // 使用解析出的参数替换签名字段中的占位符
            StringSubstitutor stringSubstitutor = new StringSubstitutor(paramsMap);
            String content = stringSubstitutor.replace(encryptDecryptConfig.getSignFields());
            // 使用私钥、初始化向量和指定编码对处理后的签名内容进行签名操作
            return sign(encryptDecryptConfig.getInnerPrk(), iv.getBytes(), content.getBytes(Charset.forName(encryptDecryptConfig.getSignEncoding())));
        } catch (Exception e) {
            // 记录签名失败的日志，并抛出服务异常
            log.info("加签失败:", e);
            throw new ServiceException(ChannelBusinessErrorEnum.SIGN_ERROR);
        }
    }


    private static String sign(String priKeyStr, byte[] randomKey, byte[] data) {
        try {
            byte[] key = Base64.getDecoder().decode(priKeyStr);
            ECPrivateKeyParameters privateKey = encodePrivateKey(key);
            SM2Signer signer = new SM2Signer();
            ParametersWithID parameters = new ParametersWithID(privateKey, randomKey);
            signer.init(true, parameters);
            signer.update(data, 0, data.length);
            byte[] signature = decodeDERSignature(signer.generateSignature());
            return Base64.getEncoder().encodeToString(signature);
        } catch (Exception e) {
            e.printStackTrace();
            throw null;
        }
    }

    private static byte[] decodeDERSignature(byte[] signature) throws Exception {
        ASN1InputStream stream = new ASN1InputStream(new ByteArrayInputStream(signature));
        ASN1Sequence primitive = (ASN1Sequence) stream.readObject();
        Enumeration enumeration = primitive.getObjects();
        BigInteger R = ((ASN1Integer) enumeration.nextElement()).getValue();
        BigInteger S = ((ASN1Integer) enumeration.nextElement()).getValue();
        byte[] bytes = new byte[64];
        byte[] r = format(R.toByteArray());
        byte[] s = format(S.toByteArray());
        System.arraycopy(r, 0, bytes, 0, 32);
        System.arraycopy(s, 0, bytes, 32, 32);
        return bytes;
    }

    private static byte[] format(byte[] value) {
        if (value.length == 32) {
            return value;
        } else {
            byte[] bytes = new byte[32];
            if (value.length > 32) {
                System.arraycopy(value, value.length - 32, bytes, 0, 32);
            } else {
                System.arraycopy(value, 0, bytes, 32 - value.length, value.length);
            }
            return bytes;
        }
    }

    private static ECPrivateKeyParameters encodePrivateKey(byte[] value) {
        BigInteger d = new BigInteger(1, value);
        ECParameterSpec spec = ECNamedCurveTable.getParameterSpec("sm2p256v1");
        ECDomainParameters ecParameters = new ECDomainParameters(spec.getCurve(), spec.getG(), spec.getN(), spec.getH(), spec.getSeed());
        return new ECPrivateKeyParameters(d, ecParameters);
    }


    /**
     * 校验签名的正确性。
     * 通过使用加密解密配置和传入的参数，验证参数字符串是否经过正确签名。
     * 这个方法首先从加密解密配置中提取初始向量（iv）和签名字段路径，
     * 然后解析参数字符串为Map，使用StringSubstitutor替换占位符，
     * 得到需要签名的内容。最后，根据配置的公钥、初始向量、编码和签名，
     * 进行签名验证。如果验证失败，将抛出服务异常。
     *
     * @param param            待验证签名的参数字符串。
     * @param encryptDecryptConfig 加密解密配置，包含公钥、初始向量、签名字段路径和编码等信息。
     * @throws ServiceException 如果签名验证失败。
     */
    @Override
    public void verifySign(String param, EncryptDecryptConfigWithBLOBs encryptDecryptConfig) {
        try {
            // 从加密解密配置的扩展信息中提取初始向量（iv）
            String iv = (String) JSONPath.read(encryptDecryptConfig.getExtInfo(), "$.iv");

            // 将参数字符串解析为Map
            Map<String, String> paramsMap = JSON.parseObject(param, new TypeReference<Map<String, String>>() {
            });

            // 使用解析出的参数替换占位符，得到待验证签名的内容
            StringSubstitutor stringSubstitutor = new StringSubstitutor(paramsMap);
            String content = stringSubstitutor.replace(encryptDecryptConfig.getSignFields());

            // 从参数字符串中提取签名值
            String sign = (String) JSONPath.read(param, encryptDecryptConfig.getSignFieldPath());

            // 使用公钥、初始向量、内容和签名值进行签名验证
            Boolean signVerify = verify(encryptDecryptConfig.getOuterPuk(), iv.getBytes(), content.getBytes(Charset.forName(encryptDecryptConfig.getSignEncoding())), Base64.getDecoder().decode(sign));

            // 如果签名验证失败，抛出服务异常
            if (BooleanUtils.isNotTrue(signVerify)) {
                log.info("验签失败:" + param);
                throw new ServiceException(ChannelBusinessErrorEnum.SIGN_CHECK_ERROR.getCode(), "验签失败, sign: " + JSONPath.read(param, encryptDecryptConfig.getSignFieldPath()));
            }
        } catch (Exception e) {
            log.info("验签失败:", e);
            // 如果在验证过程中发生异常，抛出服务异常
            throw new ServiceException(ChannelBusinessErrorEnum.SIGN_CHECK_ERROR);
        }
    }


    private static boolean verify(String pubKeyStr, byte[] randomKey, byte[] data, byte[] sign) {
        try {
            byte[] key = Base64.getDecoder().decode(pubKeyStr);
            ECPublicKeyParameters publicKey = encodePublicKey(key);
            SM2Signer signer = new SM2Signer();
            ParametersWithID parameters = new ParametersWithID(publicKey, randomKey);
            signer.init(false, parameters);
            signer.update(data, 0, data.length);
            return signer.verifySignature(encodeDERSignature(sign));
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private static byte[] encodeDERSignature(byte[] signature) throws Exception {
        byte[] r = new byte[32];
        byte[] s = new byte[32];
        System.arraycopy(signature, 0, r, 0, 32);
        System.arraycopy(signature, 32, s, 0, 32);
        ASN1EncodableVector vector = new ASN1EncodableVector();
        vector.add(new ASN1Integer(new BigInteger(1, r)));
        vector.add(new ASN1Integer(new BigInteger(1, s)));
        return (new DERSequence(vector)).getEncoded();
    }

    private static ECPublicKeyParameters encodePublicKey(byte[] value) {
        byte[] x = new byte[32];
        byte[] y = new byte[32];
        System.arraycopy(value, 1, x, 0, 32);
        System.arraycopy(value, 33, y, 0, 32);
        BigInteger X = new BigInteger(1, x);
        BigInteger Y = new BigInteger(1, y);
        ECParameterSpec spec = ECNamedCurveTable.getParameterSpec("sm2p256v1");
        ECPoint Q = spec.getCurve().createPoint(X, Y);
        ECDomainParameters ecParameters = new ECDomainParameters(spec.getCurve(), spec.getG(), spec.getN(), spec.getH(), spec.getSeed());
        return new ECPublicKeyParameters(Q, ecParameters);
    }

}
