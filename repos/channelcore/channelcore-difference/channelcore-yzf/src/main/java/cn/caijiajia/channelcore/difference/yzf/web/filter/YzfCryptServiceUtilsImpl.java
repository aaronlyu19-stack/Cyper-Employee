package cn.caijiajia.channelcore.difference.yzf.web.filter;

import cn.caijiajia.channelcore.difference.yzf.config.YzfMethodPropertiesConfig;
import cn.caijiajia.channelcore.difference.yzf.constants.YzfContextConstantInfo;
import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.difference.yzf.entity.mqdto.YzfNotifInDTO;
import cn.caijiajia.channelcore.entity.InDTO;
import cn.caijiajia.channelcore.entity.OutDTO;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.utils.CryptServiceUtils;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import cn.caijiajia.channelcore.utilities.encrptor.rsa.RSAUtil;
import cn.caijiajia.framework.global.GlobalConstants;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import org.apache.commons.lang3.StringUtils;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.security.Signature;
import java.util.*;

/**
 * <strong>数禾标准文档加解密</strong>
 *
 * @author lzb
 */
@Service
public class YzfCryptServiceUtilsImpl implements CryptServiceUtils {
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    @Value("#{${system.api.public_key}}")
    private Map<String, String> systemGroup;
    @Value("${system.private_key}")
    private String systemPrivateKey;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private Validator validator;
    @Autowired
    private YzfMethodPropertiesConfig yzfMethodPropertiesConfig;

    @Override
    public Response encrypt(Response response) {
        if (!(response instanceof OutDTO)) {
            log.error("返回的类型非法. 请阅读数禾标准文档接口.");
            throw new RuntimeException("非法的响应");
        }
        ;
        OutDTO out = (OutDTO) response;
        log.info("翼支付响应明文：{}",JSON.toJSONString(out));
        String publicKey = systemGroup.get(out.getPartner());
        if (StringUtils.isBlank(publicKey)) {
            log.error("partner:" + out.getPartner() + ",关联不到公钥.");
            //throw new RuntimeException("partner:"+out.getPartner()+",关联不到公钥.");
            return response;
        }
        String encryptBizContent = null;
        try {
            JSONObject jsonObject = (JSONObject) JSON.toJSON(out.getBizContent());
            encryptBizContent = RSAUtil.encrypt((null == jsonObject) ? "" :
                    jsonObject.toString(), publicKey);
        } catch (Exception e) {
            log.error("加密失败.", e);
            return response;
        }
        ;
        out.setBizContent(encryptBizContent);
        JSONObject jsonObject = (JSONObject) JSON.toJSON(out);
        if (jsonObject.containsKey("sign")) {
            jsonObject.remove("sign");
        }
        ;
        String sortedByASCLL = JSON.toJSONString(jsonObject, SerializerFeature.MapSortField),
                sign = null;
        try {
            sign = MD5Util.md5Hex(sortedByASCLL, GlobalConstants.UTF_8);
        } catch (Exception e) {
            log.error("MD5签名失败", e);
            throw new RuntimeException("签名失败", e);
        }
        ;
        out.setSign(sign);
        return out;
    }

    ;

