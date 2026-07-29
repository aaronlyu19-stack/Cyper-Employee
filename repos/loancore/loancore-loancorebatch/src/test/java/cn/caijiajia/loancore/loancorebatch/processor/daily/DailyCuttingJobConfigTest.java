package cn.caijiajia.loancore.loancorebatch.processor.daily;

import cn.caijiajia.loancore.common.type.GuaranteeType;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.loancorebatch.context.CutDayContext;
import cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.process.CutDayRouteProcessor;
import cn.caijiajia.loancore.springbatch.config.SpringBatchBeanUtil;
import cn.caijiajia.loancore.springbatch.data.ProcessData;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.support.CompositeItemProcessor;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * DailyCuttingJobConfig 单元测试
 * 测试日切作业配置的核心功能：
 * 1. 有担保和无担保订单使用不同的处理器链
 * 2. cutDayRouteProcessor能够正确路由订单到对应的处理器
 * 3. Bean配置的正确性
 *
 * @author zfl
 * @date 2026/01/10
 */
@RunWith(MockitoJUnitRunner.class)
public class DailyCuttingJobConfigTest {

    @InjectMocks
    private DailyCuttingJobConfig dailyCuttingJobConfig;

    @Mock
    private SpringBatchBeanUtil springBatchBeanUtil;

    private ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> loadCutDayDataProcess;
    private ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> acctingItemProcess;
    private ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> addTermExtDataProcess;
    private ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> outAccountItemProcess;
    private ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> shiftOverDueStageDataItemProcess;
    private ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> penaltyDataItemProcess;
    private ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> prepareCompensateProcess;
    private ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> prepareBuybackProcess;

    @Before
    public void setUp() {
        // 设置配置参数
        ReflectionTestUtils.setField(dailyCuttingJobConfig, "dailyRetryLimit", "3");
        ReflectionTestUtils.setField(dailyCuttingJobConfig, "dailyCommitInterval", "100");
        ReflectionTestUtils.setField(dailyCuttingJobConfig, "dailySkipLimit", "10");
        ReflectionTestUtils.setField(dailyCuttingJobConfig, "dailyPodSize", "1");
        ReflectionTestUtils.setField(dailyCuttingJobConfig, "dailyThreadSize", "1");

        // 创建Mock处理器
        loadCutDayDataProcess = mock(ItemProcessor.class);
        acctingItemProcess = mock(ItemProcessor.class);
        outAccountItemProcess = mock(ItemProcessor.class);
        shiftOverDueStageDataItemProcess = mock(ItemProcessor.class);
        penaltyDataItemProcess = mock(ItemProcessor.class);
        prepareCompensateProcess = mock(ItemProcessor.class);
        prepareBuybackProcess = mock(ItemProcessor.class);
    }

    /**
     * 测试场景：验证cutDayNoGuaranteeProcess Bean配置正确
     * 预期：返回的processor不为null
     */
    @Test
    public void testCutDayNoGuaranteeProcess_BeanConfiguration() {
        // 执行测试
        ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> processor =
                dailyCuttingJobConfig.cutDayNoGuaranteeProcess(
                        addTermExtDataProcess,
                        acctingItemProcess,
                        outAccountItemProcess);

        // 验证结果
        assertNotNull("cutDayNoGuaranteeProcess不应为null", processor);
    }

    /**
     * 测试场景：验证cutDayProcess Bean配置正确
     * 预期：返回的processor不为null
     */
    @Test
    public void testCutDayProcess_BeanConfiguration() {
        // 执行测试 - 根据新的方法签名，移除loadCutDayDataProcess参数
        ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> processor =
                dailyCuttingJobConfig.cutDayProcess(
                        acctingItemProcess,
                        outAccountItemProcess,
                        shiftOverDueStageDataItemProcess,
                        prepareCompensateProcess,
                        prepareBuybackProcess,
                        penaltyDataItemProcess);

        // 验证结果
        assertNotNull("cutDayProcess不应为null", processor);
    }

    /**
     * 测试场景：验证cutDayRouteProcess Bean配置正确
     * 预期：返回CompositeItemProcessor实例(包含loadCutDayDataProcess和CutDayRouteProcessor)
     */
    @Test
    public void testCutDayRouteProcess_BeanConfiguration() {
        // 准备测试数据 - 根据新的方法签名，需要3个参数
        ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> cutDayProcess = mock(ItemProcessor.class);
        ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> cutDayNoGuaranteeProcess = mock(ItemProcessor.class);

        // 执行测试
        ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> processor =
                dailyCuttingJobConfig.cutDayRouteProcess(loadCutDayDataProcess, cutDayProcess, cutDayNoGuaranteeProcess);

        // 验证结果
        assertNotNull("cutDayRouteProcess不应为null", processor);
        // 新的实现返回的是CompositeItemProcessor，包含loadCutDayDataProcess和CutDayRouteProcessor
        assertTrue("应返回CompositeItemProcessor实例", processor instanceof CompositeItemProcessor);
    }

