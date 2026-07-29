package cn.caijiajia.payment.service.refund.impl;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.req.RefundReq;
import cn.caijiajia.payment.common.resp.MerchPayResultResp;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayForm;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.service.base.BaseMockTest;
import cn.caijiajia.payment.service.common.PaymentTransService;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 退款服务实现类单元测试
 *
 * @author caijiajia
 * @date 2025/12/29
 */
public class RefundServiceImplTest extends BaseMockTest {

    @InjectMocks
    private RefundServiceImpl refundServiceImpl;

    @Mock
    private IPaymentTransRepository paymentTransRepository;

    @Mock
    private DistributedLock distributedLock;

    @Mock
    private PaymentTransService paymentTransService;

    /**
     * 测试退款 - 幂等控制，bizSerial已存在
     */
    @Test
    public void testRefund_DuplicateBizSerial_ThrowsException() {
        // 准备数据
        RefundReq refundReq = buildMockRefundReq();
        PaymentTrans existingTrans = new PaymentTrans();
        existingTrans.setId(1L);

        // mock
        when(paymentTransRepository.getByBizSerial(refundReq.getBizSerial(), TransType.USER_PAY))
                .thenReturn(Optional.of(existingTrans));

        // 执行并验证
        try {
            refundServiceImpl.refund(refundReq);
            Assert.fail("应该抛出 CjjServerException");
        } catch (CjjServerException e) {
            assertEquals(ErrorRspCodeEnum.DUPLICATE_BIZSERIAL_ERROR.getCode(), e.getCode());
            assertEquals(ErrorRspCodeEnum.DUPLICATE_BIZSERIAL_ERROR.getMsg(), e.getMessage());
        }

        // 验证方法调用
        verify(paymentTransRepository, times(1)).getByBizSerial(refundReq.getBizSerial(), TransType.USER_PAY);
    }

    /**
     * 测试退款 - 未找到原始交易，退转付
     */
    @Test
    public void testRefund_OriginTransNotFound_MerchPay() {
        // 准备数据
        RefundReq refundReq = buildMockRefundReq();
        TransResult transResult = buildMockTransResult(TransResultStatus.SUCCESS);

        // mock
        when(paymentTransRepository.getByBizSerial(refundReq.getBizSerial(), TransType.USER_PAY))
                .thenReturn(Optional.empty());
        when(paymentTransRepository.getByBizSerial(refundReq.getOriginBizSerial(), TransType.USER_PAY))
                .thenReturn(Optional.empty());
        when(paymentTransService.merchPay(any(MerchPayForm.class)))
                .thenReturn(transResult);

        // 执行
        MerchPayResultResp result = refundServiceImpl.refund(refundReq);

        // 验证
        assertNotNull(result);
        assertEquals(TransResultStatus.SUCCESS.name(), result.getTransResultStatus());

        // 验证调用了代付接口
        ArgumentCaptor<MerchPayForm> formCaptor = ArgumentCaptor.forClass(MerchPayForm.class);
        verify(paymentTransService, times(1)).merchPay(formCaptor.capture());
        MerchPayForm capturedForm = formCaptor.getValue();
        assertEquals(refundReq.getUid(), capturedForm.getUid());
        assertEquals(refundReq.getBizSerial(), capturedForm.getBizSerial());
        assertNull(capturedForm.getPayChannel()); // 退转付场景下payChannel为空
    }

    /**
     * 测试退款 - 卡号不匹配，退转付
     */
    @Test
    public void testRefund_CardNoNotMatch_MerchPay() {
        // 准备数据
        RefundReq refundReq = buildMockRefundReq();
        PaymentTrans originTrans = buildMockPaymentTrans();
        originTrans.setCardNo("6222000000000000"); // 不同的卡号
        TransResult transResult = buildMockTransResult(TransResultStatus.SUCCESS);

        // mock
        when(paymentTransRepository.getByBizSerial(refundReq.getBizSerial(), TransType.USER_PAY))
                .thenReturn(Optional.empty());
        when(paymentTransRepository.getByBizSerial(refundReq.getOriginBizSerial(), TransType.USER_PAY))
                .thenReturn(Optional.of(originTrans));
        when(paymentTransService.merchPay(any(MerchPayForm.class)))
                .thenReturn(transResult);

        // 执行
        MerchPayResultResp result = refundServiceImpl.refund(refundReq);

        // 验证
        assertNotNull(result);
        assertEquals(TransResultStatus.SUCCESS.name(), result.getTransResultStatus());

        // 验证调用了代付接口
        verify(paymentTransService, times(1)).merchPay(any(MerchPayForm.class));
    }

