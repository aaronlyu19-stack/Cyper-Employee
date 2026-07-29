package cn.caijiajia.payment.service.common.recon.impl;

import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.recon.ReconDiffDealInput;
import cn.caijiajia.payment.domain.bo.common.recon.ReconDiffDealOutput;
import cn.caijiajia.payment.domain.bo.common.recon.ReconDiffDetailBo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayApplyInput;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.service.base.BaseMockTest;
import cn.caijiajia.payment.service.common.ITransService;
import cn.caijiajia.payment.service.merchpay.IMerchPayService;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * UserPayRefundReconDiffDealServiceImpl单元测试
 *
 * 测试覆盖：
 * 1. validateRefundPreCheck方法的各种场景
 * 2. diffRepair方法的主流程
 *
 * @author gengzhuozhuo
 * @date 2025-12-30
 */
public class UserPayRefundReconDiffDealServiceImplTest extends BaseMockTest {

    @InjectMocks
    private UserPayRefundReconDiffDealServiceImpl userPayRefundReconDiffDealService;

    @Mock
    private ITransService transService;

    @Mock
    private IPaymentTransRepository paymentTransRepository;

    @Mock
    private IMerchPayService merchPayService;

    @Mock
    private DistributedLock distributedLock;

    /**
     * 测试diffRepair：输入参数为空的场景
     * 预期：返回noRepair
     */
    @Test
    public void testDiffRepair_EmptyReconDiffDetailBoList() {
        // Arrange
        ReconDiffDealInput input = new ReconDiffDealInput();
        input.setReconDiffDetailBoList(new ArrayList<>());
        input.setTransType(TransType.USER_PAY);

        // Act
        ReconDiffDealOutput result = userPayRefundReconDiffDealService.diffRepair(input);

        // Assert
        assertNotNull("结果不应为null", result);
        assertEquals("空列表应返回noRepair", TransResultStatus.SUCCESS, result.getTransResultStatus());
        assertEquals("返回描述应为'无需修复'", "无需修复", result.getDesc());
    }

    /**
     * 测试diffRepair：TransType不是USER_PAY的场景
     * 预期：返回noRepair
     */
    @Test
    public void testDiffRepair_TransTypeNotUserPay() {
        // Arrange
        ReconDiffDealInput input = new ReconDiffDealInput();
        input.setReconDiffDetailBoList(Arrays.asList(buildReconDiffDetailBo()));
        input.setTransType(TransType.MERCH_PAY);

        // Act
        ReconDiffDealOutput result = userPayRefundReconDiffDealService.diffRepair(input);

        // Assert
        assertNotNull("结果不应为null", result);
        assertEquals("TransType不是USER_PAY应返回noRepair", TransResultStatus.SUCCESS, result.getTransResultStatus());
        assertEquals("返回描述应为'无需修复'", "无需修复", result.getDesc());
    }

    /**
     * 测试diffRepair：校验通过，已退款金额等于代收金额的场景
     * 预期：不调用merchPayService.apply
     */
    @Test
    public void testDiffRepair_RefundAmountEqualsUserPayAmount() {
        // Arrange
        ReconDiffDealInput input = buildReconDiffDealInput();
        TransLogInfo transLogInfo = buildTransLogInfo(TransResultStatus.FAILED, "true");
        PaymentTransInfo userPayTrans = buildPaymentTransInfo();
        userPayTrans.setAmount(10000L); // 代收金额100元

        // 已退款金额100元（等于代收金额）
        PaymentTransInfo refundTrans = new PaymentTransInfo();
        refundTrans.setAmount(10000L);
        refundTrans.setResult(TransResultStatus.SUCCESS.name());

        when(transService.getMerchSerialChannelTransType(anyString(), any(ThirdPartyChannel.class), any(TransType.class)))
                .thenReturn(transLogInfo);
        when(paymentTransRepository.getByThirdPartyMerchSerial(anyString(), any(TransType.class)))
                .thenReturn(Optional.of(userPayTrans));
        when(paymentTransRepository.listByLikeBizSerialTransType(anyString(), eq(TransType.MERCH_PAY)))
                .thenReturn(Arrays.asList(refundTrans));

        // Act
        ReconDiffDealOutput result = userPayRefundReconDiffDealService.diffRepair(input);

        // Assert
        assertNotNull(result);
        // 验证没有调用退款申请
        verify(merchPayService, never()).apply(any(MerchPayApplyInput.class));
        // 验证释放了锁
        verify(distributedLock, times(1)).unlock(anyString());
    }

