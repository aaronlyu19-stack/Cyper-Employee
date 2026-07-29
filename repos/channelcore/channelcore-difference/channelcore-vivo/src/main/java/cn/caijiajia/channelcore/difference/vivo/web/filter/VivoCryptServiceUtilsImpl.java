package cn.caijiajia.channelcore.difference.vivo.web.filter;

import cn.caijiajia.channelcore.difference.vivo.config.VivoMethodPropertiesConfig;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoContextConstantInfo;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.entity.mqdto.VivoNotifInDTO;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoInDTO;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoOutDTO;
import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.LoggerOutPutInfo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.utils.CryptServiceUtils;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

@Service
public class VivoCryptServiceUtilsImpl implements CryptServiceUtils {
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    @Value("#{${system.api.public_key}}")
    private Map<String, String> systemGroup;
    @Value("${system.private_key}")
    private String systemPrivateKey;
    @Autowired
    private Validator validator;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private LoggerOutPutInfo loggerOutPutInfo;
    @Autowired
    private VivoMethodPropertiesConfig vivoMethodPropertiesConfig;


    @Override
    public Request decrypt(Request request) {
        if (!(request instanceof VivoInDTO)) {
            log.error("请求类型非法. 请阅读哈喽文档接口.");
            throw new RuntimeException("非法的请求");
        }
        VivoInDTO req = (VivoInDTO) request;
        /////// 验证器
        Set<ConstraintViolation<Request>> constraintViolations = validator.validate(req);
        if (constraintViolations != null && constraintViolations.size() > 0) {
            StringBuilder message = new StringBuilder();
            Iterator<ConstraintViolation<Request>> it=constraintViolations.iterator();
            ConstraintViolation<Request> constrainViolation=it.next();
            message
                    .append(",")
                    .append(constrainViolation.getPropertyPath().toString())
                    .append(":")
                    .append(constrainViolation.getMessage());
            String msgStr = message.substring(1);
            throw new TerminationException(VivoOutDTO.builder()
                    .respCode(RespVivoSysCode.ERROR_400.getCode())
                    .errorMsg(msgStr).respDateTime(DateUtil.convert2Str(new Date(), DateUtil.SIMPLE_DATE_TIME_FORMAT))
                    .encryptType("AES")
                    .build());
        }

        String partner = HttpReqContextLocal.getChannel();
        String publicKey = systemGroup.get(partner);
        if (StringUtils.isBlank(publicKey)) {
            log.error("partner:" + partner + ",关联不到公钥.");
            throw new RuntimeException("partner:" + partner + ",关联不到公钥.");
        }
        JSONObject input = JSON.parseObject(JSON.toJSONString(req));
        String sign = req.getSign();
        String encoding = req.getEncoding();
        Object encryptType = input.get(ParamConstants.PARAM_ENCRYPT_TYPE).toString();
        String encryptKey = input.get(ParamConstants.PARAM_ENCRYPT_KEY).toString();
        // 业务参数 json字符串
        String bizContent = req.getBizContent();
        input.remove(ParamConstants.PARAM_SIGN);
        input.remove(ParamConstants.PARAM_SIGNED);
        //排序
        String toVerifyStr = ParamUtil.sortContentMap(input);
        try {
            boolean verifyResult = AsymmetricUtil.verifySignature(toVerifyStr.getBytes(encoding),
                    cn.caijiajia.channelcore.difference.vivo.web.filter.Base64.base64ToByteArray(sign), generatePublicKey(publicKey), null);
            if (!verifyResult) {
                throw new RuntimeException("partner:" + partner + ",验签失败.");
            }
        } catch (Exception e) {
            log.error("partner:" + partner + ",验签失败.");
            throw new RuntimeException("partner:" + partner + ",验签失败.", e);
        }
        try {
            // 解密
            if (ParamConstants.PARAM_AES.equals(encryptType)) {
                byte[] key = AsymmetricUtil.decryptData(cn.caijiajia.channelcore.difference.vivo.web.filter.Base64.base64ToByteArray(encryptKey), generatePrivateKey(systemPrivateKey), null);
                byte[] byteBizContent = AESUtil.decrypt(key, cn.caijiajia.channelcore.difference.vivo.web.filter.Base64.base64ToByteArray(bizContent));
                bizContent = (new String(byteBizContent, encoding));
            }
        } catch (Exception e) {
            log.error("partner:" + partner + ",解密失败.");
            throw new RuntimeException("partner:" + partner + ",解密失败.", e);
        }
        input.put("bizContent", bizContent);
        return JSONObject.parseObject(input.toJSONString(), VivoInDTO.class);
    }

