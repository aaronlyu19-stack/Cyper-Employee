package cn.caijiajia.channelcore.difference.liantong.web.filter;

import cn.caijiajia.channelcore.difference.liantong.config.LiantongMethodPropertiesConfig;
import cn.caijiajia.channelcore.difference.liantong.constants.LiantongContextConstantInfo;
import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.entity.mqdto.LiantongNotifInDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongInDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongOutDTO;
import cn.caijiajia.channelcore.difference.liantong.enums.RespLiantongSysCode;
import cn.caijiajia.channelcore.difference.liantong.web.filter.util.AESUtil;
import cn.caijiajia.channelcore.difference.liantong.web.filter.util.SignUtil;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.utils.CryptServiceUtils;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.util.Date;
import java.util.Iterator;
import java.util.Set;

@Service
public class LiantongCryptServiceUtilsImpl implements CryptServiceUtils {
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private Validator validator;
    @Autowired
    private LiantongMethodPropertiesConfig liantongMethodPropertiesConfig;


    @Override
    public Request decrypt(Request request) {
        if (!(request instanceof LiantongInDTO)) {
            log.error("请求类型非法.");
            throw new RuntimeException("非法的请求");
        }
        LiantongInDTO req = (LiantongInDTO) request;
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
            throw new TerminationException(LiantongOutDTO.builder()
                    .code(RespLiantongSysCode.FAIL.getCode())
                    .msg(msgStr)
                    .build());
        }
        String channel = HttpReqContextLocal.getChannel();
        channel = StringUtils.defaultIfBlank(channel, LiantongSystemConstant.RouteName_Code);
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        JSONObject jsonObject = JSONObject.parseObject(JSON.toJSONString(request));
        String inputSign = jsonObject.getString("sign");
        if (jsonObject.containsKey("sign")) {
            jsonObject.remove("sign");
        }
        // 获取签名
        String sign = SignUtil.getSignString(jsonObject, channelParam.getString("signKey"), "UTF-8");
        if (!sign.equals(inputSign)) {
            throw new RuntimeException("联通验签失败.");
        }

        String decryptBizContent = null;
        try {
            decryptBizContent = AESUtil.decryptBase64(StringUtils.defaultIfBlank(req.getData(),""), channelParam.getString("aesKey"));
        } catch (Exception e) {
            log.error("解密失败", e);
            throw new RuntimeException("解密失败", e);
        }
        req.setData(decryptBizContent);
        return req;
    }

    @Override
    public Response encrypt(Response response) {
        if (!(response instanceof LiantongOutDTO)) {
            log.error("返回的类型非法.");
            throw new RuntimeException("非法的响应");
        }
        LiantongOutDTO out = (LiantongOutDTO) response;
        String jsonObjStr = JSON.toJSONString(out);
        log.info("联通响应明文：{}", jsonObjStr);
        try {
            String channel = HttpReqContextLocal.getChannel();
            channel = StringUtils.defaultIfBlank(channel, LiantongSystemConstant.RouteName_Code);
            JSONObject channelParam = configsUtil.getChannelParam(channel);
            String dataJsonAES = AESUtil.encryptBase64(StringUtils.defaultIfBlank(out.getData(),""), channelParam.getString("aesKey"));
            out.setData(dataJsonAES);
        } catch (Exception e) {
            log.error("联通加密失败.");
            throw new RuntimeException("联通加密失败.", e);
        }
        return JSONObject.parseObject(JSON.toJSONString(out), LiantongOutDTO.class);
    }

    @Override
    public Request notificationEncrypt(String partner, Request request) {
        LiantongNotifInDTO req = (request instanceof LiantongNotifInDTO) ? (LiantongNotifInDTO) request
                : LiantongNotifInDTO.builder().data(JSON.toJSONString(request)).build();
        JSONObject channelParam = configsUtil.getChannelParam(HttpReqContextLocal.getChannel());
        String method = liantongMethodPropertiesConfig.getMethod().get(HttpReqContextLocal.getArgs().get(LiantongContextConstantInfo.RabbitMqHandlerService_Function_Code));
        req.setApi(method);
        req.setVer("1.1");
        //用户id异步由异步处理中放入
        String cuid = (String) HttpReqContextLocal.getArgs().get("cuid");
        req.setUserNo(cuid);
        req.setTransId(method + System.currentTimeMillis());
        req.setTs(DateUtil.convert2Str(new Date(), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE));
        req.setType("1");
        req.setAppkey(channelParam.getString("appid"));
        try {
            req.setData(AESUtil.encryptBase64(StringUtils.defaultIfBlank(req.getData(),""), channelParam.getString("aesKey")));
            req.setSign(SignUtil.getSignString(JSONObject.parseObject(JSON.toJSONString(req)), channelParam.getString("signKey"), "UTF-8"));
        } catch (Exception e) {
            log.error("partner:" + partner + ",加密加签失败.");
            throw new RuntimeException("partner:" + partner + ",加密加签失败.");
        }
        return req;
    }


    @Override
    public String notificationDecrypt(String partner, String responseString) {
        LiantongOutDTO res = JSON.parseObject(responseString, LiantongOutDTO.class);
        try {
            // AES解密的json字符串
            JSONObject channelParam = configsUtil.getChannelParam(HttpReqContextLocal.getChannel());
            String dataJsonStr = AESUtil.decryptBase64(StringUtils.defaultIfBlank(res.getData(),""), channelParam.getString("aesKey"));
            res.setData(dataJsonStr);
        } catch (Exception e) {
            log.error("partner:" + partner + ",解密失败.");
            throw new RuntimeException("partner:" + partner + ",解密失败.");
        }
        return JSON.toJSONString(res);
    }


    @Override
    public String setGrouplingValue() {
        return LiantongSystemConstant.RouteName_Code;
    }
}