    /**
     * 测试退款 - 原始交易非成功态，抛出异常
     */
    @Test
    public void testRefund_OriginTransNotSuccess_ThrowsException() {
        // 准备数据
        RefundReq refundReq = buildMockRefundReq();
        PaymentTrans originTrans = buildMockPaymentTrans();
        originTrans.setResult(TransResultStatus.FAILED.name());

        // mock
        when(paymentTransRepository.getByBizSerial(refundReq.getBizSerial(), TransType.USER_PAY))
                .thenReturn(Optional.empty());
        when(paymentTransRepository.getByBizSerial(refundReq.getOriginBizSerial(), TransType.USER_PAY))
                .thenReturn(Optional.of(originTrans));

        // 执行并验证
        try {
            refundServiceImpl.refund(refundReq);
            Assert.fail("应该抛出 CjjServerException");
        } catch (CjjServerException e) {
            assertEquals(ErrorRspCodeEnum.PAYMENT_ORIGIN_TRANS_NOT_SUCCESS.getCode(), e.getCode());
            assertEquals(ErrorRspCodeEnum.PAYMENT_ORIGIN_TRANS_NOT_SUCCESS.getMsg(), e.getMessage());
        }
    }

    /**
     * 测试退款 - 退款金额超过原始金额，抛出异常
     */
    @Test
    public void testRefund_RefundAmountExceed_ThrowsException() {
        // 准备数据
        RefundReq refundReq = buildMockRefundReq();
        refundReq.setAmount(60000L); // 原始金额为100000，已退款50000，再退60000会超

        PaymentTrans originTrans = buildMockPaymentTrans();
        originTrans.setAmount(100000L);

        List<PaymentTransInfo> refundTransList = new ArrayList<>();
        PaymentTransInfo refundTrans = new PaymentTransInfo();
        refundTrans.setAmount(50000L);
        refundTrans.setResult(TransResultStatus.SUCCESS.name());
        refundTransList.add(refundTrans);

        // mock
        when(paymentTransRepository.getByBizSerial(refundReq.getBizSerial(), TransType.USER_PAY))
                .thenReturn(Optional.empty());
        when(paymentTransRepository.getByBizSerial(refundReq.getOriginBizSerial(), TransType.USER_PAY))
                .thenReturn(Optional.of(originTrans));
        doNothing().when(distributedLock).lock(anyString());
        doNothing().when(distributedLock).unlock(anyString());
        when(paymentTransRepository.getRefundTransList(anyString(), any(TransType.class), anyString()))
                .thenReturn(refundTransList);

        // 执行并验证
        try {
            refundServiceImpl.refund(refundReq);
            Assert.fail("应该抛出 CjjServerException");
        } catch (CjjServerException e) {
            assertEquals(ErrorRspCodeEnum.PAYMENT_REFUND_AMOUNT_EXCEED.getCode(), e.getCode());
            assertEquals(ErrorRspCodeEnum.PAYMENT_REFUND_AMOUNT_EXCEED.getMsg(), e.getMessage());
        } finally {
            verify(distributedLock, times(1)).unlock(anyString());
        }
    }

