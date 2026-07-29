package cn.caijiajia.payment.service.validation;

import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.req.DoValidationCardReq;
import cn.caijiajia.payment.common.req.PreValidationCardReq;
import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.util.PayPropertyValidator;
import org.junit.Test;
import org.powermock.reflect.Whitebox;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.validation.Errors;
import org.springframework.validation.SmartValidator;


public class VerifyCardReqServiceTest {


    @Test
    public void validateForResumeVerifyCardTest(){
        CardValidationRequestForm cardValidationRequestForm = new CardValidationRequestForm();

        cardValidationRequestForm.setVerfCode("1");
        cardValidationRequestForm.setTransSerial("1");
        cardValidationRequestForm.setUid("1");
        cardValidationRequestForm.setCardNo("1");
        cardValidationRequestForm.setCardType(CardTypeEnum.DEBIT);
        cardValidationRequestForm.setBizCode("12312");
        cardValidationRequestForm.setCertificateNo("12312");
        cardValidationRequestForm.setName("12312");
        cardValidationRequestForm.setMobile("13123");
        cardValidationRequestForm.setCertificateType(CertificateType.ID_CARD);

        VerifyCardReqService verifyCardReqService = new VerifyCardReqService();
        PayPropertyValidator validator = new PayPropertyValidator();
        SmartValidator smartValidator = new SmartValidator() {
            @Override
            public void validate(Object o, Errors errors, Object... objects) {

            }

            @Override
            public boolean supports(Class<?> aClass) {
                return false;
            }

            @Override
            public void validate(Object o, Errors errors) {

            }
        };
        Whitebox.setInternalState(verifyCardReqService,"validator",validator);
        Whitebox.setInternalState(validator,"validator",smartValidator);
        verifyCardReqService.validateForResumeVerifyCard(cardValidationRequestForm);
    }

    @Test
    public void buildForPreContractCardVerifyTest(){
        PreValidationCardReq req = new PreValidationCardReq();
        req.setUid("1");
        req.setCardNo("1");
        req.setCardType(CardTypeEnum.DEBIT.name());
        req.setBizCode("12312");
        req.setCertificateNo("12312");
        req.setName("12312");
        req.setMobile("13123");
        req.setCertificateType(CertificateType.ID_CARD.name());


        VerifyCardReqService verifyCardReqService = new VerifyCardReqService();
        PayPropertyValidator validator = new PayPropertyValidator();
        SmartValidator smartValidator = new SmartValidator() {
            @Override
            public void validate(Object o, Errors errors, Object... objects) {

            }

            @Override
            public boolean supports(Class<?> aClass) {
                return false;
            }

            @Override
            public void validate(Object o, Errors errors) {

            }
        };
        Whitebox.setInternalState(verifyCardReqService,"validator",validator);
        Whitebox.setInternalState(validator,"validator",smartValidator);
        req.setCertificateType("ID_CARD");
        verifyCardReqService.buildForPreContractCardVerify(req);

        req.setCertificateType("");
        verifyCardReqService.buildForPreContractCardVerify(req);
    }

    @Test
    public void buildForResumeContractCardVerifyTest(){

        DoValidationCardReq req = new DoValidationCardReq();
        req.setVerfCode("1");
        req.setTransSerial("1");
        req.setUid("1");
        req.setCardNo("1");
        req.setCardType(CardTypeEnum.DEBIT.name());
        req.setBizCode("12312");
        req.setCertificateNo("12312");
        req.setName("12312");
        req.setMobile("13123");
        req.setCertificateType(CertificateType.ID_CARD.name());


        VerifyCardReqService verifyCardReqService = new VerifyCardReqService();
        PayPropertyValidator validator = new PayPropertyValidator();
        SmartValidator smartValidator = new SmartValidator() {
            @Override
            public void validate(Object o, Errors errors, Object... objects) {

            }

            @Override
            public boolean supports(Class<?> aClass) {
                return false;
            }

            @Override
            public void validate(Object o, Errors errors) {

            }
        };
        Whitebox.setInternalState(verifyCardReqService,"validator",validator);
        Whitebox.setInternalState(validator,"validator",smartValidator);
        verifyCardReqService.buildForResumeContractCardVerify(req);

        req.setCertificateType("");
        verifyCardReqService.buildForResumeContractCardVerify(req);
    }


}
