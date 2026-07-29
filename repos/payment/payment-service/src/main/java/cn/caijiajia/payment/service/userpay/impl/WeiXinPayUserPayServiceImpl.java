package cn.caijiajia.payment.service.userpay.impl;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.client.wrapper.paygw.PreUserPayPayGwResponse;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.domain.bo.userpay.PreUserPayBo;
import cn.caijiajia.payment.domain.bo.userpay.PreUserPayResultBo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.common.sequence.PaymentSequenceService;
import cn.caijiajia.payment.service.userpay.AbstractUserPayService;
import cn.caijiajia.payment.service.userpay.IUserPayRepository;
import cn.caijiajia.payment.util.MD5;
import cn.caijiajia.payment.util.RandomUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @description 微信代扣
 * @date 2022-08-09
 */
@Slf4j
@Service
public class WeiXinPayUserPayServiceImpl extends AbstractUserPayService {

    /**
     * 微信交易类型：JSAPI（微信小程序）
     */
    private static final String WECHAT_TRADE_TYPE_JSAPI = "JSAPI";

    @Autowired
    private IUserPayRepository userPayRepository;

    @Autowired
    private PaymentSequenceService paymentSequenceService;

    @Override
    protected void fullParamPreUserPay(PreUserPayBo preUserPayBo) {
        return;
    }

    @Override
    protected void preUserPayEvent(PreUserPayBo preUserPayBo) {
        // PreUserPayBo --> PaymentTransInfo
        PaymentTransInfo paymentTransInfo = new PaymentTransInfo();
        paymentTransInfo.preUserPayBo2PaymentTransInfo(preUserPayBo, paymentSequenceService.getPaymentTransSerialNo(), new Date());

        userPayRepository.preUserPayEvent(preUserPayBo.getEntityTypeEnum(),paymentTransInfo);
    }

    /**
     * 根据支付机构响应结果构建
     * 合并支付就alipay.trade.merge.precreate + alipay.trade.app.merge.pay
     *
     * @param preUserPayApplyGateWayResponse
     * @param preUserPayBo
     * @return
     */
    @Override
    protected PreUserPayResultBo buildPreUserPayResultFromPayChannel(PreUserPayPayGwResponse preUserPayApplyGateWayResponse, PreUserPayBo preUserPayBo) {
        if (!TransResultStatus.SUCCESS.equals(preUserPayApplyGateWayResponse.getTransResultStatusEnum())) {
            return null;
        }

        Map<String, String> appRequestParamMap;
        if (WECHAT_TRADE_TYPE_JSAPI.equals(preUserPayBo.getTradeType())) {
            appRequestParamMap = buildJSAPIResultMap(preUserPayApplyGateWayResponse, preUserPayBo.getMd5Key());
        } else {
            appRequestParamMap = buildResultMap(preUserPayApplyGateWayResponse, preUserPayBo.getMd5Key());
        }

        // 增加 payment 需要返回给上游的业务参数
        JSONObject extend = new JSONObject();
        extend.put("bizSerial", preUserPayBo.getBizSerial());
        // 交易类型
        extend.put("transType", TransType.USER_PAY.name());
        appRequestParamMap.put("extend", extend.toJSONString());

        PreUserPayResultBo preUserPayResultBo = new PreUserPayResultBo();
        preUserPayResultBo.setAppRequestParamMap(appRequestParamMap);
        return preUserPayResultBo;
    }

    private Map<String, String> buildJSAPIResultMap(PreUserPayPayGwResponse preUserPayPayGwResponse, String md5Key) {
        Map<String, String> resultMap = Maps.newHashMap();
        resultMap.put("appId", preUserPayPayGwResponse.getAppId());
        resultMap.put("timeStamp", String.valueOf(System.currentTimeMillis() / 1000));
        resultMap.put("nonceStr", RandomUtil.generateString(32));
        resultMap.put("package", "prepay_id=" + preUserPayPayGwResponse.getPreOrderNo());
        resultMap.put("signType", "MD5");
        resultMap.put("sign", getWeChatSign(resultMap, md5Key));

        resultMap.put("partnerId", preUserPayPayGwResponse.getMerchId());
        resultMap.put("prepayId", preUserPayPayGwResponse.getPreOrderNo());

        return resultMap;
    }

    private Map<String, String> buildResultMap(PreUserPayPayGwResponse preUserPayPayGwResponse, String md5Key) {
        Map<String, String> resultMap = Maps.newHashMap();

        resultMap.put("appId", preUserPayPayGwResponse.getAppId());
        resultMap.put("partnerId", preUserPayPayGwResponse.getMerchId());
        resultMap.put("prepayId", preUserPayPayGwResponse.getPreOrderNo());
        resultMap.put("nonceStr", RandomUtil.generateString(32));
        resultMap.put("timeStamp", String.valueOf(System.currentTimeMillis() / 1000));
        resultMap.put("package", "Sign=WXPay");
        resultMap.put("sign", getWeChatSign(buildResultSignMap(resultMap), md5Key));

        return resultMap;
    }

    private Map<String, String> buildResultSignMap(Map<String, String> resultMap) {
        Map<String, String> resultSignMap = Maps.newHashMap();

        resultSignMap.put("appid", resultMap.get("appId"));
        resultSignMap.put("partnerid", resultMap.get("partnerId"));
        resultSignMap.put("prepayid", resultMap.get("prepayId"));
        resultSignMap.put("noncestr", resultMap.get("nonceStr"));
        resultSignMap.put("timestamp", resultMap.get("timeStamp"));
        resultSignMap.put("package", "Sign=WXPay");

        return resultSignMap;
    }

    private String getWeChatSign(Map<String, String> params, String key){
        try {
            String tempStr = getSignCheckContent(params, key);

            log.info("raw sign string is {}", tempStr);
            String signStr =  MD5.md5Common(tempStr, null).toUpperCase();
            log.info("sign string is {}" , signStr);
            return signStr;
        }catch (Exception e){
            log.error("get wechat sign error",e);
            throw new CjjClientException(ErrorResponseConstants.BUILD_SIGN_ERROR_CODE, ErrorResponseConstants.BUILD_SIGN_ERROR_MSG);
        }
    }

    /**
     * 生成待验签串
     *
     * @param params
     * @return
     */
    private String getSignCheckContent(Map<String, String> params, String md5Key) {
        if (params == null) {
            return null;
        } else {
            StringBuilder content = new StringBuilder();
            List<String> keys = new ArrayList(params.keySet());
            Collections.sort(keys);

            for (int i = 0; i < keys.size(); ++i) {
                String key = keys.get(i);
                String value = params.get(key);
                content.append((i == 0 ? "" : "&"));
                content.append(key);
                content.append("=");
                content.append(value);
            }
            content.append("&key=");
            content.append( md5Key);
            return content.toString();
        }
    }
}
