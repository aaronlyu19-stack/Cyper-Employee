package cn.caijiajia.channelcoreapi.processor.credit.supplement;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.channelcoreapi.config.CreditConfig;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.processor.credit.CreditApplyContext;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * 授信补件身份证OCR处理器单元测试
 *
 * @author wangtaotao
 * @date 2025/12/9
 */
@RunWith(MockitoJUnitRunner.class)
public class CreditSupplementIdCardOcrProcessTest {

    private static final String TEST_CHANNEL = "ZHX";
    private static final String TEST_APPLY_SERIAL = "REQ202512090001";
    private static final String TEST_UID = "1234567890";
    private static final String TEST_CUID = "CUID123456";
    @InjectMocks
    private CreditSupplementIdCardOcrProcess creditSupplementIdCardOcrProcess;
    @Mock
    private CreditApplyService creditApplyService;
    @Mock
    private ProcessContext<CreditApplyContext> processContext;
    private CreditApplyContext creditApplyContext;
    private CreditApplyBO creditApplyBO;
    private CreditConfig creditConfig;

    @Before
    public void setUp() {
        // 初始化测试数据
        creditApplyBO = new CreditApplyBO();
        creditApplyBO.setChannel(TEST_CHANNEL);
        creditApplyBO.setApplySerial(TEST_APPLY_SERIAL);
        creditApplyBO.setUid(TEST_UID);
        creditApplyBO.setCuid(TEST_CUID);

        creditConfig = new CreditConfig();

        creditApplyContext = new CreditApplyContext();
        creditApplyContext.setCreditApplyBO(creditApplyBO);
        creditApplyContext.setCreditConfig(creditConfig);
        creditApplyContext.setChannel(TEST_CHANNEL);
        creditApplyContext.setApplySerial(TEST_APPLY_SERIAL);
    }

    /**
     * 测试正常执行场景 - 身份证OCR识别成功
     */
    @Test
    public void testProcessSuccess() {
        // Mock 身份证OCR识别成功
        doNothing().when(creditApplyService).identificationOcr(creditApplyBO, creditConfig);

        // 执行测试
        ProcessResult result = creditSupplementIdCardOcrProcess.process(processContext, creditApplyContext);

        // 验证结果
        assertNotNull(result);
        assertTrue(checkSuccess(result));

        // 验证 creditApplyService.identificationOcr 被调用了1次
        verify(creditApplyService, times(1)).identificationOcr(creditApplyBO, creditConfig);
    }

    /**
     * 测试getName方法
     */
    @Test
    public void testGetName() {
        // 执行测试
        String name = creditSupplementIdCardOcrProcess.getName();

        // 验证结果
        assertNotNull(name);
        assertEquals("授信补件身份证ocr", name);
    }

    /**
     * 测试context中没有CreditApplyBO的场景
     */
    @Test(expected = IllegalArgumentException.class)
    public void testProcessWithNullCreditApplyBO() {
        // 准备测试数据 - CreditApplyBO为null
        creditApplyContext.setCreditApplyBO(null);

        // 执行测试 - 应该抛出 IllegalArgumentException
        creditSupplementIdCardOcrProcess.process(processContext, creditApplyContext);
    }

    /**
     * 测试context为null的场景
     */
    @Test(expected = IllegalArgumentException.class)
    public void testProcessWithNullContext() {
        // 执行测试 - 应该抛出 IllegalArgumentException
        creditSupplementIdCardOcrProcess.process(processContext, null);
    }

    /**
     * 测试身份证OCR识别抛出异常场景
     */
    @Test(expected = RuntimeException.class)
    public void testProcessWithOcrException() {
        // Mock 身份证OCR识别抛出异常
        String errorMessage = "身份证OCR识别失败";
        doThrow(new RuntimeException(errorMessage))
                .when(creditApplyService).identificationOcr(creditApplyBO, creditConfig);

        // 执行测试 - 应该抛出异常
        creditSupplementIdCardOcrProcess.process(processContext, creditApplyContext);
    }

    /**
     * 测试CreditConfig为null的场景
     */
    @Test(expected = NullPointerException.class)
    public void testProcessWithNullCreditConfig() {
        // 准备测试数据 - CreditConfig为null
        creditApplyContext.setCreditConfig(null);

        // 执行测试 - 应该抛出 NullPointerException
        creditSupplementIdCardOcrProcess.process(processContext, creditApplyContext);
    }

    /**
     * 测试多次调用process方法的场景
     */
    @Test
    public void testProcessMultipleTimes() {
        // Mock 身份证OCR识别成功
        doNothing().when(creditApplyService).identificationOcr(creditApplyBO, creditConfig);

        // 执行测试 - 多次调用
        ProcessResult result1 = creditSupplementIdCardOcrProcess.process(processContext, creditApplyContext);
        ProcessResult result2 = creditSupplementIdCardOcrProcess.process(processContext, creditApplyContext);
        ProcessResult result3 = creditSupplementIdCardOcrProcess.process(processContext, creditApplyContext);

        // 验证结果
        assertNotNull(result1);
        assertTrue(checkSuccess(result1));
        assertNotNull(result2);
        assertTrue(checkSuccess(result2));
        assertNotNull(result3);
        assertTrue(checkSuccess(result3));

        // 验证 creditApplyService.identificationOcr 被调用了3次
        verify(creditApplyService, times(3)).identificationOcr(creditApplyBO, creditConfig);
    }

