package cn.caijiajia.payment.service.paychannel.baofoo.client.delegator;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.bo.baofoo.InvokeInfoBo;
import cn.caijiajia.payment.bo.baofoo.ResponseInfoBo;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.bo.manage.BaoFooPayProperty;
import cn.caijiajia.payment.service.paychannel.baofoo.client.actualclient.IBaoFooPayHttpClient;
import cn.caijiajia.payment.service.paychannel.baofoo.client.actualclient.impl.BaoFooPayGwClientImpl;
import cn.caijiajia.payment.service.paychannel.baofoo.client.delegator.constants.BaoFooConstants;
import cn.caijiajia.payment.service.paychannel.baofoo.client.util.encrypt.FormatUtil;
import cn.caijiajia.payment.service.paychannel.baofoo.client.util.encrypt.SecurityUtils;
import cn.caijiajia.payment.service.paychannel.baofoo.client.util.encrypt.rsa.RsaCodingUtil;
import cn.caijiajia.payment.service.paychannel.baofoo.client.util.encrypt.rsa.SignatureUtils;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.nio.file.Path;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * @author qmac
 * @date 18/4/10
 */
@Service
@Slf4j
public class BaofooContractInnerDelegator {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private static final String SUCCESS_RESP_CODE = "S";

    @Value("${bf.contract.selfAesKey}")
    private String bfContractSelfAesKey;

    @Resource(type = BaoFooPayGwClientImpl.class)
    private IBaoFooPayHttpClient baoFooPayHttpClient;

    /**
     * 调用宝付协议支付
     *
     * @param invokeInfoBo invokeInfoBo
     * @return  ResponseInfoBo
     */
    public ResponseInfoBo invokeRemote(InvokeInfoBo invokeInfoBo) {
        PAY_LOG.info("宝付协议支付请求解密数据 " + JSON.toJSONString(invokeInfoBo));
        BaoFooPayProperty channelInfoMap = invokeInfoBo.getProperty();

        // 商户自定义（可随机生成  商户自定义(AES key长度为=16位)）
        String selfAesKey = bfContractSelfAesKey;
        Path bfCerPath = channelInfoMap.getPubKeyStorePath();
        Path selfPfxPath = channelInfoMap.getPriKeyStorePath();
        String selfPfxPwd = channelInfoMap.getKeyStorePassWord();

        Map<String, String> params = new TreeMap<>(invokeInfoBo.getBizInfoMap());
        params.put("txn_type", invokeInfoBo.getBaofooContractPayEnum().getCode());

        // true才生成数字信封,对敏感字段进行加密
        if (invokeInfoBo.getBaofooContractPayEnum().isNeedDigitalEnvelop()) {
            // 数字信封
            String digitalEnvelop = getDigitalEnvelop(invokeInfoBo, bfCerPath, selfAesKey);
            params.put("dgtl_envlp", digitalEnvelop);

            // 敏感信息加密
            Map<String, String> sensitiveInfoMap = invokeInfoBo.getSensitiveInfoMap();
            if (MapUtils.isNotEmpty(sensitiveInfoMap)) {
                encryptSensitiveInfo(sensitiveInfoMap, selfAesKey);
                params.putAll(sensitiveInfoMap);
            }
        }
        params.put("signature", getSign(selfPfxPath, selfPfxPwd, params));
        String postString = baoFooPayHttpClient.doPostFormContractPay(params);

        ResponseInfoBo result = convertResult(invokeInfoBo, postString, selfPfxPath, bfCerPath, selfPfxPwd);
        PAY_LOG.info("宝付协议支付响应解密数据 " + JSON.toJSONString(result));
        return result;
    }

    /**
     * 获取数字信封
     *
     * @param invokeInfoBo invokeInfoBo
     * @param postString    postString
     * @param pfxPath       pfxPath
     * @param cerPath       cerPath
     * @param pfxPwd       pfxPwd
     * @return ResponseInfoBo ResponseInfoBo
     */
    private ResponseInfoBo convertResult(InvokeInfoBo invokeInfoBo, String postString, Path pfxPath, Path cerPath, String pfxPwd) {
        Map<String, String> returnData;

        try {
            returnData = FormatUtil.getParam(postString);
            if (!returnData.containsKey("signature")) {
                throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BAOFOOPAY_VERIFY_RESPONSE_SIGN_ERROR, "缺少验签参数：" + postString);
            }

            String rSign = returnData.get("signature");
            // 需要删除签名字段
            returnData.remove("signature");
            String rSignStr = FormatUtil.coverMap2String(returnData);
            // 签名
            String rSignature = SecurityUtils.sha1X16(rSignStr);
            log.info("宝付协议支付返回SHA-1摘要结果：" + rSignature);

            if (!SignatureUtils.verifySignature(cerPath, rSignature, rSign)) {
                throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BAOFOOPAY_VERIFY_RESPONSE_SIGN_ERROR,
                    "验签失败，rSignature: " + rSignature + ", rSign: " + rSign);
            }

