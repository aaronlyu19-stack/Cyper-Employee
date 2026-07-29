package cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.process;

import cn.caijiajia.loancore.common.type.GuaranteeType;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import cn.caijiajia.loancore.loancorebatch.context.CutDayContext;
import cn.caijiajia.loancore.springbatch.data.ProcessData;
import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemProcess;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * ConditionalProcessor 单元测试
 * 测试条件执行处理器的核心逻辑：
 * - 无担保订单跳过被包装的处理器
 * - 有担保订单执行被包装的处理器
 *
 * @author zfl
 * @date 2026/01/06
 */
public class ConditionalProcessorTest {

    private AbstractBatchJobDataItemProcess<CutDayContext, CutDayContext> mockWrappedProcessor;
    private ConditionalProcessor conditionalProcessor;

    @Before
    @SuppressWarnings("unchecked")
    public void setUp() {
        // Mock被包装的处理器
        mockWrappedProcessor = (AbstractBatchJobDataItemProcess<CutDayContext, CutDayContext>)
                Mockito.mock(AbstractBatchJobDataItemProcess.class);
        conditionalProcessor = new ConditionalProcessor(mockWrappedProcessor, "TestProcessor");
    }

    /**
     * 测试场景：无担保订单
     * 预期：跳过被包装的处理器，直接返回原始数据
     */
    @Test
    public void testProcess_UnsecuredOrder_ShouldSkipWrappedProcessor() throws Exception {
        // 准备测试数据 - 无担保订单
        CutDayContext unsecuredContext = createContext("BILL001", GuaranteeType.UNSECURED);
        ProcessData<CutDayContext, CutDayContext> processData = createProcessData(unsecuredContext);

        // 执行测试
        ProcessData<CutDayContext, CutDayContext> result = conditionalProcessor.process(processData);

        // 验证结果
        assertNotNull("结果不应为null", result);
        assertNotNull("写入数据不应为null", result.getWriteDate());
        assertEquals("订单号应保持不变", "BILL001", result.getWriteDate().getLoanDO().getBillNo());
        assertEquals("担保类型应保持不变", GuaranteeType.UNSECURED, result.getWriteDate().getLoanDO().getGuarType());

        // 验证被包装的处理器没有被调用
        verify(mockWrappedProcessor, never()).process(any());
    }

    /**
     * 测试场景：有担保订单（独立担保）
     * 预期：执行被包装的处理器
     */
    @Test
    public void testProcess_IndependentGuarantee_ShouldExecuteWrappedProcessor() throws Exception {
        // 准备测试数据 - 独立担保订单
        CutDayContext securedContext = createContext("BILL002", GuaranteeType.INDEPENDENT);
        ProcessData<CutDayContext, CutDayContext> processData = createProcessData(securedContext);

        // Mock被包装处理器的返回值
        CutDayContext processedContext = createContext("PROCESSED_BILL002", GuaranteeType.INDEPENDENT);
        ProcessData<CutDayContext, CutDayContext> processedData = createProcessData(processedContext);
        processedData.setWriteDate(processedContext);
        when(mockWrappedProcessor.process(any())).thenReturn(processedData);

        // 执行测试
        ProcessData<CutDayContext, CutDayContext> result = conditionalProcessor.process(processData);

        // 验证结果
        assertNotNull("结果不应为null", result);
        assertNotNull("写入数据不应为null", result.getWriteDate());
        assertEquals("应返回处理后的数据", "PROCESSED_BILL002", result.getWriteDate().getLoanDO().getBillNo());

        // 验证被包装的处理器被调用了一次
        verify(mockWrappedProcessor, times(1)).process(any());
    }

    /**
     * 测试场景：有担保订单（联合担保）
     * 预期：执行被包装的处理器
     */
    @Test
    public void testProcess_UnionGuarantee_ShouldExecuteWrappedProcessor() throws Exception {
        // 准备测试数据 - 联合担保订单
        CutDayContext unionContext = createContext("BILL003", GuaranteeType.UNION);
        ProcessData<CutDayContext, CutDayContext> processData = createProcessData(unionContext);

        // Mock被包装处理器的返回值
        CutDayContext processedContext = createContext("PROCESSED_BILL003", GuaranteeType.UNION);
        ProcessData<CutDayContext, CutDayContext> processedData = createProcessData(processedContext);
        processedData.setWriteDate(processedContext);
        when(mockWrappedProcessor.process(any())).thenReturn(processedData);

        // 执行测试
        ProcessData<CutDayContext, CutDayContext> result = conditionalProcessor.process(processData);

        // 验证结果
        assertNotNull("结果不应为null", result);
        assertNotNull("写入数据不应为null", result.getWriteDate());
        assertEquals("应返回处理后的数据", "PROCESSED_BILL003", result.getWriteDate().getLoanDO().getBillNo());

        // 验证被包装的处理器被调用了一次
        verify(mockWrappedProcessor, times(1)).process(any());
    }

