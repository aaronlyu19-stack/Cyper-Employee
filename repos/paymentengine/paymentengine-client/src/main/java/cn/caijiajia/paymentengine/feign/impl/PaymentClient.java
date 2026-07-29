package cn.caijiajia.paymentengine.feign.impl;

import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.req.CloseTradeRequest;
import cn.caijiajia.payment.common.resp.CloseTradeResponse;
import cn.caijiajia.payment.feignclient.CardBinFeignClient;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import cn.caijiajia.paymentengine.common.configuration.PaymentengineConfigs;
import cn.caijiajia.paymentengine.common.enums.TransResultStatus;
import cn.caijiajia.paymentengine.feign.IPaymentClient;
import cn.caijiajia.paymentengine.wrapper.payment.CloseTradeRequestWrapper;
import cn.caijiajia.paymentengine.wrapper.payment.CloseTradeResponseWrapper;
import cn.caijiajia.paymentengine.wrapper.payment.CardBinWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @version 1.0.0
 * @date 2021/10/12
 */
@Component
@Slf4j
public class PaymentClient implements IPaymentClient {
    @Autowired
    private CardBinFeignClient cardBinFeignClient;

    @Autowired
    private PaymentFeignClient paymentFeignClient;

    @Autowired
    private PaymentengineConfigs paymentengineConfigs;

    @Override
    public CardBinWrapper getCardBin(String cardNo) {
        return CardBinWrapper.convert(cardBinFeignClient.getCardBin(cardNo));
    }

    @Override
    public CloseTradeResponseWrapper closeTrade(CloseTradeRequestWrapper closeTradeRequestWrapper) {
        Args.notNull(closeTradeRequestWrapper, "closeTradeRequestWrapper");
        Args.notBlank(closeTradeRequestWrapper.getBizSerial(), "bizSerial");
        Args.notBlank(closeTradeRequestWrapper.getTransType(), "transType");

        CloseTradeRequest closeTradeRequest = CloseTradeRequest.builder()
                .bizSerial(closeTradeRequestWrapper.getBizSerial())
                .transType(TransType.valueOf(closeTradeRequestWrapper.getTransType()))
                .build();
        CloseTradeResponse closeTradeResponse = paymentFeignClient.closeTrade(closeTradeRequest);

        // closeTradeResponse --> closeTradeResponseWrapper
        CloseTradeResponseWrapper closeTradeResponseWrapper = CloseTradeResponseWrapper.closeTradeResponse2Wrapper(closeTradeResponse);
        // 刷新 CloseTradeResponseWrapper 中复杂业务参数
        refreshCloseTradeResponseWrapperBizParam(closeTradeResponseWrapper, closeTradeResponse);

        return closeTradeResponseWrapper;
    }

    /**
     * 刷新 CloseTradeResponseWrapper 中复杂业务参数
     *
     * @param closeTradeResponseWrapper
     * @param closeTradeResponse
     */
    private void refreshCloseTradeResponseWrapperBizParam(CloseTradeResponseWrapper closeTradeResponseWrapper, CloseTradeResponse closeTradeResponse) {
        // 交易结果类型转换
        TransResultStatus transResultStatus = paymentengineConfigs.getWrapperConfig().transResultString2Enum(closeTradeResponse.getCloseTradeResult());
        if (transResultStatus == null) {
            transResultStatus = TransResultStatus.PROCESSING;
        }
        closeTradeResponseWrapper.setTransResultStatus(transResultStatus);
    }
}
