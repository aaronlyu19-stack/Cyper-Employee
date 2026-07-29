package cn.caijiajia.channelcore.difference.ppd.web.filter;

import java.io.ByteArrayOutputStream;
import java.security.Key;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.KeySpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.*;
import javax.annotation.Resource;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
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
import cn.caijiajia.channelcore.difference.ppd.config.PPdMethodPropertiesConfig;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdContextConstantInfo;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdInDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdNotifInDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdNotifOutDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdOutDTO;
import cn.caijiajia.channelcore.difference.ppd.enums.RespPPdSysCode;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.LoggerOutPutInfo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.utils.CryptServiceUtils;

@Service
public class PPdCryptServiceUtilsImpl implements CryptServiceUtils {
	protected Logger log = LoggerFactory.getLogger(this.getClass());
	@Value("#{${system.api.public_key}}")
	private Map<String,String> systemGroup ;
	// @Value("${system.private_key}")
	////// 拍拍贷比较特殊，生成的1024
	private String systemPrivateKey = "MIICdQIBADANBgkqhkiG9w0BAQEFAASCAl8wggJbAgEAAoGBAJ5oqym/OqYcN+ajbn+GWN914Al6ewepslCXLXxpuQMQ57t1oaRS8l0m33didITCsIUTBK6NEH11f2yN7bH4x7LxwC/MVR2DxlwqsUH8YZHRO7As0Qy/If8w7w4Zjv+u8/mqhM+RxNOXpdZ0HgOscwP1HaR2gWIimLnrKAY9sQMtAgMBAAECgYB9BYbxb+fN6j+EXEB9jX7e/p1PXcd0CM6fJHHV22sVrGX4YaKtmnmGY4PDKYVksnO204fCa7s0CWQEPQ/4gqy4oU39lDitxRxCzFOkR+s+NSCTGkbzXx/XErUw9A3F5EAusQrHFqceAXsHs9kpkIJpWaJowtVVomgaslFgBqlEgQJBAOhKO7NJ3QHSflZRNOhaVBcLjyrCBE9BGk+qQxls6GvtR+9P3KxnoqB4+KOSdf11/LCfgCpMK7gZwX0ymFYFDDkCQQCuk+mYIcqV5fgeG79BwzoA6QkPE0Ltk3SizoFZG+J40z7/1kv/NWAetJx9ImweY25aMR47yROxUoolZqOTVBaVAkBIpIZdADlkS36E4epoy27Gsi+4kGommtZumXFYby2UKuU3GsOJCvPZuVsQVEof1JkMZyT+lUmKzksrKvpm1DdJAkA3P/6MtB0ORaK5vKRR5rxDr3y7dagX0jP2lo5fKjEJdimZBDQ3B6hs71IbVDqNf4BcMPFVkHSYCPxJi+s25ETlAkA+vLQUeatWNscOAVuF+kvedASvAO/J5nWEfxnvds4wozFnXkOGBiv5aPuHiiPVeCICB9DcUJ3qaAfwmKLXrQzM";
	// @Value("${system.public_key}")
    //////拍拍贷比较特殊，生成的1024
	///private String systemPublicKey = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCeaKspvzqmHDfmo25/hljfdeAJensHqbJQly18abkDEOe7daGkUvJdJt93YnSEwrCFEwSujRB9dX9sje2x+Mey8cAvzFUdg8ZcKrFB/GGR0TuwLNEMvyH/MO8OGY7/rvP5qoTPkcTTl6XWdB4DrHMD9R2kdoFiIpi56ygGPbEDLQIDAQAB";
	@Autowired
	private Validator validator;
	@Resource
	private ConfigsUtil configsUtil;
	@Autowired
	private LoggerOutPutInfo loggerOutPutInfo;
	@Autowired
	private PPdMethodPropertiesConfig pPdMethodPropertiesConfig;
	
    public static final String SIGNATURE_ALGORITHM = "SHA1WithRSA" , // 签名算法
    		TRANSFORMATION = "DES/ECB/PKCS5Padding" , // 转换格式
    				ALGORITHM = "DES" , // 加密算是是des
    						DEFAULT_CHARSET = "utf-8" ,
    								DESK_KEY = "abcdefgh111111",
    										KEY_ALGORITHM = "RSA"; //加密算法RSA  
    /**
     * RSA最大加密明文大小（分段加密）
     */
    private static final int MAX_ENCRYPT_BLOCK = 117;

