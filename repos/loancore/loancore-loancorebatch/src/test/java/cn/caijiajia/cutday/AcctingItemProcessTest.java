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
import cn.caijiajia.loancore.component.service.cutday.AcctingService;
import cn.caijiajia.loancore.component.service.cutday.JoinMergeService;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.dal.dao.ILedgerSeqDao;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.impl.standard.LedgerSeqDaoImpl;
import cn.caijiajia.loancore.loancorebatch.LoanInfoService;
import cn.caijiajia.loancore.loancorebatch.context.BatchGlobalContext;
import cn.caijiajia.loancore.loancorebatch.context.CutDayContext;
import cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.process.AcctingItemProcess;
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
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 计提测试
 * @author zfl
 * @date 2025/6/4 14:32
 */
public class AcctingItemProcessTest extends BaseTest {

    @InjectMocks
    private LoanInfoService loanInfoService;
    @InjectMocks
    private final AcctingItemProcess acctingItemProcess = new AcctingItemProcess();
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
    private AcctingService acctingService;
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
        Mockito.when(loanQueryService.findLoan(Mockito.any(),Mockito.anyLong())).thenReturn(readFile("/cutday/accting/loan.json", LoanDO.class));
        Mockito.when(loanQueryService.findLoanExt(Mockito.any(),Mockito.anyString())).thenReturn(readFile("/cutday/accting/loanExt.json", LoanExtDO.class));
        Mockito.when(termQueryService.findTerm(Mockito.any(),Mockito.anyList())).thenReturn(readFileList("/cutday/accting/term.json", TermDO.class));
        Mockito.when(loanQueryService.findSubLoanByMainBill(Mockito.any(), Mockito.any())).thenReturn(readFileList("/cutday/accting/subLoan.json", SubLoanDO.class));
        Mockito.when(termQueryService.findSubTermByMainBills(Mockito.any(), Mockito.any())).thenReturn(readFileList("/cutday/accting/subTerm.json", SubTermDO.class));
        Mockito.when(daoFactory.getDao(ILedgerSeqDao.class)).thenReturn(ledgerSeqDao);
        Mockito.when(ledgerSeqDao.findLedgerSeq(Mockito.any(), Mockito.anyList())).thenReturn(readFileList("/cutday/ledgerSeq.json", LedgerSeqDO.class));

        Mockito.when(parameterGatewayProxy.getCutDayConfig(Mockito.anyString(), Mockito.anyString(),Mockito.anyString())).thenReturn(readFile("/cutday/cutDayConfig.json", CutDayConfig.class));
        Mockito.when(loanCodeRepositoryProxy.queryLoanCodeConfigMap()).thenReturn(readFileMapList("/cutday/loanCodeConfigMap.json", LoanCodeConfigDO.class));
        Map<String, LoanEventMappingConfig> loanEventMappingConfigMap = readFileMap("/cutday/loanEventMappingConfig.json", LoanEventMappingConfig.class);
        Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfig = loanEventMappingConfigMap.values().stream().collect(Collectors.toMap(LoanEventMappingConfig::getLoanEventEnum, Function.identity()));


