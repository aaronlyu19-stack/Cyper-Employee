package cn.caijiajia.payment.service.common.recon.impl;

import cn.caijiajia.payment.common.enums.ReconResultStatus;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.domain.dto.TransShareLogInfo;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransShareLog;
import cn.caijiajia.payment.repository.manager.master.ITransShareLogRepository;
import cn.caijiajia.payment.service.base.BaseMockTest;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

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
 * UserPayDataRepairReconDiffDealServiceImpl单元测试
 *
 * 测试覆盖：
 * 1. repairTransShareLogData方法的各种场景
 *
 * @author gengzhuozhuo
 * @date 2026-01-05
 */
public class UserPayDataRepairReconDiffDealServiceImplTest extends BaseMockTest {

    @InjectMocks
    private UserPayDataRepairReconDiffDealServiceImpl userPayDataRepairReconDiffDealService;

    @Mock
    private ITransShareLogRepository transShareLogRepository;

    /**
     * 测试repairTransShareLogData：正常场景，存在分账日志需要更新
     * 预期：调用updateTransSerialMerchSerial方法，更新shareReconStatus为SUCCESS
     */
    @Test
    public void testRepairTransShareLogData_WithTransShareLogs() {
        // Arrange
        TransLog transLogDB = buildTransLog();
        PaymentTransInfo paymentTransInfoDB = buildPaymentTransInfo();
        List<TransShareLog> transShareLogList = buildTransShareLogList();

        when(transShareLogRepository.listByTransLogTransSerial(transLogDB.getTransSerial()))
                .thenReturn(transShareLogList);

        // Act
        userPayDataRepairReconDiffDealService.repairTransShareLogData(transLogDB, paymentTransInfoDB,any());

        // Assert
        // 验证查询分账日志被调用
        verify(transShareLogRepository, times(1)).listByTransLogTransSerial(transLogDB.getTransSerial());

        // 验证更新分账日志被调用
        ArgumentCaptor<TransShareLogInfo> captor = ArgumentCaptor.forClass(TransShareLogInfo.class);
        verify(transShareLogRepository, times(1)).updateTransSerialMerchSerial(
                captor.capture(),
                eq(transLogDB.getTransSerial()),
                eq(transLogDB.getMerchSerial())
        );

        // 验证更新参数
        TransShareLogInfo updatedInfo = captor.getValue();
        assertNotNull("更新对象不应为null", updatedInfo);
        assertEquals("shareReconStatus应为SUCCESS", ReconResultStatus.SUCCESS.name(), updatedInfo.getShareReconStatus());
    }

    /**
     * 测试repairTransShareLogData：分账日志列表为空
     * 预期：不调用updateTransSerialMerchSerial方法
     */
    @Test
    public void testRepairTransShareLogData_EmptyTransShareLogList() {
        // Arrange
        TransLog transLogDB = buildTransLog();
        PaymentTransInfo paymentTransInfoDB = buildPaymentTransInfo();

        when(transShareLogRepository.listByTransLogTransSerial(transLogDB.getTransSerial()))
                .thenReturn(new ArrayList<>());

        // Act
        userPayDataRepairReconDiffDealService.repairTransShareLogData(transLogDB, paymentTransInfoDB,any());

        // Assert
        // 验证查询分账日志被调用
        verify(transShareLogRepository, times(1)).listByTransLogTransSerial(transLogDB.getTransSerial());

        // 验证更新分账日��未被调用
        verify(transShareLogRepository, never()).updateTransSerialMerchSerial(
                any(TransShareLogInfo.class),
                anyString(),
                anyString()
        );
    }

    /**
     * 测试repairTransShareLogData：分账日志列表为null
     * 预期：不调用updateTransSerialMerchSerial方法
     */
    @Test
    public void testRepairTransShareLogData_NullTransShareLogList() {
        // Arrange
        TransLog transLogDB = buildTransLog();
        PaymentTransInfo paymentTransInfoDB = buildPaymentTransInfo();

        when(transShareLogRepository.listByTransLogTransSerial(transLogDB.getTransSerial()))
                .thenReturn(null);

        // Act
        userPayDataRepairReconDiffDealService.repairTransShareLogData(transLogDB, paymentTransInfoDB,any());

        // Assert
        // 验证查询分账日志被调用
        verify(transShareLogRepository, times(1)).listByTransLogTransSerial(transLogDB.getTransSerial());

        // 验证更新分账日志未被调用
        verify(transShareLogRepository, never()).updateTransSerialMerchSerial(
                any(TransShareLogInfo.class),
                anyString(),
                anyString()
        );
    }

