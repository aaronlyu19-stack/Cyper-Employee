package cn.caijiajia.channelcore.difference.zhx.web.filter;

import static cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant.ROUTENAME_CODE_PREFIX;
import static cn.caijiajia.channelcore.difference.zhx.constants.ZhxSystemConstant.ROUTENAME_CODE_VIVO;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import cn.caijiajia.channelcore.difference.zhx.entity.mqdto.ZhxNotifInDto;
import cn.caijiajia.channelcore.difference.zhx.entity.mqdto.ZhxNotifOutDto;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.ZhxInDto;
import cn.caijiajia.channelcore.difference.zhx.entity.webvo.ZhxOutDto;
import cn.caijiajia.channelcore.entity.OutDTO;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.service.utils.CryptServiceUtils;
import cn.caijiajia.channelcore.utilities.encrptor.rsa.RSAUtil;

/**
 * <strong>数禾标准文档加解密</strong>
 * @author shaowei.duan
 */
@Service
public class ZhxCryptServiceUtilsImpl implements CryptServiceUtils {
	protected Logger log = LoggerFactory.getLogger(this.getClass());
	@Value("#{${system.api.public_key}}")
	private Map<String,String> systemGroup ;
	@Value("${system.private_key}")
	private String systemPrivateKey;
	@Autowired
	private Validator validator;
	@Override
	public Response encrypt(Response response) {
		if (!(response instanceof ZhxOutDto)) {
			log.error("返回的类型非法. 请阅读数禾标准文档接口.");
			throw new RuntimeException("非法的响应");
		} ;
		ZhxOutDto out = (ZhxOutDto)response;
		String publicKey = systemGroup.get(ROUTENAME_CODE_PREFIX);
		if (StringUtils.isBlank(publicKey)) {
			log.error("partner:"+out.getPartner()+",关联不到公钥.");
			return response;
		}
		String encryptBizContent = null ;
		try {
			JSONObject jsonObject = (JSONObject)JSON.toJSON(out.getBizContent()) ;
			encryptBizContent = RSAUtil.encrypt( (null == jsonObject)? "":
				jsonObject.toString(), publicKey);
		} catch (Exception e) {
			log.error("加密失败.", e);
			return response;
		} ;
		out.setBizContent(encryptBizContent);
		/*JSONObject jsonObject = (JSONObject) JSON.toJSON(out);
	    if (jsonObject.containsKey("sign")) {
	        jsonObject.remove("sign");
	    } ;
	    String sortedByASCLL = JSON.toJSONString(jsonObject, SerializerFeature.MapSortField),
	    		sign = null;
	    try {
	    	sign = MD5Util.md5Hex(sortedByASCLL, GlobalConstants.UTF_8);
		} catch (Exception e) {
			log.error("MD5签名失败" ,e);
			throw new RuntimeException("签名失败",e);
		} ;
		out.setSign(sign);*/
		return out ;
	} ;

