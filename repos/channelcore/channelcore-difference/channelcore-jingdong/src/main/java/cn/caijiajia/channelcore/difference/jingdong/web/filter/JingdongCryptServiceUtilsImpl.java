package cn.caijiajia.channelcore.difference.jingdong.web.filter;

import cn.caijiajia.channelcore.difference.jingdong.config.CRPLSecurityManager;
import cn.caijiajia.channelcore.difference.jingdong.config.CRPLSecurityManagerV2;
import cn.caijiajia.channelcore.difference.jingdong.config.JingdongMethodPropertiesConfig;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongContextConstantInfo;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongSysInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.mqdto.JingdongNotifInDTO;
import cn.caijiajia.channelcore.difference.jingdong.entity.mqdto.JingdongNotifOutDTO;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.*;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.difference.jingdong.service.PublicKeyRefreshJdService;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.AbstractSerializable;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.utils.CryptServiceUtils;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.BooleanUtils;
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
public class JingdongCryptServiceUtilsImpl implements CryptServiceUtils {
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private Validator validator;
    @Autowired
    private JingdongMethodPropertiesConfig jingdongMethodPropertiesConfig;
    @Autowired
    private CRPLSecurityManager cRPLSecurityManager;
	@Autowired
	private CRPLSecurityManagerV2 crplSecurityManagerV2;
    @Autowired
    private PublicKeyRefreshJdService publicKeyRefreshJdService;
    
    @Override
    public Request decrypt(Request request) {
    	JingdongInDTO req = (JingdongInDTO) request;
        /////// 验证器
        Set<ConstraintViolation<Request>> constraintViolations = validator.validate(req);
        if (!constraintViolations.isEmpty()) {
            StringBuilder message = new StringBuilder();
            Iterator<ConstraintViolation<Request>> it = constraintViolations.iterator();
            if (it.hasNext()) {
            	ConstraintViolation<Request> constrainViolation=it.next();
                message
                       .append(",")
                       .append(constrainViolation.getPropertyPath().toString())
                       .append(":")
                       .append(constrainViolation.getMessage());
                String msgStr = message.substring(1);
                throw new TerminationException(buildErrorResp(JingdongSysInfo.builder().sysCode(RespJingdongSysCode.SYS00001.getCode())
                		.sysMsg(msgStr).sysTime(DateUtil.convertSimpleTimeString(new Date())).build(),req));
            }
            
        }
        String decodeData = null ;
        String method = req.getInterfaceId() ;
        try {
        	if (method.equals("CRPL.INVCERT.001.001")) {
        		log.info("响应 京东平台公钥接口不能加密 {} ",method);
        		decodeData = req.getCommonMsg() ;
        	} else {
				if(BooleanUtils.isTrue(configsUtil.jdCertVersionSwitch())){
					decodeData = crplSecurityManagerV2.decryptionAndCheckSign(req.getCommonMsg());
				}else{
					decodeData = cRPLSecurityManager.decryptionAndCheckSign(req.getCommonMsg());
				}
        	}
		} catch (Exception e) {
			String errStr = CharSequenceUtil.format("解密京东报文失败, commonMsg:{}", req.getCommonMsg());
			log.error(errStr , e);
			throw new TerminationException(buildErrorResp(JingdongSysInfo.builder().sysCode(RespJingdongSysCode.SYS00002.getCode())
            		.sysMsg("解密京东报文失败").sysTime(DateUtil.convertSimpleTimeString(new Date())).build(),req));
		}
        return JingdongInDTO.builder()
        		.commonMsg(decodeData).interfaceId(req.getInterfaceId())
        		.lenderId(req.getLenderId())
        		.build();
    }
    
    public static JingdongOutDTO buildErrorResp (JingdongSysInfo sysInfo , JingdongInDTO origIn) {
    	String serialNo = null;
    	if(StringUtils.isNotBlank(origIn.getCommonMsg())) {
    		JSONObject orgJsonObj = JSON.parseObject(origIn.getCommonMsg());
    		serialNo = orgJsonObj.getObject("commonHeader", JingdongCommonHeader.class).getSerialNo();
    	}
    	JingdongCommonMsg<JingdongResponseBody<?>> commonMsg = new JingdongCommonMsg<>();
		JingdongResponseBody jingdongResponseBody=new JingdongResponseBody();
		jingdongResponseBody.setSysInfo(sysInfo);
    	commonMsg.setCommonBody(jingdongResponseBody);
    	commonMsg.setCommonHeader(JingdongCommonHeader.builder().interfaceId(origIn.getInterfaceId())
    			.sendTime(DateUtil.convertSimpleTimeString(new Date())).serialNo(StringUtils.defaultIfBlank(serialNo, UUID.fastUUID().toString()))
    			.build());
    	return JingdongOutDTO.builder()
    			.interfaceId(origIn.getInterfaceId())
    			.lenderId(origIn.getLenderId()).commonMsg(JSON.toJSONString(commonMsg))
    			.build();
    }

