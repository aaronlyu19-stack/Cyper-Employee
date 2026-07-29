package cn.caijiajia.payment.service.common.callback;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.userpay.app.AppPayCallback;
import cn.caijiajia.payment.service.base.BaseMockTest;
import cn.caijiajia.payment.service.common.paychannel.AppPayService;
import cn.caijiajia.payment.service.common.paychannel.constants.ThirdAppPayEnum;
import cn.caijiajia.payment.service.common.producer.PaymentProducer;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * AppPayCallbackService 单元测试
 *
 * @date 2026-03-05
 */
public class AppPayCallbackServiceTest extends BaseMockTest {

    @InjectMocks
    private AppPayCallbackService appPayCallbackService;

    @Mock
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    @Mock
    private PaymentProducer paymentProducer;

    /**
     * 测试正常流程 - 微信支付（数禾商户号）
     */
    @Test
    public void testSendAppPayCallback_WeChatShuHeMerchant_Success() {
        // Arrange
        String bizSerial = "BIZ123456";
        EntityTypeEnum entityType = EntityTypeEnum.XD;
        ThirdPartyChannel realChannel = ThirdPartyChannel.WEIXINPAY;

        TransLogInfo transLogInfo = buildTransLogInfo(
                bizSerial,
                "TRANS123456",
                ThirdAppPayEnum.WeChat.toString(),
                AppPayService.SHUHE_WECHAT_MERCHANT_ID,
                TransResultStatus.SUCCESS
        );

        when(mulEntityDataShardingTableService.getByBizSerialRealChannelTransType(
                entityType, bizSerial, realChannel, TransType.USER_PAY))
                .thenReturn(transLogInfo);

        ArgumentCaptor<AppPayCallback> callbackCaptor = ArgumentCaptor.forClass(AppPayCallback.class);

        // Act
        appPayCallbackService.sendAppPayCallback(entityType, bizSerial, realChannel);

        // Assert
        verify(mulEntityDataShardingTableService).getByBizSerialRealChannelTransType(
                entityType, bizSerial, realChannel, TransType.USER_PAY);
        verify(paymentProducer).sendAppPayCallback(callbackCaptor.capture());

        AppPayCallback callback = callbackCaptor.getValue();
        assertNotNull(callback);
        assertEquals(bizSerial, callback.getBizSerial());
        assertEquals("TRANS123456", callback.getTransSerial());
        assertEquals(TransResultStatus.SUCCESS.name(), callback.getTransResult());

        assertNotNull(callback.getPayPassBack());
        assertEquals(ThirdAppPayEnum.WeChat.toString(), callback.getPayPassBack().getAppPayChannel());
        // 数禾微信商户号应该返回 WeChatPay
        assertEquals(AppPayService.WE_CHAT_PAY_CHANNEL, callback.getPayPassBack().getSubAppPayChannel());
    }

    /**
     * 测试正常流程 - 微信支付（非数禾商户号）
     */
    @Test
    public void testSendAppPayCallback_WeChatOtherMerchant_Success() {
        // Arrange
        String bizSerial = "BIZ789012";
        String otherMerchantId = "9876543210";
        EntityTypeEnum entityType = EntityTypeEnum.SH;
        ThirdPartyChannel realChannel = ThirdPartyChannel.WEIXINPAY;

        TransLogInfo transLogInfo = buildTransLogInfo(
                bizSerial,
                "TRANS789012",
                ThirdAppPayEnum.WeChat.toString(),
                otherMerchantId,
                TransResultStatus.SUCCESS
        );

        when(mulEntityDataShardingTableService.getByBizSerialRealChannelTransType(
                entityType, bizSerial, realChannel, TransType.USER_PAY))
                .thenReturn(transLogInfo);

        ArgumentCaptor<AppPayCallback> callbackCaptor = ArgumentCaptor.forClass(AppPayCallback.class);

        // Act
        appPayCallbackService.sendAppPayCallback(entityType, bizSerial, realChannel);

        // Assert
        verify(paymentProducer).sendAppPayCallback(callbackCaptor.capture());

        AppPayCallback callback = callbackCaptor.getValue();
        // 非数禾商户号应该返回 WeChatPay_商户号
        assertEquals(AppPayService.WE_CHAT_PAY_CHANNEL + "_" + otherMerchantId,
                callback.getPayPassBack().getSubAppPayChannel());
    }