    @Override
    public Response encrypt(Response response) {
        if (!(response instanceof VivoOutDTO)) {
            log.error("返回的类型非法. 请阅读哈喽文档接口.");
            throw new RuntimeException("非法的响应");
        }
        String partner = HttpReqContextLocal.getChannel();
        partner = StringUtils.defaultIfBlank(partner, VivoSystemConstant.RouteName_Code);
        String publicKey = systemGroup.get(partner);
        if (StringUtils.isBlank(publicKey)) {
            log.error("partner:" + partner + ",关联不到公钥.");
            //throw new RuntimeException("partner:"+out.getPartner()+",关联不到公钥.");
            return response;
        }
        VivoOutDTO out = (VivoOutDTO) response;
        log.info("响应明文:{}", JSON.toJSONString(out));
        try {
            // 生成AES的128位key
            byte[] key = AESUtil.generateKey(128);
            // 使用机构方公钥和key加密请求数据
            out.setEncryptKey(cn.caijiajia.channelcore.difference.vivo.web.filter.Base64.byteArrayToBase64(AsymmetricUtil.encryptData(key, generatePublicKey(publicKey), null)));
            // 用AES生成的KEY 进行数据加密
            byte[] byteBizContent = AESUtil.encrypt(key, out.getBizContent().getBytes(ParamConstants.PARAM_UTF8));
            // 加密后数据进行BASE64
            out.setBizContent(cn.caijiajia.channelcore.difference.vivo.web.filter.Base64.byteArrayToBase64(byteBizContent));
            // 自身私钥签名
            out.sign(generatePrivateKey(systemPrivateKey));
        } catch (Exception e) {
            log.error("partner:" + partner + ",加密加签失败.");
            throw new RuntimeException("partner:" + partner + ",加密加签失败.", e);
        }
        return out;
    }


    @Override
    public Request notificationEncrypt(String partner, Request request) {
        VivoNotifInDTO req = (request instanceof VivoNotifInDTO) ? (VivoNotifInDTO) request
                : VivoNotifInDTO.builder().bizContent(JSON.toJSONString(request)).build();
        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        String method = vivoMethodPropertiesConfig.getMethod().get(HttpReqContextLocal.getArgs().get(VivoContextConstantInfo.RabbitMqHandlerService_Function_Code));
        req.setAppId(channelParam.getString("appid"));
        req.setMerchantId(channelParam.getString("merchantId"));
        req.setFlowNo(req.getAppId() + System.currentTimeMillis());
        req.setEncoding("UTF-8");
        req.setReqServiceId(method);
        req.setEncryptType("AES");
        req.setReqDateTime(DateUtil.convert2Str(new Date(), DateUtil.SIMPLE_DATE_TIME_FORMAT));
        String publicKey = systemGroup.get(partner);
        if (StringUtils.isBlank(publicKey)) {
            log.error("partner:" + partner + ",关联不到公钥.");
            throw new RuntimeException("partner:" + partner + ",关联不到公钥.");
        }
        try {
            // 生成AES的128位key
            byte[] key = AESUtil.generateKey(128);
            // 使用机构方公钥和key加密请求数据
            req.setEncryptKey(cn.caijiajia.channelcore.difference.vivo.web.filter.Base64.byteArrayToBase64(AsymmetricUtil.encryptData(key, generatePublicKey(publicKey), null)));
            // 用AES生成的KEY 进行数据加密
            byte[] byteBizContent = AESUtil.encrypt(key, req.getBizContent().getBytes(ParamConstants.PARAM_UTF8));
            // 加密后数据进行BASE64
            req.setBizContent(cn.caijiajia.channelcore.difference.vivo.web.filter.Base64.byteArrayToBase64(byteBizContent));
            // 自身私钥签名
            req.sign(generatePrivateKey(systemPrivateKey));
        } catch (Exception e) {
            log.error("partner:" + partner + ",加密加签失败.");
            throw new RuntimeException("partner:" + partner + ",加密加签失败.");
        }
        return req;
    }

    @Override
    public String notificationDecrypt(String partner, String responseString) {
        return responseString;
    }

    @Override
    public String setGrouplingValue() {
        return VivoSystemConstant.RouteName_Code;
    }

    public PublicKey generatePublicKey(String pubKey) throws GeneralSecurityException {
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(Base64.decodeBase64(pubKey));
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePublic(keySpec);
    }

    public PrivateKey generatePrivateKey(String priKey) throws GeneralSecurityException {
        PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(Base64.decodeBase64(priKey));
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePrivate(pkcs8KeySpec);
    }

}
