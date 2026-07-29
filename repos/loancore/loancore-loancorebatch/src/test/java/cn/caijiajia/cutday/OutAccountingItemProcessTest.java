package cn.caijiajia.cutday;

import cn.caijiajia.BaseTest;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.LoanTypeEnum;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.cutday.CutDayConfig;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.manager.LoanManager;
import cn.caijiajia.loancore.component.manager.TermManager;
import cn.caijiajia.loancore.component.service.cutday.JoinMergeService;
import cn.caijiajia.loancore.component.service.cutday.OutAccountService;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.dal.dao.ILedgerSeqDao;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.impl.standard.LedgerSeqDaoImpl;
import cn.caijiajia.loancore.loancorebatch.LoanInfoService;
import cn.caijiajia.loancore.loancorebatch.context.BatchGlobalContext;
import cn.caijiajia.loancore.loancorebatch.context.CutDayContext;
import cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.process.OutAccountItemProcess;
import cn.caijiajia.loancore.repository.LoanCodeRepositoryProxy;
import cn.caijiajia.loancore.springbatch.data.ProcessData;
import org.apache.commons.collections4.CollectionUtils;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zfl
 * @date 2025/6/4 16:30
 */
public class OutAccountingItemProcessTest extends BaseTest {

    @InjectMocks
    private LoanInfoService loanInfoService;
    @InjectMocks
    private final OutAccountItemProcess outAccountItemProcess = new OutAccountItemProcess();
    @Mock
    private LoanQueryService loanQueryService;
    @Mock
    private TermQueryService termQueryService;
    @Mock
    private ParameterGatewayProxy parameterGatewayProxy;
    @Mock
    private LoanCodeRepositoryProxy loanCodeRepositoryProxy;
    @Mock
    private Configs configs;
    @Spy
    private OutAccountService outAccountService;
    @Spy
    private LedgerManager ledgerManager;
    @Spy
    private JoinMergeService joinMergeService;
    @Mock
    private DaoFactory daoFactory;
    @Mock
    private LedgerSeqDaoImpl ledgerSeqDao;
    @Spy
    private LoanManager loanManager;
    @Spy
    private TermManager termManager;

    @Override
    public void initData() {

        ReflectionTestUtils.setField(loanInfoService, "ledgerManager", ledgerManager);
        ReflectionTestUtils.setField(ledgerManager, "daoFactory", daoFactory);

        LocalDate localDate = DateUtil.convertLocalDate("2025-06-11");
        BatchGlobalContext.setBizDate(localDate);
        Mockito.when(loanQueryService.findLoan(Mockito.any(), Mockito.anyLong())).thenReturn(readFile("/cutday/accting/loan.json", LoanDO.class));
        Mockito.when(loanQueryService.findLoanExt(Mockito.any(), Mockito.anyString())).thenReturn(readFile("/cutday/accting/loanExt.json", LoanExtDO.class));
        Mockito.when(termQueryService.findTerm(Mockito.anyString(), Mockito.anyList())).thenReturn(readFileList("/cutday/accting/term.json", TermDO.class));
        Mockito.when(loanQueryService.findSubLoanByMainBill(Mockito.any(), Mockito.any())).thenReturn(readFileList("/cutday/accting/subLoan.json", SubLoanDO.class));
        Mockito.when(termQueryService.findSubTermByMainBills(Mockito.any(), Mockito.any())).thenReturn(readFileList("/cutday/accting/subTerm.json", SubTermDO.class));
        Mockito.when(daoFactory.getDao(ILedgerSeqDao.class)).thenReturn(ledgerSeqDao);
        Mockito.when(ledgerSeqDao.findLedgerSeq(Mockito.any(), Mockito.anyList())).thenReturn(readFileList("/cutday/ledgerSeq.json", LedgerSeqDO.class));

        Mockito.when(parameterGatewayProxy.getCutDayConfig(Mockito.anyString(), Mockito.anyString(), Mockito.anyString())).thenReturn(readFile("/cutday/cutDayConfig.json", CutDayConfig.class));
        Mockito.when(loanCodeRepositoryProxy.queryLoanCodeConfigMap()).thenReturn(readFileMapList("/cutday/loanCodeConfigMap.json", LoanCodeConfigDO.class));
        Map<String, LoanEventMappingConfig> loanEventMappingConfigMap = readFileMap("/cutday/loanEventMappingConfig.json", LoanEventMappingConfig.class);
        Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfig = loanEventMappingConfigMap.values().stream().collect(Collectors.toMap(LoanEventMappingConfig::getLoanEventEnum, Function.identity()));


        Mockito.when(configs.getLoanEventMappingConfigMap()).thenReturn(loanEventMappingConfig);
        ReflectionTestUtils.setField(outAccountItemProcess, "outAccountService", outAccountService);
        ReflectionTestUtils.setField(outAccountService, "ledgerManager", ledgerManager);
        ReflectionTestUtils.setField(outAccountService, "joinMergeService", joinMergeService);
        ReflectionTestUtils.setField(joinMergeService, "loanManager", loanManager);
        ReflectionTestUtils.setField(joinMergeService, "ledgerManager", ledgerManager);
        ReflectionTestUtils.setField(joinMergeService, "termManager", termManager);
    }