    /**
     * 测试退款 - 正常退款成功，无历史退款记录
     */
    @Test
    public void testRefund_Success_NoHistoryRefund() {
        // 准备数据
        RefundReq refundReq = buildMockRefundReq();
        PaymentTrans originTrans = buildMockPaymentTrans();
        TransResult transResult = buildMockTransResult(TransResultStatus.SUCCESS);

        // mock
        when(paymentTransRepository.getByBizSerial(refundReq.getBizSerial(), TransType.USER_PAY))
                .thenReturn(Optional.empty());
        when(paymentTransRepository.getByBizSerial(refundReq.getOriginBizSerial(), TransType.USER_PAY))
                .thenReturn(Optional.of(originTrans));
        doNothing().when(distributedLock).lock(anyString());
        doNothing().when(distributedLock).unlock(anyString());
        when(paymentTransRepository.getRefundTransList(anyString(), any(TransType.class), anyString()))
                .thenReturn(new ArrayList<>());
        when(paymentTransService.merchPay(any(MerchPayForm.class)))
                .thenReturn(transResult);

        // 执行
        MerchPayResultResp result = refundServiceImpl.refund(refundReq);

        // 验证
        assertNotNull(result);
        assertEquals(TransResultStatus.SUCCESS.name(), result.getTransResultStatus());

        // 验证调用了退款接口
        ArgumentCaptor<MerchPayForm> formCaptor = ArgumentCaptor.forClass(MerchPayForm.class);
        verify(paymentTransService, times(1)).merchPay(formCaptor.capture());
        MerchPayForm capturedForm = formCaptor.getValue();
        assertEquals(refundReq.getUid(), capturedForm.getUid());
        assertEquals(refundReq.getBizSerial(), capturedForm.getBizSerial());
        assertEquals(originTrans.getThirdPartyChannel(), capturedForm.getPayChannel());
        assertEquals(TransType.REFUND, capturedForm.getTransType());
        assertEquals(0, capturedForm.getRefundTransCount());

        // 验证释放了锁
        verify(distributedLock, times(1)).unlock(anyString());
    }

    /**
     * 测试退款 - 正常退款成功，有历史退款记录
     */
    @Test
    public void testRefund_Success_WithHistoryRefund() {
        // 准备数据
        RefundReq refundReq = buildMockRefundReq();
        refundReq.setAmount(30000L);

        PaymentTrans originTrans = buildMockPaymentTrans();
        originTrans.setAmount(100000L);

        List<PaymentTransInfo> refundTransList = new ArrayList<>();
        PaymentTransInfo refundTrans1 = new PaymentTransInfo();
        refundTrans1.setAmount(20000L);
        refundTrans1.setResult(TransResultStatus.SUCCESS.name());
        refundTransList.add(refundTrans1);

        PaymentTransInfo refundTrans2 = new PaymentTransInfo();
        refundTrans2.setAmount(10000L);
        refundTrans2.setResult(TransResultStatus.FAILED.name()); // 失败的不计入
        refundTransList.add(refundTrans2);

        TransResult transResult = buildMockTransResult(TransResultStatus.SUCCESS);

        // mock
        when(paymentTransRepository.getByBizSerial(refundReq.getBizSerial(), TransType.USER_PAY))
                .thenReturn(Optional.empty());
        when(paymentTransRepository.getByBizSerial(refundReq.getOriginBizSerial(), TransType.USER_PAY))
                .thenReturn(Optional.of(originTrans));
        doNothing().when(distributedLock).lock(anyString());
        doNothing().when(distributedLock).unlock(anyString());
        when(paymentTransRepository.getRefundTransList(anyString(), any(TransType.class), anyString()))
                .thenReturn(refundTransList);
        when(paymentTransService.merchPay(any(MerchPayForm.class)))
                .thenReturn(transResult);

        // 执行
        MerchPayResultResp result = refundServiceImpl.refund(refundReq);

        // 验证
        assertNotNull(result);
        assertEquals(TransResultStatus.SUCCESS.name(), result.getTransResultStatus());

        // 验证退款次数
        ArgumentCaptor<MerchPayForm> formCaptor = ArgumentCaptor.forClass(MerchPayForm.class);
        verify(paymentTransService, times(1)).merchPay(formCaptor.capture());
        MerchPayForm capturedForm = formCaptor.getValue();
        assertEquals(2, capturedForm.getRefundTransCount()); // 2次退款记录（包括失败的）

        // 验证释放了锁
        verify(distributedLock, times(1)).unlock(anyString());
    }

