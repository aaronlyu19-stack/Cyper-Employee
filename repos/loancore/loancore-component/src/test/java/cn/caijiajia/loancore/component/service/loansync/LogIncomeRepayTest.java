package cn.caijiajia.loancore.component.service.loansync;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.ConfigMockUtil;
import cn.caijiajia.loancore.component.base.BaseBeanMock;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.config.ProcessorConfig;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.processor.FeeFunctionContext;
import cn.caijiajia.loancore.component.processor.IProcessor;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.logincome.LoanCodeGenerateProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LoanLoadProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LoanLogIncomeProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.component.processor.logincome.adjust.LogAdjustCalculatorProcessor;
import cn.caijiajia.loancore.component.processor.logincome.repay.LoanLogRepayAdjustIncomeProcessor;
import cn.caijiajia.loancore.component.processor.logincome.repay.LogRepayAcctingCalculatorProcessor;
import cn.caijiajia.loancore.component.processor.logincome.repay.LogRepayCalculatorProcessor;
import cn.caijiajia.loancore.component.processor.logincome.repay.LogRepayDataLoadProcessor;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.function.enums.processor.loglncome.REPAY.LogIncomeRepayProcessorType;
import cn.caijiajia.loancore.repository.LoanCodeRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.LoanSaveDTO;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;

import java.util.List;
import java.util.Map;

/**
 * @description: LogIncomeRepayTest - 还款入账测试
 * 参考 AcctingServiceTest.acctingNoGuarantee_withoutAdjust_unAcctingEnough 编写
 * @author: zfl
 * @create: 2026-01-18 22:26
 **/
@Slf4j
public class LogIncomeRepayTest extends BaseTestWithoutSpring {
    @Spy
    private ProcessorChain processorChain;
    @Mock
    protected ConfigsProxy configs;
    @Spy
    private LoanQueryService loanQueryService;
    @Spy
    private TermQueryService termQueryService;
    @Spy
    private LedgerManager ledgerManager;
    @Mock
    private LoanCodeRepositoryProxy loanCodeRepositoryProxy;

    // 添加 loanRepositoryProxy 的引用，用于捕获 LoanSaveDTO
    private cn.caijiajia.loancore.repository.LoanRepositoryProxy loanRepositoryProxy;

    @Override
    public void initData() {
        // Mock configs 的行为
        Mockito.when(configs.getLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockEventMappingConfig());

        // Mock loanCodeRepositoryProxy 的行为
        Mockito.when(loanCodeRepositoryProxy.queryLoanCodeConfigMap()).thenReturn(ConfigMockUtil.mockCodeConfig());

        ProcessorConfig processorConfig = BaseBeanMock.mockProcessorConfig("config-processor.properties");
        processorChain = mockLogIncomeRepayProcessorChain(processorConfig);
    }

    /**
     * 测试还款入账_提前结清第一期
     * 场景：提前结清第一期，正常还款
     * 数据来源：log/logTermPayOff.json
     */
    @Test
    public void logIncomeRepayTermPayOff() {
        // 读取测试数据
        LogIncomeContext context = mockRepayData("log/logTermPayOff.json");

//        Mockito.when()
        // 执行还款入账
        List<String> processorList = LogIncomeRepayProcessorType.getProcessorList();
//        loanSyncService.handleLoanSyncTask(loanLogSyncTaskDO);
        processorChain.doProcess(context, processorList);

        // 验证还款结果
        Assert.assertNotNull(context);
        Assert.assertEquals(LoanEventEnum.REPAY, context.getLoanEventEnum());
        Assert.assertEquals("2b3680b7-3c61-4b87-b968-e87ac22930ec", context.getAdjustId());
        Assert.assertEquals("XDCH202601071000003", context.getBillNo());
        Assert.assertEquals("16a8c4f4375740598ee4825eea9192e5xd", context.getUid());

        // 验证账务码生成
        if (context.getLoanCodeDOS() != null) {
            log.info("生成的账务码数量: {}", context.getLoanCodeDOS().size());
        }

        // 验证LoanBO中的数据
        if (context.getLoanBO() != null) {
            log.info("LoanBO billNo: {}", context.getLoanBO().getBillNo());
        }

        // 验证期次日志
        if (context.getTermLog() != null && !context.getTermLog().isEmpty()) {
            log.info("期次日志数量: {}", context.getTermLog().size());
            context.getTermLog().forEach(termLog -> {
                log.info("期次 {} 还款金额: {}", termLog.getTermNo(), termLog.getTermRepayAmt());
            });
        }

        log.info("还款入账测试完成");
    }