            if (!returnData.containsKey("resp_code")) {
                throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BAOFOOPAY_VERIFY_RESPONSE_SIGN_ERROR, "缺少resp_code参数: " + postString);
            }

            if (SUCCESS_RESP_CODE.equals(returnData.get("resp_code"))) {
                if (CollectionUtils.isNotEmpty(invokeInfoBo.getReturnSensitiveInfoList())) {
                    if (!returnData.containsKey("dgtl_envlp")) {
                        throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BAOFOOPAY_VERIFY_RESPONSE_SIGN_ERROR, "缺少dgtl_envlp参数：" + postString);
                    }

                    String rDgtlEnvlp = SecurityUtils.base64Decode(RsaCodingUtil.decryptByPriPfxFile(returnData.get("dgtl_envlp"), pfxPath, pfxPwd));
                    // 获取返回的 AES key
                    String rAesKey = FormatUtil.getAesKey(rDgtlEnvlp);
                    List<String> sensitiveInfos = invokeInfoBo.getReturnSensitiveInfoList();
                    for (String sentiKey : sensitiveInfos) {
                        if (returnData.containsKey(sentiKey)) {
                            returnData.put(sentiKey, SecurityUtils.base64Decode(SecurityUtils.aesDecrypt(returnData.get(sentiKey), rAesKey)));
                        }
                    }
                }
            }
        } catch (NoSuchAlgorithmException | InvalidKeySpecException | InvalidKeyException | SignatureException e) {
            PAY_LOG.warn(e, ErrorRspCodeEnum.BAOFOOPAY_VERIFY_RESPONSE_SIGN_ERROR.getMsg());
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BAOFOOPAY_VERIFY_RESPONSE_SIGN_ERROR, postString, e);
        }

        String respCode = returnData.get("resp_code");
        String bizRespCode = returnData.get("biz_resp_code");
        String bizRespMsg = returnData.get("biz_resp_msg");
        boolean isSuccess = false;
        if (SUCCESS_RESP_CODE.equals(respCode)) {
            isSuccess = true;
        }

        return ResponseInfoBo.builder()
                .respParams(returnData)
                .success(isSuccess)
                .respCode(respCode)
                .bizRespCode(bizRespCode)
                .errorMsg(bizRespMsg)
                .build();
    }

    /**
     * 使用接收方的公钥加密后的对称密钥，并做Base64转码，明文01|对称密钥，01代表AES[密码商户自定义]
     */
    private String getDigitalEnvelop(InvokeInfoBo invokeInfoBo, Path bfCerPath, String aesKey) {
        String digitalEnvelop = "01|" + aesKey;
        //公钥加密
        try {
            digitalEnvelop = RsaCodingUtil.encryptByPubCerFile(SecurityUtils.base64Encode(digitalEnvelop), bfCerPath);
        } catch (Exception e) {
            log.error("宝付协议支付请求参数base64加密失败. info:{}, requestId:{}",
                    JSON.toJSONString(invokeInfoBo.getBizInfoMap()), ParameterThreadLocal.getRequestId(), e);
            throw new CjjClientException(BaoFooConstants.ABOFOO_BASE64ENCODE_ENCRYPTION_ERROR,
                    BaoFooConstants.ABOFOO_BASE64ENCODE_ENCRYPTION_ERROR_MGS);
        }
        return digitalEnvelop;
    }

    /**
     * 先BASE64后进行AES加密
     */
    private void encryptSensitiveInfo(Map<String, String> sensitiveInfoMap, String aesKey) {
        sensitiveInfoMap.replaceAll((key, value) -> SecurityUtils.aesEncrypt(SecurityUtils.base64Encode(value), aesKey));
    }

    private String getSign(Path selfPfxPath, String selfPfxPwd, Map<String, String> params) {
        String sign;
        try {
            String signStr = FormatUtil.coverMap2String(params);
            //签名
            String signature = SecurityUtils.sha1X16(signStr);
            sign = SignatureUtils.encryptByRsa(signature, selfPfxPath, selfPfxPwd);
            log.info("RSA签名结果：" + sign);
        } catch (Exception e) {
            log.error("宝付协议支付请求参数sha1X16加密失败. requestId:{}", ParameterThreadLocal.getRequestId(), e);
            throw new CjjClientException(BaoFooConstants.ABOFOO_BASE64ENCODE_ENCRYPTION_ERROR,
                    BaoFooConstants.ABOFOO_BASE64ENCODE_ENCRYPTION_ERROR_MGS);
        }
        return sign;
    }

}
