package cn.caijiajia.repayengineapi.api;

import cn.caijiajia.repayengine.common.api.req.CreateCardReq;
import cn.caijiajia.repayengineapi.integration.CustomercenterClientService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * @description: 单测
 * @author: wuqingwu
 * @create: 2024/10/14 14:00
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class CardInfoApiServiceTest {

    @InjectMocks
    private CardInfoApiService cardInfoApiService;
    @Mock
    private CustomercenterClientService customercenterClientService;

    @Test
    public void jTest (){
        //创建卡
        Mockito.when(customercenterClientService.createCard(Mockito.any())).thenReturn("cardId");
        cardInfoApiService.createCard(CreateCardReq.builder().build());
    }
}