    /**
     * 测试还款入账_提前结清第一期
     * 场景：提前结清第一期，正常还款
     * 数据来源：log/logTermPayOff.json
     */
    @Test
    public void log_loan_payoff_accting_adjust() {
        // 读取测试数据
        LogIncomeContext context = mockRepayData("log/repay/log_loan_payoff_accting_adjust/context.json");

        // 确保必要的字段已设置
        Assert.assertNotNull("loanEventEnum should not be null", context.getLoanEventEnum());
        Assert.assertNotNull("loanEventMappingConfigMap should not be null", context.getLoanEventMappingConfigMap());
        Assert.assertNotNull("loanCodeConfigMap should not be null", context.getLoanCodeConfigMap());

        // 验证事件映射配置中包含当前事件
        Assert.assertNotNull("loanEventMappingConfig for REPAY should not be null",
            context.getLoanEventMappingConfigMap().get(context.getLoanEventEnum()));

        log.info("Test setup completed - loanEventEnum: {}", context.getLoanEventEnum());

        // 创建 ArgumentCaptor 来捕获 LoanSaveDTO
        ArgumentCaptor<LoanSaveDTO> loanSaveDTOCaptor = ArgumentCaptor.forClass(LoanSaveDTO.class);

        // 执行还款入账
        List<String> processorList = LogIncomeRepayProcessorType.getProcessorList();
        processorChain.doProcess(context, processorList);

        // 验证 loanRepositoryProxy.saveLoan 被调用，并捕获参数
        Mockito.verify(loanRepositoryProxy).saveLoan(loanSaveDTOCaptor.capture());
        // 获取捕获的 LoanSaveDTO
        LoanSaveDTO actualLoanSaveDTO = loanSaveDTOCaptor.getValue();

        // 进行断言验证
        Assert.assertNotNull("LoanSaveDTO should not be null", actualLoanSaveDTO);
        Assert.assertNotNull("Loan should not be null", actualLoanSaveDTO.getLoan());
        Assert.assertNotNull("TermList should not be null", actualLoanSaveDTO.getTermList());
        Assert.assertFalse("TermList should not be empty", actualLoanSaveDTO.getTermList().isEmpty());

        // 打印关键信息
        log.info("捕获的 LoanSaveDTO - BillNo: {}", actualLoanSaveDTO.getLoan().getBillNo());
        log.info("捕获的 LoanSaveDTO - TermList size: {}", actualLoanSaveDTO.getTermList().size());
        log.info("捕获的 LoanSaveDTO - AccountingCodeList size: {}",
                actualLoanSaveDTO.getAccountingCodeList() != null ? actualLoanSaveDTO.getAccountingCodeList().size() : 0);

        // 可选：与预期结果对比
         LoanSaveDTO expectedLoanSaveDTO = readFile("log/repay/log_loan_payoff_accting_adjust/result.json", LoanSaveDTO.class);
         check(expectedLoanSaveDTO, actualLoanSaveDTO);
        // 添加更详细的对比逻辑
    }

    /**
     * 模拟还款数据
     *
     * @param filePath 文件路径
     * @return LogIncomeContext
     */
    private LogIncomeContext mockRepayData(String filePath) {
        LogIncomeContext context = readFile(filePath, LogIncomeContext.class);

        // 设置事件类型（如果测试数据中没有）
        if (context.getLoanEventEnum() == null) {
            context.setLoanEventEnum(LoanEventEnum.REPAY);
        }

        // 设置账务码配置
        if (context.getLoanCodeConfigMap() == null) {
            context.setLoanCodeConfigMap(ConfigMockUtil.mockCodeConfig());
        }

        // 设置事件映射配置
        if (context.getLoanEventMappingConfigMap() == null) {
            context.setLoanEventMappingConfigMap(ConfigMockUtil.mockEventMappingConfig());
        }

        return context;
    }

