package cn.caijiajia.loancore.component.cutday;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.resp.JointRepayIncomeLoanDetail;
import cn.caijiajia.loancore.common.resp.RepayIncomeLoanDetail;
import cn.caijiajia.loancore.common.type.CompensateStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.OverDueStage;
import cn.caijiajia.loancore.component.ConfigMockUtil;
import cn.caijiajia.loancore.component.base.BaseBeanMock;
import cn.caijiajia.loancore.component.bo.common.CompensateMsgBo;
import cn.caijiajia.loancore.component.bo.common.SubCompensateMsgBO;
import cn.caijiajia.loancore.component.bo.compensate.CompensateIncomeBO;
import cn.caijiajia.loancore.component.bo.cutday.CompensateBO;
import cn.caijiajia.loancore.component.bo.cutday.CompensateConfig;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.bo.repay.RepayConfig;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.config.ProcessorConfig;
import cn.caijiajia.loancore.component.gateway.MqClient;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.manager.LoanCheckManager;
import cn.caijiajia.loancore.component.manager.LoanManager;
import cn.caijiajia.loancore.component.manager.TermManager;
import cn.caijiajia.loancore.component.mapper.RepayMapper;
import cn.caijiajia.loancore.component.processor.FeeFunctionContext;
import cn.caijiajia.loancore.component.processor.IProcessor;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.repay.*;
import cn.caijiajia.loancore.component.service.cutday.CompensateService;
import cn.caijiajia.loancore.component.service.cutday.ShiftOverDueStageService;
import cn.caijiajia.loancore.component.service.deduct.DeductService;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.component.service.repay.RepayIncomeTest;
import cn.caijiajia.loancore.component.service.repay.RepayService;
import cn.caijiajia.loancore.dal.dao.ILedgerSeqDao;
import cn.caijiajia.loancore.dal.dao.ILoanDao;
import cn.caijiajia.loancore.dal.dao.IOrderDao;
import cn.caijiajia.loancore.dal.dao.ITermDao;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import cn.caijiajia.loancore.repository.LoanCodeRepositoryProxy;
import cn.caijiajia.loancore.repository.RepayRepositoryProxy;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class CompensateServiceTest extends BaseTestWithoutSpring {
    @InjectMocks
    private CompensateService compensateService;
    @Spy
    private DeductService deductService;
    @Spy
    private ShiftOverDueStageService shiftOverDueStageService;
    @Spy
    private RepayService repayService;
    @Mock
    private ParameterGatewayProxy parameterGatewayProxy;
    @Spy
    private LoanQueryService loanQueryService;
    @Spy
    private TermQueryService termQueryService;
    @Spy
    private LedgerManager ledgerManager;
    @Mock
    private RepayRepositoryProxy repayRepositoryProxy;
    @Mock
    private LoanCodeRepositoryProxy loanCodeRepositoryProxy;
    @Mock
    private DailyRepositoryProxy dailyRepositoryProxy;
    @Spy
    private LoanManager loanManager;
    @Spy
    private TermManager termManager;
    @Spy
    private LoanCheckManager loanCheckManager;
    @Mock
    private ConfigsProxy configsProxy;
    @Mock
    private MqClient mqClient;

    @Test
    public void compensate() {
        CompensateIncomeBO compensateBO = mockData(LocalDate.of(2024, 11, 14), "case1");
        // TODO 扣款
        Mockito.doAnswer(invocation -> {
            List<LoanCodeDO> loanCodeDOS = invocation.getArgument(0);
            Assert.assertEquals(1, loanCodeDOS.size());
            Assert.assertEquals(LoanEventEnum.REPAY_COMPENSATE.name(), loanCodeDOS.get(0).getEvent());
            Assert.assertEquals(33946,loanCodeDOS.get(0).getAmount());
            Assert.assertEquals(CompensateStatus.Y, loanCodeDOS.get(0).getCompensatedStatus());
            Assert.assertNotNull(loanCodeDOS.get(0).getBillNo());
            return invocation.getArguments();
        }).when(loanCodeRepositoryProxy).saveLoanCode(Mockito.argThat(argument -> argument.stream().anyMatch(e-> "9030".equals(e.getLoanCode()))));

        // TODO 入账
        Mockito.doAnswer(invocation -> {
            List<TermLogDO> termLogDOS = invocation.getArgument(5);
            Assert.assertTrue(termLogDOS.stream().allMatch(e -> CompensateStatus.Y == e.getPostTermCompensatory()));
            List<LoanCodeDO> loanCodeDOS = invocation.getArgument(6);
            Assert.assertTrue(loanCodeDOS.stream().allMatch(e -> CompensateStatus.Y == e.getCompensatedStatus()));
            System.out.println(JSONObject.toJSONString(invocation.getArguments()));

            return invocation.getArguments();
//        }).when(repayRepositoryProxy).repayIncome(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());
        }).when(repayRepositoryProxy).repayIncome(Mockito.any(), Mockito.any());
        compensateService.compensate(compensateBO);

    }

    @Test
    public void prepare() {
        /**
         *宽限期最后一天
         */
        CompensateBO compensateBO = initData(LocalDate.of(2024, 11, 14), "cutday/case1", 3);
        Map<Integer, TermDO> map = compensateBO.getTermDOList().stream().collect(Collectors.toMap(TermDO::getTermNo, Function.identity()));
        TermDO termDO = map.get(2);
        termDO.setCompensated(CompensateStatus.N);
        termDO.setOverdueDays(3);
        termDO.setLastPenAt(LocalDate.of(2024, 11, 13));
        //逾期3天，宽限期最后一天
        termDO.setOverdueDays(3);
        compensateService.prepareCompensate(compensateBO);
        Assert.assertEquals(CompensateStatus.N, termDO.getCompensated());
    }

    @Test
    public void outGracePrepare() {
        /**
         *宽限期最后一天
         */
        CompensateBO compensateBO = initData(LocalDate.of(2024, 11, 17), "cutday/case1", 3);
        Map<Integer, TermDO> map = compensateBO.getTermDOList().stream().collect(Collectors.toMap(TermDO::getTermNo, Function.identity()));
        TermDO termDO = map.get(2);
        termDO.setAcruPen(0);
        termDO.setSchdTotalPen(0);
        termDO.setUnpaidPen(0);
        termDO.setCompensated(CompensateStatus.N);
        termDO.setLastPenAt(LocalDate.of(2024, 11, 13));
        //逾期3天，宽限期最后一天
        termDO.setOverdueDays(4);
        compensateService.prepareCompensate(compensateBO);
        Assert.assertEquals(CompensateStatus.P, termDO.getCompensated());
    }

    private CompensateBO initData(LocalDate bizDate, String folder, int graceDays) {
        List<TermDO> termList = readFileList(folder + "/term.json", TermDO.class);
        List<LoanDO> loanBOList = readFileList(  folder + "/loan.json", LoanDO.class);
        CompensateBO compensateBO = new CompensateBO();
        compensateBO.setBizDate(bizDate);
        compensateBO.setTermDOList(termList);
        compensateBO.setCompensateConfig(new CompensateConfig().setCompensateDays(4));
        compensateBO.setLoanDO(loanBOList.get(0));

        return compensateBO;
    }

    private CompensateIncomeBO mockData(LocalDate bizDate, String folder) {// TODO
        RepayIncomeTest.MockDataPath mockDataPath = new RepayIncomeTest.MockDataPath(folder);
        String CASE_BASE_PATH = "repay/income/case/";
        LendConfig lendConfig = readFile(CASE_BASE_PATH + mockDataPath.getLendConfig(), LendConfig.class);
        when(parameterGatewayProxy.getLendConfig(Mockito.any())).thenReturn(lendConfig);

        RepayConfig repayConfig = readFile(CASE_BASE_PATH + mockDataPath.getRepayConfig(), RepayConfig.class);
        when(parameterGatewayProxy.getRepayConfig(Mockito.any())).thenReturn(repayConfig);

        DaoFactory daoFactory = BaseBeanMock.mockDaoFactory(loanQueryService, termQueryService, ledgerManager);

        List<OrderDO> orderDOS = readFileList(CASE_BASE_PATH + mockDataPath.getOrder(), OrderDO.class);
        when(daoFactory.getDao(IOrderDao.class).findOrderListByOrigOrderId(Mockito.any(), Mockito.any())).thenReturn(orderDOS);

        List<LoanDO> loanDOList = readFileList(CASE_BASE_PATH + mockDataPath.getLoan(), LoanDO.class);
        loanDOList.forEach(loanDO -> {
            loanDO.setOverDueStage(OverDueStage.M1);
            loanDO.setCutOverDueStage(OverDueStage.M1);
        });
        when(daoFactory.getDao(ILoanDao.class).findLoanList(Mockito.any(), Mockito.anyList())).thenReturn(loanDOList);
        when(daoFactory.getDao(ILoanDao.class).findLoan(Mockito.any(), Mockito.any())).thenReturn(loanDOList.get(0));

        List<TermDO> termDOList = readFileList(CASE_BASE_PATH + mockDataPath.getTerm(), TermDO.class);
        when(daoFactory.getDao(ITermDao.class).findTermList(Mockito.any(), Mockito.anyList())).thenReturn(termDOList);

        // LedgerSeqDO不影响最终逻辑，暂不以文件mock
        List<LedgerSeqDO> ledgerSeqDOS = loanDOList.stream().map(loanDO -> {
            LedgerSeqDO ledgerSeqDO = new LedgerSeqDO();
            ledgerSeqDO.setUid(loanDO.getUid());
            ledgerSeqDO.setBillNo(loanDO.getBillNo());
            ledgerSeqDO.setEventId(0);
            return ledgerSeqDO;
        }).collect(Collectors.toList());
        when(daoFactory.getDao(ILedgerSeqDao.class).findLedgerSeq(Mockito.any(), Mockito.anyList())).thenReturn(ledgerSeqDOS);

        when(configsProxy.getLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockEventMappingConfig());
        when(loanCodeRepositoryProxy.queryLoanCodeConfigMap()).thenReturn(ConfigMockUtil.mockCodeConfig());

        repayService.setDailyRepositoryProxy(dailyRepositoryProxy);
        when(dailyRepositoryProxy.querySystemStatus()).thenAnswer(it -> new SystemStatusDO().setOrg("SHUHE")
                .setBusinessDate(LocalDate.now()).setProcessDate(LocalDate.now()));

        LoanDO loanDO = loanDOList.get(0);
        termDOList.forEach(termDO -> termDO.setCompensated(CompensateStatus.P));
        TermDO termDO = RepayMapper.INSTANCE.copy(termDOList.stream().filter(e -> e.getUnpaidAmt() > 0).findFirst().get());
        termDO.setCompensated(CompensateStatus.P);
        CompensateIncomeBO compensateBO = new CompensateIncomeBO();
        compensateBO.setBizDate(bizDate)
                .setLoanCodeConfigMap(ConfigMockUtil.mockCodeConfig())
                .setLoanDO(loanDO)
                .setTermDO(termDO);
        return compensateBO;
    }


    @Override
    public void initData(){
        ProcessorChain processorChain = mockCompensateIncomeProcessorChain(parameterGatewayProxy,loanQueryService,
                termQueryService, ledgerManager, repayRepositoryProxy, loanCodeRepositoryProxy,
                configsProxy, "config-processor.properties");
        ReflectionTestUtils.setField(repayService, "processorChain", processorChain);

        ReflectionTestUtils.setField(deductService, "dailyRepositoryProxy", dailyRepositoryProxy);
        ReflectionTestUtils.setField(deductService, "loanCodeRepositoryProxy", loanCodeRepositoryProxy);
        ReflectionTestUtils.setField(compensateService, "deductService", deductService);
        ReflectionTestUtils.setField(compensateService, "repayService", repayService);
        ReflectionTestUtils.setField(compensateService, "ledgerManager", ledgerManager);
        ReflectionTestUtils.setField(compensateService, "loanQueryService", loanQueryService);
        ReflectionTestUtils.setField(compensateService, "termQueryService", termQueryService);

        ReflectionTestUtils.setField(shiftOverDueStageService, "loanManager", loanManager);
        ReflectionTestUtils.setField(shiftOverDueStageService, "termManager", termManager);
        ReflectionTestUtils.setField(shiftOverDueStageService, "ledgerManager", ledgerManager);
        ReflectionTestUtils.setField(shiftOverDueStageService, "loanCheckManager", loanCheckManager);
    }
    public static ProcessorChain mockCompensateIncomeProcessorChain(ParameterGatewayProxy parameterGatewayProxy,
                                                                    LoanQueryService loanQueryService,
                                                                    TermQueryService termQueryService,
                                                                    LedgerManager ledgerManager,
                                                                    RepayRepositoryProxy repayRepositoryProxy,
                                                                    LoanCodeRepositoryProxy loanCodeRepositoryProxy,
                                                                    ConfigsProxy configsProxy, String processorConfigPath) {
        ProcessorConfig processorConfig = BaseBeanMock.mockProcessorConfig(processorConfigPath);
        Map<String, IProcessor<? extends FeeFunctionContext>> feeFunctionProcessorMap = mockCompensateIncomeProcessMap(parameterGatewayProxy,loanQueryService,
                termQueryService, ledgerManager, repayRepositoryProxy, loanCodeRepositoryProxy, configsProxy, processorConfig);
        return BaseBeanMock.mockProcessorChain(feeFunctionProcessorMap, processorConfig);
    }

    private static Map<String, IProcessor<? extends FeeFunctionContext>> mockCompensateIncomeProcessMap(ParameterGatewayProxy parameterGatewayProxy,
                                                                                                        LoanQueryService loanQueryService,
                                                                                                        TermQueryService termQueryService,
                                                                                                        LedgerManager ledgerManager,
                                                                                                        RepayRepositoryProxy repayRepositoryProxy,
                                                                                                        LoanCodeRepositoryProxy loanCodeRepositoryProxy,
                                                                                                        ConfigsProxy  configsProxy,
                                                                                                        ProcessorConfig processorConfig) {
        CompensateRepayLoadAndCheckProcessor compensateRepayLoadAndCheckProcessor = BaseBeanMock.mockCompensateLoadAndCheckProcessor(loanQueryService, termQueryService);;
        RepayConfigProcessor repayConfigProcessor = BaseBeanMock.mockRepayConfigProcessor(parameterGatewayProxy,configsProxy);
        RepayTrialProcessor repayTrialProcessor = BaseBeanMock.mockRepayTrialProcessor(processorConfig);
        RepayAmountIncomeProcessor repayAmountIncomeProcessor = BaseBeanMock.mockRepayAmountIncomeProcessor();
        RepayLoanCodeGenerateProcessor repayLoanCodeGenerateProcessor = BaseBeanMock.mockRepayLoanCodeGenerateProcessor(loanCodeRepositoryProxy);
        RepayIncomeProcessor repayIncomeProcessor = BaseBeanMock.mockRepayIncomeProcessor(ledgerManager, repayRepositoryProxy, loanQueryService, termQueryService);
        Map<String, IProcessor<? extends FeeFunctionContext>> feeFunctionProcessorMap = Maps.newHashMap();
        feeFunctionProcessorMap.put("CompensateRepayLoadAndCheckProcessor", compensateRepayLoadAndCheckProcessor);
        feeFunctionProcessorMap.put("RepayConfigProcessor", repayConfigProcessor);
        feeFunctionProcessorMap.put("RepayTrialProcessor", repayTrialProcessor);
        feeFunctionProcessorMap.put("RepayLoanCodeGenerateProcessor", repayLoanCodeGenerateProcessor);
        feeFunctionProcessorMap.put("RepayAmountIncomeProcessor", repayAmountIncomeProcessor);
        feeFunctionProcessorMap.put("RepayIncomeProcessor", repayIncomeProcessor);
        return feeFunctionProcessorMap;
    }
    @Test
    public void testCompensateMessage_WithJointLoan_Success() {
        // 准备数据
        String serialNo = "SERIAL123";
        LoanDO loanDO = new LoanDO();
        loanDO.setBillNo("BILL001");
        loanDO.setUid("UID001");
        loanDO.setProductCd("PROD001");
        loanDO.setChannel("CHANNEL001");
        loanDO.setAssetId("ASSET001");
        loanDO.setIsJointLoan(Indicator.Y);

        JointRepayIncomeLoanDetail jointDetail = new JointRepayIncomeLoanDetail();
        jointDetail.setSubBillNo("SUB_BILL001");
        jointDetail.setSubAssetId("SUB_ASSET001");
        jointDetail.setRepayPrincipal(1000);
        jointDetail.setBackup(Indicator.N);

        RepayIncomeLoanDetail incomeDetail = new RepayIncomeLoanDetail();
        incomeDetail.setBillNo("BILL001");
        incomeDetail.setRepayPrincipal(2000);
        incomeDetail.setJointRepayIncomeLoanDetails(Collections.singletonList(jointDetail));

        Map<String, List<RepayIncomeLoanDetail>> repayIncomeLoanMap = new HashMap<>();
        repayIncomeLoanMap.put("key", Collections.singletonList(incomeDetail));

        // 执行
        compensateService.compensateMessage(serialNo, loanDO, repayIncomeLoanMap);

        // 验证
        ArgumentCaptor<CompensateMsgBo> boCaptor = ArgumentCaptor.forClass(CompensateMsgBo.class);
        verify(mqClient).sendMq(anyString(), boCaptor.capture());

        CompensateMsgBo captured = boCaptor.getValue();
        assert captured.getUid().equals("UID001");
        assert captured.getBillNo().equals("BILL001");
        assert captured.getCompensatePrincipal() == 2000;
        assert captured.getSubCompensateMsgBOList().size() == 1;
        SubCompensateMsgBO sub = captured.getSubCompensateMsgBOList().get(0);
        assert sub.getSubBillNo().equals("SUB_BILL001");
        assert sub.getCompensatePrincipal() == 1000;
    }

    @Test
    public void testCompensateMessage_NoJointLoan_Success() {
        String serialNo = "SERIAL123";
        LoanDO loanDO = new LoanDO();
        loanDO.setBillNo("BILL001");
        loanDO.setUid("UID001");
        loanDO.setProductCd("PROD001");
        loanDO.setChannel("CHANNEL001");
        loanDO.setAssetId("ASSET001");
        loanDO.setIsJointLoan(Indicator.N);

        RepayIncomeLoanDetail incomeDetail = new RepayIncomeLoanDetail();
        incomeDetail.setBillNo("BILL001");
        incomeDetail.setRepayPrincipal(2000);
        incomeDetail.setJointRepayIncomeLoanDetails(null);

        Map<String, List<RepayIncomeLoanDetail>> repayIncomeLoanMap = new HashMap<>();
        repayIncomeLoanMap.put("key", Collections.singletonList(incomeDetail));

        compensateService.compensateMessage(serialNo, loanDO, repayIncomeLoanMap);

        ArgumentCaptor<CompensateMsgBo> boCaptor = ArgumentCaptor.forClass(CompensateMsgBo.class);
        verify(mqClient).sendMq(anyString(), boCaptor.capture());

        CompensateMsgBo captured = boCaptor.getValue();
        assert captured.getSubCompensateMsgBOList() == null;
    }

    @Test(expected = RuntimeException.class)
    public void testCompensateMessage_NotFound_ThrowsException() {
        String serialNo = "SERIAL123";
        LoanDO loanDO = new LoanDO();
        loanDO.setBillNo("BILL001");

        Map<String, List<RepayIncomeLoanDetail>> repayIncomeLoanMap = new HashMap<>();
        repayIncomeLoanMap.put("key", Collections.emptyList());

        compensateService.compensateMessage(serialNo, loanDO, repayIncomeLoanMap);
    }

    @Test(expected = RuntimeException.class)
    public void testCompensateMessage_MultipleFound_ThrowsException() {
        String serialNo = "SERIAL123";
        LoanDO loanDO = new LoanDO();
        loanDO.setBillNo("BILL001");

        RepayIncomeLoanDetail detail1 = new RepayIncomeLoanDetail();
        detail1.setBillNo("BILL001");
        RepayIncomeLoanDetail detail2 = new RepayIncomeLoanDetail();
        detail2.setBillNo("BILL001");

        Map<String, List<RepayIncomeLoanDetail>> repayIncomeLoanMap = new HashMap<>();
        repayIncomeLoanMap.put("key", Arrays.asList(detail1, detail2));

        compensateService.compensateMessage(serialNo, loanDO, repayIncomeLoanMap);
    }

}
