package cn.caijiajia.payment.service.validation.verifycard.service;

import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.global.bo.CardVerifyFourElements;
import cn.caijiajia.payment.util.PayPropertyValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author liMingLiang
 * @date 2019/11/21
 */
@Component
public class VerifyCardCommonAssemble {

    @Autowired
    private PayPropertyValidator validator;

    public CardVerifyFourElements buildFourElements(CardValidationRequestForm form) {
        CardVerifyFourElements fourElements = new CardVerifyFourElements();
        fourElements.setMobile(form.getMobile());
        fourElements.setCardNo(form.getCardNo());
        fourElements.setIdNo(form.getCertificateNo());
        fourElements.setName(form.getName());
        fourElements.setCardType(form.getCardType());
        validator.validateWarn(fourElements);
        return fourElements;
    }

}
