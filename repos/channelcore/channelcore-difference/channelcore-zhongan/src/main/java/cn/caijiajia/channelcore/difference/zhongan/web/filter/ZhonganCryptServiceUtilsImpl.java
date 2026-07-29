package cn.caijiajia.channelcore.difference.zhongan.web.filter;

import cn.caijiajia.channelcore.difference.zhongan.config.ZhonganMethodPropertiesConfig;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganContextConstantInfo;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.entity.mqdto.ZhonganNotifInDTO;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganInDTO;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganOutDTO;
import cn.caijiajia.channelcore.difference.zhongan.enums.RespZhonganSysCode;
import cn.caijiajia.channelcore.difference.zhongan.web.filter.util.SignUtil;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.utils.CryptServiceUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.util.*;


@Service
public class ZhonganCryptServiceUtilsImpl implements CryptServiceUtils {
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    private static final String API_NAME = "apiName";
    private static final String CHANNEL_NO = "channelNo";
    private static final String SUPPLIER_NO = "supplierNo";
    private static final String REQ_DATE = "reqDate";
    private static final String REQ_NO = "reqNo";
    private static final String RESP_CODE = "respCode";
    private static final String RESP_MSG = "respMsg";
    private static final String RESP_NO = "respNo";
    private static final String RESULT = "result";
    private static final String THIRD_USER_NO = "thirdUserNo";
    private static final String APPKEY = "huanbei";
    private static final String SERVICE_NAME = "serviceName";
    private static final String BIZ_CONTENT = "bizContent";
    private static final String TIMESTAMP = "timestamp";
    private static final String FORMAT = "format";
    private static final String SIGN_TYPE = "signType";
    private static final String CHARSET = "charset";
    private static final String VERSION = "1.0.0";
    private static final String SIGN = "sign";
    private static final String CERTI_NO = "certiNo";
    private static final String PHONE = "phone";
    private static final String IS_ALLOW_CREDIT = "isAllowCredit";
    private static final String ERROR_CODE = "errorCode";
    private static final String ERROR_MSG = "errorMsg";
    private static final String VAL_APP_KEY = "Iy3HB0gFFdha2ifV";
    private static final String VAL_CHANNEL_NO = "DL-ZAXD001";
    private static final String VAL_CHARSET_DEFAULT = "UTF-8";
    private static final String VAL_FORMAT_DEFAULT = "json";
    private static final String VAL_SIGN_TYPE_DEFAULT = "RSA";
    private static final String VAL_SERVICE_NAME = "duolai.preloan";
    private static final String VAL_SUCCESS_CODE = "0000";
    private static final String VAL_SUCCESS_MSG = "";
    private static final String VAL_VERSION = "1.0.0";

    @Value("#{${system.api.public_key}}")
    private Map<String, String> systemGroup;
    @Value("${system.private_key}")
    private String systemPrivateKey;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private Validator validator;
    @Autowired
    private ZhonganMethodPropertiesConfig zhonganMethodPropertiesConfig;


    @Override
    public Request decrypt(Request request) {
        if (!(request instanceof ZhonganInDTO)) {
            log.error("请求类型非法.");
            throw new RuntimeException("非法的请求");
        }
        ZhonganInDTO req = (ZhonganInDTO) request;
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
            throw new TerminationException(ZhonganOutDTO.builder()
                    .errorCode(RespZhonganSysCode.FAIL.getCode())
                    .errorMsg(msgStr)
                    .build());
        }
        String channel =ZhonganSystemConstant.RouteName_Code;
        JSONObject jsonObject = JSONObject.parseObject(JSON.toJSONString(request));


