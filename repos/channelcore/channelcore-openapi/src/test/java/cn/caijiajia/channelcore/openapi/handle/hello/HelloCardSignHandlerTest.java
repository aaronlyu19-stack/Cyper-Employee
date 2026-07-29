package cn.caijiajia.channelcore.openapi.handle.hello;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.difference.defaults.handle.card.SigningCardHandlerService;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.openapi.entity.hello.HelloCardSignRequest;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/9/2 10:01
 */
public class HelloCardSignHandlerTest {

    @InjectMocks
    private HelloCardSignHandler handler;
    @Mock
    public ICardBasicService cardBasicService;
    @Mock
    private IVcodeService vcodeService;
    @Mock
    private SigningCardHandlerService signingCardHandlerService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(cardBasicService.queryByCuidAndChannelAndSerial(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    BindCard bindCard = new BindCard();
                    bindCard.setSignStatus(CardSignStatusEnum.Y.name());
                    return bindCard;
                });

        Mockito.when(vcodeService.getLastSeqNo(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    Vcode vcode = new Vcode();
                    return vcode;
                });

        Mockito.when(signingCardHandlerService.handle(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    DefaultResponseBody defaultResponseBody = new DefaultResponseBody();
                    defaultResponseBody.setResult(RespChannelCoreCode.STATUS_S.getCode());
                    return defaultResponseBody;
                });
    }

    @Test
    public void handle() {
        handler.handle(HelloCardSignRequest.builder().build());
    }

    @Test
    public void handleNoCard() {
        Mockito.when(cardBasicService.queryByCuidAndChannelAndSerial(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> null);
        handler.handle(HelloCardSignRequest.builder().build());
    }
}