    @Override
    public Response encrypt(Response response) {
        JingdongOutDTO out = (JingdongOutDTO) response;
        String jsonObjStr = JSON.toJSONString(out);
        log.info("京东响应明文：{}", jsonObjStr);
        String method = out.getInterfaceId() ;
        try {
        	if (StringUtils.isBlank(method) || "CRPL.INVCERT.001.001".equals(method)) {
        		log.info("响应 京东平台公钥接口不能加密 , method:{} ",method);
        	} else {
				if(BooleanUtils.isTrue(configsUtil.jdCertVersionSwitch())){
					if (StringUtils.isBlank(crplSecurityManagerV2.getCrplPublicCert()))publicKeyRefreshJdService.refreshPulicKey();
					out.setCommonMsg(crplSecurityManagerV2.encryptAndSign(out.getCommonMsg()));
				}else{
					if (StringUtils.isBlank(cRPLSecurityManager.getCrplPublicCert()))publicKeyRefreshJdService.refreshPulicKey();
					out.setCommonMsg(cRPLSecurityManager.encryptAndSign(out.getCommonMsg()));
				}

        	}
		} catch (Exception e) {
			String errStr = CharSequenceUtil.format("加密京东报文失败, commonMsg:{}", out.getCommonMsg());
			log.error(errStr , e);
		}
        return out;
    }

    @Override
    public Request notificationEncrypt(String partner, Request request) {
    	JSONObject channelParam = configsUtil.getChannelParam(JingdongSystemConstant.RouteName_Code);
        String method = jingdongMethodPropertiesConfig.getMethod().get(
        		HttpReqContextLocal.getArgs().get(JingdongContextConstantInfo.RabbitMqHandlerService_Function_Code));
        JingdongNotifInDTO req = null ;
        if (request instanceof JingdongNotifInDTO) req = (JingdongNotifInDTO)request ;
        else {
        	JingdongCommonHeader commonHeader = JingdongCommonHeader.builder()
        			.interfaceId(method).sendTime(DateUtil.convertSimpleTimeString(new Date()))
        			.serialNo(UUID.fastUUID().toString())
        			.build();
        	JingdongCommonMsg<AbstractSerializable> commonMsg =new  JingdongCommonMsg();
        	commonMsg.setCommonBody((JingdongRequestBody)request);
        	commonMsg.setCommonHeader(commonHeader);
        	req = JingdongNotifInDTO.builder().interfaceId(method)
        			.commonMsg(JSON.toJSONString(commonMsg))
        			.build();
        }
        req.setLenderId(StringUtils.defaultIfBlank(channelParam.getString("appid"), req.getLenderId()));
        try {
        	if (method.equals("CRPL.CRPLCERT.001.001")) {
        		log.info("请求 京东平台公钥接口不能加密 , method:{} ",method);
        	} else {
				if(BooleanUtils.isTrue(configsUtil.jdCertVersionSwitch())){
					if (StringUtils.isBlank(crplSecurityManagerV2.getCrplPublicCert())) publicKeyRefreshJdService.refreshPulicKey();
					String encryptData = crplSecurityManagerV2.encryptAndSign(req.getCommonMsg());
					req.setCommonMsg(encryptData);
				}else {
					if (StringUtils.isBlank(cRPLSecurityManager.getCrplPublicCert())) publicKeyRefreshJdService.refreshPulicKey();
					String encryptData = cRPLSecurityManager.encryptAndSign(req.getCommonMsg());
					req.setCommonMsg(encryptData);
				}
        	}
		} catch (Exception e) {
			String errStr = CharSequenceUtil.format("京东回调报文加密失败,partner:{},request:{}", partner,JSON.toJSONString(request));
			log.error(errStr,e);
			throw new RuntimeException(errStr , e);
		}
        return req;
    }


    @Override
    public String notificationDecrypt(String partner, String responseString) {
    	JingdongNotifOutDTO res = JSON.parseObject(responseString, JingdongNotifOutDTO.class);
    	String method = res.getInterfaceId() ;
    	try {
    		if (method.equals("CRPL.CRPLCERT.001.001")) {
        		log.info("响应 京东平台公钥接口不能加密 , method:{} ",method);
        	} else {
				if(BooleanUtils.isTrue(configsUtil.jdCertVersionSwitch())){
					String decodeData = crplSecurityManagerV2.decryptionAndCheckSign(res.getCommonMsg());
					res.setCommonMsg(decodeData);
				}else {
					String decodeData = cRPLSecurityManager.decryptionAndCheckSign(res.getCommonMsg());
					res.setCommonMsg(decodeData);
				}
        	}
    		JSONObject commonMsg = JSON.parseObject(res.getCommonMsg());
    		return commonMsg.getString("commonBody");
		} catch (Exception e) {
			String errStr = CharSequenceUtil.format("京东回调报文解密失败,partner:{},request:{}", partner,responseString);
			log.error(errStr,e);
			throw new RuntimeException(errStr , e);
		}
    }

    @Override
    public String setGrouplingValue() {
        return JingdongSystemConstant.RouteName_Code;
    }
}