        String getSign = String.valueOf(jsonObject.remove("sign"));
        // 使用供应商的公钥验签
        boolean verify = SignUtil.rsa256CheckContent(jsonObject, getSign, systemGroup.get(channel));
        if (!verify) {
            throw new RuntimeException("众安验签失败.");
        }
        String decryptBizContent = null;
        try {
            decryptBizContent = SignUtil.decryptRSAByPrivateKeyForLongData(String.valueOf(jsonObject.get("bizContent")),
                    systemPrivateKey);
        } catch (Exception e) {
            log.error("解密失败", e);
            throw new RuntimeException("解密失败", e);
        }
        req.setBizContent(decryptBizContent);
        return req;
    }

    @Override
    public Response encrypt(Response response) {
        if (!(response instanceof ZhonganOutDTO)) {
            log.error("返回的类型非法.");
            throw new RuntimeException("非法的响应");
        }
        ZhonganOutDTO out = (ZhonganOutDTO) response;
        String jsonObjStr = JSON.toJSONString(out);
        log.info("众安响应明文：{}", jsonObjStr);
        try {
            //使用众安的公钥加密
            String channel =ZhonganSystemConstant.RouteName_Code;
            String bizContent = SignUtil.encryptByPublicKeyWithNoOrderForLongData(StringUtils.defaultIfBlank(out.getBizContent(), ""),
                    systemGroup.get(channel));
            Map<String, Object> resp = new HashMap<>();
            out.setBizContent(bizContent);
            out.setCharset(VAL_CHARSET_DEFAULT);
            out.setFormat(VAL_FORMAT_DEFAULT);
            out.setTimestamp(DateFormatUtils.format(new Date(), "yyyyMMddHHmmssSSS"));
            out.setSignType(VAL_SIGN_TYPE_DEFAULT);
            out.setErrorCode(VAL_SUCCESS_CODE);
            out.setErrorMsg(VAL_SUCCESS_MSG);

            // 供应商的私钥加签
            String sign = SignUtil.doSign(JSON.parseObject(JSON.toJSONString(out)), systemPrivateKey);
            // sign签名当成请求入参
            out.setSign(sign);
            System.out.println("加密后的数据:" + JSONObject.toJSONString(resp));
        } catch (Exception e) {
            log.error("众安加密失败.");
            throw new RuntimeException("众安加密失败.", e);
        }
        return JSONObject.parseObject(JSON.toJSONString(out), ZhonganOutDTO.class);
    }

    @Override
    public Request notificationEncrypt(String partner, Request request) {
        ZhonganNotifInDTO req = (request instanceof ZhonganNotifInDTO) ? (ZhonganNotifInDTO) request
                : ZhonganNotifInDTO.builder().bizContent(JSON.toJSONString(request)).build();
        //响应加密不从threadLocal获取channel
        String channel = ZhonganSystemConstant.RouteName_Code;
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        String method = zhonganMethodPropertiesConfig.getMethod().get(HttpReqContextLocal.getArgs().get(ZhonganContextConstantInfo.RabbitMqHandlerService_Function_Code));
        req.setAppKey(channelParam.getString("appKey"));
        req.setServiceName(method);
        req.setCharset(VAL_CHARSET_DEFAULT);
        req.setFormat(VAL_FORMAT_DEFAULT);
        req.setTimestamp(DateFormatUtils.format(new Date(), "yyyyMMddHHmmssSSS"));
        req.setSignType(VAL_SIGN_TYPE_DEFAULT);
        req.setVersion(VERSION);
        req.setSupplierNo("HB");
        try {
            req.setBizContent(SignUtil.encryptByPublicKeyWithNoOrderForLongData(StringUtils.defaultIfBlank(req.getBizContent(), ""),
                    systemGroup.get(channel)));
            String sign = SignUtil.doSign(JSON.parseObject(JSON.toJSONString(req)), systemPrivateKey);
            req.setSign(sign);
        } catch (Exception e) {
            log.error("partner:" + partner + ",加密加签失败.");
            throw new RuntimeException("partner:" + partner + ",加密加签失败.");
        }
        return req;
    }


    @Override
    public String notificationDecrypt(String partner, String responseString) {
        ZhonganOutDTO res = JSON.parseObject(responseString, ZhonganOutDTO.class);
        String decryptBizContent = null;
        try {
            decryptBizContent = SignUtil.decryptRSAByPrivateKeyForLongData(StringUtils.defaultIfBlank(res.getBizContent(), ""), systemPrivateKey);
            res.setBizContent(decryptBizContent);
        } catch (Exception e) {
            log.error("解密失败", e);
            throw new RuntimeException("解密失败", e);
        }
        return res.getBizContent();
    }


    @Override
    public String setGrouplingValue() {
        return ZhonganSystemConstant.RouteName_Code;
    }
}
