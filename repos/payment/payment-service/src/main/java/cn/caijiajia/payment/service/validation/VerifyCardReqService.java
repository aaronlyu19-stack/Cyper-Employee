package cn.caijiajia.payment.service.validation;

import cn.caijiajia.payment.common.req.DoValidationCardReq;
import cn.caijiajia.payment.common.req.PreValidationCardReq;
import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.util.PayPropertyValidator;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2019/11/21
 */
@Service
public class VerifyCardReqService {

    @Autowired
    private PayPropertyValidator validator;

    public CardValidationRequestForm buildForPreContractCardVerify(PreValidationCardReq req) {
        CardValidationRequestForm form = new CardValidationRequestForm();
        BeanUtils.copyProperties(req, form);

        form.setCardType(CardTypeEnum.valueOf(req.getCardType()));
        if (StringUtils.isBlank(req.getCertificateType())) {
            form.setCertificateType(CertificateType.ID_CARD);
        } else {
            form.setCertificateType(CertificateType.valueOf(req.getCertificateType()));
        }

        validateForPreVerifyCard(form);
        return form;
    }

    public CardValidationRequestForm buildForResumeContractCardVerify(DoValidationCardReq req) {
        CardValidationRequestForm form = new CardValidationRequestForm();
        BeanUtils.copyProperties(req, form);

        form.setCardType(CardTypeEnum.valueOf(req.getCardType()));
        if (StringUtils.isBlank(req.getCertificateType())) {
            form.setCertificateType(CertificateType.ID_CARD);
        } else {
            form.setCertificateType(CertificateType.valueOf(req.getCertificateType()));
        }

        validateForResumeVerifyCard(form);
        return form;
    }

    public void validateForPreVerifyCard(CardValidationRequestForm form) {
        validator.validate(form);
        Args.notNull(form.getCertificateType(), "certificateType");
        Args.notBlank(form.getMobile(), "mobile");
    }

    public void validateForResumeVerifyCard(CardValidationRequestForm form) {
        validateForPreVerifyCard(form);
        Args.notBlank(form.getVerfCode(), "verfCode");
        Args.notBlank(form.getTransSerial(), "transSerial");
    }
}
