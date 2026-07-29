package cn.caijiajia.loancore.component.base;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.component.ConfigMockUtil;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.config.ProcessorConfig;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.manager.*;
import cn.caijiajia.loancore.component.mapper.LoanCodeMapperProxy;
import cn.caijiajia.loancore.component.mapper.RepayMapperProxy;
import cn.caijiajia.loancore.component.monitor.LogMonitorService;
import cn.caijiajia.loancore.component.processor.FeeFunctionContext;
import cn.caijiajia.loancore.component.processor.FeeFunctionNoneProcessor;
import cn.caijiajia.loancore.component.processor.IProcessor;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.adapter.lend.TermDueDateAdapter;
import cn.caijiajia.loancore.component.processor.adapter.lend.TermGuaranteeAdapter;
import cn.caijiajia.loancore.component.processor.adapter.lend.TermPrincipalAndInterestAdapter;
import cn.caijiajia.loancore.component.processor.adapter.repay.EarlySettleAdvFunctionAdapter;
import cn.caijiajia.loancore.component.processor.adapter.repay.RepayIncomeAdapter;
import cn.caijiajia.loancore.component.processor.adapter.repay.RepayTrialCalculatorAdapter;
import cn.caijiajia.loancore.component.processor.lend.*;
import cn.caijiajia.loancore.component.processor.logincome.LoanLoadProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LoanLogIncomeProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.component.processor.logincome.adjust.LogAdjustCalculatorProcessor;
import cn.caijiajia.loancore.component.processor.logincome.repay.LoanLogRepayAdjustIncomeProcessor;
import cn.caijiajia.loancore.component.processor.logincome.repay.LogRepayAcctingCalculatorProcessor;
import cn.caijiajia.loancore.component.processor.logincome.repay.LogRepayCalculatorProcessor;
import cn.caijiajia.loancore.component.processor.logincome.repay.LogRepayDataLoadProcessor;
import cn.caijiajia.loancore.component.processor.repay.*;
import cn.caijiajia.loancore.component.processor.repay.earlysettle.EarlySettleAdvSettleFeeProcessor;
import cn.caijiajia.loancore.component.processor.repay.earlysettle.EarlySettleGuaranteeProcessor;
import cn.caijiajia.loancore.component.processor.repay.earlysettle.EarlySettleInterestProcessor;
import cn.caijiajia.loancore.component.processor.repay.v2.*;
import cn.caijiajia.loancore.component.processor.repay.v2.income.*;
import cn.caijiajia.loancore.component.processor.repay.v2.trial.JointLoanRepayTrialProcessor;
import cn.caijiajia.loancore.component.processor.repay.v2.trial.JointSubLoanTrialProcessor;
import cn.caijiajia.loancore.component.processor.repay.v2.trial.NormalRepayTrialProcessor;
import cn.caijiajia.loancore.component.service.LendUtilService;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeOperationService;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeServiceUtil;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import cn.caijiajia.loancore.component.service.repay.income.IPackageRepayIncomeService;
import cn.caijiajia.loancore.component.service.repay.income.IncomeService;
import cn.caijiajia.loancore.component.service.repay.income.RepayIncomeFactory;
import cn.caijiajia.loancore.component.service.repay.income.impl.EarlySettleIncomeServiceImpl;
import cn.caijiajia.loancore.component.service.repay.income.impl.NormalIncomeServiceImpl;
import cn.caijiajia.loancore.component.service.repay.income.impl.RechargeIncomeServiceImpl;
import cn.caijiajia.loancore.component.service.repay.trial.RepayCalculatorFactory;
import cn.caijiajia.loancore.component.service.repay.trial.RepayIncomeImplType;
import cn.caijiajia.loancore.component.service.repay.trial.RepayTrialType;
import cn.caijiajia.loancore.component.service.repay.trial.impl.*;
import cn.caijiajia.loancore.dal.dao.*;
import cn.caijiajia.loancore.dal.dao.domain.LedgerSeqDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.enums.processor.repay.income.JointRepayIncomeProcessorType;
import cn.caijiajia.loancore.function.enums.processor.repay.income.JointSubRepayIncomeProcessorType;
import cn.caijiajia.loancore.function.enums.processor.repay.income.NormalRepayIncomeProcessorType;
import cn.caijiajia.loancore.function.enums.processor.repay.trial.*;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import cn.caijiajia.loancore.repository.LoanCodeRepositoryProxy;
import cn.caijiajia.loancore.repository.RepayRepositoryProxy;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/11/15 1:59 PM
 */
public class BaseBeanMock {

    public static LoanCodeServiceUtil mockLoanCodeServiceUtil() {
        LoanCodeServiceUtil loanCodeServiceUtil = Mockito.spy(LoanCodeServiceUtil.class);
        LoanCodeOperationService loanCodeOperationService = Mockito.spy(LoanCodeOperationService.class);
        ReflectionTestUtils.setField(loanCodeServiceUtil, "loanCodeOperationService", loanCodeOperationService);
        ReflectionTestUtils.setField(loanCodeOperationService, "configs", Mockito.spy(Configs.class));
        ReflectionTestUtils.setField(loanCodeServiceUtil, "loanManager", Mockito.spy(LoanManager.class));
        ReflectionTestUtils.setField(loanCodeServiceUtil, "termManager", Mockito.spy(TermManager.class));
        ReflectionTestUtils.setField(loanCodeServiceUtil, "loanCheckManager", Mockito.mock(LoanCheckManager.class));
        return loanCodeServiceUtil;
    }

    /**
     * 模拟贷款码操作服务
     *
     * @return LoanCodeOperationService
     */
    public static LoanCodeOperationService mockLoanCodeOperationService() {
        Configs configs = Mockito.spy(Configs.class);
        LoanCodeOperationService loanCodeOperationService = Mockito.spy(LoanCodeOperationService.class);
        ReflectionTestUtils.setField(loanCodeOperationService, "configs", configs);
        ReflectionTestUtils.setField(loanCodeOperationService, "loanManager", Mockito.spy(LoanManager.class));
        ReflectionTestUtils.setField(loanCodeOperationService, "loanCheckManager", Mockito.spy(LoanCheckManager.class));
        ReflectionTestUtils.setField(loanCodeOperationService, "termManager", Mockito.spy(TermManager.class));
        Map<String, List<String>> termExtComponentAmountTypes = new HashMap<String, List<String>>() {{
            put("ORIG", Lists.newArrayList("UN_ACCTING", "ACCTING"));
            put("SCHD", Lists.newArrayList("UN_ACCTING"));
            put("ADJUST", Lists.newArrayList("UN_ACCTING", "ACCTING"));
            put("ORIG_REBATE", Lists.newArrayList("PRINCIPAL", "INTEREST", "GUARANTEE_FEE", "ADV_SETTLE_FEE"));
            put("SCHD_REBATE", Lists.newArrayList("PRINCIPAL", "INTEREST", "GUARANTEE_FEE", "ADV_SETTLE_FEE"));
            put("REBATED", Lists.newArrayList("PRINCIPAL", "INTEREST", "GUARANTEE_FEE", "ADV_SETTLE_FEE"));
        }};
        Mockito.when(configs.getTermExtComponentAmountTypes()).thenReturn(termExtComponentAmountTypes);
        return loanCodeOperationService;
    }


