package cn.caijiajia.payment.util;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.framework.global.GlobalConstants;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.req.PaymentCipherReq;
import cn.caijiajia.payment.form.CipherRequestForm;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.utils.crypto.Base64Utils;
import cn.caijiajia.utils.crypto.RsaUtils;
import cn.caijiajia.utils.crypto.TripleDesUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * @author roderickWang
 * @date 3/21/16
 */
@Component
public class PaymentCryptoUtils {
    private Cache<String, JSONObject> keys = CacheBuilder.newBuilder().maximumSize(1).expireAfterWrite(60 * 5, TimeUnit.SECONDS).build();

    @Autowired
    private S3Service s3Service;

    @Value("${payment.secretPath}")
    private String paymentSecretPath;

    @Autowired
    private String keyBucketName;

    private static String inputStream2String(InputStream in) throws IOException {
        StringBuilder out = new StringBuilder();
        byte[] b = new byte[4096];
        for (int n; (n = in.read(b)) != -1; ) {
            out.append(new String(b, 0,
                n));
        }
        return out.toString();
    }

    private JSONObject getKeys() throws IOException {
        String keys = inputStream2String(s3Service.downloadFile(getBucketName(), paymentSecretPath));
        return JSON.parseObject(keys);
    }

    public JSONObject decodeBody(CipherRequestForm original) throws GeneralSecurityException, ExecutionException {
        return decodeBase(original.getContext(), original.getVersion(), original.getBizCode());
    }

    public JSONObject decodeCorporatePaymentCipherReq(PaymentCipherReq original) throws GeneralSecurityException, ExecutionException {
        return decodeBase(original.getContext(), original.getVersion(), original.getBizCode());
    }

    private String getBucketName() {
        return keyBucketName;
    }

    private JSONObject decodeBase(String context, String version, String bizCode) throws GeneralSecurityException, ExecutionException {
        JSONObject secrets = keys.get(PaymentConstants.SECRET_KEY, this::getKeys);

        JSONObject bizSecret = secrets.getJSONObject(bizCode);

        if (bizSecret == null) {
            bizCode = "HNBHFB";
            bizSecret = secrets.getJSONObject(bizCode);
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
            throw new CjjServerException(ErrorResponseConstants.VERIFY_SIGN_ERR_CODE, ErrorResponseConstants.VERIFY_SIGN_ERR_MSG);
        }
        return JSONObject.parseObject(toVerifyStr);
    }

}