        Mockito.when(configs.getLoanEventMappingConfigMap()).thenReturn(loanEventMappingConfig);
        ReflectionTestUtils.setField(acctingItemProcess, "acctingService", acctingService);
        ReflectionTestUtils.setField(acctingService, "ledgerManager", ledgerManager);
        ReflectionTestUtils.setField(acctingService, "joinMergeService", joinMergeService);
        ReflectionTestUtils.setField(joinMergeService, "loanManager", loanManager);
        ReflectionTestUtils.setField(joinMergeService, "ledgerManager", ledgerManager);
        ReflectionTestUtils.setField(joinMergeService, "termManager", termManager);

    }

    /**
     * 非联合贷订单测试
     */
    @Test
    public void testNormalProcess() {
        CutDayContext context = loanInfoService.loadCutDayContext(new CutDayContext(), "1", 1L);
        context.getLoanDO().setIsJointLoan(Indicator.N);
        context = processAccting(context);
        Assert.assertEquals(1, context.getLoanCodeDOS().size());
        Assert.assertTrue(CollectionUtils.isEmpty(context.getSubLoanLogDOS()));
        Assert.assertTrue(CollectionUtils.isEmpty(context.getSubTermLogDOS()));
        Assert.assertEquals(1, context.getLoanLogDOs().size());
        Assert.assertEquals(1, context.getTermLogDOS().size());

        // ~ 验证term
        List<TermDO> termDOList = context.getTermDOList();
        Assert.assertEquals(210, (int)termDOList.stream().filter(termDO -> termDO.getTermNo() == 1).findFirst().get().getAcctingInt());
        context.getLoanCodeDOS().forEach(
                loanCodeDO-> {
                    Assert.assertEquals(loanCodeDO.getEvent(),LoanEventEnum.ACCTING.name());
                    Assert.assertEquals("0005",loanCodeDO.getLoanCode());
                }
        );
        Assert.assertEquals(210, context.getLoanCodeDOS().get(0).getAmount());
        Assert.assertEquals(context.getBizDate(),context.getLoanDO().getLastAcctingDate());

    }

    /**
     * 联合贷订单测试
     */
    @Test
    public void testJointProcess() {
        CutDayContext context = loanInfoService.loadCutDayContext(new CutDayContext(), "1", 1L);
        context = processAccting(context);
        Assert.assertEquals(3, context.getLoanCodeDOS().size());
        Assert.assertEquals(2, context.getSubLoanLogDOS().size());
        Assert.assertEquals(2, context.getSubTemMap().size());
        Assert.assertEquals(1, context.getLoanLogDOs().size());
        Assert.assertEquals(1, context.getTermLogDOS().size());

        // ~ 验证 loanDO
        LoanDO loanDO = context.getLoanDO();
        Assert.assertEquals(Indicator.Y, loanDO.getIsJointLoan());
        LocalDate bizDate = context.getBizDate();
        Assert.assertEquals(bizDate,loanDO.getLastAcctingDate());

        // ~ 验证term
        List<TermDO> termDOList = context.getTermDOList();
        Assert.assertEquals(210, (int)termDOList.stream().filter(termDO -> termDO.getTermNo() == 1).findFirst().get().getAcctingInt());

        //  ~ 验证 LoanExt
        context.getSubLoanExtDos().forEach(
                (k,v)->Assert.assertNotNull(v.getExtension().getAcctingAccuracyAmt())
        );
        // ~ 验证subLoan
        context.getSubLoanDos().forEach(
                (subLoan)->Assert.assertEquals(bizDate,subLoan.getLastAcctingDate())
        );
        // ~ 验证subTerm
        Assert.assertEquals(147,(int)context.getSubTemMap().get("AIJ202505290000011").get(0).getAcctingInt());
        Assert.assertEquals(63,(int)context.getSubTemMap().get("XDJ202505290000012").get(0).getAcctingInt());
        //  ~ 验证 LedgerSeqDO
        Assert.assertEquals(2,(int)context.getCurrentLedgerSeqMap().get("AIJ202505290000011").getEventId());
        // ~ 验证 subLoanExtDos
        Map<String, LoanExtDO> subLoanExtDos = context.getSubLoanExtDos();
        subLoanExtDos.forEach(
                (key,value)->{
                    Assert.assertNotNull(value.getExtension().getAcctingAccuracyAmt());
                });
        // ~ 验证loanCOdes
        context.getLoanCodeDOS().forEach(
                loanCodeDO-> {
                    Assert.assertEquals(loanCodeDO.getEvent(),LoanEventEnum.ACCTING.name());
                    Assert.assertEquals("0005",loanCodeDO.getLoanCode());
                }
        );

        Optional<LoanCodeDO> first = context.getLoanCodeDOS().stream().filter(loanCodeDO -> LoanTypeEnum.JOINT_LOAN_MAIN.name().equals(loanCodeDO.getLoanType())).findFirst();
        Assert.assertTrue(first.isPresent());
        Assert.assertEquals(210,first.get().getAmount());

        Map<String, LoanCodeDO> loanCodeDOMap = context.getLoanCodeDOS().stream()
                .filter(loanCodeDO -> LoanTypeEnum.JOINT_LOAN_SUB.name().equals(loanCodeDO.getLoanType()))
                .collect(Collectors.toMap(LoanCodeDO::getBillNo, Function.identity()));
        LoanCodeDO loanCode1 = loanCodeDOMap.get("AIJ202505290000011");
        LoanCodeDO loanCode2 = loanCodeDOMap.get("XDJ202505290000012");
        Assert.assertEquals(147,loanCode1.getAmount());
        Assert.assertEquals(63,loanCode2.getAmount());
    }

    @Test
    public void testIgnoreProcess() {
        CutDayContext context = loanInfoService.loadCutDayContext(new CutDayContext(), "1", 1L);
        context.setBizDate(DateUtil.convertLocalDate("2025-05-11"));
        context = processAccting(context);
        Assert.assertTrue(CollectionUtils.isEmpty(context.getLoanCodeDOS()));
        Assert.assertTrue(CollectionUtils.isEmpty(context.getLoanLogDOs()));
        Assert.assertTrue(CollectionUtils.isEmpty(context.getTermLogDOS()));
        Assert.assertTrue(CollectionUtils.isEmpty(context.getSubLoanLogDOS()));
        Assert.assertTrue(CollectionUtils.isEmpty(context.getSubTermLogDOS()));
        Assert.assertNull(context.getLoanDO().getLastAcctingDate());
    }

    /**
     * 由于doProcess是protected方法，测试代码通过process()方法调用
     */
    private CutDayContext processAccting(CutDayContext context) {
        try {
            ProcessData<CutDayContext, CutDayContext> processData = new ProcessData<>();
            processData.setReadData(context);
            ProcessData<CutDayContext, CutDayContext> result = acctingItemProcess.process(processData);
            return result != null ? result.getWriteDate() : null;
        } catch (Exception e) {
            throw new RuntimeException("处理失败", e);
        }
    }

}