    /**
     * 模拟还款流程处理器
     *
     * @param configsProxy
     * @param processorConfig
     * @see RepayTrialProcessorType
     * @see RepayTrialProcessorTypeV2
     */
    public static ProcessorChain mockRepayTrialIProcessorMap(ConfigsProxy configsProxy, ProcessorConfig processorConfig,
                                                             LoanQueryService loanQueryService, TermQueryService termQueryService, ParameterGatewayProxy parameterGatewayProxy) {
        RepayOrderLoadProcessor repayOrderLoadProcessor = BaseBeanMock.mockRepayOrderLoadProcessor(loanQueryService, termQueryService);
        RepayConfigProcessor repayConfigProcessor = BaseBeanMock.mockRepayConfigProcessor(parameterGatewayProxy, configsProxy);
        RepayModeCalculatorProcessor repayModeCalculatorProcessor = BaseBeanMock.mockRepayModeCalculatorProcessor();
        RepayTrialProcessor repayTrialProcessor = BaseBeanMock.mockRepayTrialProcessor(processorConfig);
        RepayAmountIncomeProcessor repayAmountIncomeProcessor = BaseBeanMock.mockRepayAmountIncomeProcessor();

        JointLoanRepayTrialProcessor jointLoanRepayTrialProcessor = BaseBeanMock.mockJointLoanRepayTrialProcessor(processorConfig, loanQueryService, termQueryService);
        NormalRepayTrialProcessor normalRepayTrialProcessor = BaseBeanMock.mockNormalRepayTrialProcessor(processorConfig);

        Map<String, IProcessor<? extends FeeFunctionContext>> feeFunctionProcessorMap = Maps.newHashMap();
        feeFunctionProcessorMap.put("RepayOrderLoadProcessor", repayOrderLoadProcessor);
        feeFunctionProcessorMap.put("RepayConfigProcessor", repayConfigProcessor);
        feeFunctionProcessorMap.put("RepayModeCalculatorProcessor", repayModeCalculatorProcessor);
        feeFunctionProcessorMap.put("RepayTrialProcessor", repayTrialProcessor);
        feeFunctionProcessorMap.put("RepayAmountIncomeProcessor", repayAmountIncomeProcessor);
        feeFunctionProcessorMap.put("RepayTrialRespProcessor", Mockito.spy(RepayTrialRespProcessor.class));
        feeFunctionProcessorMap.put("RepayGroupByBillProcessor", Mockito.spy(RepayGroupByBillProcessor.class));
        feeFunctionProcessorMap.put("JointLoanRepayTrialProcessor", jointLoanRepayTrialProcessor);
        feeFunctionProcessorMap.put("NormalRepayTrialProcessor", normalRepayTrialProcessor);
        feeFunctionProcessorMap.put("RepayTrialRespV2Processor", Mockito.spy(RepayTrialRespV2Processor.class));
        return mockProcessorChain(feeFunctionProcessorMap, processorConfig);
    }

    public static RepayIncomeAdapter mockRepayIncomeProcess() {
        IncomeService incomeService = Mockito.spy(IncomeService.class);
        EarlySettleIncomeServiceImpl earlySettleIncomeService = Mockito.spy(EarlySettleIncomeServiceImpl.class);
        RepayIncomeFactory repayIncomeFactory = Mockito.spy(RepayIncomeFactory.class);
        NormalIncomeServiceImpl normalIncomeService = Mockito.spy(NormalIncomeServiceImpl.class);
        RechargeIncomeServiceImpl rechargeIncomeService = Mockito.spy(RechargeIncomeServiceImpl.class);
        RepayIncomeAdapter repayIncomeAdapter = Mockito.spy(RepayIncomeAdapter.class);

        ReflectionTestUtils.setField(earlySettleIncomeService, "incomeService", incomeService);

        ReflectionTestUtils.setField(rechargeIncomeService, "incomeService", incomeService);
        ReflectionTestUtils.setField(normalIncomeService, "incomeService", incomeService);

        Map<RepayIncomeImplType, IPackageRepayIncomeService> repayCalculatorServiceMap = Maps.newHashMap();
        repayCalculatorServiceMap.put(RepayIncomeImplType.EARLY_SETTLE, earlySettleIncomeService);
        repayCalculatorServiceMap.put(RepayIncomeImplType.NORMAL, normalIncomeService);
        repayCalculatorServiceMap.put(RepayIncomeImplType.EARLY_REPAY, normalIncomeService);
        repayCalculatorServiceMap.put(RepayIncomeImplType.RECHARGE, rechargeIncomeService);
        repayCalculatorServiceMap.put(RepayIncomeImplType.RECHARGE_SCHD_ACTUAL, normalIncomeService);
        ReflectionTestUtils.setField(repayIncomeFactory, "repayCalculatorServiceMap", repayCalculatorServiceMap);
        ReflectionTestUtils.setField(repayIncomeAdapter, "repayIncomeFactory", repayIncomeFactory);
        return repayIncomeAdapter;
    }


    public static DaoFactory mockDaoFactory(LoanQueryService loanQueryService, TermQueryService termQueryService, LedgerManager ledgerManager) {
        DaoFactory daoFactory = Mockito.mock(DaoFactory.class);
        ILoanDao loanDao = Mockito.mock(ILoanDao.class);
        ISubLoanDao subLoanDao = Mockito.mock(ISubLoanDao.class);
        ITermDao termDao = Mockito.mock(ITermDao.class);
        ITermTagDao termTagDao = Mockito.mock(ITermTagDao.class);
        ISubTermDao subTermDao = Mockito.mock(ISubTermDao.class);
        IOrderDao orderDao = Mockito.mock(IOrderDao.class);
        ILedgerSeqDao ledgerSeqDao = Mockito.mock(ILedgerSeqDao.class);
        ReflectionTestUtils.setField(loanQueryService, "daoFactory", daoFactory);
        ReflectionTestUtils.setField(termQueryService, "daoFactory", daoFactory);
        ReflectionTestUtils.setField(ledgerManager, "daoFactory", daoFactory);
        Mockito.when(daoFactory.getDao(ILoanDao.class)).thenReturn(loanDao);
        Mockito.when(daoFactory.getDao(ISubLoanDao.class)).thenReturn(subLoanDao);
        Mockito.when(daoFactory.getDao(ITermDao.class)).thenReturn(termDao);
        Mockito.when(daoFactory.getDao(ITermTagDao.class)).thenReturn(termTagDao);
        Mockito.when(daoFactory.getDao(ISubTermDao.class)).thenReturn(subTermDao);
        Mockito.when(daoFactory.getDao(IOrderDao.class)).thenReturn(orderDao);
        Mockito.when(daoFactory.getDao(ILedgerSeqDao.class)).thenReturn(ledgerSeqDao);
        return daoFactory;
    }

    public static RepayCalculatorFactory mockCalcFactory(EarlySettleServiceImpl earlySettleService) {
        RepayCalculatorFactory repayCalculatorFactory = Mockito.mock(RepayCalculatorFactory.class);
        Mockito.when(repayCalculatorFactory.getRepayCalculatorService(RepayTrialType.DUE_REPAY)).thenReturn(new DueRepayServiceImpl());
        Mockito.when(repayCalculatorFactory.getRepayCalculatorService(RepayTrialType.AFTER_EARLY_REPAY)).thenReturn(new AfterEarlyRepayServiceImpl());
        Mockito.when(repayCalculatorFactory.getRepayCalculatorService(RepayTrialType.EARLY_REPAY)).thenReturn(new EarlyRepayServiceImpl());
        Mockito.when(repayCalculatorFactory.getRepayCalculatorService(RepayTrialType.FREE_REPAY)).thenReturn(new FreeRepayServiceImpl());
        Mockito.when(repayCalculatorFactory.getRepayCalculatorService(RepayTrialType.OVERDUE_REPAY)).thenReturn(new OverdueRepayServiceImpl());
        Mockito.when(repayCalculatorFactory.getRepayCalculatorService(RepayTrialType.EARLY_SETTLE)).thenReturn(earlySettleService);
        Mockito.when(repayCalculatorFactory.getRepayCalculatorService(RepayTrialType.ALL_RECHARGE)).thenReturn(new RechargeRepayServiceImpl());
        return repayCalculatorFactory;
    }

