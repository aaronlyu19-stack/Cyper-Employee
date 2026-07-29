package cn.caijiajia.payment.service.paychannel.allinpay.delegator.impl;

import cn.caijiajia.allinpay.bo.AllinpayRequestBo;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.PaymentConfigFunctions;
import cn.caijiajia.payment.service.paychannel.allinpay.AllinPayTransService;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.IAllInPayCreditRepayClient;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.biz.creditrepay.util.AllInPayCreditRepayRequestBuilder;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.biz.creditrepay.util.AllInPayCreditRepayRespDealUtils;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.CreditCardRepayResultReq;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.CreditCardRepaySubmitReq;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.creditrepay.CreditCardRepayResultResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.creditrepay.CreditCardRepaySubmitResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.service.AllinPayClientBaseService;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.util.PayPropertyValidator;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-11-22
 */
@Slf4j
@Service
public class AllInPayCreditCardRepayClientImpl implements IAllInPayCreditRepayClient {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private AllinPayTransService allinPayTransService;

    @Autowired
    private AllinPayClientBaseService clientBaseService;

    @Autowired
    private PayPropertyValidator validator;

    @Autowired
    private Configs configs;

    @Autowired
    private PaymentConfigFunctions configFunctions;

    @Override
    public CreditCardRepaySubmitResp creditCardRepaySubmit(CreditCardRepaySubmitReq req) {
        validator.validate(req);
        AllinpayRequestBo allinpayRequestBo = allinPayTransService.allInPayConfigByMerchantId(BizTypeEnum.CORPORATE_MERCH_PAY, req.getMerchantId());
        AllInPayCreditRepayRequestBuilder.assembleCreditCardRepaySubmitReq(req, allinpayRequestBo, allinPayTransService);
        PAY_LOG.info(LogPayLoad.of("通联信用卡还款解密请求「还款通-实时还款100007」", allinpayRequestBo));
        Map<String, Object> rawResp = clientBaseService.safetyCallAllinPay(allinpayRequestBo);
        PAY_LOG.info(LogPayLoad.of("通联信用卡还款解密响应「还款通-实时还款100007」", rawResp));
        CreditCardRepaySubmitResp resp = AllInPayCreditRepayRequestBuilder.buildCreditCardRepaySubmitResp(rawResp);
        if (configFunctions.isSwitchOn(FunSwitchCode.CREDIT_REPAY)) {
            AllInPayCreditRepayRespDealUtils.dealResp(resp);
        } else {
            AllInPayCreditRepayRespDealUtils.dealResp(resp, configs);
        }
        return resp;
    }

    @Override
    public CreditCardRepayResultResp creditCardRepayResult(CreditCardRepayResultReq req) {
        validator.validate(req);
        AllinpayRequestBo allinpayRequestBo = allinPayTransService.allInPayConfigByMerchantId(BizTypeEnum.CORPORATE_MERCH_PAY, req.getMerchantId());
        AllInPayCreditRepayRequestBuilder.assembleCreditCardRepayResultReq(req, allinpayRequestBo);
        PAY_LOG.info(LogPayLoad.of("通联信用卡还款解密请求「还款通-结果查询200008」", allinpayRequestBo));
        Map<String, Object> rawResp = clientBaseService.safetyCallAllinPay(allinpayRequestBo);
        PAY_LOG.info(LogPayLoad.of("通联信用卡还款解密响应「还款通-结果查询200008」", rawResp));
        CreditCardRepayResultResp resp = AllInPayCreditRepayRequestBuilder.buildCreditCardRepayResultResp(rawResp);
        AllInPayCreditRepayRespDealUtils.dealResp(resp, req.getLaunchTime(), configs);
        return resp;
    }
}
