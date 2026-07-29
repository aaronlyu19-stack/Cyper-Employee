package cn.caijiajia.payment.service.paychannel.allinpay.delegator.impl;

import cn.caijiajia.payment.service.common.paygw.paychannelapi.AllInChinaPayPayGwApi;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.IAllInChinaPayCreditRepayClient;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.biz.allinchinapay.creditrepay.function.AllInChinaPayCreditRepayRequestAssembler;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.innerreq.allinchinapay.creditrepay.*;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.allinchinapay.creditrepay.*;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.allinchinapay.creditrepay.*;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.service.AllinChinaPayClientBaseService;
import cn.caijiajia.payment.util.PayPropertyValidator;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.payment.service.paychannel.allinpay.delegator.biz.allinchinapay.creditrepay.function.AllInChinaPayCreditRepayResponseAssembler.*;

/**
 * @author liMingLiang
 * @date 2019-11-22
 */
@Service
public class AllInChinaPayCreditCardRepayClientImpl implements IAllInChinaPayCreditRepayClient {

    @Autowired
    private PayPropertyValidator validator;

    @Autowired
    private AllInChinaPayCreditRepayRequestAssembler requestAssembler;

    @Autowired
    private AllinChinaPayClientBaseService clientBaseService;

    @Override
    public AllInChinaPayCreditCardRepayMemberRegisterResp memberRegister(AllInChinaPayCreditCardRepayMemberRegisterReq req) {
        validator.validate(req);
        AllInChinaPayCreditCardRepayMemberRegisterInnerReq innerReq = requestAssembler.buildForMemberRegister(req);
        JSONObject respJson = clientBaseService.safetyCall(AllInChinaPayPayGwApi.ALLIN_CHINAPAY_MEMBER_REGISTER, innerReq);
        return buildMemberRegister(respJson);
    }

    @Override
    public AllInChinaPayCreditCardRepayBindDebitCardSubmitResp bindDebitCardSubmit(AllInChinaPayCreditCardRepayBindDebitCardSubmitReq req) {
        validator.validate(req);
        AllInChinaPayCreditCardRepayBindDebitCardInnerReq innerReq = requestAssembler.buildForDebitCardSubmit(req);
        JSONObject respJson = clientBaseService.safetyCall(AllInChinaPayPayGwApi.ALLIN_CHINAPAY_BIND_DEBIT_CARD_SUBMIT, innerReq);
        return buildBindDebitCardSubmit(respJson);
    }

    @Override
    public AllInChinaPayCreditCardRepayBindDebitCardResultResp bindDebitCardResult(AllInChinaPayCreditCardRepayBindDebitCardResultReq req) {
        validator.validate(req);
        AllInChinaPayCreditCardRepayBindCardResultInnerReq innerReq = requestAssembler.buildForBindCardResult(req);
        JSONObject respJson = clientBaseService.safetyCall(AllInChinaPayPayGwApi.ALLIN_CHINAPAY_BIND_DEBIT_CARD_RESULT, innerReq);
        return buildBindDebitCardResult(respJson);
    }

    @Override
    public AllInChinaPayCreditCardRepaySubmitResp creditCardRepaySubmit(AllInChinaPayCreditCardRepaySubmitReq req) {
        validator.validate(req);
        AllInChinaPayCreditCardRepaySubmitInnerReq innerReq = requestAssembler.buildForCreditCardRepaySubmit(req);
        JSONObject respJson = clientBaseService.safetyCall(AllInChinaPayPayGwApi.ALLIN_CHINAPAY_CREDIT_CARD_REPAY_SUBMIT, innerReq);
        return buildCreditCardRepaySubmit(respJson);
    }

    @Override
    public AllInChinaPayCreditCardRepayResultResp creditCardRepayResult(AllInChinaPayCreditCardRepayResultReq req) {
        validator.validate(req);
        AllInChinaPayCreditCardRepayResultInnerReq innerReq = requestAssembler.buildForCardRepayResult(req);
        JSONObject respJson = clientBaseService.safetyCall(AllInChinaPayPayGwApi.ALLIN_CHINAPAY_CREDIT_CARD_REPAY_RESULT, innerReq);
        return buildCreditCardRepayResult(respJson, req.getLaunchTime());
    }
}