    /**
     * 测试场景：验证路由处理器对无担保订单的处理
     * 预期：无担保订单只经过cutDayNoGuaranteeProcess处理
     */
    @Test
    public void testCutDayRouteProcess_UnsecuredOrder() throws Exception {
        // 准备测试数据
        CutDayContext unsecuredContext = createContext("BILL001", GuaranteeType.UNSECURED);
        ProcessData<CutDayContext, CutDayContext> inputData = createProcessData(unsecuredContext);

        ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> mockCutDayProcess = mock(ItemProcessor.class);
        ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> mockCutDayNoGuaranteeProcess = mock(ItemProcessor.class);

        // Mock返回值 - 模拟子处理器返回的ProcessData，其中writeDate字段包含处理后的context
        ProcessData<CutDayContext, CutDayContext> mockResult = new ProcessData<>();
        mockResult.setWriteDate(unsecuredContext);  // 模拟处理后的结果
        when(mockCutDayNoGuaranteeProcess.process(any())).thenReturn(mockResult);

        // 执行测试
        CutDayRouteProcessor processor = new CutDayRouteProcessor(mockCutDayProcess, mockCutDayNoGuaranteeProcess);
        ProcessData<CutDayContext, CutDayContext> result = processor.process(inputData);

        // 验证结果
        assertNotNull("结果不应为null", result);
        assertNotNull("写入数据不应为null", result.getWriteDate());
        assertEquals("写入数据应该与预期一致", unsecuredContext, result.getWriteDate());

        // 验证只调用了无担保处理器
        verify(mockCutDayNoGuaranteeProcess, times(1)).process(any());
        verify(mockCutDayProcess, never()).process(any());
    }

    /**
     * 测试场景：验证路由处理器对有担保订单的处理
     * 预期：有担保订单只经过cutDayProcess处理
     */
    @Test
    public void testCutDayRouteProcess_SecuredOrders() throws Exception {
        // 测试所有有担保类型
        GuaranteeType[] securedTypes = {
                GuaranteeType.INDEPENDENT,
                GuaranteeType.UNION,
                GuaranteeType.INDEPENDENT_B
        };

        for (GuaranteeType type : securedTypes) {
            // 准备测试数据
            CutDayContext securedContext = createContext("BILL_" + type.name(), type);
            ProcessData<CutDayContext, CutDayContext> inputData = createProcessData(securedContext);

            ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> mockCutDayProcess = mock(ItemProcessor.class);
            ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> mockCutDayNoGuaranteeProcess = mock(ItemProcessor.class);

            // Mock返回值 - 模拟子处理器返回的ProcessData
            ProcessData<CutDayContext, CutDayContext> mockResult = new ProcessData<>();
            mockResult.setWriteDate(securedContext);
            when(mockCutDayProcess.process(any())).thenReturn(mockResult);

            // 执行测试
            CutDayRouteProcessor processor = new CutDayRouteProcessor(mockCutDayProcess, mockCutDayNoGuaranteeProcess);
            ProcessData<CutDayContext, CutDayContext> result = processor.process(inputData);

            // 验证结果
            assertNotNull("结果不应为null: " + type, result);
            assertNotNull("写入数据不应为null: " + type, result.getWriteDate());
            assertEquals("写入数据应该与预期一致: " + type, securedContext, result.getWriteDate());

            // 验证只调用了有担保处理器
            verify(mockCutDayProcess, times(1)).process(any());
            verify(mockCutDayNoGuaranteeProcess, never()).process(any());
        }
    }

    /**
     * 测试场景：验证路由处理器处理null context
     * 预期：返回null
     */
    @Test
    public void testCutDayRouteProcess_NullContext() throws Exception {
        // 准备测试数据
        ProcessData<CutDayContext, CutDayContext> inputData = createProcessData(null);

        ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> mockCutDayProcess = mock(ItemProcessor.class);
        ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> mockCutDayNoGuaranteeProcess = mock(ItemProcessor.class);

        // 执行测试
        CutDayRouteProcessor processor = new CutDayRouteProcessor(mockCutDayProcess, mockCutDayNoGuaranteeProcess);
        ProcessData<CutDayContext, CutDayContext> result = processor.process(inputData);

        // 验证结果
        assertNotNull("ProcessData结果不应为null", result);
        assertNull("写入数据应为null", result.getWriteDate());

        // 验证没有调用任何处理器
        verify(mockCutDayProcess, never()).process(any());
        verify(mockCutDayNoGuaranteeProcess, never()).process(any());
    }

