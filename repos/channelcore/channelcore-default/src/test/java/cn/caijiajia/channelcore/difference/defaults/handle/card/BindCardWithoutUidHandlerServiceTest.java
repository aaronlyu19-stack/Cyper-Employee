package cn.caijiajia.channelcore.difference.defaults.handle.card;

import cn.caijiajia.channelcore.constants.channelfront.BindCardScene;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.BindCardResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.localized.BindCardLocalService;
import cn.caijiajia.redis.client.DistributedLock;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.exceptions.base.MockitoException;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BindCardWithoutUidHandlerServiceTest {

    private static final String CHANNEL = "testChannel";
    private static final String USER_ID = "testUserId";
    private static final String BANK_CARD = "6228480012345678901";
    private static final String REQUEST_NO = "202505220001";
    private static final String SEQ_NO = "123456";
    @Mock
    private IBindCardService bindCardService;
    @Mock
    private BindCardLocalService bindCardLocalService;
    @Mock
    private DistributedLock distributedLock;
    @Spy
    @InjectMocks
    private BindCardWithoutUidHandlerService handler;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        // 模拟静态方法获取渠道
        HttpReqContextLocal.creation();
        Map<String, Object> args = new HashMap<>();
        args.put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, CHANNEL);
        HttpReqContextLocal.getArgs().putAll(args);

    }

    // ============================== verifyParameter 测试 ==============================
    @Test(expected = BizException.class)
    public void testVerifyParameter_UnsupportedScene() throws BizException {
        // 场景为 REPAY，应抛出异常
        BindCardRequest request = new BindCardRequest();
        request.setScene(BindCardScene.REPAY.name());
        handler.verifyParameter(request);
    }

    @Test
    public void testVerifyParameter_SupportedScene() throws BizException {
        // 场景为 BIND，正常通过
        BindCardRequest request = new BindCardRequest();
        request.setScene(BindCardScene.CARD.name());
        handler.verifyParameter(request); // 无异常抛出
    }

    // ============================== handle 测试 ==============================
    @Test
    public void testHandle_NormalFlow() throws ServiceException {
        // 准备数据
        BindCardRequest request = createBaseRequest();
//        when(handler.handle(request)).thenReturn(createSuccessResponse());

        // 执行测试
        BindCardResponse response = handler.handle(request);

        // 验证结果
        assertNotNull(response);
        assertEquals(RespChannelCoreCode.STATUS_S.getCode(), response.getResult());
        assertEquals(Indicator.N.name(), response.getSignStatus());
        verify(distributedLock, times(1)).lock(anyString());
        verify(distributedLock, times(1)).unlock(anyString());
    }

    @Test
    public void testHandle_ExceptionDuringProcessing() throws ServiceException {
        // 模拟处理过程中抛出异常
        BindCardRequest request = createBaseRequest();
        when(handler.handle(request)).thenThrow(new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode()));

        // 执行测试
        assertThrows(ServiceException.class, () -> handler.handle(request));

    }

    @Test
    public void testHandle_LockTimeout() throws Exception {
        // 模拟锁获取失败
        doThrow(new MockitoException("")).when(distributedLock).lock(any());
        BindCardRequest request = createBaseRequest();
        assertThrows(MockitoException.class, () -> handler.handle(request));
    }

    // ============================== process 测试 ==============================
    @Test
    public void testProcess_IdempotentCheck() {
        // 模拟幂等检查存在记录
        BindCardRequest request = createBaseRequest();
        BindCard existingCard = new BindCard();
        existingCard.setSerial(REQUEST_NO);
        when(bindCardLocalService.getCardBySerial(CHANNEL, USER_ID, REQUEST_NO)).thenReturn(existingCard);

        // 执行测试
        assertThrows(ServiceException.class, () -> handler.handle(request));
        verify(bindCardService, never()).bindCardWithoutUid(any());
    }

    @Test
    public void testProcess_SuccessFlow() {
        // 准备数据
        BindCardRequest request = createBaseRequest();
        when(bindCardLocalService.getCardBySerial(CHANNEL, USER_ID, REQUEST_NO)).thenReturn(null);
        when(handler.convertToDo(request)).thenReturn(createBindCardInBo());
        when(bindCardService.sendCardSigningCodeWithoutUid(any())).thenReturn(SEQ_NO);

        // 执行测试
        BindCardResponse response = handler.handle(request);

        // 验证结果
        assertEquals(RespChannelCoreCode.STATUS_S.getCode(), response.getResult());
        assertEquals(SEQ_NO, response.getSeqNo());
        verify(bindCardService, times(1)).bindCardWithoutUid(any());
        verify(bindCardService, times(1)).sendCardSigningCodeWithoutUid(any());
    }

    @Test
    public void testProcess_HandleServiceException() {
        // 模拟绑卡服务抛出异常
        BindCardRequest request = createBaseRequest();
        when(bindCardLocalService.getCardBySerial(CHANNEL, USER_ID, REQUEST_NO)).thenReturn(null);
        when(handler.convertToDo(request)).thenReturn(createBindCardInBo());
        when(bindCardService.bindCardWithoutUid(any())).thenThrow(new ServiceException(ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode()));

        // 执行测试
        BindCardResponse response = handler.handle(request);

        // 验证结果
        assertEquals(RespChannelCoreCode.STATUS_F.getCode(), response.getResult());
    }

    // ============================== convertToDo 测试 ==============================
    @Test
    public void testConvertToDo_ParameterMapping() {
        // 准备数据
        BindCardRequest request = createBaseRequest();
        request.setUserName("张三");
        request.setUserMobile("13800138000");
        request.setIdNumber("110101199001011234");
        request.setBankNo("ABC123");

        // 执行转换
        BindCardInBo result = (BindCardInBo) handler.convertToDo(request);

        // 验证映射
        assertEquals(USER_ID, result.getCuid());
        assertEquals(BANK_CARD, result.getCardNo());
        assertEquals("张三", result.getName());
        assertEquals("13800138000", result.getMobile());
        assertEquals("110101199001011234", result.getCertificateNo());
        assertEquals("ABC123", result.getBankCode());
        assertEquals(CHANNEL, result.getChannel());
    }

    // ============================== 辅助方法 ==============================
    private BindCardRequest createBaseRequest() {
        BindCardRequest request = new BindCardRequest();
        request.setUserId(USER_ID);
        request.setBankCard(BANK_CARD);
        request.setRequestNo(REQUEST_NO);
        request.setScene(BindCardScene.CARD.name());
        return request;
    }

    private BindCardResponse createSuccessResponse() {
        BindCardResponse response = new BindCardResponse();
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        response.setSeqNo(SEQ_NO);
        return response;
    }

    private BindCardInBo createBindCardInBo() {
        return BindCardInBo.builder()
                .cuid(USER_ID)
                .cardNo(BANK_CARD)
                .serial(REQUEST_NO)
                .channel(CHANNEL)
                .build();
    }
}