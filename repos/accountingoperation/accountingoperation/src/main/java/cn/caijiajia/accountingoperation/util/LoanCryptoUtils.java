package cn.caijiajia.accountingoperation.util;

import cn.caijiajia.accountingoperation.service.SpringConfigService;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.framework.global.GlobalConstants;
import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjServerException;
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
public class LoanCryptoUtils {

    @Autowired
    private S3Service s3Service;

    @Autowired
    private SpringConfigService springConfigService;

    @Value("${loan.secretPath}")
    private String loanSecretPath;

    private Cache<String, JSONObject> keys = CacheBuilder.newBuilder().maximumSize(1).expireAfterWrite(60 * 5, TimeUnit.SECONDS).build();

    public static final String SECRET_KEY = "loanSecret";

    private Logger logger = LoggerFactory.getLogger(LoanCryptoUtils.class);

    private static String inputStream2String(InputStream in) throws IOException {
        StringBuilder out = new StringBuilder();
        byte[] b = new byte[4096];
        for (int n; (n = in.read(b)) != -1; ) {
            out.append(new String(b, 0,
                    n));
        }
        return out.toString();
    }

    public Map<String, Object> encryptBody(JSONObject original, String bizCode) throws GeneralSecurityException {
        Map<String, Object> originalMap = new HashMap<>();
        for (Map.Entry<String, Object> entry : original.entrySet()) {
            originalMap.put(entry.getKey(), entry.getValue());
        }
//        for (String key : original.keySet()) {
//            originalMap.put(key, original.get(key));
//        }
        return encryptBody(originalMap, bizCode);
    }

    public Map<String, Object> encryptBody(Map<String, Object> original, String bizCode) {
        try {
            JSONObject secrets = keys.get(SECRET_KEY, new Callable<JSONObject>() {
                public JSONObject call() throws IOException {
                    return getKeys();
                }
            });

            JSONObject bizSecret = secrets.getJSONObject(bizCode);

            if (bizSecret == null) {
                bizCode = "HNBHFB";
                bizSecret = secrets.getJSONObject(bizCode);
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
            logger.error(bizCode);
            logger.error("encrypt error", ex);
            throw new CjjServerException(GlobalErrorResponseConstants.COMMON_SERVER_ERROR_CODE, GlobalErrorResponseConstants.COMMON_SERVER_ERROR_MESSAGE, ex);
        }
    }

    private JSONObject getKeys() throws IOException {
        String keys = inputStream2String(s3Service.downloadFile(springConfigService.getBucketName(), loanSecretPath));
        return JSON.parseObject(keys);
    }
}