    /**
     * 测试退款 - 带RE_前缀的流水号，退卡号应该是原始卡号
     */
    @Test
    public void testRefund_WithRefundPrefix_OriginalCardNo() {
        // 准备数据
        RefundReq refundReq = buildMockRefundReq();
        PaymentTrans originTrans = buildMockPaymentTrans();
        TransResult transResult = buildMockTransResult(TransResultStatus.SUCCESS);
        transResult.setThirdPartySerial("RE_123456789"); // 带RE_前缀

        // mock
        when(paymentTransRepository.getByBizSerial(refundReq.getBizSerial(), TransType.USER_PAY))
                .thenReturn(Optional.empty());
        when(paymentTransRepository.getByBizSerial(refundReq.getOriginBizSerial(), TransType.USER_PAY))
                .thenReturn(Optional.of(originTrans));
        doNothing().when(distributedLock).lock(anyString());
        doNothing().when(distributedLock).unlock(anyString());
        when(paymentTransRepository.getRefundTransList(anyString(), any(TransType.class), anyString()))
                .thenReturn(new ArrayList<>());
        when(paymentTransService.merchPay(any(MerchPayForm.class)))
                .thenReturn(transResult);

        // 执行
        MerchPayResultResp result = refundServiceImpl.refund(refundReq);

        // 验证
        assertNotNull(result);
        assertEquals(originTrans.getCardNo(), result.getRefundCardNo()); // 应该返回原始卡号
    }

    /**
     * 测试退款 - 分布式锁异常时确保释放锁
     */
    @Test
    public void testRefund_LockException_EnsureUnlock() {
        // 准备数据
        RefundReq refundReq = buildMockRefundReq();
        PaymentTrans originTrans = buildMockPaymentTrans();

        // mock
        when(paymentTransRepository.getByBizSerial(refundReq.getBizSerial(), TransType.USER_PAY))
                .thenReturn(Optional.empty());
        when(paymentTransRepository.getByBizSerial(refundReq.getOriginBizSerial(), TransType.USER_PAY))
                .thenReturn(Optional.of(originTrans));
        doNothing().when(distributedLock).lock(anyString());
        doNothing().when(distributedLock).unlock(anyString());
        when(paymentTransRepository.getRefundTransList(anyString(), any(TransType.class), anyString()))
                .thenThrow(new RuntimeException("数据库异常"));

        // 执行并验证
        try {
            refundServiceImpl.refund(refundReq);
            Assert.fail("应该抛出异常");
        } catch (RuntimeException e) {
            assertEquals("数据库异常", e.getMessage());
        }

        // 验证即使抛异常也释放了锁
        verify(distributedLock, times(1)).unlock(anyString());
    }

    // ==================== 辅助方法 ====================

    /**
     * 构建Mock RefundReq
     */
    private RefundReq buildMockRefundReq() {
        RefundReq refundReq = new RefundReq();
        refundReq.setUid("test_uid_123");
        refundReq.setName("张三");
        refundReq.setBizSerial("REFUND_20251229_001");
        refundReq.setOriginBizSerial("PAY_20251228_001");
        refundReq.setCardNo("6217000000000001");
        refundReq.setAmount(50000L); // 500元
        refundReq.setBizCode("TEST_BIZ");
        refundReq.setTransactionChannelSource("APP");
        return refundReq;
    }

    /**
     * 构建Mock PaymentTrans
     */
    private PaymentTrans buildMockPaymentTrans() {
        PaymentTrans paymentTrans = new PaymentTrans();
        paymentTrans.setId(1L);
        paymentTrans.setUid("test_uid_123");
        paymentTrans.setCardNo("6217000000000001");
        paymentTrans.setAmount(100000L); // 1000元
        paymentTrans.setResult(TransResultStatus.SUCCESS.name());
        paymentTrans.setThirdPartyChannel("ALLINPAY");
        paymentTrans.setThirdPartyMerchId("MERCH_001");
        paymentTrans.setThirdPartyMerchDay(DateUtil.stringToDate("20251228"));
        paymentTrans.setThirdPartyMerchSerial("SERIAL_001");
        return paymentTrans;
    }

    /**
     * 构建Mock TransResult
     */
    private TransResult buildMockTransResult(TransResultStatus status) {
        TransResult transResult = new TransResult();
        transResult.setResult(status);
        transResult.setThirdPartySerial("THIRD_SERIAL_001");
        transResult.setMessage("交易成功");
        return transResult;
    }
}