package cn.caijiajia.channelcore.service.defaults.impl;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.service.bo.card.CardSigningInBo;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.consts.BizFact;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 14:57
 */
public class SigningCardHandlerServiceImplTest {

    @Mock
    private BizFlowExeService bizFlowExeService;

    @InjectMocks
    private SigningCardHandlerServiceImpl signingCardHandlerService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void handle() {
        // Arrange
        SigningCardRequest cardRequest = new SigningCardRequest();

        CardSigningInBo inBo = new CardSigningInBo();

        String requestNo = "123456";
        BizflowResp bizflowResp = new BizflowResp();
        Map<String, Object> respFacts = new HashMap<>();
        respFacts.put(BizFact.BIND_CARD_SIGN_RESULT.getCode(), Indicator.Y.name());
        bizflowResp.setFacts(respFacts);

        Mockito.when(bizFlowExeService.callBackBizFlow(Mockito.anyString(), Mockito.anyMap()))
                .thenReturn(bizflowResp);

        // Act
        DefaultResponseBody response = signingCardHandlerService.handle(cardRequest);

        System.out.println(JSON.toJSONString(response));
    }

    @Test
    public void handleSync() {
    }
}