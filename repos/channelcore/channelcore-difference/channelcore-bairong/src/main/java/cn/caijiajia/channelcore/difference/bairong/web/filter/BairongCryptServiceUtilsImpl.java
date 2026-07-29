package cn.caijiajia.channelcore.difference.bairong.web.filter;

import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.entity.mqdto.BairongNotifInDTO;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongInDTO;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongOutDTO;
import cn.caijiajia.channelcore.difference.bairong.enums.RespBairongSysCode;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.utils.CryptServiceUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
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
public class BairongCryptServiceUtilsImpl implements CryptServiceUtils {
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
    public Response encrypt(Response response) {
        if (!(response instanceof BairongOutDTO)) {
            log.error("返回的类型非法.");
            throw new RuntimeException("非法的响应");
        }
        BairongOutDTO out = (BairongOutDTO) response;
        log.info("百融响应明文：{}", JSON.toJSON(out));
        return JSONObject.parseObject(JSON.toJSONString(out), BairongOutDTO.class);
    }

    @Override
    public Request decrypt(Request request) {
        if (!(request instanceof BairongInDTO)) {
            log.error("请求类型非法.");
            throw new RuntimeException("非法的请求");
        }
        BairongInDTO req = (BairongInDTO) request;
        /////// 验证器
        Set<ConstraintViolation<Request>> constraintViolations = validator.validate(req);
        if (constraintViolations != null && constraintViolations.size() > 0) {
            StringBuilder message = new StringBuilder();
            Iterator<ConstraintViolation<Request>> it= constraintViolations.iterator();
            ConstraintViolation<Request> constrainViolation=it.next();
            message
                    .append(",")
                    .append(constrainViolation.getPropertyPath().toString())
                    .append(":")
                    .append(constrainViolation.getMessage());
            String msgStr = message.substring(1);
            throw new TerminationException(BairongOutDTO.builder()
                    .code(RespBairongSysCode.ERROR_PARAM.getCode())
                    .msg(msgStr)
                    .build());
        }
        String channel = HttpReqContextLocal.getChannel();
        boolean flag = BairongEnAndDeTools.checkSignSHA1(JSONObject.parseObject(JSON.toJSONString(request)), req.getSign(), systemGroup.get(channel));
        if (!flag) {
            throw new TerminationException(BairongOutDTO.builder()
                    .code(RespBairongSysCode.ERROR_SIGN.getCode())
                    .msg(RespBairongSysCode.ERROR_SIGN.getMsg())
                    .build());
        }
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        String decryptBizContent = null;
        try {
            decryptBizContent = BairongEnAndDeTools.decryptAES(channelParam.getString("AES_KEY"), req.getData());
        } catch (Exception e) {
            log.error("解密失败", e);
            throw new RuntimeException("解密失败", e);
        }
        req.setData(decryptBizContent);
        return req;
    }

    @Override
    public Request notificationEncrypt(String channel, Request request) {
        BairongNotifInDTO req;
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        log.info("获取渠道配置参数为：{}",channelParam);
        log.info("推送百融明文为：{}",JSON.toJSON(request));
        if (request instanceof BairongNotifInDTO) {
            req = (BairongNotifInDTO) request;
        } else {
            req = new BairongNotifInDTO();
            req.setData(BairongEnAndDeTools.encryptAES(channelParam.getString("AES_KEY"), JSON.toJSONString(request)));
        }
        req.setPid(channelParam.getInteger("appid"));
        req.setTimestamp(System.currentTimeMillis());
        //加签
        try {
            String sign = BairongEnAndDeTools.signSHA1(JSONObject.parseObject(JSON.toJSONString(req))
                    , systemPrivateKey);
            req.setSign(sign);
        } catch (Exception e) {
            throw new TerminationException(BairongOutDTO.builder()
                    .code(RespBairongSysCode.ERROR_SIGN.getCode())
                    .msg(RespBairongSysCode.ERROR_SIGN.getMsg())
                    .build());
        }
        return req;
    }


    @Override
    public String notificationDecrypt(String partner, String responseString) {
        return responseString;

    }


    @Override
    public String setGrouplingValue() {
        return BairongSystemConstant.RouteName_Code;
    }
}