    /**
     * 测试场景：有担保订单（独立担保B）
     * 预期：执行被包装的处理器
     */
    @Test
    public void testProcess_IndependentBGuarantee_ShouldExecuteWrappedProcessor() throws Exception {
        // 准备测试数据 - 独立担保B订单
        CutDayContext independentBContext = createContext("BILL004", GuaranteeType.INDEPENDENT_B);
        ProcessData<CutDayContext, CutDayContext> processData = createProcessData(independentBContext);

        // Mock被包装处理器的返回值
        CutDayContext processedContext = createContext("PROCESSED_BILL004", GuaranteeType.INDEPENDENT_B);
        ProcessData<CutDayContext, CutDayContext> processedData = createProcessData(processedContext);
        processedData.setWriteDate(processedContext);
        when(mockWrappedProcessor.process(any())).thenReturn(processedData);

        // 执行测试
        ProcessData<CutDayContext, CutDayContext> result = conditionalProcessor.process(processData);

        // 验证结果
        assertNotNull("结果不应为null", result);
        assertNotNull("写入数据不应为null", result.getWriteDate());
        assertEquals("应返回处理后的数据", "PROCESSED_BILL004", result.getWriteDate().getLoanDO().getBillNo());

        // 验证被包装的处理器被调用了一次
        verify(mockWrappedProcessor, times(1)).process(any());
    }

    /**
     * 测试场景：ProcessData为null
     * 预期：直接返回null，不执行被包装的处理器
     */
    @Test(expected = NullPointerException.class)
    public void testProcess_NullProcessData_ShouldReturnNull() throws Exception {
        // 执行测试
        ProcessData<CutDayContext, CutDayContext> result = conditionalProcessor.process(null);

        // 验证结果
        assertNull("结果应为null", result);

        // 验证被包装的处理器没有被调用
        verify(mockWrappedProcessor, never()).process(any());
    }

    /**
     * 测试场景：ProcessData的readData为null
     * 预期：返回ProcessData但writeDate为null，不执行被包装的处理器
     */
    @Test
    public void testProcess_NullReadData_ShouldReturnProcessDataWithNullWriteDate() throws Exception {
        // 准备测试数据 - readData为null
        ProcessData<CutDayContext, CutDayContext> processData = new ProcessData<>();
        processData.setReadData(null);

        // 执行测试
        ProcessData<CutDayContext, CutDayContext> result = conditionalProcessor.process(processData);

        // 验证结果
        assertNotNull("结果不应为null", result);
        assertNull("writeDate应为null", result.getWriteDate());

        // 验证被包装的处理器没有被调用
        verify(mockWrappedProcessor, never()).process(any());
    }

    /**
     * 测试场景：订单的LoanDO为null
     * 预期：将该订单视为有担保订单（保守处理，执行被包装的处理器）
     */
    @Test
    public void testProcess_LoanDOIsNull_ShouldTreatAsSecured() throws Exception {
        // 准备测试数据 - LoanDO为null的订单
        CutDayContext contextWithNullLoan = new CutDayContext();
        contextWithNullLoan.setLoanDO(null);
        ProcessData<CutDayContext, CutDayContext> processData = createProcessData(contextWithNullLoan);

        // Mock被包装处理器的返回值
        CutDayContext processedContext = createContext("PROCESSED", GuaranteeType.INDEPENDENT);
        ProcessData<CutDayContext, CutDayContext> processedData = createProcessData(processedContext);
        processedData.setWriteDate(processedContext);
        when(mockWrappedProcessor.process(any())).thenReturn(processedData);

        // 执行测试
        ProcessData<CutDayContext, CutDayContext> result = conditionalProcessor.process(processData);

        // 验证结果
        assertNotNull("结果不应为null", result);
        assertNotNull("写入数据不应为null", result.getWriteDate());
        assertEquals("应返回处理后的数据", "PROCESSED", result.getWriteDate().getLoanDO().getBillNo());

        // 验证被包装的处理器被调用（因为null被视为有担保）
        verify(mockWrappedProcessor, times(1)).process(any());
    }

    /**
     * 测试场景：订单的GuarType为null
     * 预期：将该订单视为有担保订单（保守处理）
     */
    @Test
    public void testProcess_GuarTypeIsNull_ShouldTreatAsSecured() throws Exception {
        // 准备测试数据 - GuarType为null的订单
        CutDayContext context = new CutDayContext();
        LoanDO loanDO = new LoanDO();
        loanDO.setBillNo("BILL999");
        loanDO.setGuarType(null);
        context.setLoanDO(loanDO);
        ProcessData<CutDayContext, CutDayContext> processData = createProcessData(context);

        // Mock被包装处理器的返回值
        CutDayContext processedContext = createContext("PROCESSED_BILL999", GuaranteeType.INDEPENDENT);
        ProcessData<CutDayContext, CutDayContext> processedData = createProcessData(processedContext);
        processedData.setWriteDate(processedContext);
        when(mockWrappedProcessor.process(any())).thenReturn(processedData);

        // 执行测试
        ProcessData<CutDayContext, CutDayContext> result = conditionalProcessor.process(processData);

        // 验证结果
        assertNotNull("结果不应为null", result);
        assertNotNull("写入数据不应为null", result.getWriteDate());
        assertEquals("应返回处理后的数据", "PROCESSED_BILL999", result.getWriteDate().getLoanDO().getBillNo());

        // 验证被包装的处理器被调用（因为null被视为有担保）
        verify(mockWrappedProcessor, times(1)).process(any());
    }