    /**
     * 测试repairTransShareLogData：多条分账日志
     * 预期：调用updateTransSerialMerchSerial方法，批量更新
     */
    @Test
    public void testRepairTransShareLogData_MultipleTransShareLogs() {
        // Arrange
        TransLog transLogDB = buildTransLog();
        PaymentTransInfo paymentTransInfoDB = buildPaymentTransInfo();

        TransShareLog log1 = new TransShareLog();
        log1.setTransSerial("TRANS001");
        log1.setShareReconStatus("PENDING");

        TransShareLog log2 = new TransShareLog();
        log2.setTransSerial("TRANS001");
        log2.setShareReconStatus("PENDING");

        TransShareLog log3 = new TransShareLog();
        log3.setTransSerial("TRANS001");
        log3.setShareReconStatus("PENDING");

        List<TransShareLog> transShareLogList = Arrays.asList(log1, log2, log3);

        when(transShareLogRepository.listByTransLogTransSerial(transLogDB.getTransSerial()))
                .thenReturn(transShareLogList);

        // Act
        userPayDataRepairReconDiffDealService.repairTransShareLogData(transLogDB, paymentTransInfoDB,any());

        // Assert
        // 验证查询分账日志被调用
        verify(transShareLogRepository, times(1)).listByTransLogTransSerial(transLogDB.getTransSerial());

        // 验证更新分账日志被调用（批量更新，只调用一次）
        ArgumentCaptor<TransShareLogInfo> captor = ArgumentCaptor.forClass(TransShareLogInfo.class);
        verify(transShareLogRepository, times(1)).updateTransSerialMerchSerial(
                captor.capture(),
                eq(transLogDB.getTransSerial()),
                eq(transLogDB.getMerchSerial())
        );

        // 验证更新参数
        TransShareLogInfo updatedInfo = captor.getValue();
        assertNotNull("更新对象不应为null", updatedInfo);
        assertEquals("shareReconStatus应为SUCCESS", ReconResultStatus.SUCCESS.name(), updatedInfo.getShareReconStatus());
    }

    /**
     * 测试repairTransShareLogData：transLogDB的transSerial和merchSerial验证
     * 预期：使用正确的transSerial和merchSerial参数调用更新方法
     */
    @Test
    public void testRepairTransShareLogData_VerifyParameters() {
        // Arrange
        TransLog transLogDB = buildTransLog();
        transLogDB.setTransSerial("SPECIFIC_TRANS_SERIAL_123");
        transLogDB.setMerchSerial("SPECIFIC_MERCH_SERIAL_456");

        PaymentTransInfo paymentTransInfoDB = buildPaymentTransInfo();
        List<TransShareLog> transShareLogList = buildTransShareLogList();

        when(transShareLogRepository.listByTransLogTransSerial(transLogDB.getTransSerial()))
                .thenReturn(transShareLogList);

        // Act
        userPayDataRepairReconDiffDealService.repairTransShareLogData(transLogDB, paymentTransInfoDB,any());

        // Assert
        // 验证使用正确的transSerial查询
        verify(transShareLogRepository, times(1))
                .listByTransLogTransSerial("SPECIFIC_TRANS_SERIAL_123");

        // 验证使用正确的transSerial和merchSerial更新
        verify(transShareLogRepository, times(1)).updateTransSerialMerchSerial(
                any(TransShareLogInfo.class),
                eq("SPECIFIC_TRANS_SERIAL_123"),
                eq("SPECIFIC_MERCH_SERIAL_456")
        );
    }

    /**
     * 构建TransLog测试数据
     */
    private TransLog buildTransLog() {
        TransLog transLog = new TransLog();
        transLog.setTransSerial("TRANS001");
        transLog.setMerchSerial("MERCH001");
        transLog.setMerchId("MERCHID001");
        transLog.setMerchDate(new Date());
        transLog.setThirdPartyChannel("ALIPAY");
        transLog.setMessage("支付成功");
        return transLog;
    }

    /**
     * 构建PaymentTransInfo测试数据
     */
    private PaymentTransInfo buildPaymentTransInfo() {
        PaymentTransInfo paymentTransInfo = new PaymentTransInfo();
        paymentTransInfo.setOrderNo("ORDER001");
        paymentTransInfo.setAmount(10000L);
        return paymentTransInfo;
    }

    /**
     * 构建TransShareLog列表测试数据
     */
    private List<TransShareLog> buildTransShareLogList() {
        TransShareLog transShareLog = new TransShareLog();
        transShareLog.setTransSerial("TRANS001");
        transShareLog.setShareReconStatus("PENDING");
        return Collections.singletonList(transShareLog);
    }
}
