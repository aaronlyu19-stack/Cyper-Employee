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
import cn.caijiajia.loancore.component.processor.logincome.LoanLoadProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.component.processor.logincome.forward.LogShiftDataSaveProcessor;
import cn.caijiajia.loancore.component.processor.logincome.forward.LogShiftExceedStatusProcessor;
import cn.caijiajia.loancore.component.processor.logincome.forward.LogShiftOutAccountProcessor;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.function.enums.processor.loglncome.ShiftExceedStatusProcessorType;
import cn.caijiajia.loancore.repository.LoanCodeRepositoryProxy;
import cn.caijiajia.loancore.repository.LoanRepositoryProxy;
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
 * @description: LogIncomeShiftExceedStatusTest - 逾期结转入账测试
 * 参考 LogIncomeRepayTest 编写
 * @author: zfl
 * @create: 2026-02-03
 **/
@Slf4j
public class LogIncomeShiftExceedStatusTest extends BaseTestWithoutSpring {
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
    private LoanRepositoryProxy loanRepositoryProxy;

    @Override
    public void initData() {
        // Mock configs 的行为
        Mockito.when(configs.getLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockEventMappingConfig());

        // Mock loanCodeRepositoryProxy 的行为
        Mockito.when(loanCodeRepositoryProxy.queryLoanCodeConfigMap()).thenReturn(ConfigMockUtil.mockCodeConfig());

        ProcessorConfig processorConfig = BaseBeanMock.mockProcessorConfig("config-processor.properties");
        processorChain = mockLogIncomeShiftExceedStatusProcessorChain(processorConfig);
    }

    /**
     * 测试逾期结转入账_逾期无担保账户
     * 场景：贷款从正常状态转为逾期状态，逾期阶段从M0转为M1
     * 数据来源：log/over_due_with_out_account/context.json
     */
    @Test
    public void testOverDueWithOutAccount() {
        // 读取测试数据
        LogIncomeContext context = mockShiftExceedStatusData("log/over_due_with_out_account/context.json");

        // 确保必要的字段已设置
        Assert.assertNotNull("loanEventEnum should not be null", context.getLoanEventEnum());
        Assert.assertNotNull("loanEventMappingConfigMap should not be null", context.getLoanEventMappingConfigMap());
        Assert.assertNotNull("loanCodeConfigMap should not be null", context.getLoanCodeConfigMap());

        // 验证事件映射配置中包含当前事件
        Assert.assertNotNull("loanEventMappingConfig for SHIFT_EXCEED_STATUS should not be null",
            context.getLoanEventMappingConfigMap().get(context.getLoanEventEnum()));

        log.info("Test setup completed - loanEventEnum: {}", context.getLoanEventEnum());

        // 创建 ArgumentCaptor 来捕获 LoanSaveDTO
        ArgumentCaptor<LoanSaveDTO> loanSaveDTOCaptor = ArgumentCaptor.forClass(LoanSaveDTO.class);

        // 执行逾期结转入账
        List<String> processorList = ShiftExceedStatusProcessorType.getProcessorList();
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
        log.info("捕获的 LoanSaveDTO - PreLoanStatus: {}", context.getPreLoanDO().getLoanStatus());
        log.info("捕获的 LoanSaveDTO - PostLoanStatus: {}", actualLoanSaveDTO.getLoan().getLoanStatus());
        log.info("捕获的 LoanSaveDTO - TermList size: {}", actualLoanSaveDTO.getTermList().size());
        log.info("捕获的 LoanSaveDTO - AccountingCodeList size: {}",
                actualLoanSaveDTO.getAccountingCodeList() != null ? actualLoanSaveDTO.getAccountingCodeList().size() : 0);

        // 与预期结果对比
        LoanSaveDTO expectedLoanSaveDTO = readFile("log/over_due_with_out_account/result.json", LoanSaveDTO.class);
        check(expectedLoanSaveDTO, actualLoanSaveDTO);

        log.info("逾期结转入账测试完成");
    }

    /**
     * 模拟逾期结转数据
     *
     * @param filePath 文件路径
     * @return LogIncomeContext
     */
    private LogIncomeContext mockShiftExceedStatusData(String filePath) {
        LogIncomeContext context = readFile(filePath, LogIncomeContext.class);

        // 设置事件类型（如果测试数据中没有）
        if (context.getLoanEventEnum() == null) {
            context.setLoanEventEnum(LoanEventEnum.SHIFT_EXCEED_STATUS);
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
     * 模拟逾期结转入账处理器链
     * 参考 LogIncomeRepayTest.mockLogIncomeRepayProcessorChain
     * 根据 ShiftExceedStatusProcessorType 枚举定义的处理器顺序创建
     *
     * @param processorConfig 处理器配置
     * @return ProcessorChain
     */
    private ProcessorChain mockLogIncomeShiftExceedStatusProcessorChain(ProcessorConfig processorConfig) {
        // 1. LOAD_LOAN_INFO(1) - 账务数据加载处��器
        LoanLoadProcessor loanLoadProcessor = BaseBeanMock.mockLoanLoadProcessor(
            loanQueryService, termQueryService, ledgerManager, loanCodeRepositoryProxy, configs);

        // 2. LOG_SHIFT_OUT_ACCOUNT(2) - 逾期结转出账处理
        LogShiftOutAccountProcessor logShiftOutAccountProcessor = BaseBeanMock.mockLogShiftOutAccountProcessor();

        // 3. LOG_SHIFT_EXCEED_STATUS(3) - 逾期状态事件处理
        LogShiftExceedStatusProcessor logShiftExceedStatusProcessor = BaseBeanMock.mockLogShiftExceedStatusProcessor();

        // 4. LOG_SHIFT_DATA_SAVE(4) - 逾期结转数据保存处理器
        LogShiftDataSaveProcessor logShiftDataSaveProcessor = BaseBeanMock.mockLogShiftDataSaveProcessor();

        // 创建并保存 loanRepositoryProxy 的 mock
        loanRepositoryProxy = Mockito.mock(LoanRepositoryProxy.class);
        org.springframework.test.util.ReflectionTestUtils.setField(logShiftDataSaveProcessor, "loanRepositoryProxy", loanRepositoryProxy);

        // 将processor放入map (使用类名作为key，与config-processor.properties中的映射保持一致)
        Map<String, IProcessor<? extends FeeFunctionContext>> feeFunctionProcessorMap = Maps.newHashMap();

        feeFunctionProcessorMap.put("LoanLoadProcessor", loanLoadProcessor);
        feeFunctionProcessorMap.put("LogShiftOutAccountProcessor", logShiftOutAccountProcessor);
        feeFunctionProcessorMap.put("LogShiftExceedStatusProcessor", logShiftExceedStatusProcessor);
        feeFunctionProcessorMap.put("LogShiftDataSaveProcessor", logShiftDataSaveProcessor);

        return BaseBeanMock.mockProcessorChain(feeFunctionProcessorMap, processorConfig);
    }

}
