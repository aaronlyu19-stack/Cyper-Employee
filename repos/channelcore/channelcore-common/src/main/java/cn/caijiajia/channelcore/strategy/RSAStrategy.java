package cn.caijiajia.channelcore.strategy;

import cn.caijiajia.channelcore.constants.EncryptConstant;
import cn.caijiajia.channelcore.entity.config.KeyConfig;
import cn.caijiajia.channelcore.entity.webvo.RequestWrapper;
import cn.caijiajia.channelcore.entity.webvo.ResponseWrapper;
import cn.caijiajia.channelcore.exception.EncryptException;
import cn.caijiajia.channelcore.exception.SignVerifyException;
import cn.caijiajia.channelcore.utils.AESUtil;
import cn.caijiajia.channelcore.utils.RSAUtil;
import cn.caijiajia.channelcore.utils.SignContentUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;

/**
 * RSA加解密策略
 *
 * @author toyz
 */
public class RSAStrategy implements HttpEncryptStrategy {
    private volatile static RSAStrategy instance = null;

    private RSAStrategy() {

    }

    public static RSAStrategy getInstance() {
        if (instance == null) {
            synchronized (RSAStrategy.class) {
                if (instance == null) {
                    instance = new RSAStrategy();
                }
            }
        }
        return instance;
    }

    @Override
    public JSONObject encAndSignRequest(RequestWrapper wrapper, KeyConfig keyConfig) {
        //1.生成AES key
        String aesKey = AESUtil.generateAesKey(EncryptConstant.DEFAULT_AES_KEY_LENGTH);
        //2.使用对方公钥对AES key进行加密
        String key = RSAUtil.encryptByPublicKey(aesKey, keyConfig.getPublicKey());
        wrapper.setKey(key);
        //3.使用AES key对业务参数进行加密
        String encryptedBiZParams = null;
        try {
            encryptedBiZParams = AESUtil.encrypt(wrapper.getBizContent(), aesKey);
        } catch (Exception e) {
            throw new EncryptException(e);
        }
        wrapper.setBizContent(encryptedBiZParams);
        //4.对请求参数进行排序
        String content = SignContentUtil.getSignContent(wrapper);
        //5.使用SHA256WithRSA生成签名
        String signature = RSAUtil.signByPrivateKey(content, keyConfig.getPrivateKey());
        wrapper.setSign(signature);
        return wrapper.toRSAStrategyJSONObject();
    }

    @Override
    public RequestWrapper verifyAndDecRequest(RequestWrapper wrapper, KeyConfig keyConfig) {
        // 验签：取出签名字段sign的值
        String signOrigin = wrapper.getSign();
        //参数判空
        if (StringUtils.isNotBlank(signOrigin)) {
            String signContent = SignContentUtil.getSignContent(wrapper);
            boolean verifyResult = RSAUtil.verifySignByPublicKey(signContent, signOrigin, keyConfig.getPublicKey());
            if (!verifyResult) {
                throw new SignVerifyException();
            }
        }
        //解密
        String encryptKey = wrapper.getKey();
        //encryptKey 为空说明业务参数没有加密直接返回
        if (StringUtils.isBlank(encryptKey)) {
            return wrapper;
        }
        //使⽤被调用方的RSA私钥进⾏解密得到原始AES KEY
        String key = RSAUtil.decryptByPrivateKey(encryptKey, keyConfig.getPrivateKey());
        String encryptData = wrapper.getBizContent();
        if (StringUtils.isBlank(encryptData)) {
            return wrapper;
        }
        //使⽤AES KEY进⾏解密，得到业务数据的原始json字符串
        String decodeData = null;
        try {
            decodeData = AESUtil.decrypt(encryptData, key);
            wrapper.setBizContent(decodeData);
            return wrapper;
        } catch (Exception e) {
            throw new EncryptException(e);
        }
    }

    @Override
    public ResponseWrapper encAndSignResponse(ResponseWrapper wrapper, KeyConfig keyConfig) {
        String originalData = wrapper.getBizContent();
        //如果响应不为空，加密业务参数
        if (StringUtils.isNotBlank(originalData)) {
            //1.生成AES key
            String aesKey = AESUtil.generateAesKey(EncryptConstant.DEFAULT_AES_KEY_LENGTH);
            //2.使用对方公钥对AES key进行加密
            String key = RSAUtil.encryptByPublicKey(aesKey, keyConfig.getPublicKey());
            wrapper.setKey(key);
            //3.使用AES key对业务参数进行加密
            String encryptedBiZParams = null;
            try {
                encryptedBiZParams = AESUtil.encrypt(wrapper.getBizContent(), aesKey);
            } catch (Exception e) {
                throw new EncryptException(e);
            }
            wrapper.setBizContent(encryptedBiZParams);
        }

        //4.对请求参数进行排序
        String content = SignContentUtil.getSignContent(wrapper);
        //5.使用SHA256WithRSA生成签名
        String signature = RSAUtil.signByPrivateKey(content, keyConfig.getPrivateKey());
        wrapper.setSign(signature);
        return wrapper;
    }

    @Override
    public ResponseWrapper verifyAndDecResponse(ResponseWrapper wrapper, KeyConfig keyConfig) {
        //取出签名字段sign的值
        String signOrigin = wrapper.getSign();
        //参数判空
        if (StringUtils.isNotBlank(signOrigin)) {
            String signContent = SignContentUtil.getSignContent(wrapper);
            boolean verifyResult = RSAUtil.verifySignByPublicKey(signContent, signOrigin, keyConfig.getPublicKey());
            if (!verifyResult) {
                throw new SignVerifyException();
            }
        }
        //解密
        String encryptKey = wrapper.getKey();
        //encryptKey 为空说明业务参数没有加密直接返回
        if (StringUtils.isBlank(encryptKey)) {
            return wrapper;
        }
        //使⽤被调用方的RSA私钥进⾏解密得到原始AES KEY
        String key = RSAUtil.decryptByPrivateKey(encryptKey, keyConfig.getPrivateKey());

        String encryptData = wrapper.getBizContent();
        if (StringUtils.isBlank(encryptData)) {
            return wrapper;
        }
        //使⽤AES KEY进⾏解密，得到业务数据的原始json字符串
        String decodeData = null;
        try {
            decodeData = AESUtil.decrypt(encryptData, key);
            wrapper.setBizContent(decodeData);
            return wrapper;
        } catch (Exception e) {
            throw new EncryptException(e);
        }
    }
}
