package cn.caijiajia.channelcore.difference.eleme.web.filter;

import cn.caijiajia.channelcore.difference.eleme.constants.ElemeSystemConstant;
import cn.caijiajia.channelcore.difference.eleme.entity.mqdto.ElemeNotifInDTO;
import cn.caijiajia.channelcore.difference.eleme.entity.webvo.ElemeInDTO;
import cn.caijiajia.channelcore.difference.eleme.entity.webvo.ElemeOutDTO;
import cn.caijiajia.channelcore.difference.eleme.enums.RespElemeSysCode;
import cn.caijiajia.channelcore.difference.eleme.web.filter.util.AesUtil;
import cn.caijiajia.channelcore.difference.eleme.web.filter.util.RsaUtil;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.service.utils.CryptServiceUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

@Service
public class ElemeCryptServiceUtilsImpl implements CryptServiceUtils {
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    @Value("#{${system.api.public_key}}")
    private Map<String, String> systemGroup;
    //饿了么比较特殊，生成的2048
    private String systemPrivateKey = "MIIEvwIBADANBgkqhkiG9w0BAQEFAASCBKkwggSlAgEAAoIBAQCc6EO1buA8G9cJJrrIWBrsfqOe5xwyLwLfDQZbsmGZ8RqRb2smeFeOrPAFvl7IyY_zSv8HwiX3Zy9KOR8N093XQL8yGUjc08tRz8plQY5aAFJxsPgdHs23IEVowLd97kJSZq_5sCCpLLJ-QEOrocGxIGBpukJSJpO43clGhFGg2CkTXKDN2phWduuEITW6cZwzQBmmh5ukGgTT-ngm6_b94X0j_mF60i62lC0LqcLFqvQ4JBw28LP0lVpMhAh59rwYE3wkbM7yXfYGxPhlZhxByGIiMiWsF_UcvLEBhizfCRLbsu_if6jLYwN6rSwNp2EaGIhhEFO-0Xl-jNcjsc5pAgMBAAECggEBAIBKxHnHc16SYMshuJzwtOrjTMMzMfGyUIWxr54wBu-InHGHiTPGN8j3i7UWh4dijumdS1K7orFb0-W7OLHkpkFGtk2vMM0l-tskq9cIt-zM0JwW13dv5UGzCC1zTVSRB_c58O6V3M6WNkdWIj5mHunFkC9CVNG4qxX_eX_H1rpMW3sVv1l__0jPi8DboBSWIrKsWlKi2HSlTUBGnGenrw8RgvV5Hkw2xmY1DDettPkt2TpvZpDfQl-Y3SjCeOjVWFDGx4gNNYReurHuIhx5PjYTEqa5a42jMpirIJ5SmuhQtbodLADXxj9mzaXgLnsr8Qygp41QnBt9R9f7ZhfAuQECgYEA0qUMM4bx6e9znbgHmWhp1PZhSqSNR3xNy0bfMakLe75TYDB2fbLjCaoFDwLXF-mswjsrbtwMEesVe21xcMaFQCbIs58TQU340w4QyYZ7axXq12Olp28xfglS0MToLaDL5TBo0W5B2oELhEGCoodd21f0hPVvPjF-6q2vz3d0SCECgYEAvrEni0msZArN1Pf74-75O_17mZiHbjMmcCGBKmsIv0kDAzXexhBJ09UXNLbgJXMNXJtDvs5IqYO3GpsQATlUjlIir0NnLj94WenzrhinyQm6p0zXGLd3kxFNoo_8zL7r7ZDndFG4eKsA-hxObbQoh0BAqu2A7NQaen8AImWtnUkCgYEAhhMLqxhvjkkdO_xQyfJNuoF_97S5QBD8qzBXDBLe_kpsY0M1iFh-bj5LrfxO0CeqEI783DkvbZBGQiOtGu0hD24gPUQ5S03H3P6M7NiuYcC3k5UXcXUy-VgR4FQUvEYmwaCIdxVI0T1mCS5xaeXjdaOMPbzCq8FxWQpoZxNPbkECgYAgIPUKsNUM3g0kDswv8Tmo8-J5VIus841MYzjCDtqgcArD5bWtJV1rBYItbYqChMoBil91rIftl7WoE-w0aJZojEovwWmHD0aVz6cw9BKA-tSqD3ZGQdMxwj6UXzI2xQw3MKzumj48hoNZoJ9OOIaDkz3SDsYkIPB9Jxy8ruj7kQKBgQCyORIuMdiAnk6uMHgYZZ9hhtEqsuky7SWwVUwP_euqWTqPFBvx4ns_AN67PRZ5NxZR2iEumsrCvXFbSOQLmcT0TfCdCnm4kF7L_H40P2BIWkabbJr4uPv-biwqDSIUdx37CDyv-1s98Zl6T8E1HsEeRDS2nQuxZNjrEHu5bUvNvQ";
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private Validator validator;


