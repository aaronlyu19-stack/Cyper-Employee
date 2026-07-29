package cn.caijiajia.channelcore.difference.defaults.handle.card;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.SigningCardRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.card.CardSigningInBo;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SigningCardWithoutUidHandlerServiceTest {

    private static final String CHANNEL = "testChannel";
    private static final String USER_ID = "testUserId";
    private static final String CARD_NO = "6228480012345678901";
    private static final String REQUEST_NO = "202505220002";
    private static final String SEQ_NO = "123456";
    private static final String VERIFY_CODE = "654321";
    @Mock
    private IBindCardService bindCardService;
    @Spy
    @InjectMocks
    private SigningCardWithoutUidHandlerService handler;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        // 模拟静态方法获取渠道
        HttpReqContextLocal.creation();
        Map<String, Object> args = new HashMap<>();
        args.put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, CHANNEL);
        HttpReqContextLocal.getArgs().putAll(args);
    }

    // ============================== handle 测试 ==============================
    @Test
    public void testHandle_SigningSuccess() throws ServiceException {
        // 模拟签约成功
        SigningCardRequest request = createBaseRequest();
        when(bindCardService.cardSigningWithoutUid(any(CardSigningInBo.class))).thenReturn(true);

        DefaultResponseBody response = handler.handle(request);

        verify(bindCardService, times(1)).cardSigningWithoutUid(any());
    }

    @Test
    public void testHandle_SigningFailure() throws ServiceException {
        // 模拟签约失败
        SigningCardRequest request = createBaseRequest();
        when(bindCardService.cardSigningWithoutUid(any(CardSigningInBo.class))).thenReturn(false);

        DefaultResponseBody response = handler.handle(request);

        assertEquals(RespChannelCoreCode.STATUS_F.getCode(), response.getResult());
    }

    @Test
    public void testHandle_ServiceException() throws ServiceException {
        // 模拟服务抛出异常
        SigningCardRequest request = createBaseRequest();
        when(bindCardService.cardSigningWithoutUid(any(CardSigningInBo.class)))
                .thenThrow(new ServiceException(ChannelBusinessErrorEnum.VCODE_SEND_ERROR.getCode()));

        DefaultResponseBody response = handler.handle(request);

        assertEquals(RespChannelCoreCode.STATUS_F.getCode(), response.getResult());
    }

    @Test
    public void testHandle_UnexpectedException() {
        // 模拟非ServiceException异常
        SigningCardRequest request = createBaseRequest();
        when(bindCardService.cardSigningWithoutUid(any(CardSigningInBo.class)))
                .thenThrow(new RuntimeException("Unexpected error"));

        DefaultResponseBody response = handler.handle(request);

        assertEquals(RespChannelCoreCode.STATUS_F.getCode(), response.getResult());
    }


    // ============================== 辅助方法 ==============================
    private SigningCardRequest createBaseRequest() {
        SigningCardRequest request = new SigningCardRequest();
        request.setUserId(USER_ID);
        request.setCardNo(CARD_NO);
        request.setRequestNo(REQUEST_NO);
        request.setSeqNo(SEQ_NO);
        return request;
    }
}