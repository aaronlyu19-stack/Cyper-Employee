package cn.caijiajia.fundcore.util;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.req.CipherRequest;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.framework.global.GlobalConstants;
import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import cn.caijiajia.utils.crypto.Base64Utils;
import cn.caijiajia.utils.crypto.RsaUtils;
import cn.caijiajia.utils.crypto.TripleDesUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * Created by roderickWang on 3/21/16.
 */
@Service
public class BankDockingCryptoUtils {
    private Cache<String, JSONObject> keys = CacheBuilder.newBuilder().maximumSize(1).expireAfterWrite(60 * 5, TimeUnit.SECONDS).build();
    private static final String SECRET_KEY = "bankGateWaySecret";
    public static final String VERIFY_SIGN_ERR_MSG = "验证签名错误";
    public static final int VERIFY_SIGN_ERR_CODE = 18000;

    @Autowired
    private S3Service s3Service;
    @Value("${bankgateway.secretKeyPath}")
    private String secretKeyPath;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bankgatewayBucket;

    private Logger logger = LoggerFactory.getLogger(BankDockingCryptoUtils.class);

    private static String inputStream2String(InputStream in) throws IOException {
        StringBuilder out = new StringBuilder();
        byte[] b = new byte[4096];
        for (int n; (n = in.read(b)) != -1; ) {
            out.append(new String(b, 0,
                    n));
        }
        return out.toString();
    }

    public Map<String, Object> encryptBody(JSONObject original, String bank){
        Map<String, Object> originalMap = new HashMap<>();
        for (String key : original.keySet()) {
            originalMap.put(key, original.get(key));
        }
        return encryptBody(originalMap, bank);
    }

    public Map<String, Object> encryptBody(Map<String, Object> original, String bank) {
        try {
            JSONObject secrets = keys.get(SECRET_KEY, new Callable<JSONObject>() {
                @Override
                public JSONObject call() throws IOException {
                    return getKeys();
                }
            });

            JSONObject bizSecret = secrets.getJSONObject(bank);

            if (bizSecret == null) {
                bank = "HNBHFB";
                bizSecret = secrets.getJSONObject(bank);
            }

            String version = bizSecret.getString("version");
            JSONObject keys = bizSecret.getJSONObject("keys").getJSONObject(version);

            String signOriginal = JSON.toJSONString(original);
            byte[] sign = RsaUtils.rsaSign(signOriginal.getBytes(GlobalConstants.DEFAULT_CHARSET),
                    Base64Utils.decodeBase64(keys.getString("private")));
            String signStr = Base64Utils.encodeBase64String(sign);

            Map<String, String> dataMap = new HashMap<>();
            dataMap.put("chkval", signStr);
            dataMap.put("data", signOriginal);
            String toEncryptStr = JSON.toJSONString(dataMap);
            byte[] encrypt = TripleDesUtils.encrypt(toEncryptStr.getBytes(GlobalConstants.DEFAULT_CHARSET),
                    keys.getString("des").getBytes(GlobalConstants.DEFAULT_CHARSET));

            Map<String, Object> encryptedMap = new HashMap<>();
            encryptedMap.put("context", Base64Utils.encodeBase64String(encrypt));
            encryptedMap.put("version", version);
            return encryptedMap;
        } catch (Exception ex) {
            logger.warn(bank);
            logger.warn("encrypt error", ex);
            throw new CjjServerException(GlobalErrorResponseConstants.COMMON_SERVER_ERROR_CODE, GlobalErrorResponseConstants.COMMON_SERVER_ERROR_MESSAGE, ex);
        }
    }

    public String encryptLine(String original, String bank) {
        try {
            JSONObject secrets = keys.get(SECRET_KEY, new Callable<JSONObject>() {
                @Override
                public JSONObject call() throws IOException {
                    return getKeys();
                }
            });

            String version = secrets.getJSONObject(bank).getString("version");
            JSONObject keys = secrets.getJSONObject(bank).getJSONObject("keys").getJSONObject(version);
            byte[] sign = RsaUtils.rsaSign(original.getBytes(GlobalConstants.DEFAULT_CHARSET),
                    Base64Utils.decodeBase64(keys.getString("private")));
            String signStr = original + "|" + Base64Utils.encodeBase64String(sign);
            byte[] encrypt = TripleDesUtils.encrypt(signStr.getBytes(GlobalConstants.DEFAULT_CHARSET),
                    keys.getString("des").getBytes(GlobalConstants.DEFAULT_CHARSET));
            return Base64Utils.encodeBase64String(encrypt);
        } catch (Exception ex) {
            logger.warn(bank);
            logger.warn("encrypt error", ex);
            throw new CjjServerException(GlobalErrorResponseConstants.COMMON_SERVER_ERROR_CODE, GlobalErrorResponseConstants.COMMON_SERVER_ERROR_MESSAGE, ex);
        }
    }

