package cn.caijiajia.payment.service;

import cn.caijiajia.payment.Application;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.req.DoValidationCardReq;
import cn.caijiajia.payment.common.req.PreValidationCardReq;
import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.service.validation.VerifyCardReqService;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

//@SpringBootTest(classes = Application.class,properties = {"application-local.properties","application.properties"})
@SpringBootTest
@RunWith(SpringRunner.class)
@Ignore
public class VerifyCardReqServiceTest {
    @Autowired
    private VerifyCardReqService verifyCardReqService;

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

        req.setCertificateType("ID_CARD");
        verifyCardReqService.buildForPreContractCardVerify(req);

        req.setCertificateType("");
        verifyCardReqService.buildForPreContractCardVerify(req);
    }

    @Test
    public void buildForResumeContractCardVerifyTset(){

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

        verifyCardReqService.buildForResumeContractCardVerify(req);

        req.setCertificateType("");
        verifyCardReqService.buildForResumeContractCardVerify(req);
    }



}
