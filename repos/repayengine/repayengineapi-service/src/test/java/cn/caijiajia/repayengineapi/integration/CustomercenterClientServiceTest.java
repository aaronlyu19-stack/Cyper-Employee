package cn.caijiajia.repayengineapi.integration;

import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.card.CardPutResp;
import cn.caijiajia.customercenter.base.resp.card.CardWrapperResp;
import cn.caijiajia.customercenter.base.vo.CardVo;
import cn.caijiajia.customercenter.feignclient.CustomerCardFeignClient;
import cn.caijiajia.repayengineapi.integration.bo.CardBo;
import cn.caijiajia.repayengineapi.integration.bo.CreateCardBo;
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
 * @description: 单测
 * @author: wuqingwu
 * @create: 2024/10/17 15:05
 */

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class CustomercenterClientServiceTest {

    @InjectMocks
    private CustomercenterClientService customercenterClientService;
    @Mock
    private CustomerCardFeignClient customerCardFeignClient;


    @Test
    public void createCard(){

        ResponseData<CardPutResp> resp = new ResponseData(200,"",CardPutResp.builder().cardId("cardId").build());

        Mockito.when(customerCardFeignClient.create(Mockito.any())).thenReturn(resp);

        customercenterClientService.createCard(CreateCardBo.builder().cardType("DEBIT").scene("LEND_BIND_CARD").build());
    }

    @Test
    public void testGetCardByCardNo() {
        // Setup
        // Configure CustomerCardFeignClient.getCardByCardNo(...).
        ResponseData<CardWrapperResp> cardWrapperRespResponseData = new ResponseData<>(200, "message", new CardWrapperResp(new CardVo("cardId", "cardNo", "customerNo", 0, "creditCardDueDate", Arrays.asList("value"), "mobile", "uid", "name", 0, "certificateNo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "dataSource"), false, false, false));
        Mockito.when(customerCardFeignClient.getCardByCardNo(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(cardWrapperRespResponseData);

        // Run the test
        final CardBo result = customercenterClientService.getCardByCardNo("cardNo");

        // Verify the results
    }
}