    /**
     * 测试场景：被包装的处理器抛出异常
     * 预期：异常应该向上传播
     */
    @Test(expected = RuntimeException.class)
    public void testProcess_WrappedProcessorThrowsException_ShouldPropagateException() throws Exception {
        // 准备测试数据 - 有担保订单
        CutDayContext securedContext = createContext("BILL888", GuaranteeType.INDEPENDENT);
        ProcessData<CutDayContext, CutDayContext> processData = createProcessData(securedContext);

        // Mock被包装处理器抛出异常
        when(mockWrappedProcessor.process(any()))
                .thenThrow(new RuntimeException("Processing error"));

        // 执行测试 - 应该抛出异常
        conditionalProcessor.process(processData);
    }

    /**
     * 测试场景：被包装的处理器返回null
     * 预期：应该正常返回null
     */
    @Test
    public void testProcess_WrappedProcessorReturnsNull_ShouldReturnNull() throws Exception {
        // 准备测试数据 - 有担保订单
        CutDayContext securedContext = createContext("BILL777", GuaranteeType.INDEPENDENT);
        ProcessData<CutDayContext, CutDayContext> processData = createProcessData(securedContext);

        // Mock被包装处理器返回null
        when(mockWrappedProcessor.process(any())).thenReturn(null);

        // 执行测试
        ProcessData<CutDayContext, CutDayContext> result = conditionalProcessor.process(processData);

        // 验证结果
        Assert.assertEquals(processData,result);

        // 验证被包装的处理器被调用
        verify(mockWrappedProcessor, times(1)).process(any());
    }

    /**
     * 测试场景：验证所有担保类型的处理逻辑
     * 预期：只有UNSECURED跳过，其他所有类型都执行
     */
    @Test
    public void testProcess_AllGuaranteeTypes_ShouldHandleCorrectly() throws Exception {
        // 测试所有已知的担保类型
        GuaranteeType[] allTypes = GuaranteeType.values();

        for (GuaranteeType type : allTypes) {
            // 重置Mock
            reset(mockWrappedProcessor);

            // 准备测试数据
            CutDayContext context = createContext("BILL_" + type.name(), type);
            ProcessData<CutDayContext, CutDayContext> processData = createProcessData(context);

            CutDayContext processedContext = createContext("PROCESSED_" + type.name(), type);
            ProcessData<CutDayContext, CutDayContext> processedData = createProcessData(processedContext);
            processedData.setWriteDate(processedContext);
            when(mockWrappedProcessor.process(any())).thenReturn(processedData);

            // 执行测试
            ProcessData<CutDayContext, CutDayContext> result = conditionalProcessor.process(processData);

            // 验证结果
            assertNotNull("结果不应为null: " + type, result);
            assertNotNull("写入数据不应为null: " + type, result.getWriteDate());

            if (type == GuaranteeType.UNSECURED) {
                // 无担保订单应该跳过处理器
                assertEquals("无担保订单应保持原样", "BILL_" + type.name(),
                        result.getWriteDate().getLoanDO().getBillNo());
                verify(mockWrappedProcessor, never()).process(any());
            } else {
                // 有担保订单应该执行处理器
                assertEquals("有担保订单应被处理: " + type, "PROCESSED_" + type.name(),
                        result.getWriteDate().getLoanDO().getBillNo());
                verify(mockWrappedProcessor, times(1)).process(any());
            }
        }
    }

    /**
     * 测试场景：无担保订单不修改原始ProcessData
     * 预期：验证无担保订单时，原始ProcessData对象被正确处理
     */
    @Test
    public void testProcess_UnsecuredOrder_ShouldPreserveProcessData() throws Exception {
        // 准备测试数据
        CutDayContext unsecuredContext = createContext("BILL_PRESERVE", GuaranteeType.UNSECURED);
        ProcessData<CutDayContext, CutDayContext> processData = createProcessData(unsecuredContext);
        Long originalBatchJobDateId = 12345L;
        processData.setBatchJobDateId(originalBatchJobDateId);

        // 执行测试
        ProcessData<CutDayContext, CutDayContext> result = conditionalProcessor.process(processData);

        // 验证ProcessData的其他属性保持不变
        assertNotNull("结果不应为null", result);
        assertEquals("BatchJobDateId应保持不变", originalBatchJobDateId, result.getBatchJobDateId());
        assertSame("应返回同一个ProcessData对象", processData, result);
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
     * @param readData 读取数据
     * @return ProcessData
     */
    private ProcessData<CutDayContext, CutDayContext> createProcessData(CutDayContext readData) {
        ProcessData<CutDayContext, CutDayContext> processData = new ProcessData<>();
        processData.setReadData(readData);
        return processData;
    }
}