    /**
     * RSA最大解密密文大小（分段解密）
     */
    private static final int MAX_DECRYPT_BLOCK = 128;
	
	@Override
	public Response encrypt(Response response) {
		if (!(response instanceof PPdOutDTO)) {
			log.error("返回的类型非法. 请阅读拍拍贷文档接口.");
			throw new RuntimeException("非法的响应");
		} ;
		String partner = HttpReqContextLocal.getChannel() ;
		partner = StringUtils.defaultIfBlank(partner, PPdSystemConstant.RouteName_Code);
		PPdOutDTO out = (PPdOutDTO)response;
		String publicKey = systemGroup.get(partner);
		if (StringUtils.isBlank(publicKey)) {
			log.error("partner:{},关联不到公钥.",partner);
			//throw new RuntimeException("partner:"+out.getPartner()+",关联不到公钥.");
			return response;
		} ;
		String jsonObjStr = JSON.toJSONString(out) ;
        JSONObject jsonObject = JSON.parseObject(jsonObjStr);
        loggerOutPutInfo.outInfoLog(log, "响应:{}", jsonObjStr);
        /*try {
            jiaMi(generatePublicKey(publicKey), jsonObject);//响应方加密
            addSign(generatePrivateKey(systemPrivateKey), jsonObject);//响应方加签
        } catch (Exception e) {
            log.error("partner:" + partner + ",加密加签失败.");
            throw new RuntimeException("partner:" + partner + ",加密加签失败." , e);
        } ;*/
        return JSONObject.parseObject(jsonObject.toJSONString(),PPdOutDTO.class);
	}

	@Override
	public Request decrypt(Request request) {
		if (!(request instanceof PPdInDTO)) {
			log.error("请求类型非法. 请阅读拍拍贷文档接口.");
			throw new RuntimeException("非法的请求");
		} ;
		PPdInDTO req = (PPdInDTO)request ;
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
			throw new TerminationException(PPdOutDTO.builder()
					.code(RespPPdSysCode.ERROR_400.getCode())
					.msg(msgStr)
					.build());
		} ;