	@Override
	public Request decrypt(Request request) {
		if (!(request instanceof ZhxInDto)) {
			log.error("请求类型非法. 请阅读数禾标准文档接口.");
			throw new RuntimeException("非法的请求");
		} ;
		ZhxInDto req = (ZhxInDto)request ;
		/////// 验证器
		Set<ConstraintViolation<Request>> constraintViolations = validator.validate(req);
		if (constraintViolations != null && constraintViolations.size() > 0) {
			StringBuilder message = new StringBuilder();
			ConstraintViolation<Request> constrainViolation=constraintViolations.iterator().next();
			message.append(",")
					.append(constrainViolation.getPropertyPath().toString())
					.append(":")
					.append(constrainViolation.getMessage());
			String msgStr = message.substring(1) ;
			throw new TerminationException (OutDTO.builder()
		            .code(RespChannelCoreCode.STATUS_400.getCode())
		        	.msg(msgStr).partner(req.getPartner()).responseNo(req.getRequestNo())
		        	.responseTime(String.valueOf(System.currentTimeMillis()))
		        			.build());
		} ;
		////////
		/*String requestSign = req.getSign();
        JSONObject jsonObject = (JSONObject) JSON.toJSON(req);
        if (jsonObject.containsKey("sign")) {
            jsonObject.remove("sign");
        }
        String sortedByASCLL = JSON.toJSONString(jsonObject, SerializerFeature.MapSortField);
        String mySign;
        try {
            mySign = MD5Util.md5Hex(sortedByASCLL, GlobalConstants.UTF_8);
        } catch (Exception e) {
        	log.error("MD5签名失败" ,e);
			throw new RuntimeException("签名失败",e);
        } ;*/
        if (StringUtils.isNotBlank(req.getRequestTime()) &&
        		(System.currentTimeMillis() - Long.valueOf(req.getRequestTime())> (1000 * 60))) {
        	log.error("交易请求时间戳超时! 不能超过当前时间1分钟.spendTime={}", (System.currentTimeMillis() - Long.valueOf(req.getRequestTime())));
        } ;
        /*if (mySign.equals(requestSign)) {*/
            String decryptBizContent = null;
            try {
                decryptBizContent = RSAUtil.decrypt(req.getBizContent(), systemPrivateKey);
            } catch (Exception e) {
            }
            req.setBizContent(decryptBizContent);
        /*} else {
        	log.warn("警告!非法的请求.Sign 参数验证失败");
        	throw new TerminationException (OutDTO.builder()
            .code(RespChannelCoreCode.STATUS_400.getCode())
        	.msg("Sign验证失败").partner(req.getPartner()).responseNo(req.getRequestNo())
        	.responseTime(String.valueOf(System.currentTimeMillis()))
        			.build());
        }*/
        return req ;
	} ;
	@Override
	public Request notificationEncrypt(String partner , Request request) {
		ZhxNotifInDto req = (request instanceof ZhxNotifInDto) ? (ZhxNotifInDto)request 
				: ZhxNotifInDto.builder().bizContent(JSON.toJSON(request).toString()).build() ;
		req.setPartner(partner);
		req.setRequestNo(UUID.randomUUID().toString());
		req.setRequestTime(String.valueOf(System.currentTimeMillis()));
		req.setRouteNameOrig("FUNDS_CHANNELCORE");
		String publicKey = systemGroup.get(ROUTENAME_CODE_PREFIX);
		if (StringUtils.isBlank(publicKey)) {
			log.error("partner:{},关联不到公钥.",partner);
			throw new RuntimeException("partner:"+partner+",关联不到公钥.");
		}
		String encryptBizContent = null ;
		try {
			encryptBizContent = RSAUtil.encrypt(JSON.toJSON(req.getBizContent()).toString(), publicKey);
		} catch (Exception e) {
			log.error("加密失败.", e);
			return req;
		} ;
		req.setBizContent(encryptBizContent);
		/*JSONObject jsonObject = (JSONObject) JSON.toJSON(req);
	    if (jsonObject.containsKey("sign")) {
	        jsonObject.remove("sign");
	    } ;
	    String sortedByASCLL = JSON.toJSONString(jsonObject, SerializerFeature.MapSortField),
	    		sign = null;
	    try {
	    	sign = MD5Util.md5Hex(sortedByASCLL, GlobalConstants.UTF_8);
		} catch (Exception e) {
			log.error("MD5签名失败" ,e);
			throw new RuntimeException("签名失败",e);
		} ;
		req.setSign(sign);*/
		return req;
	} ;

	@Override
	public String notificationDecrypt(String partner, String responseString) {
		ZhxNotifOutDto res = JSON.parseObject(responseString,ZhxNotifOutDto.class);
		/*String requestSign = res.getSign();
		JSONObject jsonObject = (JSONObject) JSON.toJSON(res);
		if (jsonObject.containsKey("sign")) {
			jsonObject.remove("sign");
		}
		String sortedByASCLL = JSON.toJSONString(jsonObject, SerializerFeature.MapSortField);
		String mySign;
		try {
			mySign = MD5Util.md5Hex(sortedByASCLL, GlobalConstants.UTF_8);
		} catch (Exception e) {
			log.error("MD5签名失败" ,e);
			throw new RuntimeException("签名失败",e);
		} ;*/
		if (StringUtils.isNotBlank(res.getResponseTime()) &&
				(System.currentTimeMillis() - Long.valueOf(res.getResponseTime())> (1000 * 60))) {
			log.error("交易请求时间戳超时! 不能超过当前时间1分钟.spendTimes={}" ,(System.currentTimeMillis() - Long.valueOf(res.getResponseTime())));
		} ;
		/*if (mySign.equals(requestSign)) {*/
			String decryptBizContent = null;
			try {
				decryptBizContent = RSAUtil.decrypt(res.getBizContent(), systemPrivateKey);
			} catch (Exception e) {
				log.warn("解密失败",e);
			}
			res.setBizContent(decryptBizContent);
		/*} else {
			log.warn("警告!非法的请求.Sign 参数验证失败");
			throw new TerminationException (OutDTO.builder()
					.code(RespChannelCoreCode.STATUS_400.getCode())
					.msg("Sign验证失败").partner(res.getPartner()).responseNo(res.getResponseNo())
					.responseTime(String.valueOf(System.currentTimeMillis()))
					.build());
		}*/
		return JSON.toJSONString(res) ;
	}

	@Override
	public String setGrouplingValue() {
		return ROUTENAME_CODE_VIVO;
	}
}
