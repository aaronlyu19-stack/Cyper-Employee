package cn.caijiajia.payment.service.paychannel.allinpay.delegator.impl;

import cn.caijiajia.allinpay.bo.AllinpayRequestBo;
import cn.caijiajia.payment.common.configuration.entity.switchkey.PaymentConfigFunctions;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import cn.caijiajia.payment.service.paychannel.allinpay.AllinPayTransService;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.IAllInPayCommonClient;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.AccountInfoQueryReq;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.TransResultQueryReq;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.AccountInfoQueryResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.TransResultQueryResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.service.AllinPayClientBaseService;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.util.AllInPayCommonRequestBuilder;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.util.PayPropertyValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-03-25
 */
@Slf4j
@Service
public class AllInPayCommonClientImpl implements IAllInPayCommonClient {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private AllinPayTransService allinPayTransService;

    @Autowired
    private AllinPayClientBaseService clientBaseService;

    @Autowired
    private PayPropertyValidator validator;

    @Override
    public TransResultQueryResp transResultQuery(TransResultQueryReq req) {
        validator.validate(req);
        AllinpayRequestBo allinpayRequestBo = allinPayTransService.allInPayConfigByMerchantId(req.getBizType(), req.getMerchantId());
        AllInPayCommonRequestBuilder.assembleTransResultQuery(req, allinpayRequestBo);
        PAY_LOG.info(LogPayLoad.of("通联支付解密请求「交易查询200004」", allinpayRequestBo));
        Map<String, Object> rawResp = clientBaseService.safetyCallAllinPay(allinpayRequestBo);
        PAY_LOG.info(LogPayLoad.of("通联支付解密响应「交易查询200004」", rawResp));
        return AllInPayCommonRequestBuilder.buildTransResultQueryResp(rawResp);
    }

    @Override
    public AccountInfoQueryResp accountInfoQuery(AccountInfoQueryReq req) {
        AllinpayRequestBo allinpayRequestBo = allinPayTransService.allInPayConfigByMerchantId(req.getBizType(), req.getMerchantId());
        AllInPayCommonRequestBuilder.assembleAccountInfoQuery(req, allinpayRequestBo);
        PAY_LOG.info(LogPayLoad.of("通联支付解密请求「账户信息查询300000」", allinpayRequestBo));
        Map<String, Object> rawResp = clientBaseService.safetyCallAllinPay(allinpayRequestBo);
        PAY_LOG.info(LogPayLoad.of("通联支付解密响应「账户信息查询300000」", rawResp));
        return AllInPayCommonRequestBuilder.buildAccountInfoQueryResp(rawResp);
    }

}