    /**
     * 测试正常流程 - 支付宝支付（subAppPayChannel应为null）
     */
    @Test
    public void testSendAppPayCallback_Alipay_Success() {
        // Arrange
        String bizSerial = "BIZ111222";
        EntityTypeEnum entityType = EntityTypeEnum.XD;
        ThirdPartyChannel realChannel = ThirdPartyChannel.ALIPAY;

        TransLogInfo transLogInfo = buildTransLogInfo(
                bizSerial,
                "TRANS111222",
                ThirdPartyChannel.ALIPAY.toString(),
                "ALIPAY_MERCHANT_123",
                TransResultStatus.SUCCESS
        );

        when(mulEntityDataShardingTableService.getByBizSerialRealChannelTransType(
                entityType, bizSerial, realChannel, TransType.USER_PAY))
                .thenReturn(transLogInfo);

        ArgumentCaptor<AppPayCallback> callbackCaptor = ArgumentCaptor.forClass(AppPayCallback.class);

        // Act
        appPayCallbackService.sendAppPayCallback(entityType, bizSerial, realChannel);

        // Assert
        verify(paymentProducer).sendAppPayCallback(callbackCaptor.capture());

        AppPayCallback callback = callbackCaptor.getValue();
        assertEquals(ThirdPartyChannel.ALIPAY.toString(), callback.getPayPassBack().getAppPayChannel());
        // 支付宝支付，subAppPayChannel 应为 null
        assertNull(callback.getPayPassBack().getSubAppPayChannel());
    }

    /**
     * 测试 transLog 为 null 的场景
     */
    @Test
    public void testSendAppPayCallback_TransLogIsNull_ShouldLogAndReturn() {
        // Arrange
        String bizSerial = "BIZ_NOT_EXIST";
        EntityTypeEnum entityType = EntityTypeEnum.XD;
        ThirdPartyChannel realChannel = ThirdPartyChannel.WEIXINPAY;

        when(mulEntityDataShardingTableService.getByBizSerialRealChannelTransType(
                entityType, bizSerial, realChannel, TransType.USER_PAY))
                .thenReturn(null);

        // Act
        appPayCallbackService.sendAppPayCallback(entityType, bizSerial, realChannel);

        // Assert
        verify(mulEntityDataShardingTableService).getByBizSerialRealChannelTransType(
                entityType, bizSerial, realChannel, TransType.USER_PAY);
        // 应该不发送消息
        verify(paymentProducer, never()).sendAppPayCallback(any());
    }

    /**
     * 测试 PayPassBack 字段完整性
     */
    @Test
    public void testBuildAppPayCallback_AllFieldsSet() {
        // Arrange
        String bizSerial = "BIZ_FULL_TEST";
        EntityTypeEnum entityType = EntityTypeEnum.XD;
        ThirdPartyChannel realChannel = ThirdPartyChannel.WEIXINPAY;

        TransLogInfo transLogInfo = new TransLogInfo();
        transLogInfo.setBizSerial(bizSerial);
        transLogInfo.setTransSerial("TRANS_FULL_TEST");
        transLogInfo.setResult(TransResultStatus.UNKNOWN);
        transLogInfo.setBizCode("TEST_BIZ_CODE");
        transLogInfo.setUid("USER_123");
        transLogInfo.setAmount(10000);
        transLogInfo.setThirdPartyChannel(ThirdAppPayEnum.WeChat.toString());
        transLogInfo.setMerchId(AppPayService.SHUHE_WECHAT_MERCHANT_ID);

        when(mulEntityDataShardingTableService.getByBizSerialRealChannelTransType(
                entityType, bizSerial, realChannel, TransType.USER_PAY))
                .thenReturn(transLogInfo);

        ArgumentCaptor<AppPayCallback> callbackCaptor = ArgumentCaptor.forClass(AppPayCallback.class);

        // Act
        appPayCallbackService.sendAppPayCallback(entityType, bizSerial, realChannel);

        // Assert
        verify(paymentProducer).sendAppPayCallback(callbackCaptor.capture());

        AppPayCallback callback = callbackCaptor.getValue();
        assertEquals(bizSerial, callback.getBizSerial());
        assertEquals("TRANS_FULL_TEST", callback.getTransSerial());
        assertEquals(TransResultStatus.UNKNOWN.name(), callback.getTransResult());

        AppPayCallback.PayPassBack payPassBack = callback.getPayPassBack();
        assertNotNull(payPassBack);
        assertEquals("TEST_BIZ_CODE", payPassBack.getBizCode());
        assertEquals("USER_123", payPassBack.getUid());
        assertEquals(Integer.valueOf(10000), payPassBack.getAmount());
        assertEquals(ThirdAppPayEnum.WeChat.toString(), payPassBack.getAppPayChannel());
        assertEquals(AppPayService.WE_CHAT_PAY_CHANNEL, payPassBack.getSubAppPayChannel());
        assertNull(payPassBack.getStagePlanList());
    }