    private JSONObject getKeys() throws IOException {
        try (InputStream inputStream = s3Service.downloadFile(bankgatewayBucket, secretKeyPath)) {
            String keys = inputStream2String(inputStream);
            return JSON.parseObject(keys);
        }
    }

    public JSONObject decodeBody(JSONObject original, String bank) throws GeneralSecurityException, ExecutionException {
        String context = original.getString("context");
        String version = original.getString("version");
        return decodeBase(context, version, bank);
    }

    public JSONObject decodeBody(Map<String, Object> original, String bank) throws GeneralSecurityException, ExecutionException {
        String context = (String) original.get("context");
        String version = (String) original.get("version");
        return decodeBase(context, version, bank);
    }

    public JSONObject decodeBody(CipherRequest original) throws GeneralSecurityException, ExecutionException {
        return decodeBase(original.getContext(), original.getVersion(), original.getBank());
    }

    public String decodeLine(String original, String version, String bank) throws ExecutionException, GeneralSecurityException {
        JSONObject secrets = keys.get(SECRET_KEY, new Callable<JSONObject>() {
            @Override
            public JSONObject call() throws IOException {
                return getKeys();
            }
        });

        JSONObject keys = secrets.getJSONObject(bank).getJSONObject("keys").getJSONObject(version);
        byte[] decrypt = TripleDesUtils.decrypt(Base64Utils.decodeBase64(original),
                keys.getString("des").getBytes(GlobalConstants.DEFAULT_CHARSET));
        String decryptStr = new String(decrypt, GlobalConstants.DEFAULT_CHARSET);
        String toVerifyStr = decryptStr.substring(0, decryptStr.lastIndexOf('|'));
        String chkval = decryptStr.substring(decryptStr.lastIndexOf('|') + 1);

        boolean verify = RsaUtils.rsaVerify(toVerifyStr.getBytes(GlobalConstants.DEFAULT_CHARSET),
                Base64Utils.decodeBase64(keys.getString("public")), Base64Utils.decodeBase64(chkval));

        if (!verify) {
            throw new CjjServerException(VERIFY_SIGN_ERR_CODE, VERIFY_SIGN_ERR_MSG);
        }
        return toVerifyStr;
    }

    private JSONObject decodeBase(String context, String version, String bank) throws GeneralSecurityException, ExecutionException {
        JSONObject secrets = keys.get(SECRET_KEY, new Callable<JSONObject>() {
            @Override
            public JSONObject call() throws IOException {
                return getKeys();
            }
        });

        JSONObject bizSecret = secrets.getJSONObject(bank);

        if (bizSecret == null) {
            bank = "HNBHFB";
            bizSecret = secrets.getJSONObject(bank);
        }

        JSONObject keys = bizSecret.getJSONObject("keys").getJSONObject(version);

        byte[] decrypt = TripleDesUtils.decrypt(Base64Utils.decodeBase64(context),
                keys.getString("des").getBytes(GlobalConstants.DEFAULT_CHARSET));
        String decryptStr = new String(decrypt, GlobalConstants.DEFAULT_CHARSET);
        JSONObject decryptJson = JSON.parseObject(decryptStr);
        String chkval = decryptJson.getString("chkval");
        String toVerifyStr = decryptJson.getString("data");

        boolean verify = RsaUtils.rsaVerify(toVerifyStr.getBytes(GlobalConstants.DEFAULT_CHARSET),
                Base64Utils.decodeBase64(keys.getString("public")), Base64Utils.decodeBase64(chkval));

        if (!verify) {
            throw new CjjServerException(VERIFY_SIGN_ERR_CODE, VERIFY_SIGN_ERR_MSG);
        }
        return JSONObject.parseObject(toVerifyStr);
    }

    public String getVersion(String bank) throws ExecutionException {
        JSONObject secrets = keys.get(SECRET_KEY, new Callable<JSONObject>() {
            @Override
            public JSONObject call() throws IOException {
                return getKeys();
            }
        });
        return secrets.getJSONObject(bank).getString("version");
    }
}