    public static RepayIncomeProcessor mockRepayIncomeProcessor(LedgerManager ledgerManager, RepayRepositoryProxy repayRepositoryProxy, LoanQueryService loanQueryService, TermQueryService termQueryService) {
        RepayIncomeProcessor repayIncomeProcessor = Mockito.spy(RepayIncomeProcessor.class);
        ReflectionTestUtils.setField(repayIncomeProcessor, "repayRepositoryProxy", repayRepositoryProxy);
        RepayMapperProxy repayMapperProxy = Mockito.spy(RepayMapperProxy.class);
        ReflectionTestUtils.setField(repayIncomeProcessor, "repayMapperProxy", repayMapperProxy);

        RepayUtilService repayUtilService = mockRepayUtilService(loanQueryService, termQueryService, ledgerManager);
        ReflectionTestUtils.setField(repayIncomeProcessor, "repayUtilService", repayUtilService);
        OrderManager orderManager = Mockito.spy(OrderManager.class);
        ReflectionTestUtils.setField(repayUtilService, "orderManager", orderManager);
        LoanManager loanManager = Mockito.spy(LoanManager.class);
        ReflectionTestUtils.setField(repayUtilService, "loanManager", loanManager);
        TermManager termManager = Mockito.spy(TermManager.class);
        ReflectionTestUtils.setField(repayUtilService, "termManager", termManager);
        LoanCheckManager loanCheckManager = Mockito.spy(LoanCheckManager.class);
        ReflectionTestUtils.setField(repayUtilService, "loanCheckManager", loanCheckManager);
        LoanCodeOperationService loanCodeOperationService = Mockito.spy(LoanCodeOperationService.class);
        ReflectionTestUtils.setField(repayUtilService, "loanCodeOperationService", loanCodeOperationService);
        ReflectionTestUtils.setField(repayUtilService, "ledgerManager", ledgerManager);

        return repayIncomeProcessor;
    }

    private static LoanCheckManager getLoanCheckManager() {
        LoanCheckManager loanCheckManager = Mockito.spy(LoanCheckManager.class);
        LogMonitorService logMonitorService = Mockito.mock(LogMonitorService.class);
        ReflectionTestUtils.setField(loanCheckManager, "logMonitorService", logMonitorService);
        return loanCheckManager;
    }

    public static ProcessorConfig mockProcessorConfig(String fileName) {
        ProcessorConfig processorConfig = new ProcessorConfig();
        Map<String, String> processorMapping = BaseTestWithoutSpring.loadProperties(fileName);
        processorConfig.setProcessorMapping(processorMapping);
        return processorConfig;
    }

    public static RepayAmountIncomeProcessor mockRepayAmountIncomeProcessor() {
        RepayAmountIncomeProcessor repayAmountIncomeProcessor = Mockito.spy(RepayAmountIncomeProcessor.class);
        RepayIncomeAdapter repayIncomeAdapter = mockRepayIncomeProcess();
        ReflectionTestUtils.setField(repayAmountIncomeProcessor, "repayIncomeAdapter", repayIncomeAdapter);
        ReflectionTestUtils.setField(repayAmountIncomeProcessor, "repayMapperProxy", Mockito.spy(RepayMapperProxy.class));
        ReflectionTestUtils.setField(repayAmountIncomeProcessor, "repayUtilService", mockRepayUtilService(null, null, null));
        ReflectionTestUtils.setField(repayAmountIncomeProcessor, "logMonitorService", Mockito.spy(LogMonitorService.class));
        return repayAmountIncomeProcessor;
    }

    private static RepayUtilService mockRepayUtilService(LoanQueryService loanQueryService, TermQueryService termQueryService, LedgerManager ledgerManager) {
        RepayUtilService repayUtilService = Mockito.spy(RepayUtilService.class);
        OrderManager orderManager = mockOrderManager(null);
        LoanManager loanManager = Mockito.spy(LoanManager.class);
        TermManager termManager = Mockito.spy(TermManager.class);
        LoanCheckManager loanCheckManager = Mockito.spy(LoanCheckManager.class);
        LoanCodeOperationService loanCodeOperationService = Mockito.spy(LoanCodeOperationService.class);
        LoanCodeServiceUtil loanCodeServiceUtil = mockLoanCodeServiceUtil();
        RepayMapperProxy repayMapperProxy = Mockito.spy(RepayMapperProxy.class);
        ReflectionTestUtils.setField(repayUtilService, "orderManager", orderManager);
        ReflectionTestUtils.setField(repayUtilService, "repayMapperProxy", repayMapperProxy);
        ReflectionTestUtils.setField(repayMapperProxy, "loanCodeMapperProxy", Mockito.spy(LoanCodeMapperProxy.class));
        ReflectionTestUtils.setField(repayUtilService, "loanManager", loanManager);
        ReflectionTestUtils.setField(repayUtilService, "termManager", termManager);
        ReflectionTestUtils.setField(repayUtilService, "loanCheckManager", loanCheckManager);
        ReflectionTestUtils.setField(repayUtilService, "loanCodeOperationService", loanCodeOperationService);
        ReflectionTestUtils.setField(repayUtilService, "ledgerManager", ledgerManager);
        ReflectionTestUtils.setField(repayUtilService, "loanQueryService", loanQueryService);
        ReflectionTestUtils.setField(repayUtilService, "termQueryService", termQueryService);
        ReflectionTestUtils.setField(repayUtilService, "loanCodeServiceUtil", loanCodeServiceUtil);
        return repayUtilService;
    }

    private static LedgerManager mockLedgerManager() {
        LedgerManager ledgerManager = Mockito.spy(LedgerManager.class);
        DaoFactory daoFactory = Mockito.mock(DaoFactory.class);
        ReflectionTestUtils.setField(ledgerManager, "daoFactory", daoFactory);
        ILedgerSeqDao ledgerSeqDao = Mockito.mock(ILedgerSeqDao.class);
        Mockito.when(daoFactory.getDao(ILedgerSeqDao.class)).thenReturn(ledgerSeqDao);
        LedgerSeqDO context = new LedgerSeqDO();
        context.setEventId(1);
        Mockito.when(ledgerSeqDao.findLedgerSeq(Mockito.anyString(), Mockito.anyString())).thenReturn(context);
        return ledgerManager;
    }

    private static OrderManager mockOrderManager(LoanQueryService loanQueryService) {
        OrderManager orderManager = Mockito.spy(OrderManager.class);
        ReflectionTestUtils.setField(orderManager, "loanQueryService", loanQueryService);
        return orderManager;
    }

    public static ProcessorChain mockProcessorChain(Map<String, IProcessor<? extends FeeFunctionContext>> processorMap, ProcessorConfig processorConfig) {
        ProcessorChain processorChain = Mockito.spy(ProcessorChain.class);
        ReflectionTestUtils.setField(processorChain, "feeFunctionProcessorMap", processorMap);
        ReflectionTestUtils.setField(processorChain, "processorConfig", processorConfig);
        return processorChain;
    }

    public static RepayIncomeOrderLoadAndCheckProcessor mockRepayIncomeOrderLoanAndCheckProcessor(LoanQueryService loanQueryService, TermQueryService termQueryService) {
        RepayIncomeOrderLoadAndCheckProcessor repayIncomeOrderLoadAndCheckProcessor = Mockito.spy(RepayIncomeOrderLoadAndCheckProcessor.class);
        ReflectionTestUtils.setField(repayIncomeOrderLoadAndCheckProcessor, "loanQueryService", loanQueryService);
        ReflectionTestUtils.setField(repayIncomeOrderLoadAndCheckProcessor, "termQueryService", termQueryService);
        return repayIncomeOrderLoadAndCheckProcessor;
    }

    public static EarlySettleInterestProcessor mockEarlySettleInterestProcessor() {
        EarlySettleInterestProcessor earlySettleInterestProcessor = Mockito.spy(EarlySettleInterestProcessor.class);
        EarlySettleAdvFunctionAdapter earlySettleAdvFunctionAdapter = mockEarlySettleAdvFunctionAdapter();
        ReflectionTestUtils.setField(earlySettleInterestProcessor, "earlySettleAdvFunctionAdapter", earlySettleAdvFunctionAdapter);
        ReflectionTestUtils.setField(earlySettleInterestProcessor, "repayMapperProxy", Mockito.spy(RepayMapperProxy.class));
        return earlySettleInterestProcessor;
    }

    private static EarlySettleAdvFunctionAdapter mockEarlySettleAdvFunctionAdapter() {
        EarlySettleAdvFunctionAdapter earlySettleAdvFunctionAdapter = Mockito.spy(EarlySettleAdvFunctionAdapter.class);
        ReflectionTestUtils.setField(earlySettleAdvFunctionAdapter, "lendUtilService", Mockito.spy(LendUtilService.class));
        ReflectionTestUtils.setField(earlySettleAdvFunctionAdapter, "repayMapperProxy", Mockito.spy(RepayMapperProxy.class));
        return earlySettleAdvFunctionAdapter;
    }