    /**
     * 辅助方法：执行处理器并返回结果
     * 由于doProcess是protected方法，测试代码通过process()方法调用
     */
    private CutDayContext processContext(CutDayContext context) {
        try {
            ProcessData<CutDayContext, CutDayContext> processData = new ProcessData<>();
            processData.setReadData(context);
            ProcessData<CutDayContext, CutDayContext> result = outAccountItemProcess.process(processData);
            return result != null ? result.getWriteDate() : null;
        } catch (Exception e) {
            throw new RuntimeException("处理失败", e);
        }
    }

    @Test
    public void testIgnoreProcess() {
        CutDayContext context = loanInfoService.loadCutDayContext(new CutDayContext(), "1", 1L);
        context.setBizDate(DateUtil.convertLocalDate("2025-06-29"));
        context = processContext(context);
        Assert.assertTrue(CollectionUtils.isEmpty(context.getLoanCodeDOS()));
        Assert.assertTrue(CollectionUtils.isEmpty(context.getLoanLogDOs()));
        Assert.assertTrue(CollectionUtils.isEmpty(context.getTermLogDOS()));
        Assert.assertTrue(CollectionUtils.isEmpty(context.getSubLoanLogDOS()));
        Assert.assertTrue(CollectionUtils.isEmpty(context.getSubTermLogDOS()));
        context.getTermDOList().forEach(termDO -> {
            Assert.assertSame(Indicator.N, termDO.getOutAccount());
        });
    }

    @Test
    public void testJointProcess() {
        CutDayContext context = loanInfoService.loadCutDayContext(new CutDayContext(), "1", 1L);
        LocalDate localDate = DateUtil.convertLocalDate("2025-06-30");
        context.setBizDate(localDate);
        context = processContext(context);
        Assert.assertEquals(6, context.getLoanCodeDOS().size());
        Assert.assertEquals(2, context.getSubLoanLogDOS().size());
        Assert.assertEquals(2, context.getSubTemMap().size());
        Assert.assertEquals(1, context.getLoanLogDOs().size());
        Assert.assertEquals(1, context.getTermLogDOS().size());
        List<TermDO> subOutAccountTerms = context.getSubTemMap().values().stream()
                .flatMap(list -> list.stream().filter(term -> term.getOutAccount().equals(Indicator.Y)))
                .collect(Collectors.toList());
        Assert.assertEquals(2, subOutAccountTerms.size());
        List<TermDO> outAccountTerms = context.getTermDOList().stream().filter(term -> term.getOutAccount().equals(Indicator.Y)).collect(Collectors.toList());
        Assert.assertEquals(1, outAccountTerms.size());
        outAccountTerms.forEach(termDO -> {
            Assert.assertEquals(0, (int) termDO.getAcctingInt());
            Assert.assertEquals(termDO.getOutAccountAt(), localDate);
        });
        // ~ 验证tc
        context.getLoanCodeDOS().forEach(
                loanCodeDO -> Assert.assertEquals("2020", loanCodeDO.getLoanCode())
        );
        Map<String, LoanCodeDO> mainLoanCodeDOMap = context.getLoanCodeDOS().stream()
                .filter(loanCodeDO -> LoanTypeEnum.JOINT_LOAN_MAIN.name().equals(loanCodeDO.getLoanType()))
                .collect(Collectors.toMap(LoanCodeDO::getBalanceComponent, Function.identity()));
        Assert.assertEquals(mainLoanCodeDOMap.get("PRINCIPAL").getAmount(), (int) outAccountTerms.get(0).getSchdTotalPrin());
        Assert.assertEquals(mainLoanCodeDOMap.get("LEGAL_INTEREST").getAmount(), (int) outAccountTerms.get(0).getSchdTotalInt());

        Map<String, List<LoanCodeDO>> subLoanCOdeMap = context.getLoanCodeDOS().stream()
                .filter(loanCodeDO -> LoanTypeEnum.JOINT_LOAN_SUB.name().equals(loanCodeDO.getLoanType()))
                .collect(Collectors.groupingBy(LoanCodeDO::getBillNo));
        List<LoanCodeDO> subLoanCode1 = subLoanCOdeMap.get("AIJ202505290000011");
        List<LoanCodeDO> subLoanCode2 = subLoanCOdeMap.get("XDJ202505290000012");
        subLoanCode1.forEach(
                loanCodeDO -> {
                    if ("PRINCIPAL".equals(loanCodeDO.getBalanceComponent())) {
                        Assert.assertEquals(13895, loanCodeDO.getAmount());
                    } else {
                        Assert.assertEquals(315, loanCodeDO.getAmount());
                    }
                }
        );
        subLoanCode2.forEach(
                loanCodeDO -> {
                    if ("PRINCIPAL".equals(loanCodeDO.getBalanceComponent())) {
                        Assert.assertEquals(5955, loanCodeDO.getAmount());
                    } else {
                        Assert.assertEquals(135, loanCodeDO.getAmount());
                    }
                }
        );

        context.getLoanCodeDOS().stream()
                .filter(loanCodeDO -> LoanTypeEnum.JOINT_LOAN_SUB.name().equals(loanCodeDO.getLoanType()))
                .collect(Collectors.groupingBy(LoanCodeDO::getBalanceComponent))
                .forEach((balanceComponent, loanCodeDOList) -> {
                    Assert.assertEquals(loanCodeDOList.stream().mapToInt(LoanCodeDO::getAmount).sum(),
                            mainLoanCodeDOMap.get(balanceComponent).getAmount());
                });
    }