    @Override
    public Request decrypt(Request request) {
        if (!(request instanceof ElemeInDTO)) {
            log.error("请求类型非法.");
            throw new RuntimeException("非法的请求");
        }
        ElemeInDTO req = (ElemeInDTO) request;
        /////// 验证器
        Set<ConstraintViolation<Request>> constraintViolations = validator.validate(req);
        if (constraintViolations != null && constraintViolations.size() > 0) {
            StringBuilder message = new StringBuilder();
            Iterator<ConstraintViolation<Request>> it = constraintViolations.iterator();
            ConstraintViolation<Request> constrainViolation = it.next();
            message
                    .append(",")
                    .append(constrainViolation.getPropertyPath().toString())
                    .append(":")
                    .append(constrainViolation.getMessage());

            String msgStr = message.substring(1);
            throw new TerminationException(ElemeOutDTO.builder()
                    .code(RespElemeSysCode.FAIL.getCode())
                    .message(msgStr)
                    .build());
        }
        String channel = HttpReqContextLocal.getChannel();
        String publicKey = systemGroup.get(channel);
        JSONObject jsonObject = JSONObject.parseObject(JSON.toJSONString(request));
        boolean rsaSignVerify;
        try {
            rsaSignVerify = RsaUtil.rsaSignVerify(publicKey, JSONObject.parseObject(JSON.toJSONString(request)));
        } catch (Exception e) {
            log.error("获取签名失败", e);
            throw new RuntimeException("获取签名失败", e);
        }

        if (!rsaSignVerify) {
            throw new RuntimeException("饿了么验签失败.");
        }

        String decryptBizContent = null;
        try {
            decryptBizContent = AesUtil.decrypt(StringUtils.defaultIfBlank(req.getData(), ""), jsonObject.getString("secretKey"));
        } catch (Exception e) {
            log.error("解密失败", e);
            throw new RuntimeException("解密失败", e);
        }
        req.setData(decryptBizContent);
        return req;
    }

    @Override
    public Response encrypt(Response response) {
        if (!(response instanceof ElemeOutDTO)) {
            log.error("返回的类型非法.");
            throw new RuntimeException("非法的响应");
        }
        ElemeOutDTO out = (ElemeOutDTO) response;
        String jsonObjStr = JSON.toJSONString(out);
        log.info("饿了么响应明文：{}", jsonObjStr);
        JSONObject channelParam = configsUtil.getChannelParam(HttpReqContextLocal.getChannel());
        out.setChannelId(channelParam.getString("channelId"));
        out.setProductId(channelParam.getString("productId"));
        out.setResponseId(UuidUtil.randomUUID());
        try {
            String secretKey = AesUtil.randomSecretKey();
            String dataJsonAES = AesUtil.encrypt(StringUtils.defaultIfBlank(out.getData(), ""), secretKey);
            out.setData(dataJsonAES);
            secretKey = RsaUtil.encrypt(secretKey, systemGroup.get(HttpReqContextLocal.getChannel()));
            out.setSecretKey(secretKey);
            String sign = RsaUtil.rsaSign(systemPrivateKey, JSONObject.parseObject(JSON.toJSONString(out)));
            out.setSign(sign);
        } catch (Exception e) {
            log.error("饿了么加密失败.");
            throw new RuntimeException("饿了么加密失败.", e);
        }
        return JSONObject.parseObject(JSON.toJSONString(out), ElemeOutDTO.class);
    }

    @Override
    public Request notificationEncrypt(String partner, Request request) {
        ElemeNotifInDTO req = (request instanceof ElemeNotifInDTO) ? (ElemeNotifInDTO) request
                : ElemeNotifInDTO.builder().data(JSON.toJSONString(request)).build();
        JSONObject channelParam = configsUtil.getChannelParam(HttpReqContextLocal.getChannel());
        req.setChannelId(channelParam.getString("channelId"));
        req.setProductId(channelParam.getString("productId"));
        req.setRequestId(UuidUtil.randomUUID());
        try {
            String secretKey = AesUtil.randomSecretKey();
            String dataJsonAES = AesUtil.encrypt(StringUtils.defaultIfBlank(req.getData(), ""), secretKey);
            secretKey = RsaUtil.encrypt(secretKey, systemGroup.get(HttpReqContextLocal.getChannel()));
            req.setSecretKey(secretKey);
            req.setData(dataJsonAES);
            String sign = RsaUtil.rsaSign(systemPrivateKey, JSONObject.parseObject(JSON.toJSONString(req)));
            req.setSign(sign);
        } catch (Exception e) {
            log.error("partner:" + partner + ",加密加签失败.");
            throw new RuntimeException("partner:" + partner + ",加密加签失败.");
        }
        return req;
    }


    @Override
    public String notificationDecrypt(String partner, String responseString) {
        ElemeOutDTO res = JSON.parseObject(responseString, ElemeOutDTO.class);
        String channel = HttpReqContextLocal.getChannel();
        String publicKey = systemGroup.get(channel);
        boolean rsaSignVerify;
        try {
            rsaSignVerify = RsaUtil.rsaSignVerify(publicKey, JSONObject.parseObject(JSON.toJSONString(res)));
        } catch (Exception e) {
            log.error("获取签名失败", e);
            throw new RuntimeException("获取签名失败", e);
        }

        if (!rsaSignVerify) {
            throw new RuntimeException("饿了么验签失败.");
        }
        try {
            String secretKey = res.getSecretKey();
            secretKey = RsaUtil.decrypt(secretKey, systemPrivateKey);
            // AES解密的json字符串
            String dataJsonStr = AesUtil.decrypt(StringUtils.defaultIfBlank(res.getData(), ""), secretKey);
            res.setData(dataJsonStr);
        } catch (Exception e) {
            log.error("partner:" + partner + ",解密失败.");
            throw new RuntimeException("partner:" + partner + ",解密失败.");
        }
        return JSON.toJSONString(res);
    }


    @Override
    public String setGrouplingValue() {
        return ElemeSystemConstant.ROUTENAME_CODE;
    }
}