    public static RepayTrialProcessor mockRepayTrialProcessor(ProcessorConfig processorConfig) {
        ProcessorChain earlySettleProcessorChain = mockEarlySettleProcessChain(processorConfig);
        EarlySettleServiceImpl earlySettleService = Mockito.spy(EarlySettleServiceImpl.class);
        ReflectionTestUtils.setField(earlySettleService, "processorChain", earlySettleProcessorChain);
        RepayMapperProxy repayMapperProxy = Mockito.spy(RepayMapperProxy.class);
        ReflectionTestUtils.setField(earlySettleService, "repayMapperProxy", repayMapperProxy);

        RepayTrialProcessor repayTrialProcessor = Mockito.spy(RepayTrialProcessor.class);
        RepayTrialCalculatorAdapter repayTrialCalculatorAdapter = mockCalcAdapter(earlySettleService);
        ReflectionTestUtils.setField(repayTrialProcessor, "repayTrialCalculatorAdapter", repayTrialCalculatorAdapter);
        ReflectionTestUtils.setField(repayTrialProcessor, "repayMapperProxy", repayMapperProxy);
        ReflectionTestUtils.setField(repayMapperProxy, "loanCodeMapperProxy", Mockito.spy(LoanCodeMapperProxy.class));
        ReflectionTestUtils.setField(repayTrialProcessor, "repayUtilService", mockRepayUtilService(null, null, null));
        return repayTrialProcessor;

    }

    private static ProcessorChain mockEarlySettleProcessChain(ProcessorConfig processorConfig) {
        Map<String, IProcessor<? extends FeeFunctionContext>> earlySettleProcessorMap = Maps.newHashMap();
        EarlySettleInterestProcessor earlySettleInterestProcessor = BaseBeanMock.mockEarlySettleInterestProcessor();
        earlySettleProcessorMap.put("EarlySettleInterestProcessor", earlySettleInterestProcessor);
        earlySettleProcessorMap.put("EarlySettleAdvSettleFeeProcessor", Mockito.spy(EarlySettleAdvSettleFeeProcessor.class));
        earlySettleProcessorMap.put("EarlySettleGuaranteeProcessor", Mockito.spy(EarlySettleGuaranteeProcessor.class));
        earlySettleProcessorMap.put("FeeFunctionNoneProcessor", Mockito.mock(FeeFunctionNoneProcessor.class));
        return mockProcessorChain(earlySettleProcessorMap, processorConfig);
    }


    private static RepayTrialCalculatorAdapter mockCalcAdapter(EarlySettleServiceImpl earlySettleService) {
        RepayMapperProxy repayMapperProxy = Mockito.spy(RepayMapperProxy.class);
        RepayTrialCalculatorAdapter repayTrialCalculatorAdapter = Mockito.spy(RepayTrialCalculatorAdapter.class);
        RepayCalculatorFactory repayCalculatorFactory = BaseBeanMock.mockCalcFactory(earlySettleService);
        ReflectionTestUtils.setField(repayTrialCalculatorAdapter, "repayCalculatorFactory", repayCalculatorFactory);
        ReflectionTestUtils.setField(repayTrialCalculatorAdapter, "repayMapperProxy", repayMapperProxy);
        return repayTrialCalculatorAdapter;
    }

    public static RepayConfigProcessor mockRepayConfigProcessor(ParameterGatewayProxy parameterGatewayProxy, ConfigsProxy configsProxy) {
        RepayConfigProcessor repayConfigProcessor = Mockito.spy(RepayConfigProcessor.class);
        ReflectionTestUtils.setField(repayConfigProcessor, "parameterGatewayProxy", parameterGatewayProxy);
        ReflectionTestUtils.setField(repayConfigProcessor, "configsProxy", configsProxy);
        return repayConfigProcessor;
    }

    public static RepayLoanCodeGenerateProcessor mockRepayLoanCodeGenerateProcessor(LoanCodeRepositoryProxy loanCodeRepositoryProxy) {
        RepayLoanCodeGenerateProcessor repayLoanCodeGenerateProcessor = Mockito.spy(RepayLoanCodeGenerateProcessor.class);
        // 账务码配置
        ReflectionTestUtils.setField(repayLoanCodeGenerateProcessor, "loanCodeRepositoryProxy", loanCodeRepositoryProxy);
        return repayLoanCodeGenerateProcessor;
    }

    public static RepayOrderLoadProcessor mockRepayOrderLoadProcessor(LoanQueryService loanQueryService, TermQueryService termQueryService) {
        RepayOrderLoadProcessor repayOrderLoadProcessor = Mockito.spy(RepayOrderLoadProcessor.class);
        repayOrderLoadProcessor.setLoanQueryService(loanQueryService);
        repayOrderLoadProcessor.setTermQueryService(termQueryService);
        return repayOrderLoadProcessor;
    }

    public static RepayModeCalculatorProcessor mockRepayModeCalculatorProcessor() {
        return Mockito.spy(RepayModeCalculatorProcessor.class);
    }

    public static RepaySchdLoanCodeProcessor mockRepaySchdLoanCodeProcessor(LoanCodeRepositoryProxy loanCodeRepositoryProxy) {
        RepaySchdLoanCodeProcessor repayLoanCodeGenerateProcessor = Mockito.spy(RepaySchdLoanCodeProcessor.class);
        // 账务码配置
        ReflectionTestUtils.setField(repayLoanCodeGenerateProcessor, "loanCodeRepositoryProxy", loanCodeRepositoryProxy);
        return repayLoanCodeGenerateProcessor;
    }

    public static CompensateRepayLoadAndCheckProcessor mockCompensateLoadAndCheckProcessor(LoanQueryService loanQueryService, TermQueryService termQueryService) {
        CompensateRepayLoadAndCheckProcessor compensateLoadAndCheckProcessor = Mockito.spy(CompensateRepayLoadAndCheckProcessor.class);
        ReflectionTestUtils.setField(compensateLoadAndCheckProcessor, "loanQueryService", loanQueryService);
        ReflectionTestUtils.setField(compensateLoadAndCheckProcessor, "termQueryService", termQueryService);
        return compensateLoadAndCheckProcessor;
    }

    /**
     * 联合贷借据还款试算
     *
     * @return
     */
    public static JointLoanRepayTrialProcessor mockJointLoanRepayTrialProcessor(ProcessorConfig processorConfig, LoanQueryService loanQueryService, TermQueryService termQueryService) {
        JointLoanRepayTrialProcessor jointLoanRepayTrialProcessor = Mockito.spy(JointLoanRepayTrialProcessor.class);
        ProcessorChain jointRepayProcessChain = mockJointRepayProcessChain(processorConfig, loanQueryService, termQueryService);
        ReflectionTestUtils.setField(jointLoanRepayTrialProcessor, "processorChain", jointRepayProcessChain);
        return jointLoanRepayTrialProcessor;
    }

    /**
     * 联合贷还款试算
     *
     * @see JointRepayTrialProcessorType
     */
    private static ProcessorChain mockJointRepayProcessChain(ProcessorConfig processorConfig, LoanQueryService loanQueryService, TermQueryService termQueryService) {
        Map<String, IProcessor<? extends FeeFunctionContext>> jointRepayProcessMap = Maps.newHashMap();
        JointSubRepayLoanLoadProcessor jointSubRepayLoanLoadProcessor = mockJointRepayProcessor(loanQueryService, termQueryService);
        JointSubLoanTrialProcessor jointSubLoanTrialProcessor = mockJointSubLoanTrialProcessor(processorConfig, loanQueryService, termQueryService);
        jointRepayProcessMap.put("JointSubRepayLoanLoadProcessor", jointSubRepayLoanLoadProcessor);
        jointRepayProcessMap.put("JointSubLoanConfigProcessor", Mockito.spy(JointSubLoanConfigProcessor.class));
        jointRepayProcessMap.put("JointSubLoanTrialProcessor", jointSubLoanTrialProcessor);
        jointRepayProcessMap.put("JointMergeRepayProcessor", Mockito.spy(JointMergeRepayProcessor.class));
        return mockProcessorChain(jointRepayProcessMap, processorConfig);
    }

