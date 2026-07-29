package cn.caijiajia.paymentengine.service.card.impl;

import cn.caijiajia.paymentengine.feign.impl.PersonasClient;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;


/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/02/21 14:34
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class PersonasInfoServiceImplTest {

    @InjectMocks
    private PersonasInfoServiceImpl personasInfoService;

    @Mock
    private PersonasClient personasClient;


    @Test
    public void getUserApplyInfoByUid(){
        Mockito.when(personasClient.getUserApplyInfoByUid("uid")).thenReturn(null);
        personasInfoService.getUserApplyInfoByUid("uid");

        Mockito.when(personasClient.getUserApplyInfoByUid("uid")).thenReturn(UserApplyInfoResp.builder().academic("ss").build());
        personasInfoService.getUserApplyInfoByUid("uidsdf");
    }

}
