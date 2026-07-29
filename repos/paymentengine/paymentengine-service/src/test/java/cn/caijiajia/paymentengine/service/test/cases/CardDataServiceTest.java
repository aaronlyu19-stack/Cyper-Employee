package cn.caijiajia.paymentengine.service.test.cases;

import cn.caijiajia.bankgateway.common.resp.QueryCardDetailResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.paymentengine.common.configuration.PaymentEngineConfigFunctions;
import cn.caijiajia.paymentengine.common.request.CardInfoReq;
import cn.caijiajia.paymentengine.feign.impl.BankGateWayFeignClient;
import cn.caijiajia.paymentengine.feign.impl.CustomerCenterFeignClient;
import cn.caijiajia.paymentengine.service.bo.CardInfoBo;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.card.IPersonasInfoService;
import cn.caijiajia.paymentengine.service.card.impl.CardDataServiceImpl;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import org.apache.commons.compress.utils.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/01/14 11:06
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class CardDataServiceTest {
    @InjectMocks
    private CardDataServiceImpl cardDataService;


    @Mock
    private IPersonasInfoService personasInfoService;


    @Mock
    private PaymentEngineConfigFunctions paymentEngineConfigFunctions;

    @Mock
    private CustomerCenterFeignClient customerCenterFeignClient;
    @Mock
    private BankGateWayFeignClient bankGateWayFeignClient;

    @Test
    public void getCardTransList(){
        ICardTransService cardTransService = Mockito.mock(ICardTransService.class);
        Mockito.when(cardTransService.getCardTransList(Mockito.any())).thenReturn(null);
        cardDataService.setCardTransService(cardTransService);
        cardDataService.getCardTransList(null);
    }

    @Test
    public void testGetCardInfoList(){
        Mockito.when(personasInfoService.getUserApplyInfoByUid(Mockito.any())).thenReturn(UserApplyInfoResp.builder().build());
        Mockito.when(paymentEngineConfigFunctions.checkGrayCCUid(Mockito.any(),Mockito.any())).thenReturn(true);
        Mockito.when(paymentEngineConfigFunctions.needRealTimeQueryFundCardInfo(Mockito.any(),Mockito.any())).thenReturn(false);
        Mockito.when(customerCenterFeignClient.queryUserCard(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(Lists.newArrayList());

        List<CardInfoBo> result = cardDataService.getCardInfoList(CardInfoReq.builder().build());
        Assert.assertNotNull(result);

        /**
         * 返回小写x场景
         */
        Mockito.when(paymentEngineConfigFunctions.needRealTimeQueryFundCardInfo(Mockito.any(),Mockito.any())).thenReturn(true);
        QueryCardDetailResp queryCardDetailResp = new QueryCardDetailResp();
        queryCardDetailResp.setCertificateNo("3172881001002x12");
        Mockito.when(bankGateWayFeignClient.queryBindCard(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(queryCardDetailResp);

        List<CardInfoBo> result1 = cardDataService.getCardInfoList(CardInfoReq.builder().assetBank(BankEnum.AIBANK).build());
        Assert.assertNotNull(result1);

    }



}