    private static JointSubLoanTrialProcessor mockJointSubLoanTrialProcessor(ProcessorConfig processorConfig, LoanQueryService loanQueryService, TermQueryService termQueryService) {
        JointSubLoanTrialProcessor jointSubLoanTrialProcessor = Mockito.spy(JointSubLoanTrialProcessor.class);
        ProcessorChain processorChain = mockSubLoanTrialProcessChain(processorConfig);
        ReflectionTestUtils.setField(jointSubLoanTrialProcessor, "processorChain", processorChain);
        return jointSubLoanTrialProcessor;
    }

    /**
     * 联合贷子借据还款试算流程
     *
     * @see JointSubRepayTrialProcessorType
     */
    private static ProcessorChain mockSubLoanTrialProcessChain(ProcessorConfig processorConfig) {
        Map<String, IProcessor<? extends FeeFunctionContext>> processMap = Maps.newHashMap();
        RepayPreHandleProcessor repayPreHandleProcessor = Mockito.spy(RepayPreHandleProcessor.class);
        RepayTrialProcessor repayTrialProcessor = mockRepayTrialProcessor(processorConfig);
        RepayAmountIncomeProcessor repayAmountIncomeProcessor = mockRepayAmountIncomeProcessor();
        processMap.put("RepayPreHandleProcessor", repayPreHandleProcessor);
        processMap.put("RepayTrialProcessor", repayTrialProcessor);
        processMap.put("RepayAmountIncomeProcessor", repayAmountIncomeProcessor);
        return mockProcessorChain(processMap, processorConfig);
    }

    private static JointSubRepayLoanLoadProcessor mockJointRepayProcessor(LoanQueryService loanQueryService, TermQueryService termQueryService) {
        JointSubRepayLoanLoadProcessor jointSubRepayLoanLoadProcessor = Mockito.spy(JointSubRepayLoanLoadProcessor.class);
        ReflectionTestUtils.setField(jointSubRepayLoanLoadProcessor, "loanQueryService", loanQueryService);
        ReflectionTestUtils.setField(jointSubRepayLoanLoadProcessor, "termQueryService", termQueryService);
        return jointSubRepayLoanLoadProcessor;
    }

    /**
     * 非联合贷还款试算
     *
     * @see NormalRepayTrialProcessorType
     */
    public static NormalRepayTrialProcessor mockNormalRepayTrialProcessor(ProcessorConfig processorConfig) {
        NormalRepayTrialProcessor normalRepayTrialProcessor = Mockito.spy(NormalRepayTrialProcessor.class);
        ProcessorChain processorChain = mockNormalRepayProcessChain(processorConfig);
        ReflectionTestUtils.setField(normalRepayTrialProcessor, "processorChain", processorChain);
        return normalRepayTrialProcessor;
    }

    private static ProcessorChain mockNormalRepayProcessChain(ProcessorConfig processorConfig) {
        Map<String, IProcessor<? extends FeeFunctionContext>> processMap = Maps.newHashMap();
        RepayTrialProcessor repayTrialProcessor = mockRepayTrialProcessor(processorConfig);
        RepayAmountIncomeProcessor repayAmountIncomeProcessor = mockRepayAmountIncomeProcessor();
        processMap.put("RepayTrialProcessor", repayTrialProcessor);
        processMap.put("RepayAmountIncomeProcessor", repayAmountIncomeProcessor);
        return mockProcessorChain(processMap, processorConfig);
    }

    public static NormalLoanRepayIncomeProcessor mockNormalLoanRepayIncomeProcessor(ProcessorConfig processorConfig, LoanCodeRepositoryProxy loanCodeRepositoryProxy,
                                                                                    LoanQueryService loanQueryService,
                                                                                    TermQueryService termQueryService,
                                                                                    LedgerManager ledgerManager) {
        NormalLoanRepayIncomeProcessor normalLoanRepayIncomeProcessor = Mockito.spy(NormalLoanRepayIncomeProcessor.class);
        ProcessorChain processorChain = mockNormalRepayIncomeProcessChain(processorConfig, loanCodeRepositoryProxy, loanQueryService, termQueryService, ledgerManager);
        ReflectionTestUtils.setField(normalLoanRepayIncomeProcessor, "processorChain", processorChain);
        return normalLoanRepayIncomeProcessor;
    }

    /**
     * 常规借据还款入账流程模拟
     *
     * @see NormalRepayIncomeProcessorType
     */
    private static ProcessorChain mockNormalRepayIncomeProcessChain(ProcessorConfig processorConfig,
                                                                    LoanCodeRepositoryProxy loanCodeRepositoryProxy,
                                                                    LoanQueryService loanQueryService,
                                                                    TermQueryService termQueryService,
                                                                    LedgerManager ledgerManager) {
        Map<String, IProcessor<? extends FeeFunctionContext>> processMap = Maps.newHashMap();
        RepayTrialProcessor repayTrialProcessor = mockRepayTrialProcessor(processorConfig);
        RepaySchdLoanCodeProcessor repaySchdLoanCodeProcessor = mockRepaySchdLoanCodeProcessor(loanCodeRepositoryProxy);
        RepayAmountIncomeProcessor repayAmountIncomeProcessor = mockRepayAmountIncomeProcessor();
        RepayLoanCodeGenerateProcessor repayLoanCodeGenerateProcessor = mockRepayLoanCodeGenerateProcessor(loanCodeRepositoryProxy);
        BuildRepayIncomeResultProcessor buildRepayIncomeResultProcessor = mockBuildRepayIncomeResultProcessor(loanQueryService, termQueryService, ledgerManager);
        processMap.put("RepayTrialProcessor", repayTrialProcessor);
        processMap.put("RepaySchdLoanCodeProcessor", repaySchdLoanCodeProcessor);
        processMap.put("RepayAmountIncomeProcessor", repayAmountIncomeProcessor);
        processMap.put("RepayLoanCodeGenerateProcessor", repayLoanCodeGenerateProcessor);
        processMap.put("BuildRepayIncomeResultProcessor", buildRepayIncomeResultProcessor);
        return mockProcessorChain(processMap, processorConfig);
    }

    private static BuildRepayIncomeResultProcessor mockBuildRepayIncomeResultProcessor(LoanQueryService loanQueryService,
                                                                                       TermQueryService termQueryService,
                                                                                       LedgerManager ledgerManager) {
        BuildRepayIncomeResultProcessor buildRepayIncomeResultProcessor = Mockito.spy(BuildRepayIncomeResultProcessor.class);
        RepayUtilService repayUtilService = mockRepayUtilService(loanQueryService, termQueryService, ledgerManager);
        ReflectionTestUtils.setField(buildRepayIncomeResultProcessor, "repayUtilService", repayUtilService);
        return buildRepayIncomeResultProcessor;
    }

    public static RepayIncomeV2Processor mockRepayIncomeV2Processor() {
        RepayIncomeV2Processor repayIncomeV2Processor = Mockito.spy(RepayIncomeV2Processor.class);
        RepayMapperProxy repayMapperProxy = Mockito.spy(RepayMapperProxy.class);
        RepayRepositoryProxy repayRepositoryProxy = Mockito.mock(RepayRepositoryProxy.class);
        ReflectionTestUtils.setField(repayIncomeV2Processor, "repayMapperProxy", repayMapperProxy);
        ReflectionTestUtils.setField(repayIncomeV2Processor, "repayRepositoryProxy", repayRepositoryProxy);
        return repayIncomeV2Processor;
    }

    public static JointLoanRepayIncomeProcessor mockJointLoanRepayIncomeProcessor(ProcessorConfig processorConfig, LoanCodeRepositoryProxy loanCodeRepositoryProxy, LoanQueryService loanQueryService, TermQueryService termQueryService, LedgerManager ledgerManager) {
        JointLoanRepayIncomeProcessor processor = Mockito.spy(JointLoanRepayIncomeProcessor.class);
        ProcessorChain processorChain = mockJointRepayIncomeProcessChain(processorConfig, loanCodeRepositoryProxy, loanQueryService, termQueryService, ledgerManager);
        ReflectionTestUtils.setField(processor, "processorChain", processorChain);
        return processor;
    }


