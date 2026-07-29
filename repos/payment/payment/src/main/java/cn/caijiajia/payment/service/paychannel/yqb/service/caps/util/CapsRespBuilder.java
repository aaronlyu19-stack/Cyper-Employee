package cn.caijiajia.payment.service.paychannel.yqb.service.caps.util;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.service.paychannel.yqb.bo.YqbBaseConfig;
import cn.caijiajia.payment.service.paychannel.yqb.constant.YqbConstant;
import cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.resp.CapsResp;
import cn.caijiajia.payment.service.paychannel.yqb.service.caps.util.encrypt.AESDecoder;
import cn.caijiajia.payment.service.paychannel.yqb.service.caps.util.encrypt.StringEncrypt;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;

/**
 * @author liMingLiang
 * @date 2019-01-21
 */
@Slf4j
public class CapsRespBuilder {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private CapsRespBuilder() {
    }

    public static String parseResponse(CapsResp capsResp, YqbBaseConfig yqbConfig) {
        PAY_LOG.info("平安壹钱包CAPS响应密文：" + JSON.toJSONString(capsResp));
        String respStr = new AESDecoder().decrypt4Aes2Str(capsResp.getContent(), yqbConfig.getAesKey());
        PAY_LOG.info("平安壹钱包CAPS响应明文：" + respStr);
        try {
            checkResponse(respStr, capsResp.getHashFunc(), capsResp.getToken(), yqbConfig.getHashKey());
        } catch (UnsupportedEncodingException e) {
            PAY_LOG.error(e, "平安壹钱包签名创建出错");
            throw new CjjServerException(e);
        }
        return respStr;
    }

    private static void checkResponse(String respStr, String hashFunc, String signatureRemote, String hashKey) throws UnsupportedEncodingException {
        if (!YqbConstant.CAPS_HASH_FUNC.equals(hashFunc)) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.YQB_CAPS_HASH_FUNC, "CAPS_HASH_FUNC：" + YqbConstant.CAPS_HASH_FUNC + " ,hashFunc: " + hashFunc);
        }
        String signatureLocal = StringEncrypt.encryptPwd(respStr, YqbConstant.CAPS_HASH_FUNC, "UTF-8", hashKey);
        if (!StringUtils.equals(signatureLocal, signatureRemote)) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.YQB_CAPS_SHA_SIGNITURE_VERIFY_ERROR, "signatureLocal: " + signatureLocal + " ,signatureRemote: " + signatureRemote + " ,info: " + respStr);
        }
    }
}
