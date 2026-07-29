package cn.caijiajia.payment.service.creditcardrepay.channel.impl.allchinapay.util;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import cn.caijiajia.payment.util.BizCodeEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardPreSignCardInput;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.allinchinapay.creditrepay.AllInChinaPayCreditCardRepayBindDebitCardSubmitReq;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.allinchinapay.creditrepay.AllInChinaPayCreditCardRepayBindDebitCardSubmitResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.util.AllInPayBaseBuilderUtils;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;

/**
 * @author liMingLiang
 * @date 2019/12/4
 */
public class AllInChinaPayInnerBuilder {

    private AllInChinaPayInnerBuilder() {
    }

    public static PaymentTransInfo assemblePaymentTransBo(CreditCardPreSignCardInput input, AllInChinaPayCreditCardRepayBindDebitCardSubmitResp resp, AllInChinaPayCreditCardRepayBindDebitCardSubmitReq req, String bankName, String transSerial) {

        PaymentTransInfo paymentTransBo = new PaymentTransInfo();
        paymentTransBo.setOrderNo(transSerial);
        paymentTransBo.setResult(AllInPayBaseBuilderUtils.calcStatus(resp.getRespStatus()).toString());
        // todo-gzz: 通联银联预签约会给前端返回一个第三方提供的输入验证码的url，用户直接在页面中输入验证码，后续操作（验码）和 payment无关，payment调确认签约只是从渠道方那边去同步签约结果;
        paymentTransBo.setResult(TransResultStatus.valueOf(paymentTransBo.getResult()) == TransResultStatus.SUCCESS ? TransResultStatus.UNKNOWN.toString() : paymentTransBo.getResult());
        //记录签约数据
        paymentTransBo.setCardNo(input.getCardNo());
        paymentTransBo.setCardType(CardType.DEBIT.toString());
        paymentTransBo.setCertificateNo(input.getIdNo());
        paymentTransBo.setName(input.getUserName());
        paymentTransBo.setThirdPartyChannel(CreditCardPayChannel.ALLIN_CHINAPAY.toString());
        paymentTransBo.setBizSerial(input.getBizSerial());
        paymentTransBo.setUid(input.getUid());
        paymentTransBo.setBizCode(BizCodeEnum.CREDIT_CARD_REPAY.name());
        paymentTransBo.setThirdPartyMerchId(req.getMerchantId());
        paymentTransBo.setMobile(input.getMobile());
        PaymentTransInfo.SignLog signLog = new PaymentTransInfo.SignLog();
        signLog.setTransId(req.getTradeNo());
        signLog.setStatusOriginal(resp.getRespCode() + "_" + resp.getRespMsg());
        PaymentTransInfo.Extend extend = paymentTransBo.fetchExtend();
        extend.setDebitCardNo(input.getCardNo());
        extend.setDebitCardName(bankName);
        extend.setSignLog(signLog);

        return paymentTransBo;
    }
}