    /**
     * 测试不同的交易状态
     */
    @Test
    public void testSendAppPayCallback_DifferentTransStatus() {
        // Arrange
        String bizSerial = "BIZ_FAILED";
        EntityTypeEnum entityType = EntityTypeEnum.XD;
        ThirdPartyChannel realChannel = ThirdPartyChannel.ALIPAY;

        TransLogInfo transLogInfo = buildTransLogInfo(
                bizSerial,
                "TRANS_FAILED",
                ThirdPartyChannel.ALIPAY.toString(),
                "MERCHANT_456",
                TransResultStatus.FAILED
        );

        when(mulEntityDataShardingTableService.getByBizSerialRealChannelTransType(
                entityType, bizSerial, realChannel, TransType.USER_PAY))
                .thenReturn(transLogInfo);

        ArgumentCaptor<AppPayCallback> callbackCaptor = ArgumentCaptor.forClass(AppPayCallback.class);

        // Act
        appPayCallbackService.sendAppPayCallback(entityType, bizSerial, realChannel);

        // Assert
        verify(paymentProducer).sendAppPayCallback(callbackCaptor.capture());

        AppPayCallback callback = callbackCaptor.getValue();
        assertEquals(TransResultStatus.FAILED.name(), callback.getTransResult());
    }

    /**
     * 测试 EntityTypeEnum.SH 类型
     */
    @Test
    public void testSendAppPayCallback_EntityTypeSH() {
        // Arrange
        String bizSerial = "BIZ_SH_001";
        EntityTypeEnum entityType = EntityTypeEnum.SH;
        ThirdPartyChannel realChannel = ThirdPartyChannel.WEIXINPAY;

        TransLogInfo transLogInfo = buildTransLogInfo(
                bizSerial,
                "TRANS_SH_001",
                ThirdAppPayEnum.WeChat.toString(),
                "1111111111",
                TransResultStatus.SUCCESS
        );

        when(mulEntityDataShardingTableService.getByBizSerialRealChannelTransType(
                entityType, bizSerial, realChannel, TransType.USER_PAY))
                .thenReturn(transLogInfo);

        // Act
        appPayCallbackService.sendAppPayCallback(entityType, bizSerial, realChannel);

        // Assert
        verify(mulEntityDataShardingTableService).getByBizSerialRealChannelTransType(
                entityType, bizSerial, realChannel, TransType.USER_PAY);
        verify(paymentProducer).sendAppPayCallback(any());
    }

