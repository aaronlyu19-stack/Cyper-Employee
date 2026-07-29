package cn.caijiajia.channelcore.difference.eleme.web.filter.util;


import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
@Slf4j
public class RsaUtil {

    public static final String KEY_ALGORITHM = "RSA";

    public static final Integer KEY_SIZE = 2048;

    public static final String DEFAULT_SIGNATURE_ALGORITHM = "SHA256WithRSA";

    public static final String SIGN_FIELD = "sign";

    public static String rsaSign(String privateKey, Map<String, Object> params, String signatureAlgorithm) throws Exception {
        if (StringUtils.isBlank(privateKey)) {
            throw new RuntimeException("privateKey can not be empty");
        } else if (params == null || params.size() == 0) {
            throw new RuntimeException("params can not be empty");
        } else if (StringUtils.isBlank(signatureAlgorithm)) {
            throw new RuntimeException("signatureAlgorithm can not be empty");
        }

        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(Base64.decodeBase64(privateKey));
        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
        RSAPrivateKey rsaPrivateKey = (RSAPrivateKey) keyFactory.generatePrivate(keySpec);
        Signature signature = Signature.getInstance(signatureAlgorithm);
        signature.initSign(rsaPrivateKey);
        signature.update(paramConverter(params).getBytes());
        byte[] sign = signature.sign();
        return Base64.encodeBase64String(sign);
    }

    //加签
    public static String rsaSign(String privateKey, Map<String, Object> params) throws Exception {
        return rsaSign(privateKey, params, DEFAULT_SIGNATURE_ALGORITHM);
    }

    public static boolean rsaSignVerify(String publicKey, Map<String, Object> params, String signatureAlgorithm) throws Exception {
        if (StringUtils.isBlank(publicKey)) {
            throw new RuntimeException("publicKey can not be empty");
        } else if (params == null || params.size() == 0) {
            throw new RuntimeException("params can not be empty");
        } else if (StringUtils.isBlank(signatureAlgorithm)) {
            throw new RuntimeException("signatureAlgorithm can not be empty");
        }

        String sign = (String) params.get("sign");
        if (StringUtils.isBlank(sign)) {
            throw new RuntimeException("no sign in params");
        }

        String content = paramConverter(params);

        return rsaSignVerify(publicKey, content, signatureAlgorithm, sign);
    }

    //验签，参数里面包含sign
    public static boolean rsaSignVerify(String publicKey, Map<String, Object> params) throws Exception {
        return rsaSignVerify(publicKey, params, DEFAULT_SIGNATURE_ALGORITHM);
    }

    public static boolean rsaSignVerify(String publicKey, String urlParams, String signatureAlgorithm) throws Exception {
        if (StringUtils.isBlank(publicKey)) {
            throw new RuntimeException("publicKey can not be empty");
        } else if (StringUtils.isBlank(urlParams)) {
            throw new RuntimeException("urlParams can not be empty");
        } else if (StringUtils.isBlank(signatureAlgorithm)) {
            throw new RuntimeException("signatureAlgorithm can not be empty");
        }

        String sign = urlParams.substring(urlParams.lastIndexOf("sign=") + 5);
        if (StringUtils.isBlank(sign)) {
            throw new RuntimeException("no sign in urlParams");
        }

        String content = urlParams.substring(0, urlParams.indexOf("&sign="));

        return rsaSignVerify(publicKey, content, signatureAlgorithm, sign);
    }

    public static boolean rsaSignVerify(String publicKey, String content, String signatureAlgorithm, String sign) throws NoSuchAlgorithmException, InvalidKeySpecException, InvalidKeyException, SignatureException {
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(Base64.decodeBase64(publicKey));
        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
        RSAPublicKey rsaPublicKey = (RSAPublicKey) keyFactory.generatePublic(keySpec);
        Signature signature = Signature.getInstance(signatureAlgorithm);
        signature.initVerify(rsaPublicKey);
        signature.update(content.getBytes());
        return signature.verify(Base64.decodeBase64(sign));
    }

    public static String encrypt(String content, String publicKey) throws Exception {
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(Base64.decodeBase64(publicKey));
        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
        RSAPublicKey rsaPublicKey = (RSAPublicKey) keyFactory.generatePublic(keySpec);
        Cipher cipher = Cipher.getInstance(KEY_ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, rsaPublicKey);
        byte[] result = cipher.doFinal(content.getBytes(StandardCharsets.UTF_8));
        return new String(Base64.encodeBase64(result));
    }

    public static String decrypt(String content, String privateKey) throws Exception {
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(Base64.decodeBase64(privateKey));
        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
        RSAPrivateKey rsaPrivateKey = (RSAPrivateKey) keyFactory.generatePrivate(keySpec);
        Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
        cipher.init(Cipher.DECRYPT_MODE, rsaPrivateKey);
        byte[] result = cipher.doFinal(Base64.decodeBase64(content));
        return new String(result, StandardCharsets.UTF_8);
    }

    public static String paramConverter(Map<String, Object> paramMap) {
        TreeMap<String, Object> sortMap = new TreeMap<>(paramMap);
        sortMap.remove(SIGN_FIELD);
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Object> entry : sortMap.entrySet()) {
            sb.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
        }
        String str = sb.toString();
        if (str.endsWith("&")) {
            str = sb.deleteCharAt(sb.lastIndexOf("&")).toString();
        }
        return str;
    }

    public static Map<String, String> initRSAKey() throws NoSuchAlgorithmException {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance(KEY_ALGORITHM);
        kpg.initialize(KEY_SIZE);
        KeyPair keyPair = kpg.generateKeyPair();
        Key publicKey = keyPair.getPublic();
        String publicKeyStr = Base64.encodeBase64URLSafeString(publicKey.getEncoded());
        Key privateKey = keyPair.getPrivate();
        String privateKeyStr = Base64.encodeBase64URLSafeString(privateKey.getEncoded());
        Map<String, String> keyPairMap = new HashMap<>(4, 1);
        keyPairMap.put("publicKey", publicKeyStr);
        keyPairMap.put("privateKey", privateKeyStr);
        return keyPairMap;
    }


}
