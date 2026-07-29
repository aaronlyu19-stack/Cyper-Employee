package cn.caijiajia.payment.service.paychannel.allinpay.delegator.biz.allinchinapay.creditrepay.function;

import cn.caijiajia.payment.service.paychannel.allinpay.AllinPayTransService;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.innerreq.allinchinapay.creditrepay.*;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.allinchinapay.creditrepay.*;
import cn.caijiajia.payment.util.MoneyUtil;
import cn.caijiajia.payment.util.PayPropertyValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019/12/03
 */
@Component
public class AllInChinaPayCreditRepayRequestAssembler {

    @Autowired
    private AllinPayTransService allinPayTransService;

    @Autowired
    private PayPropertyValidator validator;

    public AllInChinaPayCreditCardRepayMemberRegisterInnerReq buildForMemberRegister(AllInChinaPayCreditCardRepayMemberRegisterReq req) {
        AllInChinaPayCreditCardRepayMemberRegisterInnerReq innerReq = new AllInChinaPayCreditCardRepayMemberRegisterInnerReq();
        assembleBaseWithSequenceNo(innerReq, req);
        innerReq.setIdNo(req.getIdNo());
        innerReq.setMobile(req.getMobile());
        innerReq.setName(req.getName());
        return validator.requireVerified(innerReq);
    }


    public AllInChinaPayCreditCardRepayBindDebitCardInnerReq buildForDebitCardSubmit(AllInChinaPayCreditCardRepayBindDebitCardSubmitReq req) {
        AllInChinaPayCreditCardRepayBindDebitCardInnerReq innerReq = new AllInChinaPayCreditCardRepayBindDebitCardInnerReq();
        assembleBase(innerReq, req);
        innerReq.setTradeNo(req.getTradeNo());
        innerReq.setMemberId(req.getMemberId());
        innerReq.setDebitCardNo(req.getDebitCardNo());
        innerReq.setMobile(req.getMobile());
        innerReq.setFrontUrl(req.getFrontUrl());
        return innerReq;
    }

    public AllInChinaPayCreditCardRepayBindCardResultInnerReq buildForBindCardResult(AllInChinaPayCreditCardRepayBindDebitCardResultReq req) {
        AllInChinaPayCreditCardRepayBindCardResultInnerReq innerReq = new AllInChinaPayCreditCardRepayBindCardResultInnerReq();
        assembleBaseWithSequenceNo(innerReq, req);
        innerReq.setSrcTradeNo(req.getSrcTradeNo());
        return innerReq;
    }

    public AllInChinaPayCreditCardRepaySubmitInnerReq buildForCreditCardRepaySubmit(AllInChinaPayCreditCardRepaySubmitReq req) {
        AllInChinaPayCreditCardRepaySubmitInnerReq innerReq = new AllInChinaPayCreditCardRepaySubmitInnerReq();
        assembleBase(innerReq, req);
        innerReq.setTradeNo(req.getTradeNo());
        innerReq.setMemberId(req.getMemberId());
        innerReq.setAmount(MoneyUtil.fenLong2YuanBigDecimal(req.getAmount()).toString());
        innerReq.setCreditCardNo(req.getCreditCardNo());
        innerReq.setDebitCardNo(req.getDebitCardNo());
        innerReq.setOutOrderNo(req.getTradeNo());
        return innerReq;
    }

    public AllInChinaPayCreditCardRepayResultInnerReq buildForCardRepayResult(AllInChinaPayCreditCardRepayResultReq req) {
        AllInChinaPayCreditCardRepayResultInnerReq innerReq = new AllInChinaPayCreditCardRepayResultInnerReq();
        assembleBaseWithSequenceNo(innerReq, req);
        innerReq.setMemberId(req.getMemberId());
        innerReq.setOutOrderNo(req.getSrcTradeNo());
        return innerReq;
    }

    public String serialNo() {
        return "allin" + allinPayTransService.querySerialNo();
    }

    private void assembleBaseWithSequenceNo(AllInChinaPayCreditCardRepayBaseInnerReq targetReq, AllInChinaPayCreditCardRepayBaseReq srcReq) {
        assembleBase(targetReq, srcReq);
        targetReq.setTradeNo(serialNo());
    }

    private void assembleBase(AllInChinaPayCreditCardRepayBaseInnerReq targetReq, AllInChinaPayCreditCardRepayBaseReq srcReq) {
        targetReq.setMerchantId(srcReq.getMerchantId());
        targetReq.setTradeTime(new Date());
    }
}
