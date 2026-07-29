package cn.caijiajia.channelcore.openapi.sign.dxm;

import cn.caijiajia.channelcore.config.constants.SignTypeEnum;
import cn.caijiajia.channelcore.config.service.sign.ISignService;
import cn.caijiajia.channelcore.dal.mybatis.model.EncryptDecryptConfigWithBLOBs;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.openapi.util.dxm.DxmKeyUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONPath;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringSubstitutor;
import org.jolokia.util.Base64Util;
import org.springframework.stereotype.Service;

import java.nio.charset.Charset;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/4/18 15:56
 */
@Slf4j
@Service
public class DxmRsaSignServiceImpl implements ISignService {

    @Override
    public String getSignType() {
        return SignTypeEnum.DXM_RSA.name();
    }

    @Override
    public String sign(String param, EncryptDecryptConfigWithBLOBs encryptDecryptConfig) {
        try {
            Map<String, String> paramsMap = JSON.parseObject(param, new TypeReference<Map<String, String>>() {});
            StringSubstitutor stringSubstitutor = new StringSubstitutor(paramsMap);
            String content = stringSubstitutor.replace(encryptDecryptConfig.getSignFields());

            PrivateKey privateKey = DxmKeyUtil.toPrivateKey(encryptDecryptConfig.getSignType(), Base64Util.decode(encryptDecryptConfig.getInnerPrk()));
            Signature signature = Signature.getInstance(encryptDecryptConfig.getSignAlgorithm());
            signature.initSign(privateKey);
            signature.update(content.getBytes(Charset.forName(encryptDecryptConfig.getSignEncoding())));
            return Base64Util.encode(signature.sign());
        } catch (Exception e) {
            log.info("加签失败:", e);
            throw new ServiceException(ChannelBusinessErrorEnum.SIGN_ERROR);
        }

    }

    @Override
    public void verifySign(String param, EncryptDecryptConfigWithBLOBs encryptDecryptConfig) {
        try {
            Map<String, String> paramsMap = JSON.parseObject(param, new TypeReference<Map<String, String>>() {});
            StringSubstitutor stringSubstitutor = new StringSubstitutor(paramsMap);
            String content = stringSubstitutor.replace(encryptDecryptConfig.getSignFields());
            String sign = (String) JSONPath.read(param, encryptDecryptConfig.getSignFieldPath());

            PublicKey publicKey = DxmKeyUtil.toPublicKey(encryptDecryptConfig.getSignType(),Base64Util.decode(encryptDecryptConfig.getOuterPuk()));
            Signature signature = Signature.getInstance(encryptDecryptConfig.getSignAlgorithm());
            signature.initVerify(publicKey);
            signature.update(content.getBytes(Charset.forName(encryptDecryptConfig.getSignEncoding())));

            if (!signature.verify(Base64Util.decode(sign))) {
                log.info("验签失败:" + param);
                throw new ServiceException(ChannelBusinessErrorEnum.SIGN_CHECK_ERROR.getCode(), "验签失败, sign: " + JSONPath.read(param, encryptDecryptConfig.getSignFieldPath()));
            }
        } catch (Exception e) {
            log.info("验签失败:", e);
            throw new ServiceException(ChannelBusinessErrorEnum.SIGN_CHECK_ERROR);
        }
    }


}