    @Override
    public Request decrypt(Request request) {
        if (!(request instanceof InDTO)) {
            log.error("请求类型非法. 请阅读数禾标准文档接口.");
            throw new RuntimeException("非法的请求");
        }
        ;
        InDTO req = (InDTO) request;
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
            throw new TerminationException(OutDTO.builder()
                    .code(RespChannelCoreCode.STATUS_400.getCode())
                    .msg(msgStr).partner(req.getPartner()).responseNo(req.getRequestNo())
                    .responseTime(String.valueOf(System.currentTimeMillis()))
                    .build());
        }
        ;
        ////////
        String requestSign = req.getSign();
        JSONObject jsonObject = (JSONObject) JSON.toJSON(req);
        if (jsonObject.containsKey("sign")) {
            jsonObject.remove("sign");
        }
        String sortedByASCLL = JSON.toJSONString(jsonObject, SerializerFeature.MapSortField);
        String mySign;
        try {
            mySign = MD5Util.md5Hex(sortedByASCLL, GlobalConstants.UTF_8);
        } catch (Exception e) {
            log.error("MD5签名失败", e);
            throw new RuntimeException("签名失败", e);
        }
        if (mySign.equals(requestSign)) {
            String decryptBizContent = null;
            try {
                decryptBizContent = RSAUtil.decrypt(req.getBizContent(), systemPrivateKey);
            } catch (Exception e) {
                log.error("解密失败", e);
                throw new RuntimeException("解密失败", e);
            }
            req.setBizContent(decryptBizContent);
        } else {
            log.warn("警告!非法的请求.Sign 参数验证失败");
            throw new TerminationException(OutDTO.builder()
                    .code(RespChannelCoreCode.STATUS_400.getCode())
                    .msg("Sign验证失败").partner(req.getPartner()).responseNo(req.getRequestNo())
                    .responseTime(String.valueOf(System.currentTimeMillis()))
                    .build());
        }
        return req;
    }

    @Override
    public Request notificationEncrypt(String partner, Request request) {
        YzfNotifInDTO req;
        if (request instanceof YzfNotifInDTO) {
            req = (YzfNotifInDTO) request;
        } else {
            req = new YzfNotifInDTO();
            req.setParameters(JSON.toJSONString(request));
        }
        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);

        req.setMerchantNo(channelParam.getString("merchantNo"));
        String method = yzfMethodPropertiesConfig.getMethod().get(HttpReqContextLocal.getArgs().get(YzfContextConstantInfo.RabbitMqHandlerService_Function_Code));
        req.setActivityCode(method);
        req.setProductCode("CLP_LOANS");
        req.setPartnerCode("HUANBEI");
        //加签
        try {
            addSign(req);
        } catch (Exception e) {
            throw new RuntimeException("调用翼支付签名失败", e);
        }
        return req;
    }


    @Override
    public String notificationDecrypt(String partner, String responseString) {
        return responseString;

    }

    private void addSign(YzfNotifInDTO req) throws GeneralSecurityException, IOException {
        @SuppressWarnings("unchecked")
		HashMap<String, Object> origin = JSONObject.parseObject(JSON.toJSONString(req), HashMap.class);
        StringBuilder sb = new StringBuilder();
        TreeMap<String, Object> treeMap = new TreeMap<String, Object>(origin);
        for (Map.Entry<String, Object> ent : treeMap.entrySet()) {
            String name = ent.getKey();
            if (!"sign".equals(name)) {
                sb.append(name).append('=').append(ent.getValue()).append('&');
            }
        }
        if (sb.length() > 0) {
            sb.setLength(sb.length() - 1);
        }
        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);

        BouncyCastleProvider bouncyCastleProvider = new BouncyCastleProvider();
        Signature signature = Signature.getInstance("SHA256withRSA", bouncyCastleProvider);
        ClassPathResource resource =new ClassPathResource(channelParam.getString("signCertName"));
        InputStream resourceAsStream = resource.getInputStream();
        String signPassword = channelParam.getString("signPassword");
        String signAlias = channelParam.getString("signAlias");
        String keyStoreType = "PKCS12";
        KeyCertInfo keyCertInfo = CryptoUtil.fileStreamToKeyCertInfo(resourceAsStream, signPassword, keyStoreType, signAlias);
        PrivateKey privateKey = (PrivateKey) keyCertInfo.getPrivateKey();
        signature.initSign(privateKey);
        signature.update(sb.toString().getBytes("UTF-8"));

        byte[] signBytes = signature.sign();
        String sign = new String(org.bouncycastle.util.encoders.Base64.encode(signBytes));
        req.setSign(sign);

    }

    @Override
    public String setGrouplingValue() {
        return YzfSystemConstant.RouteName_Code;
    }
}
