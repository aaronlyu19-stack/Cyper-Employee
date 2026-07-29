package cn.caijiajia.hbloandeal.consumer;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.cardengine.common.req.BindDefaultDebitCardReq;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.card.SupportSetDefaultCardService;
import cn.caijiajia.hbloandeal.service.function.LPFunctions;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import cn.caijiajia.lendengine.common.mq.LendResultMsg;
import cn.caijiajia.paymentengine.feignclient.BindCardFeignClient;
import cn.caijiajia.redis.client.DistributedLock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Collections;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith({MockitoExtension.class, SpringExtension.class})
class LendResultMsgConsumerTest {

    @InjectMocks
    private LendResultMsgConsumer consumer;

    @Mock
    private Configs configs;

    @Mock
    private SupportSetDefaultCardService supportSetDefaultCardService;

    @Mock
    private LPFunctions lpFunctions;

    @Mock
    private SignDebitCardFeignClient signDebitCardFeignClient;

    @Mock
    private CustomerSdkSupportService customerSdk;

    @Mock
    private BindCardFeignClient bindCardFeignClient;

    @Mock
    private DistributedLock distributedLock;

    private LendResultMsg lendMsg;

    @BeforeEach
    void setUp() {
        lendMsg = new LendResultMsg();
        lendMsg.setUid("testUid");
        lendMsg.setAssetBank("FOCUS_LOAN");
        lendMsg.setAssetProductId("FOCUS_LOAN");
        lendMsg.setLendCardId("testCardId");
        lendMsg.setBizType(BizTypeCode.CASH.name());
        lendMsg.setMsgSender("lendengine");
        lendMsg.setLendStatus(LendStatusCode.lent);
        lendMsg.setLendSource("API_ELMAPI");

        // 初始化 ParameterThreadLocal
        ParameterThreadLocal.setRequestId(UUID.randomUUID().toString());
    }

    @AfterEach
    void tearDown() {
        ParameterThreadLocal.clear();
    }

    @Test
    void testSupportSetDefaultCardAndValidBizType() throws Exception {
        when(supportSetDefaultCardService.isSupportSetDefaultCard(anyString(), anyString())).thenReturn(true);
        when(configs.getDefaultCardAfterLentOnErrorConfig()).thenReturn(Collections.emptyList());

        consumer.setDefaultCardAfterLent(lendMsg);

        verify(lpFunctions).setDefaultCard(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void testIgnoreErrorConfigBank() throws Exception {
        when(supportSetDefaultCardService.isSupportSetDefaultCard(anyString(), anyString())).thenReturn(true);
        when(configs.getDefaultCardAfterLentOnErrorConfig()).thenReturn(Collections.singletonList("FOCUS_LOAN"));

        consumer.setDefaultCardAfterLent(lendMsg);

        verifyNoMoreInteractions(lpFunctions);
    }

    @Test
    void testNotSupportSetDefaultCardWithValidDebitCard() throws Exception {
        when(supportSetDefaultCardService.isSupportSetDefaultCard(anyString(), anyString())).thenReturn(false);

        CardWrapper cardWrapper = new CardWrapper();
        CardVo cardVo = new CardVo();
        cardVo.setCardId("testCardId");
        cardVo.setCardType(CardType.DEBIT);
        cardWrapper.setCard(cardVo);

        when(customerSdk.getCard(anyString(), anyString())).thenReturn(cardWrapper);

        consumer.setDefaultCardAfterLent(lendMsg);

        verify(signDebitCardFeignClient).bindDefaultDebitCard(any(BindDefaultDebitCardReq.class));
    }

    @Test
    void testNormalException() throws Exception {
        when(supportSetDefaultCardService.isSupportSetDefaultCard(anyString(), anyString())).thenReturn(true);
        when(configs.getDefaultCardAfterLentOnErrorConfig()).thenReturn(Collections.emptyList());

        doThrow(new RuntimeException("test exception")).when(lpFunctions).setDefaultCard(anyString(), anyString(), anyString(), anyString());

        Assertions.assertThrows(Exception.class, () -> consumer.setDefaultCardAfterLent(lendMsg));
    }

}