    /**
     * 测试场景：验证处理器处理LoanDO为null的订单
     * 预期：将其视为有担保订单处理（保守策略）
     */
    @Test
    public void testCutDayRouteProcess_NullLoanDO() throws Exception {
        // 准备测试数据 - LoanDO为null
        CutDayContext contextWithNullLoan = new CutDayContext();
        contextWithNullLoan.setLoanDO(null);
        ProcessData<CutDayContext, CutDayContext> inputData = createProcessData(contextWithNullLoan);

        ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> mockCutDayProcess = mock(ItemProcessor.class);
        ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> mockCutDayNoGuaranteeProcess = mock(ItemProcessor.class);

        // Mock返回值
        ProcessData<CutDayContext, CutDayContext> expectedResult = createProcessData(contextWithNullLoan);
        when(mockCutDayProcess.process(any())).thenReturn(expectedResult);

        // 执行测试
        CutDayRouteProcessor processor = new CutDayRouteProcessor(mockCutDayProcess, mockCutDayNoGuaranteeProcess);
        ProcessData<CutDayContext, CutDayContext> result = processor.process(inputData);

        // 验证结果
        assertNotNull("结果不应为null", result);

        // 验证被路由到有担保处理器（保守策略）
        verify(mockCutDayProcess, times(1)).process(any());
        verify(mockCutDayNoGuaranteeProcess, never()).process(any());
    }

    /**
     * 测试场景：验证处理器处理GuarType为null的订单
     * 预期：将其视为有担保订单处理（保守策略）
     */
    @Test
    public void testCutDayRouteProcess_NullGuarType() throws Exception {
        // 准备测试数据 - GuarType为null
        CutDayContext context = new CutDayContext();
        LoanDO loanDO = new LoanDO();
        loanDO.setBillNo("BILL999");
        loanDO.setGuarType(null);
        context.setLoanDO(loanDO);
        ProcessData<CutDayContext, CutDayContext> inputData = createProcessData(context);

        ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> mockCutDayProcess = mock(ItemProcessor.class);
        ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> mockCutDayNoGuaranteeProcess = mock(ItemProcessor.class);

        // Mock返回值
        ProcessData<CutDayContext, CutDayContext> expectedResult = createProcessData(context);
        when(mockCutDayProcess.process(any())).thenReturn(expectedResult);

        // 执行测试
        CutDayRouteProcessor processor = new CutDayRouteProcessor(mockCutDayProcess, mockCutDayNoGuaranteeProcess);
        ProcessData<CutDayContext, CutDayContext> result = processor.process(inputData);

        // 验证结果
        assertNotNull("结果不应为null", result);

        // ���证被路由到有担保处理器（保守策略）
        verify(mockCutDayProcess, times(1)).process(any());
        verify(mockCutDayNoGuaranteeProcess, never()).process(any());
    }

    /**
     * 测试场景：验证所有担保类型的路由逻辑
     * 预期：只有UNSECURED走无担保流程，其他都走有担保流程
     */
    @Test
    public void testCutDayRouteProcess_AllGuaranteeTypes() throws Exception {
        GuaranteeType[] allTypes = GuaranteeType.values();

        for (GuaranteeType type : allTypes) {
            // 准备测试数据
            CutDayContext context = createContext("BILL_" + type.name(), type);
            ProcessData<CutDayContext, CutDayContext> inputData = createProcessData(context);

            ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> mockCutDayProcess = mock(ItemProcessor.class);
            ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> mockCutDayNoGuaranteeProcess = mock(ItemProcessor.class);

            // Mock返回值
            ProcessData<CutDayContext, CutDayContext> expectedResult = createProcessData(context);
            when(mockCutDayProcess.process(any())).thenReturn(expectedResult);
            when(mockCutDayNoGuaranteeProcess.process(any())).thenReturn(expectedResult);

            // 执行测试
            CutDayRouteProcessor processor = new CutDayRouteProcessor(mockCutDayProcess, mockCutDayNoGuaranteeProcess);
            ProcessData<CutDayContext, CutDayContext> result = processor.process(inputData);

            // 验证结果
            assertNotNull("结果不应为null: " + type, result);

            if (type == GuaranteeType.UNSECURED) {
                // 无担保订单应该走无担保流程
                verify(mockCutDayNoGuaranteeProcess, times(1)).process(any());
                verify(mockCutDayProcess, never()).process(any());
            } else {
                // 有担保订单应该走有担保流程
                verify(mockCutDayProcess, times(1)).process(any());
                verify(mockCutDayNoGuaranteeProcess, never()).process(any());
            }
        }
    }

