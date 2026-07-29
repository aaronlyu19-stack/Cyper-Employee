package cn.caijiajia.payment.service.paychannel.baofoo.client.delegator;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import cn.caijiajia.payment.domain.bo.manage.BaoFooPayProperty;
import cn.caijiajia.payment.service.paychannel.baofoo.client.actualclient.IBaoFooPayHttpClient;
import cn.caijiajia.payment.service.paychannel.baofoo.client.actualclient.impl.BaoFooPayGwClientImpl;
import cn.caijiajia.payment.service.paychannel.baofoo.client.delegator.constants.TxnSubTypeEnum;
import cn.caijiajia.payment.service.paychannel.baofoo.client.util.encrypt.SecurityUtils;
import cn.caijiajia.payment.service.paychannel.baofoo.client.util.encrypt.rsa.RsaCodingUtil;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/10/14
 */
@Slf4j
@Service
public class BaoFooUserPayInnerDelegator {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Resource(type = BaoFooPayGwClientImpl.class)
    private IBaoFooPayHttpClient baoFooPayHttpClient;

    /**
     * 统一调用宝付接口
     *
     * @param innerReq 请求参数
     * @param property 渠道配置信息
     * @param txnSubTypeEnum 请求子类型
     * @return 响应结果
     */
    public String callBaoFoo(Object innerReq, BaoFooPayProperty property, TxnSubTypeEnum txnSubTypeEnum) {
        Map<String, String> headPostParam = Maps.newHashMap();
        headPostParam.put("txn_sub_type", txnSubTypeEnum.getValue());
        headPostParam.put("version", "4.0.0.0");
        headPostParam.put("member_id", property.getMerchantId());
        headPostParam.put("terminal_id", property.getTerminalId());
        headPostParam.put("txn_type", "0431");
        headPostParam.put("data_type", "json");
        String jsonStr = JSON.toJSONString(innerReq);
        PAY_LOG.info(LogPayLoad.of("宝付解密原始请求 " + jsonStr, JSON.toJSONString(headPostParam)));
        String base64str = SecurityUtils.base64Encode(jsonStr);
        String dataContent = RsaCodingUtil.encryptByPriPfxFile(base64str, property.getPriKeyStorePath(), property.getKeyStorePassWord());
        if (StringUtils.isBlank(dataContent)) {
            PAY_LOG.error(null, LogPayLoad.of("宝付请求参数私钥加密失败", jsonStr + ", property: " + JSON.toJSONString(property)));
            throw PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.BAOFOOPAY_PRIVATE_KEY_ENCRYPTION_ERROR,
                jsonStr + ", property: " + JSON.toJSONString(property));
        }
        headPostParam.put("data_content", dataContent);

        // 构建结果
        String resultRawStr = baoFooPayHttpClient.doPostFormUserPay(headPostParam);
        String resultStr = RsaCodingUtil.decryptByPubCerFile(resultRawStr, property.getPubKeyStorePath());

        if (StringUtils.isBlank(resultStr)) {
            throw failExceptionForResp(null, property, resultRawStr);
        }
        try {
            String respStr = SecurityUtils.base64Decode(resultStr);
            PAY_LOG.info(LogPayLoad.of("宝付解密原始响应", respStr));
            return respStr;
        } catch (Exception e) {
            throw failExceptionForResp(e, property, resultRawStr);
        }
    }

    /**
     * 响应失败处理
     *
     * @param e e
     * @param property  property
     * @param resultRawStr resultRawStr
     * @return CjjException
     */
    private CjjException failExceptionForResp(Exception e, BaoFooPayProperty property, String resultRawStr) {
        PAY_LOG.error(e, "宝付响应解密失败: " + resultRawStr + ", property: " + JSON.toJSONString(property));
        return PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.BAOFOOPAY_PUBLIC_KEY_ENCRYPTION_ERROR_MGS,
            resultRawStr + ", property: " + JSON.toJSONString(property), e);
    }
}