    /**
     * 模拟还款入账处理器链
     * 参考 AcctingServiceTest.mockAcctingIncomeProcessMap
     * 根据 LogIncomeRepayProcessorType 枚举定义的处理器顺序创建
     *
     * @param processorConfig 处理器配置
     * @return ProcessorChain
     */
    private ProcessorChain mockLogIncomeRepayProcessorChain(ProcessorConfig processorConfig) {
        // 1. LOAD_LOAN_INFO(10) - 账务数据加载处理器
        LoanLoadProcessor loanLoadProcessor = BaseBeanMock.mockLoanLoadProcessor(loanQueryService, termQueryService, ledgerManager, loanCodeRepositoryProxy, configs);

        // 2. LOG_REPAY_DATA_LOAD(20) - 还款额外数据加载
        LogRepayDataLoadProcessor logRepayDataLoadProcessor = BaseBeanMock.mockLogRepayDataLoadProcessor();

        // 3. LOG_REPAY_ADJUST_CALCULATOR(30) - 调账计算
        LogAdjustCalculatorProcessor logAdjustCalculatorProcessor = BaseBeanMock.mockLogAdjustCalculatorProcessor();

        // 4. LOG_REPAY_ADJUST_LOAN_CODE_GENERATE(40) - 调账tc码生成
        // 注意：LoanCodeGenerateProcessor 被多次使用，但由于它们在不同阶段被调用，
        // 在实际运行时会根据 config-processor.properties 中的映射来选择正确的实例
        LoanCodeGenerateProcessor loanCodeGenerateProcessor = Mockito.spy(LoanCodeGenerateProcessor.class);

        // 5. LOAN_LOG_REPAY_ADJUST_INCOME(50) - 调账入账
        LoanLogRepayAdjustIncomeProcessor loanLogRepayAdjustIncomeProcessor = BaseBeanMock.mockLoanLogRepayAdjustIncomeProcessor();

        // 5. LOG_REPAY_ACCTING_CALCULATOR(60) - 还款补计提
        LogRepayAcctingCalculatorProcessor logRepayAcctingCalculatorProcessor = BaseBeanMock.mockLogRepayAcctingCalculatorProcessor();

        // 7. LOG_REPAY_CALCULATOR(80) - 还款计算
        LogRepayCalculatorProcessor logRepayCalculatorProcessor = BaseBeanMock.spyLogRepayCalculatorProcessor(loanQueryService, termQueryService, ledgerManager);

        // 9. LOAN_LOG_INCOME(90) - 还款入账
        LoanLogIncomeProcessor loanLogIncomeProcessor = BaseBeanMock.mockLoanLogIncomeProcessor();

        // 创建并保存 loanRepositoryProxy 的 mock
        loanRepositoryProxy = Mockito.mock(cn.caijiajia.loancore.repository.LoanRepositoryProxy.class);
        org.springframework.test.util.ReflectionTestUtils.setField(loanLogIncomeProcessor, "loanRepositoryProxy", loanRepositoryProxy);

        // 将processor放入map (使用类名作为key，与config-processor.properties中的映射保持一致)
        Map<String, IProcessor<? extends FeeFunctionContext>> feeFunctionProcessorMap = Maps.newHashMap();

        feeFunctionProcessorMap.put("LoanLoadProcessor", loanLoadProcessor);
        feeFunctionProcessorMap.put("LogRepayDataLoadProcessor", logRepayDataLoadProcessor);
        feeFunctionProcessorMap.put("LogAdjustCalculatorProcessor", logAdjustCalculatorProcessor);
        feeFunctionProcessorMap.put("LoanCodeGenerateProcessor", loanCodeGenerateProcessor);
        feeFunctionProcessorMap.put("LoanLogRepayAdjustIncomeProcessor", loanLogRepayAdjustIncomeProcessor);
        feeFunctionProcessorMap.put("LogRepayAcctingCalculatorProcessor", logRepayAcctingCalculatorProcessor);
        feeFunctionProcessorMap.put("LogRepayCalculatorProcessor", logRepayCalculatorProcessor);
        feeFunctionProcessorMap.put("LoanLogIncomeProcessor", loanLogIncomeProcessor);

        return BaseBeanMock.mockProcessorChain(feeFunctionProcessorMap, processorConfig);
    }

}