    /**
     * 测试场景：验证处理器返回null时的处理
     * 预期：最终结果的写入数据为null
     */
    @Test
    public void testCutDayRouteProcess_ProcessorReturnsNull() throws Exception {
        // 准备测试数据
        CutDayContext unsecuredContext = createContext("BILL001", GuaranteeType.UNSECURED);
        ProcessData<CutDayContext, CutDayContext> inputData = createProcessData(unsecuredContext);

        ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> mockCutDayProcess = mock(ItemProcessor.class);
        ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> mockCutDayNoGuaranteeProcess = mock(ItemProcessor.class);

        // Mock返回null
        when(mockCutDayNoGuaranteeProcess.process(any())).thenReturn(null);

        // 执行测试
        CutDayRouteProcessor processor = new CutDayRouteProcessor(mockCutDayProcess, mockCutDayNoGuaranteeProcess);
        ProcessData<CutDayContext, CutDayContext> result = processor.process(inputData);

        // 验证结果
        assertNotNull("ProcessData结果不应为null", result);
        assertNull("写入数据应为null", result.getWriteDate());
    }

    /**
     * 测试场景：验证处理器抛出异常时的处理
     * 预期：异常被包装为RuntimeException向上抛出
     */
    @Test(expected = RuntimeException.class)
    public void testCutDayRouteProcess_ProcessorThrowsException() throws Exception {
        // 准备测试数据
        CutDayContext unsecuredContext = createContext("BILL001", GuaranteeType.UNSECURED);
        ProcessData<CutDayContext, CutDayContext> inputData = createProcessData(unsecuredContext);

        ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> mockCutDayProcess = mock(ItemProcessor.class);
        ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> mockCutDayNoGuaranteeProcess = mock(ItemProcessor.class);

        // Mock抛出异常
        when(mockCutDayNoGuaranteeProcess.process(any())).thenThrow(new Exception("测试异常"));

        // 执行测试 - 应该抛出RuntimeException
        CutDayRouteProcessor processor = new CutDayRouteProcessor(mockCutDayProcess, mockCutDayNoGuaranteeProcess);
        processor.process(inputData);
    }

    /**
     * 测试场景：验证ProcessData的属性被正确传递
     * 预期：输入的ProcessData属性（如position, batchJobDateId等）被保留
     */
    @Test
    public void testCutDayRouteProcess_ProcessDataAttributesPreserved() throws Exception {
        // 准备测试数据
        CutDayContext unsecuredContext = createContext("BILL001", GuaranteeType.UNSECURED);
        ProcessData<CutDayContext, CutDayContext> inputData = createProcessData(unsecuredContext);

        ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> mockCutDayProcess = mock(ItemProcessor.class);
        ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> mockCutDayNoGuaranteeProcess = mock(ItemProcessor.class);

        // 使用ArgumentCaptor捕获传递给processor的参数
        ArgumentCaptor<ProcessData> captor = ArgumentCaptor.forClass(ProcessData.class);
        ProcessData<CutDayContext, CutDayContext> expectedResult = createProcessData(unsecuredContext);
        when(mockCutDayNoGuaranteeProcess.process(captor.capture())).thenReturn(expectedResult);

        // 执行测试
        CutDayRouteProcessor processor = new CutDayRouteProcessor(mockCutDayProcess, mockCutDayNoGuaranteeProcess);
        processor.process(inputData);

        // 验证传递给processor的ProcessData包含了正确的readData
        ProcessData<CutDayContext, CutDayContext> capturedData = captor.getValue();
        assertNotNull("捕获的ProcessData不应为null", capturedData);
        assertEquals("readData应该与输入一致", unsecuredContext, capturedData.getReadData());
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建测试用的CutDayContext
     *
     * @param billNo        借据号
     * @param guaranteeType 担保类型
     * @return CutDayContext
     */
    private CutDayContext createContext(String billNo, GuaranteeType guaranteeType) {
        CutDayContext context = new CutDayContext();
        LoanDO loanDO = new LoanDO();
        loanDO.setBillNo(billNo);
        loanDO.setGuarType(guaranteeType);
        context.setLoanDO(loanDO);
        return context;
    }

    /**
     * 创建测试用的ProcessData
     *
     * @param context CutDayContext
     * @return ProcessData
     */
    private ProcessData<CutDayContext, CutDayContext> createProcessData(CutDayContext context) {
        ProcessData<CutDayContext, CutDayContext> processData = new ProcessData<>();
        processData.setReadData(context);
        return processData;
    }
}