    @Test
    public void testNormalIgnoreProcess() {
        CutDayContext context = loanInfoService.loadCutDayContext(new CutDayContext(), "1", 1L);
        context.setBizDate(DateUtil.convertLocalDate("2025-06-29"));
        context.getLoanDO().setIsJointLoan(Indicator.N);
        context = processContext(context);
        Assert.assertTrue(CollectionUtils.isEmpty(context.getLoanCodeDOS()));
        Assert.assertTrue(CollectionUtils.isEmpty(context.getLoanLogDOs()));
        Assert.assertTrue(CollectionUtils.isEmpty(context.getTermLogDOS()));
        Assert.assertTrue(CollectionUtils.isEmpty(context.getSubLoanLogDOS()));
        Assert.assertTrue(CollectionUtils.isEmpty(context.getSubTermLogDOS()));
        context.getTermDOList().forEach(termDO -> {
            Assert.assertSame(Indicator.N, termDO.getOutAccount());
        });
    }

    @Test
    public void testNormalProcess() {
        CutDayContext context = loanInfoService.loadCutDayContext(new CutDayContext(), "1", 1L);
        context.setBizDate(DateUtil.convertLocalDate("2025-06-30"));
        context.getLoanDO().setIsJointLoan(Indicator.N);
        context = processContext(context);
        Assert.assertEquals(2, context.getLoanCodeDOS().size());
        Assert.assertEquals(1, context.getLoanLogDOs().size());
        Assert.assertEquals(1, context.getTermLogDOS().size());

        List<TermDO> outAccountTerms = context.getTermDOList().stream()
                .filter(term -> term.getOutAccount().equals(Indicator.Y)).collect(Collectors.toList());
        Assert.assertEquals(1, outAccountTerms.size());
        outAccountTerms.forEach(termDO -> {
            Assert.assertEquals(0, (int) termDO.getAcctingInt());
        });
        // ~ 验证tc
        context.getLoanCodeDOS().forEach(
                loanCodeDO -> Assert.assertEquals("2020", loanCodeDO.getLoanCode())
        );
        Map<String, LoanCodeDO> mainLoanCodeDOMap = context.getLoanCodeDOS().stream()
                .filter(loanCodeDO -> LoanTypeEnum.NORMAL.name().equals(loanCodeDO.getLoanType()))
                .collect(Collectors.toMap(LoanCodeDO::getBalanceComponent, Function.identity()));
        Assert.assertEquals(mainLoanCodeDOMap.get("PRINCIPAL").getAmount(), (int) outAccountTerms.get(0).getSchdTotalPrin());
        Assert.assertEquals(mainLoanCodeDOMap.get("LEGAL_INTEREST").getAmount(), (int) outAccountTerms.get(0).getSchdTotalInt());

    }
}