    /**
     * 测试不同渠道的场景
     */
    @Test
    public void testProcessWithDifferentChannels() {
        // Mock 身份证OCR识别成功
        doNothing().when(creditApplyService).identificationOcr(any(CreditApplyBO.class), any(CreditConfig.class));

        // 测试不同的渠道
        String[] channels = {"ZHX", "AQY", "PPD", "JINGDONG", "ZHONGAN"};
        for (String channel : channels) {
            // 准备测试数据
            CreditApplyBO testBO = new CreditApplyBO();
            testBO.setChannel(channel);
            testBO.setApplySerial("SERIAL_" + channel);
            testBO.setUid("UID_" + channel);

            CreditConfig testConfig = new CreditConfig();

            CreditApplyContext testContext = new CreditApplyContext();
            testContext.setCreditApplyBO(testBO);
            testContext.setCreditConfig(testConfig);
            testContext.setChannel(channel);
            testContext.setApplySerial("SERIAL_" + channel);

            // 执行测试
            ProcessResult result = creditSupplementIdCardOcrProcess.process(processContext, testContext);

            // 验证结果
            assertNotNull(result);
            assertTrue(checkSuccess(result));
        }

        // 验证 creditApplyService.identificationOcr 被调用了5次
        verify(creditApplyService, times(5)).identificationOcr(any(CreditApplyBO.class), any(CreditConfig.class));
    }

    /**
     * 测试并发调用场景
     */
    @Test
    public void testProcessConcurrently() throws InterruptedException {
        // Mock 身份证OCR识别成功
        doNothing().when(creditApplyService).identificationOcr(any(CreditApplyBO.class), any(CreditConfig.class));

        // 创建多个线程并发调用
        final int threadCount = 10;
        Thread[] threads = new Thread[threadCount];
        final ProcessResult[] results = new ProcessResult[threadCount];

        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                // 准备测试数据
                CreditApplyBO testBO = new CreditApplyBO();
                testBO.setChannel(TEST_CHANNEL);
                testBO.setApplySerial("SERIAL_" + index);
                testBO.setUid("UID_" + index);

                CreditConfig testConfig = new CreditConfig();

                CreditApplyContext testContext = new CreditApplyContext();
                testContext.setCreditApplyBO(testBO);
                testContext.setCreditConfig(testConfig);
                testContext.setChannel(TEST_CHANNEL);
                testContext.setApplySerial("SERIAL_" + index);

                // 执行测试
                results[index] = creditSupplementIdCardOcrProcess.process(processContext, testContext);
            });
            threads[i].start();
        }

        // 等待所有线程完成
        for (Thread thread : threads) {
            thread.join();
        }

        // 验证结果
        for (ProcessResult result : results) {
            assertNotNull(result);
            assertTrue(checkSuccess(result));
        }

        // 验证 creditApplyService.identificationOcr 被调用了threadCount次
        verify(creditApplyService, times(threadCount)).identificationOcr(any(CreditApplyBO.class), any(CreditConfig.class));
    }

    /**
     * 测试CreditApplyBO中字段为空的场景
     */
    @Test
    public void testProcessWithEmptyCreditApplyBO() {
        // 准备测试数据 - CreditApplyBO字段为空
        CreditApplyBO emptyBO = new CreditApplyBO();
        CreditConfig testConfig = new CreditConfig();

        CreditApplyContext testContext = new CreditApplyContext();
        testContext.setCreditApplyBO(emptyBO);
        testContext.setCreditConfig(testConfig);

        // Mock 身份证OCR识别成功
        doNothing().when(creditApplyService).identificationOcr(emptyBO, testConfig);

        // 执行测试
        ProcessResult result = creditSupplementIdCardOcrProcess.process(processContext, testContext);

        // 验证结果
        assertNotNull(result);
        assertTrue(checkSuccess(result));

        // 验证 creditApplyService.identificationOcr 被调用了1次
        verify(creditApplyService, times(1)).identificationOcr(emptyBO, testConfig);
    }

    /**
     * 测试process返回结果的完整性
     */
    @Test
    public void testProcessResultCompleteness() {
        // Mock 身份证OCR识别成功
        doNothing().when(creditApplyService).identificationOcr(creditApplyBO, creditConfig);

        // 执行测试
        ProcessResult result = creditSupplementIdCardOcrProcess.process(processContext, creditApplyContext);

        // 验证结果的完整性
        assertNotNull("ProcessResult should not be null", result);
        assertTrue("ProcessResult should be success", checkSuccess(result));
        assertNotNull("ProcessResult message should not be null", result.getMessage());
    }

    /**
     * 测试与父类BaseCreditSupplementProcess的集成
     */
    @Test
    public void testIntegrationWithBaseCreditSupplementProcess() {
        // Mock 身份证OCR识别成功
        doNothing().when(creditApplyService).identificationOcr(creditApplyBO, creditConfig);

        // 执行测试
        ProcessResult result = creditSupplementIdCardOcrProcess.process(processContext, creditApplyContext);

        // 验证结果 - 确保父类的loadCheck方法被正确调用
        assertNotNull(result);
        assertTrue(checkSuccess(result));

        // 验证CreditApplyContext中的BO和Config被正确设置
        assertNotNull(creditApplyContext.getCreditApplyBO());
        assertNotNull(creditApplyContext.getCreditConfig());
        assertEquals(TEST_CHANNEL, creditApplyContext.getChannel());
        assertEquals(TEST_APPLY_SERIAL, creditApplyContext.getApplySerial());
    }

    /**
     * 辅助方法：检查任务是否成功
     */
    private boolean checkSuccess(JobResult result) {
        return JobCodeMessages.SUCCESS_CODE.equals(result.getCode());
    }

    /**
     * 辅助方法：检查任务是否成功
     */
    private boolean checkSuccess(ProcessResult result) {
        return BizFlowStatus.SUCCESS.equals(result.getProcessExecStatus());
    }
}
