package cn.caijiajia.payment.service.paychannel.allinpay.delegator.service;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.service.creditcardrepay.service.CreditRepaySelector;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.AllInChinaPayPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.IPayChannelGwApi;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.actualclient.IAllInChinaPayActualClient;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.actualclient.impl.AllInChinaPayPayGwClientImpl;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.biz.allinchinapay.creditrepay.bo.AllInChinaPayBaseConfig;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.biz.allinchinapay.creditrepay.encrypt.AllInChinaPayUtils;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.innerreq.allinchinapay.creditrepay.AllInChinaPayCreditCardRepayBaseInnerReq;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.LinkedHashMap;

/**
 * @author liMingLiang
 * @date 2019/11/22
 */
@Slf4j
@Service
public class AllinChinaPayClientBaseService {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Resource(type = AllInChinaPayPayGwClientImpl.class)
    private IAllInChinaPayActualClient actualClient;

    @Autowired
    private CreditRepaySelector creditRepaySelector;

    public <T extends AllInChinaPayCreditCardRepayBaseInnerReq> JSONObject safetyCall(AllInChinaPayPayGwApi api, T innerReq) {
        PAY_LOG.info(LogPayLoad.of(apiDesc(api) + "解密请求", innerReq));
        String innerResp = actualClient.call(api, buildMap(innerReq));
        JSONObject respJson = JSON.parseObject(innerResp);
        checkResp(api, respJson);
        PAY_LOG.info(LogPayLoad.of(apiDesc(api) + "解密响应", respJson));
        return respJson;
    }

    private void checkResp(IPayChannelGwApi api, JSONObject respJson) {
        if (respJson == null) {
            PAY_LOG.error(null, apiDesc(api) + "响应为空");
            throw ExceptionUtils.newServerException(ErrorRspCodeEnum.ALLIN_CHINAPAY_CREDIT_CARD_REPAY_RESPONSE_EXCEPTION);
        }
    }

    private <T extends AllInChinaPayCreditCardRepayBaseInnerReq> LinkedHashMap<String, String> buildMap(T innerReq) {
        String jsonStr = JSON.toJSONString(innerReq);
        AllInChinaPayBaseConfig baseConfig = creditRepaySelector.safetyAllInChinaPayBaseConfig();
        String encryptedStr = AllInChinaPayUtils.encryptByPrivateKey(jsonStr, baseConfig.getPrivateKey());
        String signStr = AllInChinaPayUtils.sign(jsonStr, baseConfig.getPrivateKey());
        LinkedHashMap<String, String> map = Maps.newLinkedHashMap();
        map.put("key", baseConfig.getMerchantKey());
        map.put("sign", signStr);
        map.put("params", encryptedStr);
        return map;
    }

    private String apiDesc(IPayChannelGwApi api) {
        return api.getPayGwAppId().getAppName() + "「" + api.getApiDesc() + "」";
    }
}
