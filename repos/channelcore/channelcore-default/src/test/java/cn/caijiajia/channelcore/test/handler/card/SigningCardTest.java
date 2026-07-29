package cn.caijiajia.channelcore.test.handler.card;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.cardengine.common.resp.PreBindDebitCardResp;
import cn.caijiajia.channelcore.difference.defaults.handle.card.SigningCardHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <p>
 * </p>
 *
 * @author xun.wang
 * @since 2020-11-06 11:45:38
 */
@Ignore
public class SigningCardTest extends PowerMockBaseTest {
    @InjectMocks
    private SigningCardHandlerService signingCardHandlerService;

    @Mock
    private IBindCardService iBindCardService;
    @Test
    public void handle() throws Exception {
        when(iBindCardService, "bindCard" ,any()).thenReturn(true);
        when(iBindCardService, "cardSigning" ,any()).thenReturn(true);
        when(iBindCardService, "verifyCard" ,any()).thenReturn(true);
        when(iBindCardService, "setDefaultCard" ,any(),any(),any()).thenReturn(true);
        when(iBindCardService, "sendCardSigningCode" ,any()).thenReturn(new PreBindDebitCardResp());
        when(iBindCardService, "startBindCardBizFlow" ,any(),any(),any()).thenReturn(new BizflowResp());
        signingCardHandlerService.handle(new SigningCardRequest());
    }
}

