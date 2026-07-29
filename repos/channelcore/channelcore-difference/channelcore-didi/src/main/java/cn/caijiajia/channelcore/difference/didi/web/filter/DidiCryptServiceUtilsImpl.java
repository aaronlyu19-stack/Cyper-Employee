package cn.caijiajia.channelcore.difference.didi.web.filter;

import cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant;
import cn.caijiajia.channelcore.difference.didi.entity.mqdto.DidiNotiInDTO;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.DidiInDTO;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.DidiOutDTO;
import cn.caijiajia.channelcore.difference.didi.enums.RespDidiSysCode;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.utils.CryptServiceUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang.RandomStringUtils;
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
public class DidiCryptServiceUtilsImpl implements CryptServiceUtils {
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    @Value("#{${system.api.public_key}}")
    private Map<String, String> systemGroup;
    @Value("${system.private_key}")
    private String systemPrivateKey;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private Validator validator;

    @Override
    public Request decrypt(Request request) {
        if (!(request instanceof DidiInDTO)) {
            log.error("请求类型非法.");
            throw new RuntimeException("非法的请求");
        }
        DidiInDTO req = (DidiInDTO) request;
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
            throw new TerminationException(DidiOutDTO.builder()
                    .errorCode(RespDidiSysCode.ERROR.getCode())
                    .errorMsg(msgStr)
                    .build());
        }
        String channel = HttpReqContextLocal.getChannel();

        String decryptBizContent = null;
        try {
            String key = DESUtil.decrypt("RSA", systemPrivateKey, req.getEncryptKey());
            decryptBizContent = DESUtil.decrypt("AES", key, req.getBizContent());
        } catch (Exception e) {
            log.error("解密失败", e);
            throw new RuntimeException("解密失败", e);
        }
        req.setBizContent(decryptBizContent);
        //先解密后验签
        boolean flag;
        try {
            flag = DESUtil.verifySign(systemGroup.get(channel), req.getSign(), decryptBizContent);
        } catch (Exception e) {
            log.error("验签失败", e);
            throw new RuntimeException("验签失败", e);
        }
        if (!flag) {
            throw new TerminationException(DidiOutDTO.builder()
                    .errorCode(RespDidiSysCode.ERROR.getCode())
                    .errorMsg("验签失败")
                    .build());
        }
        return req;
    }

    @Override
    public Response encrypt(Response response) {
        if (!(response instanceof DidiOutDTO)) {
            log.error("返回的类型非法.");
            throw new RuntimeException("非法的响应");
        }

        String partner = HttpReqContextLocal.getChannel();
        partner = StringUtils.defaultIfBlank(partner, DidiSystemConstant.RouteName_Code);
        DidiOutDTO out = (DidiOutDTO) response;
        log.info("滴滴响应明文：{}", JSON.toJSON(out));
        String publicKey = systemGroup.get(partner);
        if (StringUtils.isBlank(publicKey)) {
            log.error("partner:{},关联不到公钥.", partner);
            return response;
        }
        try {
            String sign = DESUtil.sign(systemPrivateKey, StringUtils.defaultIfBlank(out.getData(),""));
            String key = RandomStringUtils.randomAlphanumeric(16);
            String encryptKey = DESUtil.encrypt("RSA", publicKey, key);
            String bizData = DESUtil.encrypt("AES", key, StringUtils.defaultIfBlank(out.getData(),""));
            out.setData(bizData);
            out.setSign(sign);
            out.setEncryptKey(encryptKey);
            out.setEncryptType("AES");
        } catch (Exception e) {
            log.error("partner:" + partner + ",加密加签失败.");
            throw new RuntimeException("partner:" + partner + ",加密加签失败.", e);
        }
        return JSONObject.parseObject(JSON.toJSONString(out), DidiOutDTO.class);
    }

    @Override
    public Request notificationEncrypt(String channel, Request request) {
        DidiNotiInDTO req;
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        log.info("获取渠道配置参数为：{}", channelParam);
        log.info("推送滴滴明文为：{}", JSON.toJSON(request));
        String partner = HttpReqContextLocal.getChannel();
        partner = StringUtils.defaultIfBlank(partner, DidiSystemConstant.RouteName_Code);
        String publicKey = systemGroup.get(partner);
        if (request instanceof DidiNotiInDTO) {
            req = (DidiNotiInDTO) request;
        } else {
            req = new DidiNotiInDTO();
            req.setBizContent(JSON.toJSONString(request));
        }
        try {
            String sign = DESUtil.sign(systemPrivateKey, StringUtils.defaultIfBlank(req.getBizContent(),""));
            String key = RandomStringUtils.randomAlphanumeric(16);
            String encryptKey = DESUtil.encrypt("RSA", publicKey, key);
            String bizData = DESUtil.encrypt("AES", key, StringUtils.defaultIfBlank(req.getBizContent(),""));
            req.setBizContent(bizData);
            req.setSign(sign);
            req.setEncryptKey(encryptKey);
            req.setEncryptType("AES");
            req.setFlowNo(System.currentTimeMillis() + "");
            req.setAppId(channelParam.getString("appid"));
            req.setSignType("RSA");

        } catch (Exception e) {
            log.error("partner:" + partner + ",加密加签失败.");
            throw new RuntimeException("partner:" + partner + ",加密加签失败.", e);
        }
        return req;
    }


    @Override
    public String notificationDecrypt(String partner, String responseString) {
        return responseString;

    }


    @Override
    public String setGrouplingValue() {
        return DidiSystemConstant.RouteName_Code;
    }
}