        String partner = HttpReqContextLocal.getChannel() ;
        String publicKey = systemGroup.get(partner);
        if (StringUtils.isBlank(publicKey)) {
            log.error("partner:{},关联不到公钥.",partner);
            throw new RuntimeException("partner:"+partner+",关联不到公钥.");
        }
		JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(req));
        try {
			boolean verify = checkSignPPd(publicKey, jsonObject);//请求方对响应结果验签
			if (!verify) {
				throw new RuntimeException("partner:" + partner + ",验签失败.");
			}
		}catch (Exception e){
			log.error("partner:{},验签失败.",partner );
			throw new RuntimeException("partner:" + partner + ",验签失败.",e);
		}
		try {
			jieMiPPd(jsonObject , systemPrivateKey);//请求方对响应结果解密
		} catch (Exception e) {
			log.error("partner:{},解密失败.",partner);
			throw new RuntimeException("partner:" + partner + ",解密失败.",e);
		}
        return JSONObject.parseObject(jsonObject.toJSONString(),PPdInDTO.class);
	}

	@Override
	public Request notificationEncrypt(String partner, Request request) {
		PPdNotifInDTO req = (request instanceof PPdNotifInDTO) ? (PPdNotifInDTO) request
				: PPdNotifInDTO.builderPPdNotifInDTO().biz_data(JSONObject.toJSONString(request)).build();
		String channel = HttpReqContextLocal.getChannel();
		JSONObject channelParam = configsUtil.getChannelParam(channel);
		req.setApp_id(channelParam.getString("appid"));
		String method = pPdMethodPropertiesConfig.getMethod().get(HttpReqContextLocal.getArgs().get(PPdContextConstantInfo.RabbitMqHandlerService_Function_Code));
		req.setMethod(method);
		req.setTimestamp(String.valueOf((System.currentTimeMillis() / 1000)));
		String publicKey = systemGroup.get(partner);
		if (StringUtils.isBlank(publicKey)) {
			log.error("partner:{},关联不到公钥.",partner );
			throw new RuntimeException("partner:" + partner + ",关联不到公钥.");
		}
		JSONObject jsonObject=JSON.parseObject(JSON.toJSONString(req));
		loggerOutPutInfo.outInfoLog(log, "回调明文:{}", jsonObject);
		try {
			jiaMiPPd(DESK_KEY , jsonObject, publicKey);//响应方加密
			addSign(jsonObject,systemPrivateKey);//响应方加签
			String desk = encryptByPublicKey(DESK_KEY.getBytes(), publicKey);
			jsonObject.put("des_key", desk);
		} catch (Exception e) {
			log.error("partner:{},加密加签失败.",partner);
			throw new RuntimeException("partner:" + partner + ",加密加签失败.");
		} ;
		return JSONObject.parseObject(jsonObject.toJSONString(),PPdNotifInDTO.class);
	}

	@Override
	public String notificationDecrypt(String partner, String responseString) {
//		////// 为了自测 默认 200
//		PPdNotifOutDTO outDto = JSONObject.parseObject(responseString,PPdNotifOutDTO.class);
//		outDto.setCode(200);
//		return JSONObject.toJSONString(responseString);
        return responseString;
	}

	@Override
	public String setGrouplingValue() {
		return PPdSystemConstant.RouteName_Code;
	}

	public void addSign(JSONObject jsonObject , String priKey) {
        // 字典排序（获取所有参数并排序）
        List<String> keyList = new ArrayList<>(jsonObject.keySet());
        Collections.sort(keyList);
        // 拼接参数
        StringBuilder sbOrigin = new StringBuilder();
        for (String key : keyList) {
            if (jsonObject.get(key) != null) {
                sbOrigin.append(key).append("=")
                .append(jsonObject.get(key)).append("&");
            }
        }
        String signStr = sbOrigin.toString();
        if (signStr.endsWith("&")) {
            signStr = signStr.substring(0, signStr.length() - 1);
        } ;
        try {
			String sign = sign (signStr.getBytes() , priKey) ;
			jsonObject.put("sign", sign);
		} catch (Exception e) {
			log.error("sign 签名失败!" , e);
			throw new RuntimeException("签名失败" , e);
		} ;
        
	} ;
	
    public static void jiaMiPPd(String desKey , JSONObject jsonObject
    		, String publicKey)
            throws Exception {
        if (jsonObject.get("biz_enc").toString().equalsIgnoreCase("1")) {
        	String encryptData = encrypt (desKey
        			,jsonObject.getString("biz_data"));
        	jsonObject.put("biz_data", encryptData);
        } ;
    } ;
    
    public void jieMiPPd(JSONObject jsonObject
    		, String privateKey) {
        String decryptData = null;
		try {
			decryptData = decryptByPrivateKey(jsonObject.getString("biz_data"),privateKey);
		} catch (Exception e) {
			log.info("biz_data:{} , public:{}",jsonObject.getString("biz_data"),privateKey);
			log.error("解密失败!!" , e);
			throw new RuntimeException("解密失败!!",e);
		}
        jsonObject.put("biz_data", decryptData);
    } ;
	
    /*public static void main(String[] args) throws Exception {
    	String data = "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";
		String privateKey = "MIICdQIBADANBgkqhkiG9w0BAQEFAASCAl8wggJbAgEAAoGBAJ5oqym/OqYcN+ajbn+GWN914Al6ewepslCXLXxpuQMQ57t1oaRS8l0m33didITCsIUTBK6NEH11f2yN7bH4x7LxwC/MVR2DxlwqsUH8YZHRO7As0Qy/If8w7w4Zjv+u8/mqhM+RxNOXpdZ0HgOscwP1HaR2gWIimLnrKAY9sQMtAgMBAAECgYB9BYbxb+fN6j+EXEB9jX7e/p1PXcd0CM6fJHHV22sVrGX4YaKtmnmGY4PDKYVksnO204fCa7s0CWQEPQ/4gqy4oU39lDitxRxCzFOkR+s+NSCTGkbzXx/XErUw9A3F5EAusQrHFqceAXsHs9kpkIJpWaJowtVVomgaslFgBqlEgQJBAOhKO7NJ3QHSflZRNOhaVBcLjyrCBE9BGk+qQxls6GvtR+9P3KxnoqB4+KOSdf11/LCfgCpMK7gZwX0ymFYFDDkCQQCuk+mYIcqV5fgeG79BwzoA6QkPE0Ltk3SizoFZG+J40z7/1kv/NWAetJx9ImweY25aMR47yROxUoolZqOTVBaVAkBIpIZdADlkS36E4epoy27Gsi+4kGommtZumXFYby2UKuU3GsOJCvPZuVsQVEof1JkMZyT+lUmKzksrKvpm1DdJAkA3P/6MtB0ORaK5vKRR5rxDr3y7dagX0jP2lo5fKjEJdimZBDQ3B6hs71IbVDqNf4BcMPFVkHSYCPxJi+s25ETlAkA+vLQUeatWNscOAVuF+kvedASvAO/J5nWEfxnvds4wozFnXkOGBiv5aPuHiiPVeCICB9DcUJ3qaAfwmKLXrQzM";
    	System.out.println(decryptByPrivateKey(data, privateKey));
	}*/
    
    /**
     * <p>
     * 公钥加密
     * </p>
     *
     * @param decryptedData 源数据
     * @param publicKey 公钥(BASE64编码)
     * @return
     * @throws Exception
     */
    public static String encryptByPublicKey(byte[] decryptedData, String publicKey)
            throws Exception {
        byte[] keyBytes = org.apache.commons.codec.binary.Base64.decodeBase64(publicKey);
        X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
        Key publicK = keyFactory.generatePublic(x509KeySpec);
        // 对数据加密
        Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
        cipher.init(Cipher.ENCRYPT_MODE, publicK);
        // 对数据分段加密
        byte[] segment = segment(decryptedData, cipher, MAX_ENCRYPT_BLOCK);
        return org.apache.commons.codec.binary.Base64.encodeBase64String(segment);
    } ;
    
    /**
     * 解密
     * @param key 秘钥
     * @param data 数据
     * @return String
     */
    public static String decrypt(String data, String privateKey) throws Exception{
        //64位解码加密后的字符串
        byte[] inputByte = org.apache.commons.codec.binary.Base64.decodeBase64(data.getBytes(DEFAULT_CHARSET));
        //base64编码的私钥
        byte[] decoded = org.apache.commons.codec.binary.Base64.decodeBase64(privateKey.getBytes(DEFAULT_CHARSET));
        RSAPrivateKey priKey = (RSAPrivateKey) KeyFactory.getInstance(KEY_ALGORITHM)
        		.generatePrivate(new PKCS8EncodedKeySpec(decoded));
        //RSA解密
        Cipher cipher = Cipher.getInstance(KEY_ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, priKey);
        String outStr = new String(cipher.doFinal(inputByte));
        return outStr;
    } ;
    
    /**
     * 解密
     * @param key 秘钥
     * @param encryptBytes 数据
     * @return String
     */
    public static byte[] decrypt(byte[] encryptBytes, byte[]key){
        try {
            //解密
            //Cipher deCipher = Cipher.getInstance("DES/CBC/PKCS5Padding");
            Cipher deCipher = Cipher.getInstance(TRANSFORMATION);
            SecretKeyFactory deDecretKeyFactory = SecretKeyFactory.getInstance(ALGORITHM);
            KeySpec deKeySpec = new DESKeySpec(key);
            SecretKey deSecretKey = deDecretKeyFactory.generateSecret(deKeySpec);
            deCipher.init(Cipher.DECRYPT_MODE, deSecretKey, new SecureRandom());
            byte[] deMsgBytes = deCipher.doFinal(encryptBytes);
            return deMsgBytes;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * <P>
     * 私钥解密
     * </p>
     * @param data 已加密数据
     * @param privateKey 私钥(BASE64编码)
     * @return
     * @throws Exception
     */
    public static String decryptByPrivateKey(String data, String privateKey)
            throws Exception {
        byte[] keyBytes = org.apache.commons.codec.binary.Base64.decodeBase64(privateKey);
        PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
        Key privateK = keyFactory.generatePrivate(pkcs8KeySpec);
        Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
        cipher.init(Cipher.DECRYPT_MODE, privateK);
        // 对数据分段解密
        return new String(segment(org.apache.commons.codec.binary.Base64.decodeBase64(data), cipher, MAX_DECRYPT_BLOCK));
    }    
    
    /**
     * 加密
     * @param key 秘钥
     * @param data 数据
     * @return String
     */
    public static String encrypt(String key, String data){
        return org.apache.commons.codec.binary.Base64.encodeBase64String(encrypt(data.getBytes(), key.getBytes()));
    } ;
    
    /**
     * 加密
     * @param key 秘钥
     * @param src 数据
     * @return String
     */
    private static byte[] encrypt(byte[] src, byte[]key){
        try {
            //加密
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            SecretKeyFactory secretKeyFactory = SecretKeyFactory.getInstance(ALGORITHM);
            KeySpec keySpec = new DESKeySpec(key);
            SecretKey secretKey = secretKeyFactory.generateSecret(keySpec);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new SecureRandom());
            byte[] enMsgBytes = cipher.doFinal(src);    
            return enMsgBytes;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * 对数据分段加、解密
     * @param data
     * @param cipher
     * @return doneData  返回处理后的数据
     * @throws Exception
     */
    private static byte[] segment(byte[] data, Cipher cipher, int block) throws Exception {
        int inputLen = data.length;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int offSet = 0;
        byte[] cache;
        int i = 0;
        // 对数据分段解密
        while (inputLen - offSet > 0) {
            if (inputLen - offSet > block) {
                cache = cipher.doFinal(data, offSet, block);
            } else {
                cache = cipher.doFinal(data, offSet, inputLen - offSet);
            }
            out.write(cache, 0, cache.length);
            i++;
            offSet = i * block;
        }
        byte[] doneData = out.toByteArray();
        out.close();
        return doneData;
    } ;
    
    /** *//**
     * <p>
     * 用私钥对信息生成sign，并对sign进行base64编码
     * </p>
     *
     * @param data 已加密数据
     * @param privateKey 私钥(BASE64编码)
     *
     * @return
     * @throws Exception
     */
    public static String sign(byte[] data, String privateKey) throws Exception {
        byte[] keyBytes = org.apache.commons.codec.binary.Base64.decodeBase64(privateKey);
        PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
        PrivateKey privateK = keyFactory.generatePrivate(pkcs8KeySpec);
        Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
        signature.initSign(privateK);
        signature.update(data);
        return org.apache.commons.codec.binary.Base64.encodeBase64String(signature.sign());
    } ;
    
    public boolean checkSignPPd(String publicKey , JSONObject jsonObject) {
    	 String sign = (String) jsonObject.getString("sign");
         if(StringUtils.isEmpty(sign)) return false;
         try {
			boolean verifyResult = 
					verify(jsonObject.getString("biz_data").getBytes(DEFAULT_CHARSET), publicKey, sign) ;
			if (!verifyResult) log.warn("验签失败...");
			return verifyResult ;
		} catch (Exception e) {
			log.info("biz_data:{} , public:{} , sign:{}",jsonObject.getString("biz_data"),publicKey,sign);
			log.error("验签异常!",e);
			return false ;
		} 
    } ;

    /**
     * <p>
     * 校验数字签名
     * </p>
     * @param data 已加密数据
     * @param publicKey 公钥(BASE64编码)
     * @param sign 数字签名
     * @return
     * @throws Exception
     */
    public static boolean verify(byte[] data, String publicKey, String sign)
            throws Exception {
        byte[] keyBytes = org.apache.commons.codec.binary.Base64.decodeBase64(publicKey);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
        PublicKey publicK = keyFactory.generatePublic(keySpec);
        Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
        signature.initVerify(publicK);
        signature.update(data);
        return signature.verify(org.apache.commons.codec.binary.Base64.decodeBase64(sign));
    }

}
