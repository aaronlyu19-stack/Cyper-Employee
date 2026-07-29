package cn.caijiajia.channelcore.openapi.crypt.msxj;

import cn.caijiajia.channelcore.config.constants.EncryptTypeEnum;
import cn.caijiajia.channelcore.config.constants.SignTypeEnum;
import cn.caijiajia.channelcore.config.service.ServiceFetchCommon;
import cn.caijiajia.channelcore.config.service.encrypt.IEncryptService;
import cn.caijiajia.channelcore.config.service.sign.ISignService;
import cn.caijiajia.channelcore.dal.mybatis.model.EncryptDecryptConfigWithBLOBs;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.openapi.crypt.dxm.Json;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.jolokia.util.Base64Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.Charset;
import java.util.Objects;

/**
 * 马上消金 SM2+SM4 加解密
 *
 * @author wuxiaoxing
 * @date 2023/4/19 15:10
 */
@Slf4j
@Service
public class MsxjSm2Sm4EncryptServiceImpl implements IEncryptService {

    @Autowired
    private ServiceFetchCommon serviceFetchCommon;

    @Override
    public String getSignEncryptType() {
        return EncryptTypeEnum.MSXJ_SM2_SM4.name();
    }

    /**
     * 根据配置加密参数。
     * 如果配置中指示不加密，则直接返回参数的JSON字符串。
     * 如果需要加密，使用SM4算法对指定字段进行加密，并根据配置决定是否进行签名。
     *
     * @param param 待加密的参数，作为JSON字符串输入。
     * @param encryptDecryptConfig 加密/解密配置，包含加密/解密的相关信息和设置。
     * @return 加密后的参数JSON字符串。
     * @throws ServiceException 如果加密或签名过程中发生错误。
     */
    @Override
    public String encrypt(String param, EncryptDecryptConfigWithBLOBs encryptDecryptConfig) {
        // 检查是否需要加密，如果不需要，则直接返回参数的JSON字符串
        if (BooleanUtils.isNotTrue(encryptDecryptConfig.getEncrypt())) {
            return JSONUtil.toJsonStr(param);
        }

        // 从加密/解密配置中提取加密所需的IV和密钥
        String iv = (String) JSONPath.read(encryptDecryptConfig.getExtInfo(), "$.iv");
        String sm4key = (String) JSONPath.read(encryptDecryptConfig.getExtInfo(), "$.secretKey");

        // 将参数解析为JSONObject，以便操作其中的字段
        JSONObject request = JSON.parseObject(param);
        try {
            // 提取需要加密的数据字段
            Object encryptData = JSONPath.read(param, encryptDecryptConfig.getEncryptFieldPath());
            if(Objects.isNull(encryptData)){
                encryptData = new JSONObject();
            }
            // 使用SM4算法对数据进行加密
            byte[] result = cryptSM4WithCBC(sm4key.getBytes(), iv.getBytes(), Json.format(encryptData).getBytes(Charset.forName(encryptDecryptConfig.getEncoding())), Cipher.ENCRYPT_MODE, encryptDecryptConfig.getEncryptAlgorithm(), "BC");
            // 将加密后的数据替换原字段，并清空加密关键字字段
            JSONPath.set(request, encryptDecryptConfig.getEncryptFieldPath(), Base64Util.encode(result));
            JSONPath.set(request,encryptDecryptConfig.getEncryptKeyFieldPath(),"");

            // 如果配置中指示需要签名，进行签名操作
            if (BooleanUtils.isTrue(encryptDecryptConfig.getSign())) {
                ISignService signService = serviceFetchCommon.fetchSignService(SignTypeEnum.MSXJ_SM2.name());
                // 生成签名并设置到请求中
                String sign = signService.sign(request.toJSONString(), encryptDecryptConfig);
                JSONPath.set(request, encryptDecryptConfig.getSignFieldPath(), sign);
            }
            // 返回加密并可能已签名的请求JSON字符串
            return request.toJSONString();
        } catch (Exception e) {
            // 记录加密失败的日志，并抛出服务异常
            log.error("加密失败: ", e);
            throw new ServiceException(ChannelBusinessErrorEnum.ENCRYPT_ERROR);
        }

    }


    /**
     * 解密传入的参数字符串。
     *
     * @param param 待解密的参数字符串。
     * @param encryptDecryptConfig 加解密配置，包含加密字段路径、签名验证信息、加密算法等。
     * @return 解密后的参数字符串。
     * @throws ServiceException 如果解密过程中发生错误。
     */
    @Override
    public String decrypt(String param, EncryptDecryptConfigWithBLOBs encryptDecryptConfig) {
        // 根据配置获取待解密的参数值
        String encryptParam = (String) JSONPath.read(param, encryptDecryptConfig.getEncryptFieldPath());
        // 如果待解密参数为空，则直接返回原始参数
        if (StringUtils.isBlank(encryptParam)) {
            return param;
        }

        // 如果配置了签名验证，则进行签名验证
        if (BooleanUtils.isTrue(encryptDecryptConfig.getSign())) {
            ISignService signService = serviceFetchCommon.fetchSignService(SignTypeEnum.MSXJ_SM2.name());
            signService.verifySign(param, encryptDecryptConfig);
        }

        // 如果未配置加密，则直接返回原始参数
        if (BooleanUtils.isNotTrue(encryptDecryptConfig.getEncrypt())) {
            return param;
        }

        // 从加密配置中获取解密所需的IV和密钥
        String iv = (String) JSONPath.read(encryptDecryptConfig.getExtInfo(), "$.iv");
        String sm4key = (String) JSONPath.read(encryptDecryptConfig.getExtInfo(), "$.secretKey");

        // 解析传入的参数字符串为JSONObject
        JSONObject request = JSON.parseObject(param);
        try {
            // 使用SM4算法和CBC模式解密加密参数，并设置解密后的值回原参数中
            byte[] result = cryptSM4WithCBC(sm4key.getBytes(), iv.getBytes(), Base64Util.decode(encryptParam), Cipher.DECRYPT_MODE, encryptDecryptConfig.getEncryptAlgorithm(), "BC");
            String decryptedContent =  new String(result,encryptDecryptConfig.getEncoding());
            JSONPath.set(request, encryptDecryptConfig.getEncryptFieldPath(), JSON.parseObject(decryptedContent));
            // 返回解密后的参数字符串
            return request.toJSONString();
        } catch (Exception e) {
            // 记录解密失败的日志，并抛出服务异常
            log.error("解密失败: ", e);
            throw new ServiceException(ChannelBusinessErrorEnum.DECRYPT_ERROR);
        }
    }



    private static byte[] cryptSM4WithCBC(byte[] key, byte[] iv, byte[] input, int mode, String algorithm, String provider) throws Exception {
        SecretKeySpec spec = new SecretKeySpec(key, "SM4");
        Cipher cipher;
        if (StringUtils.isBlank(provider)) {
            cipher = Cipher.getInstance(algorithm);
        } else {
            cipher = Cipher.getInstance(algorithm, provider);
        }
        if (iv == null || iv.length == 0) {
            cipher.init(mode, spec);
        } else {
            IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);
            cipher.init(mode, spec, ivParameterSpec);
        }
        return cipher.doFinal(input);
    }



}
