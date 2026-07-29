package cn.caijiajia.channelcore.difference.hello.web.filter;

import cn.caijiajia.channelcore.difference.hello.constants.HelloContextConstantInfo;
import cn.caijiajia.channelcore.difference.hello.constants.HelloSystemConstant;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloInDTO;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloOutDTO;
import cn.caijiajia.channelcore.difference.hello.enums.RespHelloSysCode;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.LoggerOutPutInfo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.utils.CryptServiceUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.codec.Charsets;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.*;

@Service
public class HelloCryptServiceUtilsImpl implements CryptServiceUtils {
	protected Logger log = LoggerFactory.getLogger(this.getClass());
	@Value("#{${system.api.public_key}}")
	private Map<String,String> systemGroup ;
	@Value("${system.private_key}")
	private String systemPrivateKey;
	@Autowired
	private Validator validator;
	@Resource
	private ConfigsUtil configsUtil;
	@Autowired
	private LoggerOutPutInfo loggerOutPutInfo;
	
	static String
			AES_CIPHER_ALGORITHM = "AES/ECB/PKCS5Padding",
			RSA_CIPHER_ALGORITHM = "RSA",
			RSA_SIGN_ALGORITHM = "SHA1WithRSA";
	
	@Override
	public Response encrypt(Response response) {
		if (!(response instanceof HelloOutDTO)) {
			log.error("返回的类型非法. 请阅读哈喽文档接口.");
			throw new RuntimeException("非法的响应");
		} ;
		String partner = HttpReqContextLocal.getChannel() ;
		partner = StringUtils.defaultIfBlank(partner, HelloSystemConstant.RouteName_Code);
		HelloOutDTO out = (HelloOutDTO)response;
		String publicKey = systemGroup.get(partner);
		if (StringUtils.isBlank(publicKey)) {
			log.error("partner:{},关联不到公钥.",partner);
			//throw new RuntimeException("partner:"+out.getPartner()+",关联不到公钥.");
			return response;
		} ;
		String jsonObjStr = JSON.toJSONString(out) ;
        JSONObject jsonObject = JSON.parseObject(jsonObjStr);
        loggerOutPutInfo.outInfoLog(log, "响应:{}", jsonObjStr);
        try {
            jiaMi(generatePublicKey(publicKey), jsonObject);//响应方加密
            addSign(generatePrivateKey(systemPrivateKey), jsonObject);//响应方加签
        } catch (Exception e) {
            log.error("partner:" + partner + ",加密加签失败.");
            throw new RuntimeException("partner:" + partner + ",加密加签失败." , e);
        } ;
        return JSONObject.parseObject(jsonObject.toJSONString(),HelloOutDTO.class);
	}

	@Override
	public Request decrypt(Request request) {
		if (!(request instanceof HelloInDTO)) {
			log.error("请求类型非法. 请阅读哈喽文档接口.");
			throw new RuntimeException("非法的请求");
		} ;
		HelloInDTO req = (HelloInDTO)request ;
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
			String msgStr = message.substring(1) ;
			throw new TerminationException(HelloOutDTO.builder()
					.code(RespHelloSysCode.ERROR_1.getCode())
					.msg(msgStr).timestamp(System.currentTimeMillis())
					.build());
		}