    /**
     * 联合贷借据还款入账流程
     *
     * @see JointRepayIncomeProcessorType
     */
    private static ProcessorChain mockJointRepayIncomeProcessChain(ProcessorConfig processorConfig, LoanCodeRepositoryProxy loanCodeRepositoryProxy, LoanQueryService loanQueryService, TermQueryService termQueryService, LedgerManager ledgerManager) {
        Map<String, IProcessor<? extends FeeFunctionContext>> processMap = Maps.newHashMap();
        JointSubRepayLoanLoadProcessor jointSubRepayLoanLoadProcessor = mockJointRepayProcessor(loanQueryService, termQueryService);
        JointSubLoanConfigProcessor jointSubLoanConfigProcessor = Mockito.spy(JointSubLoanConfigProcessor.class);
        JointSubLoanRepayProcessor jointSubLoanRepayProcessor = mockJointSubLoanRepayProcessor(processorConfig, loanCodeRepositoryProxy, loanQueryService, termQueryService, ledgerManager);
        JointMergeRepayProcessor jointMergeRepayProcessor = Mockito.spy(JointMergeRepayProcessor.class);
        JointLoanRepayLoanCodeGenerateProcessor jointLoanRepayLoanCodeGenerateProcessor = mockJointLoanRepayLoanCodeGenerateProcessor(loanCodeRepositoryProxy);
        BuildRepayIncomeResultProcessor buildRepayIncomeResultProcessor = mockBuildRepayIncomeResultProcessor(loanQueryService, termQueryService, ledgerManager);
        processMap.put("JointSubRepayLoanLoadProcessor", jointSubRepayLoanLoadProcessor);
        processMap.put("JointSubLoanConfigProcessor", jointSubLoanConfigProcessor);
        processMap.put("JointSubLoanRepayProcessor", jointSubLoanRepayProcessor);
        processMap.put("JointMergeRepayProcessor", jointMergeRepayProcessor);
        processMap.put("JointLoanRepayLoanCodeGenerateProcessor", jointLoanRepayLoanCodeGenerateProcessor);
        processMap.put("BuildRepayIncomeResultProcessor", buildRepayIncomeResultProcessor);
        return mockProcessorChain(processMap, processorConfig);
    }

    private static JointLoanRepayLoanCodeGenerateProcessor mockJointLoanRepayLoanCodeGenerateProcessor(LoanCodeRepositoryProxy loanCodeRepositoryProxy) {
        JointLoanRepayLoanCodeGenerateProcessor processor = Mockito.spy(JointLoanRepayLoanCodeGenerateProcessor.class);
        ReflectionTestUtils.setField(processor, "loanCodeRepositoryProxy", loanCodeRepositoryProxy);
        return processor;
    }

    private static JointSubLoanRepayProcessor mockJointSubLoanRepayProcessor(ProcessorConfig processorConfig,
                                                                             LoanCodeRepositoryProxy loanCodeRepositoryProxy,
                                                                             LoanQueryService loanQueryService,
                                                                             TermQueryService termQueryService,
                                                                             LedgerManager ledgerManager) {
        JointSubLoanRepayProcessor processor = Mockito.spy(JointSubLoanRepayProcessor.class);
        ProcessorChain processorChain = mockJointSubLoanRepayProcessChain(processorConfig, loanCodeRepositoryProxy, loanQueryService, termQueryService, ledgerManager);
        ReflectionTestUtils.setField(processor, "processorChain", processorChain);
        return processor;
    }

    /**
     * 联合贷子贷还款流程
     *
     * @return
     * @see JointSubRepayIncomeProcessorType
     */
    private static ProcessorChain mockJointSubLoanRepayProcessChain(ProcessorConfig processorConfig, LoanCodeRepositoryProxy loanCodeRepositoryProxy,
                                                                    LoanQueryService loanQueryService, TermQueryService termQueryService,
                                                                    LedgerManager ledgerManager) {
        Map<String, IProcessor<? extends FeeFunctionContext>> processMap = Maps.newHashMap();
        RepayPreHandleProcessor repayPreHandleProcessor = Mockito.spy(RepayPreHandleProcessor.class);
        RepayTrialProcessor repayTrialProcessor = mockRepayTrialProcessor(processorConfig);
        RepaySchdLoanCodeProcessor repaySchdLoanCodeProcessor = mockRepaySchdLoanCodeProcessor(loanCodeRepositoryProxy);
        RepayAmountIncomeProcessor repayAmountIncomeProcessor = mockRepayAmountIncomeProcessor();
        RepayLoanCodeGenerateProcessor repayLoanCodeGenerateProcessor = mockRepayLoanCodeGenerateProcessor(loanCodeRepositoryProxy);
        SubRepayIncomeProcessor subRepayIncomeProcessor = mockSubRepayIncomeProcessor(loanQueryService, termQueryService, ledgerManager);
        processMap.put("RepayPreHandleProcessor", repayPreHandleProcessor);
        processMap.put("RepayTrialProcessor", repayTrialProcessor);
        processMap.put("RepaySchdLoanCodeProcessor", repaySchdLoanCodeProcessor);
        processMap.put("RepayAmountIncomeProcessor", repayAmountIncomeProcessor);
        processMap.put("RepayLoanCodeGenerateProcessor", repayLoanCodeGenerateProcessor);
        processMap.put("SubRepayIncomeProcessor", subRepayIncomeProcessor);
        return mockProcessorChain(processMap, processorConfig);
    }

    private static SubRepayIncomeProcessor mockSubRepayIncomeProcessor(LoanQueryService loanQueryService, TermQueryService termQueryService, LedgerManager ledgerManager) {
        SubRepayIncomeProcessor processor = Mockito.spy(SubRepayIncomeProcessor.class);
        RepayUtilService repayUtilService = mockRepayUtilService(loanQueryService, termQueryService, ledgerManager);
        ReflectionTestUtils.setField(processor, "repayUtilService", repayUtilService);
        return processor;
    }


    /**
     * 常规借款试算流程
     *
     * @param processorConfig        processorConfig
     * @param parameterGatewayProxy  parameterGatewayProxy
     * @param accountRepositoryProxy accountRepositoryProxy
     * @return ProcessorChain
     */
    public static ProcessorChain mockLendTrialProcessorChain(ConfigsProxy configs, ProcessorConfig processorConfig, ParameterGatewayProxy parameterGatewayProxy, AccountRepositoryProxy accountRepositoryProxy) {
        Map<String, IProcessor<? extends FeeFunctionContext>> processorMap = Maps.newHashMap();
        InterestRateProcessor interestRateProcessor = Mockito.spy(InterestRateProcessor.class);
        LendTrialCheckProcessor lendTrialCheckProcessor = mockLendTrialCheckProcessor(accountRepositoryProxy);
        LendConfigProcessor lendConfigProcessor = mockLendConfigProcessor(configs, parameterGatewayProxy);
        RepayDateProcessor repayDateProcessor = mockRepayDateProcessor();
        PrincipalInterestProcessor processor = mockPrincipalInterestProcessor();
        GuaranteeProcessor guaranteeProcessor = mockGuaranteeProcessor();
        FeeFunctionNoneProcessor feeFunctionNoneProcessor = Mockito.spy(FeeFunctionNoneProcessor.class);
        LendTrialRespProcessor lendTrialRespProcessor = mockLendTrialRespProcessor();

        processorMap.put("InterestRateProcessor", interestRateProcessor);
        processorMap.put("LendTrialCheckProcessor", lendTrialCheckProcessor);
        processorMap.put("LendConfigProcessor", lendConfigProcessor);
        processorMap.put("RepayDateProcessor", repayDateProcessor);
        processorMap.put("PrincipalInterestProcessor", processor);
        processorMap.put("GuaranteeProcessor", guaranteeProcessor);
        processorMap.put("FeeFunctionNoneProcessor", feeFunctionNoneProcessor);
        processorMap.put("LendTrialRespProcessor", lendTrialRespProcessor);
        return BaseBeanMock.mockProcessorChain(processorMap, processorConfig);
    }

