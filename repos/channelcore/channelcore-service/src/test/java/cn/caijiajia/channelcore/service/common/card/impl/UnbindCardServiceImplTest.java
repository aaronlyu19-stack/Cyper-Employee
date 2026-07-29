package cn.caijiajia.channelcore.service.common.card.impl;

import cn.caijiajia.channelcore.integration.http.feign.paymentengine.UnBindCardFeignDelegator;
import cn.caijiajia.channelcore.service.bo.card.UnBindCardInBo;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.response.UnBindCardResp;
import cn.caijiajia.paymentengine.feignclient.UnBindCardFeignClient;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

@Ignore
public class UnbindCardServiceImplTest {

    @InjectMocks
    private UnbindCardServiceImpl unbindCardService;
    @Mock
    private ICardBasicService cardBasicService;
    @Mock
    private UnBindCardFeignDelegator unBindCardFeignDelegator;
    @Mock
    private UnBindCardFeignClient unBindCardFeignClient;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(unBindCardFeignClient.unBindCard(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UnBindCardResp unBindCardResp = UnBindCardResp.builder().build();
                    unBindCardResp.setHbCode(HBCode.HBCODE_SUCCESS_CODE.getCode());
                    return unBindCardResp;
                });

        ReflectionTestUtils.setField(unBindCardFeignDelegator, "unBindCardFeignClient", unBindCardFeignClient);
    }

    @Test
    public void unbindCard() {
        UnBindCardInBo unBindCardInBo = UnBindCardInBo.builder()
                .serial("ec45725f-6fa5-465c-9ab0-a80d20477fcc")
                .cardId("1909a194-fe09-4927-9e14-a9610610f830")
                .cardNo("6222023605477760301")
                .cuid("U1703122711")
                .uid("cb32725f-6fa5-465c-9ab0-a80d20599fca")
                .channel("LXJ").build();

        Mockito.when(unBindCardFeignDelegator.unbindCard(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UnBindCardResp unBindCardResp = UnBindCardResp.builder().build();
                    unBindCardResp.setHbCode(HBCode.HBCODE_SUCCESS_CODE.getCode());
                    return unBindCardResp;
                });

        unbindCardService.unbindCard(unBindCardInBo);
    }
}
