package cn.caijiajia.repayengine.util;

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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @author roderickWang
 * @date 3/21/16
 */
@Slf4j
@Service
public class CryptoUtils {
    private static final String SECRET_KEY = "loanSecret";
    private Cache<String, JSONObject> keys = CacheBuilder.newBuilder().maximumSize(1).expireAfterWrite(60L * 5, TimeUnit.SECONDS).build();
    @Autowired
    private S3Service s3Service;
    @Value("${loan.secretPath}")
    private String loanSecretPath;
    @Value("${aws.s3.bucketName.loan}")
    private String bucketNameLoan;

    private static String inputStream2String(InputStream in) throws IOException {
        StringBuilder out = new StringBuilder();
        byte[] b = new byte[4096];
        for (int n; (n = in.read(b)) != -1; ) {
            out.append(new String(b, 0,
                    n));
        }
        return out.toString();
    }

    public Map<String, Object> encryptBody(JSONObject original, String bizCode) {
        Map<String, Object> originalMap = new HashMap<>();
        for (Map.Entry<String, Object> entry : original.entrySet()) {
            originalMap.put(entry.getKey(), entry.getValue());
        }
        return encryptBody(originalMap, bizCode);
    }

    public Map<String, Object> encryptBody(Map<String, Object> original, String bizCode) {
        try {
            JSONObject secrets = keys.get(SECRET_KEY, this::getKeys);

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
            log.error(bizCode);
            log.error("encrypt error", ex);
            throw new CjjServerException(GlobalErrorResponseConstants.COMMON_SERVER_ERROR_CODE, GlobalErrorResponseConstants.COMMON_SERVER_ERROR_MESSAGE, ex);
        }
    }

    private JSONObject getKeys() throws IOException {
        String keys = inputStream2String(s3Service.downloadFile(bucketNameLoan, loanSecretPath));
        return JSON.parseObject(keys);
    }
}