    private static LendTrialCheckProcessor mockLendTrialCheckProcessor(AccountRepositoryProxy accountRepositoryProxy) {
        LendTrialCheckProcessor processor = Mockito.spy(LendTrialCheckProcessor.class);
        ReflectionTestUtils.setField(processor, "accountRepositoryProxy", accountRepositoryProxy);
        return processor;
    }

    private static LendTrialRespProcessor mockLendTrialRespProcessor() {
        LendTrialRespProcessor processor = Mockito.spy(LendTrialRespProcessor.class);
        LoanCheckManager checkManager = getLoanCheckManager();
        ReflectionTestUtils.setField(processor, "checkManager", checkManager);
        return processor;
    }

    private static GuaranteeProcessor mockGuaranteeProcessor() {
        GuaranteeProcessor guaranteeProcessor = Mockito.spy(GuaranteeProcessor.class);
        TermGuaranteeAdapter termGuaranteeAdapter = Mockito.spy(TermGuaranteeAdapter.class);
        ReflectionTestUtils.setField(guaranteeProcessor, "termGuaranteeAdapter", termGuaranteeAdapter);
        return guaranteeProcessor;
    }

    private static PrincipalInterestProcessor mockPrincipalInterestProcessor() {
        PrincipalInterestProcessor processor = Mockito.spy(PrincipalInterestProcessor.class);
        TermPrincipalAndInterestAdapter termPrincipalAndInterestAdapter = Mockito.spy(TermPrincipalAndInterestAdapter.class);
        ReflectionTestUtils.setField(processor, "termPrincipalAndInterestAdapter", termPrincipalAndInterestAdapter);
        return processor;
    }

    private static RepayDateProcessor mockRepayDateProcessor() {
        RepayDateProcessor repayDateProcessor = Mockito.spy(RepayDateProcessor.class);
        TermDueDateAdapter termDueDateAdapter = Mockito.spy(TermDueDateAdapter.class);
        ReflectionTestUtils.setField(repayDateProcessor, "termDueDateAdapter", termDueDateAdapter);
        return repayDateProcessor;
    }

    private static LendConfigProcessor mockLendConfigProcessor(ConfigsProxy configs, ParameterGatewayProxy parameterGatewayProxy) {
        LendConfigProcessor lendConfigProcessor = Mockito.spy(LendConfigProcessor.class);
        ReflectionTestUtils.setField(lendConfigProcessor, "parameterGatewayProxy", parameterGatewayProxy);
        ReflectionTestUtils.setField(lendConfigProcessor, "configs", configs);
        return lendConfigProcessor;
    }


    /**
     * 模拟还款入账处理器
     *
     * @return LoanLogIncomeProcessor
     */
    public static LoanLogIncomeProcessor mockLoanLogIncomeProcessor() {
        LoanLogIncomeProcessor loanLogIncomeProcessor = Mockito.spy(LoanLogIncomeProcessor.class);
        LoanCodeOperationService loanCodeOperationService = BaseBeanMock.mockLoanCodeOperationService();
        ReflectionTestUtils.setField(loanLogIncomeProcessor, "loanCodeOperationService", loanCodeOperationService);
        ReflectionTestUtils.setField(loanLogIncomeProcessor, "ledgerManager", mockLedgerManager());
        // 注入其他依赖
        ConfigsProxy configsProxy = Mockito.mock(ConfigsProxy.class);
        Mockito.when(configsProxy.getLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockEventMappingConfig());
        ReflectionTestUtils.setField(loanLogIncomeProcessor, "configs", configsProxy);
        cn.caijiajia.loancore.component.manager.LoanManager loanManager =
                Mockito.spy(cn.caijiajia.loancore.component.manager.LoanManager.class);
        ReflectionTestUtils.setField(loanLogIncomeProcessor, "loanManager", loanManager);
        cn.caijiajia.loancore.component.manager.TermManager termManager =
                Mockito.spy(cn.caijiajia.loancore.component.manager.TermManager.class);
        ReflectionTestUtils.setField(loanLogIncomeProcessor, "termManager", termManager);
        cn.caijiajia.loancore.component.manager.LoanCheckManager loanCheckManager =
                Mockito.spy(cn.caijiajia.loancore.component.manager.LoanCheckManager.class);
        ReflectionTestUtils.setField(loanLogIncomeProcessor, "loanCheckManager", loanCheckManager);
        cn.caijiajia.loancore.repository.LoanRepositoryProxy loanRepositoryProxy =
                Mockito.mock(cn.caijiajia.loancore.repository.LoanRepositoryProxy.class);
        ReflectionTestUtils.setField(loanLogIncomeProcessor, "loanRepositoryProxy", loanRepositoryProxy);
        return loanLogIncomeProcessor;
    }

    /**
     * 模拟还款调账入账处理器
     *
     * @return LoanLogRepayAdjustIncomeProcessor
     */
    public static LoanLogRepayAdjustIncomeProcessor mockLoanLogRepayAdjustIncomeProcessor() {
        LoanLogRepayAdjustIncomeProcessor loanLogRepayAdjustIncomeProcessor = Mockito.spy(LoanLogRepayAdjustIncomeProcessor.class);
        LoanCodeOperationService loanCodeOperationService = BaseBeanMock.mockLoanCodeOperationService();
        ReflectionTestUtils.setField(loanLogRepayAdjustIncomeProcessor, "loanCodeOperationService", loanCodeOperationService);
        // 注入其他依赖
        ConfigsProxy configsProxy = Mockito.mock(ConfigsProxy.class);
        Mockito.when(configsProxy.getLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockEventMappingConfig());
        ReflectionTestUtils.setField(loanLogRepayAdjustIncomeProcessor, "configs", configsProxy);

        cn.caijiajia.loancore.component.manager.LoanManager loanManager =
                Mockito.spy(cn.caijiajia.loancore.component.manager.LoanManager.class);
        ReflectionTestUtils.setField(loanLogRepayAdjustIncomeProcessor, "loanManager", loanManager);

        cn.caijiajia.loancore.component.manager.TermManager termManager =
                Mockito.spy(cn.caijiajia.loancore.component.manager.TermManager.class);
        ReflectionTestUtils.setField(loanLogRepayAdjustIncomeProcessor, "termManager", termManager);

        cn.caijiajia.loancore.component.manager.LoanCheckManager loanCheckManager =
                Mockito.spy(cn.caijiajia.loancore.component.manager.LoanCheckManager.class);
        ReflectionTestUtils.setField(loanLogRepayAdjustIncomeProcessor, "loanCheckManager", loanCheckManager);

        return loanLogRepayAdjustIncomeProcessor;
    }

    /**
     * 模拟还款计算处理器
     *
     * @return LogRepayCalculatorProcessor
     */
    public static LogAdjustCalculatorProcessor mockLogAdjustCalculatorProcessor() {
        LogAdjustCalculatorProcessor logAdjustCalculatorProcessor = Mockito.spy(LogAdjustCalculatorProcessor.class);
        // 注入 RepayMapperProxy 依赖
        RepayMapperProxy repayMapperProxy = Mockito.spy(RepayMapperProxy.class);
        ReflectionTestUtils.setField(logAdjustCalculatorProcessor, "repayMapperProxy", repayMapperProxy);
        return logAdjustCalculatorProcessor;
    }

    /**
     * 模拟还款补计提处理器
     *
     * @return LogRepayAcctingCalculatorProcessor
     */
    public static LogRepayAcctingCalculatorProcessor mockLogRepayAcctingCalculatorProcessor() {
        LogRepayAcctingCalculatorProcessor logRepayAcctingCalculatorProcessor =
                Mockito.spy(LogRepayAcctingCalculatorProcessor.class);
        // 注入 RepayMapperProxy 依赖
        ReflectionTestUtils.setField(logRepayAcctingCalculatorProcessor, "repayMapperProxy", Mockito.spy(RepayMapperProxy.class));
        // 注入 AcctingService 依赖
        cn.caijiajia.loancore.component.service.cutday.AcctingService acctingService =
                Mockito.mock(cn.caijiajia.loancore.component.service.cutday.AcctingService.class);
        ReflectionTestUtils.setField(logRepayAcctingCalculatorProcessor, "acctingService", acctingService);
        return logRepayAcctingCalculatorProcessor;
    }