    /**
     * 测试 getSubChannel 逻辑 - 边界条件：null merchId
     */
    @Test
    public void testSendAppPayCallback_WeChatNullMerchId() {
        // Arrange
        String bizSerial = "BIZ_NULL_MERCH";
        EntityTypeEnum entityType = EntityTypeEnum.XD;
        ThirdPartyChannel realChannel = ThirdPartyChannel.WEIXINPAY;

        TransLogInfo transLogInfo = buildTransLogInfo(
                bizSerial,
                "TRANS_NULL_MERCH",
                ThirdAppPayEnum.WeChat.toString(),
                null, // merchId 为 null
                TransResultStatus.SUCCESS
        );

        when(mulEntityDataShardingTableService.getByBizSerialRealChannelTransType(
                entityType, bizSerial, realChannel, TransType.USER_PAY))
                .thenReturn(transLogInfo);

        ArgumentCaptor<AppPayCallback> callbackCaptor = ArgumentCaptor.forClass(AppPayCallback.class);

        // Act
        appPayCallbackService.sendAppPayCallback(entityType, bizSerial, realChannel);

        // Assert
        verify(paymentProducer).sendAppPayCallback(callbackCaptor.capture());

        AppPayCallback callback = callbackCaptor.getValue();
        // null merchId 不等于 SHUHE_WECHAT_MERCHANT_ID，应该返回 WeChatPay_null
        assertEquals(AppPayService.WE_CHAT_PAY_CHANNEL + "_null",
                callback.getPayPassBack().getSubAppPayChannel());
    }

    /**
     * 测试消息生产者抛出异常的场景
     * 注意：当前实现没有捕获异常，这个测试用于验证异常会向上抛出
     */
    @Test(expected = RuntimeException.class)
    public void testSendAppPayCallback_ProducerThrowsException() {
        // Arrange
        String bizSerial = "BIZ_EXCEPTION";
        EntityTypeEnum entityType = EntityTypeEnum.XD;
        ThirdPartyChannel realChannel = ThirdPartyChannel.ALIPAY;

        TransLogInfo transLogInfo = buildTransLogInfo(
                bizSerial,
                "TRANS_EXCEPTION",
                ThirdPartyChannel.ALIPAY.toString(),
                "MERCHANT_789",
                TransResultStatus.SUCCESS
        );

        when(mulEntityDataShardingTableService.getByBizSerialRealChannelTransType(
                entityType, bizSerial, realChannel, TransType.USER_PAY))
                .thenReturn(transLogInfo);

        doThrow(new RuntimeException("消息发送失败"))
                .when(paymentProducer).sendAppPayCallback(any(AppPayCallback.class));

        // Act - 应该抛出异常
        appPayCallbackService.sendAppPayCallback(entityType, bizSerial, realChannel);
    }

    /**
     * 测试多种支付渠道
     */
    @Test
    public void testSendAppPayCallback_MultipleChannels() {
        // Test for different ThirdAppPayEnum values
        String[] channels = {
                ThirdAppPayEnum.WeChat.toString(),
                ThirdPartyChannel.ALIPAY.toString()
        };

        for (String channel : channels) {
            // Arrange
            String bizSerial = "BIZ_" + channel;
            EntityTypeEnum entityType = EntityTypeEnum.XD;
            ThirdPartyChannel realChannel = ThirdPartyChannel.WEIXINPAY;

            TransLogInfo transLogInfo = buildTransLogInfo(
                    bizSerial,
                    "TRANS_" + channel,
                    channel,
                    "MERCHANT_123",
                    TransResultStatus.SUCCESS
            );

            when(mulEntityDataShardingTableService.getByBizSerialRealChannelTransType(
                    eq(entityType), eq(bizSerial), eq(realChannel), eq(TransType.USER_PAY)))
                    .thenReturn(transLogInfo);

            // Act
            appPayCallbackService.sendAppPayCallback(entityType, bizSerial, realChannel);

            // Assert
            verify(paymentProducer, atLeastOnce()).sendAppPayCallback(any(AppPayCallback.class));
        }
    }

    // ==================== Helper Methods ====================

    /**
     * 构建 TransLogInfo 测试数据
     */
    private TransLogInfo buildTransLogInfo(String bizSerial, String transSerial,
                                           String thirdPartyChannel, String merchId,
                                           TransResultStatus result) {
        TransLogInfo transLogInfo = new TransLogInfo();
        transLogInfo.setBizSerial(bizSerial);
        transLogInfo.setTransSerial(transSerial);
        transLogInfo.setResult(result);
        transLogInfo.setBizCode("TEST_BIZ_CODE");
        transLogInfo.setUid("TEST_UID_001");
        transLogInfo.setAmount(50000);
        transLogInfo.setThirdPartyChannel(thirdPartyChannel);
        transLogInfo.setMerchId(merchId);
        return transLogInfo;
    }
}
