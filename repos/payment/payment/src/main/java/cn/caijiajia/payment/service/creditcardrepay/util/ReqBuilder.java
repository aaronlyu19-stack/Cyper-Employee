package cn.caijiajia.payment.service.creditcardrepay.util;

import cn.caijiajia.payment.domain.dto.contract.SignContractNoLog;
import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.util.BizCodeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.global.bo.CardVerifyFourElements;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardPreSignCardInfoInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardPreSignCardInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardResumeSignCardInput;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;

/**
 * @author liMingLiang
 * @date 2019/11/21
 */
public class ReqBuilder {

    private ReqBuilder() {
    }

    public static CardVerifyFourElements buildCardVerifyFourElements(CreditCardPreSignCardInput input) {
        CardVerifyFourElements fourElements = new CardVerifyFourElements();
        fourElements.setName(input.getUserName());
        fourElements.setIdNo(input.getIdNo());
        fourElements.setCardNo(input.getCardNo());
        fourElements.setMobile(input.getMobile());
        fourElements.setCardType(CardTypeEnum.DEBIT);
        return fourElements;
    }

    public static CardVerifyFourElements buildCardVerifyFourElements(CreditCardPreSignCardInfoInput input) {
        CardVerifyFourElements fourElements = new CardVerifyFourElements();
        fourElements.setName(input.getUserName());
        fourElements.setIdNo(input.getIdNo());
        fourElements.setCardNo(input.getCardNo());
        fourElements.setMobile(input.getMobile());
        fourElements.setCardType(CardTypeEnum.DEBIT);
        return fourElements;
    }

    public static CardValidationRequestForm build(CardVerifyFourElements fourElements, String uid) {
        CardValidationRequestForm form = new CardValidationRequestForm();
        form.setCertificateType(CertificateType.ID_CARD);
        form.setCardType(CardTypeEnum.DEBIT);
        form.setBizCode(BizCodeEnum.CCREPAY.name());

        form.setCardNo(fourElements.getCardNo());
        form.setCertificateNo(fourElements.getIdNo());
        form.setMobile(fourElements.getMobile());
        form.setName(fourElements.getName());
        form.setUid(uid);
        return form;
    }

    public static CardValidationRequestForm build(CreditCardResumeSignCardInput input, SignContractNoLog signContractNoLog) {
        CardValidationRequestForm form = new CardValidationRequestForm();
        form.setCertificateType(CertificateType.ID_CARD);
        form.setCardType(CardTypeEnum.DEBIT);
        form.setBizCode(BizCodeEnum.CCREPAY.name());

        form.setCardNo(signContractNoLog.getCardNo());
        form.setCertificateNo(signContractNoLog.getCertificateNo());
        form.setMobile(signContractNoLog.getMobile());
        form.setName(signContractNoLog.getName());
        form.setUid(signContractNoLog.getUid());

        form.setTransSerial(input.getSeqNo());
        form.setVerfCode(input.getVcode());
        return form;
    }

    public static CardValidationRequestForm build(CreditCardResumeSignCardInput input, PaymentTransInfo paymentTransBo) {
        CardValidationRequestForm form = new CardValidationRequestForm();
        form.setCertificateType(CertificateType.ID_CARD);
        form.setCardType(CardTypeEnum.DEBIT);
        form.setBizCode(BizCodeEnum.CCREPAY.name());

        form.setCardNo(paymentTransBo.getCardNo());
        form.setCertificateNo(paymentTransBo.getCertificateNo());
        form.setMobile(paymentTransBo.getMobile());
        form.setName(paymentTransBo.getName());
        form.setUid(paymentTransBo.getUid());

        form.setTransSerial(input.getSeqNo());
        form.setVerfCode(input.getVcode());
        return form;
    }
}
