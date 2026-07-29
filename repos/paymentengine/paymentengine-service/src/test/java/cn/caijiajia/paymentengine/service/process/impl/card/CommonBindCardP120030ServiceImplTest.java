package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.FundBasicConfigModule;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.paymentengine.common.configuration.FundConfigCenter;
import cn.caijiajia.paymentengine.common.enums.*;
import cn.caijiajia.paymentengine.common.request.TryBindCardReq;
import cn.caijiajia.paymentengine.common.response.TryBindCardResp;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardApplyBo;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardResult;
import cn.caijiajia.paymentengine.domain.context.BindCardApplyContext;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.when;


@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class CommonBindCardP120030ServiceImplTest {

    @InjectMocks
    private CommonBindCardP120030ServiceImpl commonBindCardP120030Service;
    @Mock
    private FundConfigCenter fundConfigCenter;

    @Test
    public void testProcess() {
        // Setup
        final BindCardApplyContext bindCardApplyContext = new BindCardApplyContext(new TryBindCardReq("bizSerial", "uid", "cardId", "cardNo", CertificateType.ID_CARD, "certificateNo", "userName", "bankMobile", TransTypeEnum.BIND_CARD, SignCardTypeEnum.ORDINARY, SceneCodeEnum.HB_OPEN, "subSceneCode", VerifyTypeEnum.SMS_TEXT, BankEnum.BOSC, "assetId", Function.BALANCE_TRANSFER, BusinessTypeEnum.CREDIT_TRANSACTION, "requestSource", new HashMap<>(), "loanLifeToken"), new BindCardApplyBo("bizSerial", "transSerial", "uid", "userName", "cardId", "cardNo", CardTypeEnum.CREDIT, "bankCode", CertificateType.ID_CARD, "certificateNo", "bankMobile", TransTypeEnum.BIND_CARD, SignCardTypeEnum.ORDINARY, SceneCodeEnum.HB_OPEN, "subSceneCode", VerifyTypeEnum.SMS_TEXT, BankEnum.BOSC, "assetId", Function.BALANCE_TRANSFER, BusinessTypeEnum.CREDIT_TRANSACTION, "requestSource", new HashMap<>(), "bankName", TransChannelEnum.PAYMENT, false, false, false, new BindCardResult("verifySerial", "verifyToken", ChannelBindCardResult.PROCESS, "channelCode", false, "message"), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), false, Arrays.asList("value"), "loanLifeToken"), new TryBindCardResp("bizSerial", "transSerial", "transStatus", "verifyType", "verifySerial", "verifyToken", "verifyStatus", "transChannel", new HashMap<>()), 0, "bizControlSerial");
        final ProcessResult expectedResult = new ProcessResult();

        // Configure FundConfigCenter.fundBasicConfigModule(...).
        final FundBasicConfigModule fundBasicConfigModule = new FundBasicConfigModule();
        fundBasicConfigModule.setCooperationState("cooperationState");
        fundBasicConfigModule.setLoanStatus("loanStatus");
        fundBasicConfigModule.setSupportChannels(Arrays.asList("value"));
        fundBasicConfigModule.setValueDate("valueDate");
        fundBasicConfigModule.setRate(new BigDecimal("0.00"));
        fundBasicConfigModule.setMaxRate(new BigDecimal("0.00"));
        fundBasicConfigModule.setRateCaliber("rateCaliber");
        fundBasicConfigModule.setDefaultFeeRule(new BigDecimal("0.00"));
        fundBasicConfigModule.setContainWarrantyFee(false);
        fundBasicConfigModule.setGuaranteeFeePointcut(new BigDecimal("0.00"));
        when(fundConfigCenter.fundBasicConfigModule("assetBank", "assetId")).thenReturn(fundBasicConfigModule);

        when(fundConfigCenter.querySignChannel("assetBank", "assetId")).thenReturn(Arrays.asList("value"));

        // Run the test
        final ProcessResult result = commonBindCardP120030Service.process(bindCardApplyContext);

        // Verify the results
        assertNotNull(result);
    }
}