    /**
     * 测试diffRepair：发生异常的场景
     * 预期：捕获异常，释放锁
     */
    @Test
    public void testDiffRepair_ExceptionThrown() {
        // Arrange
        ReconDiffDealInput input = buildReconDiffDealInput();

        when(transService.getMerchSerialChannelTransType(anyString(), any(ThirdPartyChannel.class), any(TransType.class)))
                .thenThrow(new RuntimeException("模拟异常"));

        // Act
        ReconDiffDealOutput result = userPayRefundReconDiffDealService.diffRepair(input);

        // Assert
        assertNotNull(result);
        // 验证没有调用退款申请
        verify(merchPayService, never()).apply(any(MerchPayApplyInput.class));
        // 验证释放了锁
        verify(distributedLock, times(1)).unlock(anyString());
    }

    /**
     * 构建TransLogInfo测试数据
     */
    private TransLogInfo buildTransLogInfo(TransResultStatus status, String reconDiffRepairFlag) {
        TransLogInfo transLogInfo = new TransLogInfo();
        transLogInfo.setResult(status);
        transLogInfo.setBizSerial("BIZ123456");

        JSONObject extend = new JSONObject();
        extend.put(TransLogInfo.EXTEND_KEY_PAY_RECON_DIFF_REPAIR_FLAG, reconDiffRepairFlag);
        transLogInfo.setExtend(extend);

        return transLogInfo;
    }

    /**
     * 构建PaymentTransInfo测试数据
     */
    private PaymentTransInfo buildPaymentTransInfo() {
        PaymentTransInfo paymentTransInfo = new PaymentTransInfo();
        paymentTransInfo.setResult(TransResultStatus.FAILED.name());
        paymentTransInfo.setAmount(10000L); // 100元
        paymentTransInfo.setBizSerial("BIZ123456");
        paymentTransInfo.setThirdPartyMerchSerial("MERCH123");
        paymentTransInfo.setUid("UID123");
        paymentTransInfo.setName("张三");
        paymentTransInfo.setCertificateNo("110101199001011234");
        paymentTransInfo.setCardNo("6222021234567890");

        // 设置extend
        PaymentTransInfo.Extend extend = new PaymentTransInfo.Extend();
        extend.setReconDiffRepairFlag(true);
        paymentTransInfo.setExtend(extend);

        return paymentTransInfo;
    }

    /**
     * 构建ReconDiffDetailBo测试数据
     */
    private ReconDiffDetailBo buildReconDiffDetailBo() {
        ReconDiffDetailBo reconDiffDetailBo = new ReconDiffDetailBo();
        reconDiffDetailBo.setMerchSerial("MERCH123");
        reconDiffDetailBo.setThirdPartyChannel(ThirdPartyChannel.ALIPAY);
        reconDiffDetailBo.setChannelAmount(5000L); // 50元
        reconDiffDetailBo.setDiffReason("对账差异修复");
        return reconDiffDetailBo;
    }

    /**
     * 构建ReconDiffDealInput测试数据
     */
    private ReconDiffDealInput buildReconDiffDealInput() {
        ReconDiffDealInput input = new ReconDiffDealInput();
        input.setReconDiffDetailBoList(Arrays.asList(buildReconDiffDetailBo()));
        input.setTransType(TransType.USER_PAY);
        return input;
    }
}
