package cn.caijiajia.paymentengine.service.card.impl;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.PutCardResp;
import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.customercenter.base.resp.card.CardPutResp;
import cn.caijiajia.customercenter.base.vo.CardVo;
import cn.caijiajia.payment.common.constant.ValidationResultStatus;
import cn.caijiajia.payment.common.resp.ValidationResultResp;
import cn.caijiajia.paymentengine.common.configuration.PaymentEngineConfigFunctions;
import cn.caijiajia.paymentengine.feign.ICardClient;
import cn.caijiajia.paymentengine.feign.impl.CustomerCenterFeignClient;
import cn.caijiajia.paymentengine.feign.impl.PaymentValidationClient;
import cn.caijiajia.paymentengine.service.bo.BindCardWithoutCodeBo;
import cn.caijiajia.paymentengine.service.contract.IContractService;
import cn.caijiajia.paymentengine.wrapper.card.UserInfoBO;
import cn.caijiajia.paymentengine.wrapper.card.UserRealInfoBO;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.mockito.Mockito.when;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/02/21 14:20
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class CardInfoServerImplTest {

    @InjectMocks
    private CardInfoServerImpl cardInfoServerImpl;
    @Mock
    private CardFeignClient cardFeignClient;
    @Mock
    private PaymentValidationClient paymentValidationClient;
    @Mock
    private ICardClient cardClient;
    @Mock
    private PaymentEngineConfigFunctions configFunctions;
    @Mock
    private IContractService contractService;
    @Mock
    private CustomerCenterFeignClient customerCenterFeignClient;
    @Test
    public void jTest(){
        Mockito.when(cardFeignClient.getCard(Mockito.anyString())).thenReturn(null);
        cardInfoServerImpl.getCard("uid","CardId");
        Mockito.when(configFunctions.checkCreateContractGrayUid(Mockito.any(),Mockito.any())).thenReturn(Boolean.TRUE);
        Mockito.doNothing().when(contractService).createCardContract(Mockito.any());

        Mockito.when(paymentValidationClient.cardValidationNotException(Mockito.any())).thenReturn(ValidationResultResp.builder().status(ValidationResultStatus.SUCCESS).build());
        Mockito.when(cardClient.getUserRealInfo(Mockito.any())).thenReturn(null);
        Mockito.when(cardClient.preBindCard(Mockito.any())).thenReturn(PutCardResp.builder().cardId("111111111111111111").build());
        cardInfoServerImpl.bindCardWithoutCode(BindCardWithoutCodeBo.builder().cardChannel(Function.BALANCE_TRANSFER).cardType(CardType.DEBIT).build());

        Mockito.when(cardClient.getUserRealInfo(Mockito.any())).thenReturn(UserRealInfo.builder().uid("111111111111111111").build());
        Mockito.when(cardClient.bindCard(Mockito.any())).thenReturn(PutCardResp.builder().cardId("111111111111111111").build());

        cardInfoServerImpl.bindCardWithoutCode(BindCardWithoutCodeBo.builder().cardChannel(Function.BALANCE_TRANSFER).cardType(CardType.DEBIT).uid("111111111111111111").build());

        Mockito.when(configFunctions.checkCardToCustomercenterGrayUid(Mockito.any(),Mockito.any())).thenReturn(true);
        Mockito.when(customerCenterFeignClient.createCard(Mockito.any())).thenReturn(CardPutResp.builder().cardId("asdf2ef2e").build());
        cardInfoServerImpl.bindCardWithoutCode(BindCardWithoutCodeBo.builder().cardChannel(Function.BALANCE_TRANSFER).cardType(CardType.DEBIT).uid("111111111111111111").build());

    }

    @Test
    public void testCardInfoCheck() {

        // 为空场景
        cardInfoServerImpl.cardInfoCheck("uid", "", "");


        // Setup
        when(customerCenterFeignClient.getCardByCardNo("cardNo")).thenReturn(null);
        when(customerCenterFeignClient.getUserRealInfo("uid")).thenReturn(null);
        // Run the test
        cardInfoServerImpl.cardInfoCheck("uid", "idNo", "cardNo");

        // Setup
        final CardVo cardVo = new CardVo("cardId", "cardNo", "customerNo", 0, "creditCardDueDate", Arrays.asList("value"), "mobile", "uid", "name", 0, "certificateNo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "dataSource");
        when(customerCenterFeignClient.getCardByCardNo("cardNo")).thenReturn(cardVo);

        // Configure CustomerCenterFeignClient.getUserRealInfo(...).
        final UserRealInfoBO userRealInfoBO = new UserRealInfoBO("uid", "name", "cardInfoCheck", "mobile");
        when(customerCenterFeignClient.getUserRealInfo("uid")).thenReturn(userRealInfoBO);

        // Run the test
        cardInfoServerImpl.cardInfoCheck("uid", "idNo", "cardNo");
    }

    @Test
    public void testGetUserInfo() {
        // Setup
        // Configure CustomerCenterFeignClient.getUserInfo(...).
        final UserInfoBO userInfoBO = new UserInfoBO("uid", "customerNo", "name", "certificateNo", "nation", "birthday", "birthPlace", "identificationAddress", "certificateValidFrom", "certificateValidTo", "issueGroup", "latestMobile", false, "status", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(customerCenterFeignClient.getUserInfo("uid")).thenReturn(userInfoBO);

        // Run the test
        final UserInfoBO result = cardInfoServerImpl.getUserInfo("uid");
        Assert.assertNotNull(result);

    }


    @Test
    public void testCardInfoCheckIdNo() {

        // 为空场景
        cardInfoServerImpl.cardInfoCheck("uid", "", "");


        // Setup
        when(customerCenterFeignClient.getCardByCardNo("cardNo")).thenReturn(null);
        when(customerCenterFeignClient.getUserRealInfo("uid")).thenReturn(null);
        // Run the test
        cardInfoServerImpl.cardInfoCheck("uid", "idNo", "cardNo");

        // Setup
        final CardVo cardVo = new CardVo("cardId", "cardNo", "customerNo", 0, "creditCardDueDate", Arrays.asList("value"), "mobile", "uid", "name", 0, "certificateNo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "dataSource");
        when(customerCenterFeignClient.getCardByCardNo("cardNo")).thenReturn(cardVo);

        // Configure CustomerCenterFeignClient.getUserRealInfo(...).
        final UserRealInfoBO userRealInfoBO = new UserRealInfoBO("uid", "name", "3219231190911X121", "mobile");
        when(customerCenterFeignClient.getUserRealInfo("uid")).thenReturn(userRealInfoBO);

        // Run the test
        cardInfoServerImpl.cardInfoCheck("uid", "3219231190911x121", "cardNo");
    }
}