    /**
     * 创建还款额外数据加载processor
     *
     * @return LogRepayDataLoadProcessor
     */
    public static LogRepayDataLoadProcessor mockLogRepayDataLoadProcessor() {
        LogRepayDataLoadProcessor logRepayDataLoadProcessor = Mockito.spy(LogRepayDataLoadProcessor.class);
        // 注入 LoanQueryService 依赖
        LoanQueryService loanQueryServiceForRepayDataLoad =
                Mockito.mock(LoanQueryService.class);
        ReflectionTestUtils.setField(logRepayDataLoadProcessor, "loanQueryService", loanQueryServiceForRepayDataLoad);
        return logRepayDataLoadProcessor;
    }

    /**
     * 创建还款计算processor
     *
     * @return LogRepayCalculatorProcessor
     */
    public static LogRepayCalculatorProcessor spyLogRepayCalculatorProcessor(LoanQueryService loanQueryService, TermQueryService termQueryService, LedgerManager ledgerManager) {
        LogRepayCalculatorProcessor logRepayCalculatorProcessor = Mockito.spy(LogRepayCalculatorProcessor.class);
        // 注入 RepayMapperProxy 依赖
        ReflectionTestUtils.setField(logRepayCalculatorProcessor, "repayMapperProxy", Mockito.spy(RepayMapperProxy.class));
        // 注入 RepayIncomeAdapter 依赖
        ReflectionTestUtils.setField(logRepayCalculatorProcessor, "repayIncomeAdapter", mockRepayIncomeProcess());
        // 注入 RepayUtilService 依赖
        ReflectionTestUtils.setField(logRepayCalculatorProcessor, "repayUtilService", mockRepayUtilService(loanQueryService, termQueryService, ledgerManager));
        // 注入 LogMonitorService 依赖
        cn.caijiajia.loancore.component.monitor.LogMonitorService logMonitorService =
                Mockito.mock(cn.caijiajia.loancore.component.monitor.LogMonitorService.class);
        ReflectionTestUtils.setField(logRepayCalculatorProcessor, "logMonitorService", logMonitorService);
        return logRepayCalculatorProcessor;
    }

    /**
     * 模拟LoanLoadProcessor及其依赖
     * 由于测试数据已经包含了preLoanDO、preTermDOList等数据，
     * 我们需要让LoanLoadProcessor使用这些已有数据，而不是从数据库查询
     *
     * @param loanQueryService        借据查询服务
     * @param termQueryService        期查询服务
     * @param ledgerManager           借据管理
     * @param loanCodeRepositoryProxy 借据编号仓库代理
     * @param configs                 配置
     * @return LoanLoadProcessor
     */
    public static LoanLoadProcessor mockLoanLoadProcessor(LoanQueryService loanQueryService, TermQueryService termQueryService, LedgerManager ledgerManager,
                                                          LoanCodeRepositoryProxy loanCodeRepositoryProxy, ConfigsProxy configs) {
        LoanLoadProcessor loanLoadProcessor = Mockito.spy(LoanLoadProcessor.class);

        // Mock LoanQueryService
        ReflectionTestUtils.setField(loanLoadProcessor, "loanQueryService", loanQueryService);

        // Mock TermQueryService
        ReflectionTestUtils.setField(loanLoadProcessor, "termQueryService", termQueryService);

        // Mock LedgerManager
        ReflectionTestUtils.setField(loanLoadProcessor, "ledgerManager", ledgerManager);

        // Mock LoanCodeRepositoryProxy
        ReflectionTestUtils.setField(loanLoadProcessor, "loanCodeRepositoryProxy", loanCodeRepositoryProxy);

        ReflectionTestUtils.setField(loanLoadProcessor, "configs", configs);

        // 重写process方法，使用context中已有的数据，而不是重新查询
        // 这样可以避免在测试环境中进行数据库查询
        Mockito.doAnswer(invocation -> {
            LogIncomeContext context = invocation.getArgument(0);

            // 如果context中已经有数据，直接使用，不再查询
            // 这是因为测试数据JSON文件中已经包含了这些数据
            if (context.getPreLoanDO() == null) {
                // 只有在数据不存在时才调用原方法
                return invocation.callRealMethod();
            }

            // 数据已存在，只需要设置配置相关的数据
            context.setLoanEventMappingConfigMap(ConfigMockUtil.mockEventMappingConfig());
            context.setLoanCodeConfigMap(ConfigMockUtil.mockCodeConfig());

            return cn.caijiajia.loancore.common.type.ExecuteStatus.CONTINUE;
        }).when(loanLoadProcessor).process(Mockito.any(LogIncomeContext.class));

        return loanLoadProcessor;
    }

    /**
     * 模拟逾期结转出账处理器
     *
     * @return LogShiftOutAccountProcessor
     */
    public static cn.caijiajia.loancore.component.processor.logincome.forward.LogShiftOutAccountProcessor mockLogShiftOutAccountProcessor() {
        cn.caijiajia.loancore.component.processor.logincome.forward.LogShiftOutAccountProcessor processor =
            Mockito.spy(cn.caijiajia.loancore.component.processor.logincome.forward.LogShiftOutAccountProcessor.class);
        // 注入依赖
        ReflectionTestUtils.setField(processor, "ledgerManager", mockLedgerManager());

        LoanCodeOperationService loanCodeOperationService = BaseBeanMock.mockLoanCodeOperationService();
        ReflectionTestUtils.setField(processor, "loanCodeOperationService", loanCodeOperationService);
        return processor;
    }

    /**
     * 模拟逾期状态事件处理器
     *
     * @return LogShiftExceedStatusProcessor
     */
    public static cn.caijiajia.loancore.component.processor.logincome.forward.LogShiftExceedStatusProcessor mockLogShiftExceedStatusProcessor() {
        cn.caijiajia.loancore.component.processor.logincome.forward.LogShiftExceedStatusProcessor processor =
            Mockito.spy(cn.caijiajia.loancore.component.processor.logincome.forward.LogShiftExceedStatusProcessor.class);
        // 注入依赖
        ReflectionTestUtils.setField(processor, "ledgerManager", mockLedgerManager());

        cn.caijiajia.loancore.component.manager.LoanManager loanManager =
            Mockito.spy(cn.caijiajia.loancore.component.manager.LoanManager.class);
        ReflectionTestUtils.setField(processor, "loanManager", loanManager);

        cn.caijiajia.loancore.component.manager.TermManager termManager =
            Mockito.spy(cn.caijiajia.loancore.component.manager.TermManager.class);
        ReflectionTestUtils.setField(processor, "termManager", termManager);

        cn.caijiajia.loancore.component.manager.LoanCheckManager loanCheckManager =
            Mockito.spy(cn.caijiajia.loancore.component.manager.LoanCheckManager.class);
        ReflectionTestUtils.setField(processor, "loanCheckManager", loanCheckManager);

        return processor;
    }

    /**
     * 模拟逾期结转数据保存处理器
     *
     * @return LogShiftDataSaveProcessor
     */
    public static cn.caijiajia.loancore.component.processor.logincome.forward.LogShiftDataSaveProcessor mockLogShiftDataSaveProcessor() {
        cn.caijiajia.loancore.component.processor.logincome.forward.LogShiftDataSaveProcessor processor =
            Mockito.spy(cn.caijiajia.loancore.component.processor.logincome.forward.LogShiftDataSaveProcessor.class);
        // 注入依赖
        cn.caijiajia.loancore.repository.LoanRepositoryProxy loanRepositoryProxy =
            Mockito.mock(cn.caijiajia.loancore.repository.LoanRepositoryProxy.class);
        ReflectionTestUtils.setField(processor, "loanRepositoryProxy", loanRepositoryProxy);

        cn.caijiajia.loancore.component.manager.LoanSyncManager loanSyncManager =
            Mockito.spy(cn.caijiajia.loancore.component.manager.LoanSyncManager.class);
        ReflectionTestUtils.setField(processor, "loanSyncManager", loanSyncManager);

        return processor;
    }

}