        String partner = HttpReqContextLocal.getChannel() ;
        String publicKey = systemGroup.get(partner);
        if (StringUtils.isBlank(publicKey)) {
            log.error("partner:{},关联不到公钥.",partner);
            throw new RuntimeException("partner:"+partner+",关联不到公钥.");
        }
		JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(req));
        try {
			boolean verify = checkSign(generatePublicKey(publicKey), jsonObject);//请求方对响应结果验签
			if (!verify) {
				throw new RuntimeException("partner:" + partner + ",验签失败.");
			}
		}catch (Exception e){
			log.error("partner:" + partner + ",验签失败.");
			throw new RuntimeException("partner:" + partner + ",验签失败.",e);
		}
		try {
			jieMi(generatePrivateKey(systemPrivateKey), jsonObject);//请求方对响应结果解密
		} catch (Exception e) {
			log.error("partner:" + partner + ",解密失败.");
			throw new RuntimeException("partner:" + partner + ",解密失败.",e);
		}
        return JSONObject.parseObject(jsonObject.toJSONString(),HelloInDTO.class);
	}

	@Override
	public Request notificationEncrypt(String partner, Request request) {
		HelloInDTO req = (request instanceof HelloInDTO) ? (HelloInDTO) request
				: HelloInDTO.builder().data(JSON.toJSON(request).toString()).build();
		String channel = HttpReqContextLocal.getChannel();
		JSONObject channelParam = configsUtil.getChannelParam(channel);
		req.setAppid(channelParam.getString("appid"));
		req.setPath(String.valueOf(HttpReqContextLocal.get().getArguments().get(HelloContextConstantInfo.RabbitMqHandlerService_Request_Path)));
		req.setReqid(UUID.randomUUID().toString());
		req.setTimestamp(System.currentTimeMillis());
		req.setData(req.getData());
		String publicKey = systemGroup.get(partner);
		if (StringUtils.isBlank(publicKey)) {
			log.error("partner:{},关联不到公钥.",partner);
			throw new RuntimeException("partner:" + partner + ",关联不到公钥.");
		}
		JSONObject jsonObject=JSON.parseObject(JSON.toJSONString(req));
		try {
			jiaMi(generatePublicKey(publicKey), jsonObject);//响应方加密
			addSign(generatePrivateKey(systemPrivateKey), jsonObject);//响应方加签
		} catch (Exception e) {
			log.error("partner:" + partner + ",加密加签失败.");
			throw new RuntimeException("partner:" + partner + ",加密加签失败.");
		}
		return JSONObject.parseObject(jsonObject.toJSONString(),HelloInDTO.class);
	}

	@Override
	public String notificationDecrypt(String partner, String responseString) {
		HelloOutDTO res =JSON.parseObject(responseString,HelloOutDTO.class);
		String publicKey = systemGroup.get(partner);
		if (StringUtils.isBlank(publicKey)) {
			log.error("partner:{},关联不到公钥.",partner);
			throw new RuntimeException("partner:"+partner+",关联不到公钥.");
		}
		JSONObject jsonObject=JSON.parseObject(JSON.toJSONString(res));
		try{
			boolean verify = checkSign(generatePublicKey(publicKey), jsonObject);//请求方对响应结果验签
			if(!verify){
				throw new RuntimeException("partner:"+partner+",验签失败.");
			}
			jieMi(generatePrivateKey(systemPrivateKey), jsonObject);//请求方对响应结果解密
		} catch (Exception e) {
			log.error("partner:" + partner + ",解密失败.");
			throw new RuntimeException("partner:" + partner + ",解密失败.");
		}
		return jsonObject.toJSONString();
	}

	@Override
	public String setGrouplingValue() {
		return HelloSystemConstant.RouteName_Code;
	}

	public void jiaMi(PublicKey pubKey, Map<String, Object> body) throws GeneralSecurityException {
		String data =body.get("data").toString();
		if(StringUtils.isEmpty(data)){ return; }

		KeyGenerator kg = KeyGenerator.getInstance("AES");
		kg.init(128);
		SecretKey secretKey = kg.generateKey();
		Cipher cipher = Cipher.getInstance(AES_CIPHER_ALGORITHM);
		cipher.init(Cipher.ENCRYPT_MODE, secretKey);
		byte[] bytes =  cipher.doFinal(data.getBytes(Charsets.UTF_8));
		body.put("data", Base64.encodeBase64String(bytes));

		cipher = Cipher.getInstance(RSA_CIPHER_ALGORITHM);
		cipher.init(Cipher.ENCRYPT_MODE, pubKey);
		bytes =  cipher.doFinal(Base64.encodeBase64(secretKey.getEncoded()));
		body.put("key", Base64.encodeBase64String(bytes));
	}
    public void jieMi(PrivateKey priKey, Map<String, Object> body) throws GeneralSecurityException {
        String key = (String) body.get("key");
        if(StringUtils.isEmpty(key)){ return; }

        byte[] bytes =  Base64.decodeBase64(key);
        Cipher cipher = Cipher.getInstance(RSA_CIPHER_ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, priKey);
        bytes =  cipher.doFinal(bytes);
        bytes = Base64.decodeBase64(bytes);

        SecretKey secretKey = new SecretKeySpec(bytes, "AES");
        cipher = Cipher.getInstance(AES_CIPHER_ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        String data = (String) body.get("data");
        bytes =  cipher.doFinal(Base64.decodeBase64(data));
        body.put("data", new String(bytes, Charsets.UTF_8));
    }
	public void addSign(PrivateKey priKey, Map<String, Object> body) throws GeneralSecurityException {
		if(body.get("timestamp")==null){ body.put("timestamp", System.currentTimeMillis()/1000); }
		ArrayList<String> list = new ArrayList<>(body.size());
		for(Map.Entry<String, Object> e:body.entrySet()){
			list.add(e.getKey()+"="+e.getValue());
		}
		Collections.sort(list);
		String str = StringUtils.join(list, '&');
		Signature signature = Signature.getInstance(RSA_SIGN_ALGORITHM);
		signature.initSign(priKey);
		signature.update(str.getBytes(Charsets.UTF_8));
		body.put("sign", Base64.encodeBase64String(signature.sign()));
	}

    public boolean checkSign(PublicKey pubKey, Map<String, Object> body) throws GeneralSecurityException {
        String sign = (String) body.get("sign");
        if(StringUtils.isEmpty(sign)){ return false; }
        ArrayList<String> list = new ArrayList<>(body.size());
        for(Map.Entry<String, Object> e:body.entrySet()){
            if(!"sign".equals(e.getKey())){
                list.add(e.getKey()+"="+e.getValue());
            }
        }
        Collections.sort(list);
        String str = StringUtils.join(list, '&');

        Signature signature = Signature.getInstance(RSA_SIGN_ALGORITHM);
        signature.initVerify(pubKey);
        signature.update(str.getBytes(Charsets.UTF_8));
        return signature.verify(Base64.decodeBase64(sign));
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
