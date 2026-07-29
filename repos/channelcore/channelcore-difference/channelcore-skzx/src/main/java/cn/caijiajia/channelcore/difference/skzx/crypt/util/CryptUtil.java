package cn.caijiajia.channelcore.difference.skzx.crypt.util;

import cn.caijiajia.channelcore.difference.skzx.crypt.config.RsaEncryptConfig;
import cn.caijiajia.channelcore.difference.skzx.crypt.config.SymmetricEncryptConfig;
import cn.caijiajia.channelcore.difference.skzx.crypt.enums.EncryptEnum;
import cn.caijiajia.channelcore.difference.skzx.crypt.exception.SkzxBizException;
import cn.caijiajia.channelcore.difference.skzx.crypt.vo.SignAndData;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxBizRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxBizResponse;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxRequestWrapper;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxResponseWrapper;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/16.
 */
public class CryptUtil {

    /**
     * @param encryptConfig rsa配置
     * @param req           业务请求
     * @param encFlag       是否加密
     * @param encType       加密方式
     * @param cmp           是否压缩
     */
    public static SignAndData signAndEncryptRequest(RsaEncryptConfig encryptConfig, SkzxBizRequest req, Boolean encFlag, String encType, Boolean cmp) {
        try {
            ValidateUtil.validate(req);
        } catch (Exception e) {
            throw new SkzxBizException(e.getMessage(), e);
        }
        String bizReqStr = JSON.toJSONString(req, SerializerFeature.SortField);
        return signAndEncrypt(encryptConfig, bizReqStr, encFlag, encType, cmp);
    }

    /**
     * @param encryptConfig rsa配置
     * @param response      业务响应
     * @param encFlag       是否加密
     * @param encType       加密方式
     * @param cmp           是否压缩
     */
    public static SignAndData signAndEncryptResponse(RsaEncryptConfig encryptConfig, SkzxBizResponse response, Boolean encFlag, String encType, Boolean cmp) {
        try {
            ValidateUtil.validate(response);
        } catch (Exception e) {
            throw new SkzxBizException(e.getMessage(), e);
        }
        String bizReqStr = JSON.toJSONString(response, SerializerFeature.SortField);
        return signAndEncrypt(encryptConfig, bizReqStr, encFlag, encType, cmp);
    }

    /**
     * @param encryptConfig rsa配置
     * @param bizReqStr     业务请求
     * @param encFlag       是否加密
     * @param encType       加密方式
     * @param cmp           是否压缩
     */
    private static SignAndData signAndEncrypt(RsaEncryptConfig encryptConfig, String bizReqStr, Boolean encFlag, String encType, Boolean cmp) {
        byte[] dataBytes;
        // 是否压缩
        if (Boolean.TRUE.equals(cmp)) {
            try {
                dataBytes = GzipUtil.zip(bizReqStr);
            } catch (Exception e) {
                throw new SkzxBizException("业务报文数据压缩异常, data: " + bizReqStr, e);
            }
        } else {
            dataBytes = bizReqStr.getBytes(StandardCharsets.UTF_8);
        }
        SignAndData.SignAndDataBuilder builder = SignAndData.builder();
        String dataBase64Str;
        // 是否加密
        if (Boolean.TRUE.equals(encFlag)) {
            // 构建对称加密密钥配置
            try {
                encType = StringUtils.defaultIfBlank(encType, EncryptEnum.DES.getCode());
                SymmetricEncryptConfig symmetricEncryptConfig = new SymmetricEncryptConfig.Builder()
                        .identifier(encryptConfig.getIdentifier())
                        .algorithm(encType)
                        .key(KeyBuilderUtils.initKey(encType))
                        .build();
                dataBase64Str = CipherUtil.encryptToBase64Str(symmetricEncryptConfig, dataBytes);
                String encKey = CipherUtil.encryptToBase64Str(encryptConfig, symmetricEncryptConfig.getKey());
                builder.encKey(encKey);
            } catch (Exception e) {
                throw new SkzxBizException("构建对称加密密钥key异常!", e);
            }
        } else {
            dataBase64Str = Base64.encodeBase64String(dataBytes);
        }
        builder.data(dataBase64Str);
        builder.sign(SignUtil.signToBase64Str(encryptConfig, dataBase64Str));
        return builder.build();
    }

    public static String checkSignAndDecrypt(SkzxRequestWrapper requestWrapper, RsaEncryptConfig encryptConfig) throws SkzxBizException {
        return checkSignAndDecrypt(encryptConfig, requestWrapper.getData(), requestWrapper.getSign(), requestWrapper.getEncFlag(), requestWrapper.getEncKey(),
                StringUtils.isEmpty(requestWrapper.getEncType()) ? EncryptEnum.DES.getCode() : requestWrapper.getEncType(),
                requestWrapper.getCmp()
        );
    }

    public static String checkSignAndDecrypt(SkzxResponseWrapper responseWrapper, RsaEncryptConfig encryptConfig) throws SkzxBizException {
        return checkSignAndDecrypt(encryptConfig, responseWrapper.getData(), responseWrapper.getSign(), responseWrapper.getEncFlag(), responseWrapper.getEncKey(),
                StringUtils.isEmpty(responseWrapper.getEncType()) ? EncryptEnum.DES.getCode() : responseWrapper.getEncType(),
                responseWrapper.getCmp()
        );
    }

    private static String checkSignAndDecrypt(RsaEncryptConfig encryptConfig, String dataBase64Str, String signBase64Str, String encFlag, String encKey, String encType, String cmp) {
        if (StringUtils.isEmpty(dataBase64Str)) {
            throw new SkzxBizException("data不能为空");
        }
        if (StringUtils.isEmpty(signBase64Str)) {
            throw new SkzxBizException("sign不能为空");
        }
        if (!"DES".equals(encType) && !"AES".equals(encType)) {
            throw new SkzxBizException("encType不能为空且只能为AES或DES");
        }
        if (!SignUtil.checkSignFromBase64Str(encryptConfig,
                dataBase64Str, signBase64Str)) {
            throw new SkzxBizException("验签失败, 请检查密钥对配置, 配置标识: " + encryptConfig.getIdentifier() +
                    ", sign: " + signBase64Str + ", data: " + dataBase64Str);
        }

        // 解出业务报文
        byte[] reqDataBytes;
        if (Indicator.Y.name().equals(encFlag)) {
            if (encKey == null || encKey.length() == 0) {
                throw new SkzxBizException("业务报文启用了加密但是解密key为空, 请检查!");
            }
            String realEncKey = CipherUtil.decryptFromBase64StrToStr(encryptConfig, encKey);
            // 构建对称加密密钥配置
            SymmetricEncryptConfig symmetricEncryptConfig = new SymmetricEncryptConfig.Builder()
                    .identifier(encryptConfig.getIdentifier())
                    .algorithm(encType)
                    .key(realEncKey).build();
            reqDataBytes = CipherUtil.decryptFromBase64Str(symmetricEncryptConfig, dataBase64Str);
        } else {
            reqDataBytes = Base64.decodeBase64(dataBase64Str);
        }

        // 解压缩
        String reqDataStr;
        if (Indicator.Y.name().equals(cmp)) {
            try {
                reqDataStr = GzipUtil.unzipToStr(reqDataBytes);
            } catch (IOException e) {
                throw new SkzxBizException("解压缩业务报文失败!", e);
            }
        } else {
            reqDataStr = new String(reqDataBytes, StandardCharsets.UTF_8);
        }
        return reqDataStr;
    }
}
