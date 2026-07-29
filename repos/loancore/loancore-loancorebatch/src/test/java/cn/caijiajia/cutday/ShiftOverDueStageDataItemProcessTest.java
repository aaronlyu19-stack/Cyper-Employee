package cn.caijiajia.cutday;

import cn.caijiajia.BaseTest;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.OverDueStage;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.cutday.CutDayConfig;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.manager.LoanCheckManager;
import cn.caijiajia.loancore.component.manager.LoanManager;
import cn.caijiajia.loancore.component.manager.TermManager;
import cn.caijiajia.loancore.component.service.cutday.JoinMergeService;
import cn.caijiajia.loancore.component.service.cutday.ShiftOverDueStageService;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.dal.dao.ILedgerSeqDao;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.impl.standard.LedgerSeqDaoImpl;
import cn.caijiajia.loancore.loancorebatch.LoanInfoService;
import cn.caijiajia.loancore.loancorebatch.context.BatchGlobalContext;
import cn.caijiajia.loancore.loancorebatch.context.CutDayContext;
import cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.process.ShiftOverDueStageDataItemProcess;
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
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zfl
 * @date 2025/6/5 15:46
 */
public class ShiftOverDueStageDataItemProcessTest extends BaseTest {

    @InjectMocks
    private LoanInfoService loanInfoService;
    @InjectMocks
    private final ShiftOverDueStageDataItemProcess shiftOverDueStageDataItemProcess = new ShiftOverDueStageDataItemProcess();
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
    private ShiftOverDueStageService shiftOverDueStageService;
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
    @Spy
    private LoanCheckManager loanCheckManager;

    @Override
    public void initData() {

        ReflectionTestUtils.setField(loanInfoService, "ledgerManager", ledgerManager);
        ReflectionTestUtils.setField(ledgerManager, "daoFactory", daoFactory);

        LocalDate localDate = DateUtil.convertLocalDate("2025-06-11");
        BatchGlobalContext.setBizDate(localDate);
        Mockito.when(loanQueryService.findLoan(Mockito.any(), Mockito.anyLong())).thenReturn(readFile("/cutday/accting/loan.json", LoanDO.class));
        Mockito.when(loanQueryService.findLoanExt(Mockito.any(), Mockito.anyString())).thenReturn(readFile("/cutday/accting/loanExt.json", LoanExtDO.class));
        Mockito.when(termQueryService.findTerm(Mockito.any(), Mockito.anyList())).thenReturn(readFileList("/cutday/accting/term.json", TermDO.class));
        Mockito.when(loanQueryService.findSubLoanByMainBill(Mockito.any(), Mockito.any())).thenReturn(readFileList("/cutday/accting/subLoan.json", SubLoanDO.class));
        Mockito.when(termQueryService.findSubTermByMainBills(Mockito.any(), Mockito.any())).thenReturn(readFileList("/cutday/accting/subTerm.json", SubTermDO.class));
        Mockito.when(daoFactory.getDao(ILedgerSeqDao.class)).thenReturn(ledgerSeqDao);
        Mockito.when(ledgerSeqDao.findLedgerSeq(Mockito.any(), Mockito.anyList())).thenReturn(readFileList("/cutday/ledgerSeq.json", LedgerSeqDO.class));

        Mockito.when(parameterGatewayProxy.getCutDayConfig(Mockito.anyString(), Mockito.anyString(), Mockito.anyString())).thenReturn(readFile("/cutday/cutDayConfig.json", CutDayConfig.class));
        Mockito.when(loanCodeRepositoryProxy.queryLoanCodeConfigMap()).thenReturn(readFileMapList("/cutday/loanCodeConfigMap.json", LoanCodeConfigDO.class));
        Map<String, LoanEventMappingConfig> loanEventMappingConfigMap = readFileMap("/cutday/loanEventMappingConfig.json", LoanEventMappingConfig.class);
        Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfig = loanEventMappingConfigMap.values().stream().collect(Collectors.toMap(LoanEventMappingConfig::getLoanEventEnum, Function.identity()));


        Mockito.when(configs.getLoanEventMappingConfigMap()).thenReturn(loanEventMappingConfig);
        ReflectionTestUtils.setField(shiftOverDueStageDataItemProcess, "shiftOverDueStageService", shiftOverDueStageService);
        ReflectionTestUtils.setField(shiftOverDueStageService, "ledgerManager", ledgerManager);
        ReflectionTestUtils.setField(shiftOverDueStageService, "joinMergeService", joinMergeService);
        ReflectionTestUtils.setField(shiftOverDueStageService, "loanManager", loanManager);
        ReflectionTestUtils.setField(shiftOverDueStageService, "ledgerManager", ledgerManager);
        ReflectionTestUtils.setField(shiftOverDueStageService, "termManager", termManager);
        ReflectionTestUtils.setField(shiftOverDueStageService, "loanCheckManager", loanCheckManager);
        ReflectionTestUtils.setField(joinMergeService, "loanManager", loanManager);
        ReflectionTestUtils.setField(joinMergeService, "ledgerManager", ledgerManager);
        ReflectionTestUtils.setField(joinMergeService, "termManager", termManager);
    }

    @Test
    public void testIgnoreProcess() {
        CutDayContext context = loanInfoService.loadCutDayContext(new CutDayContext(), "1", 1L);
        context.setBizDate(DateUtil.convertLocalDate("2025-06-28"));
        context = processShiftOverDueStage(context);
        Assert.assertTrue(CollectionUtils.isEmpty(context.getLoanCodeDOS()));
        Assert.assertTrue(CollectionUtils.isEmpty(context.getLoanLogDOs()));
        Assert.assertTrue(CollectionUtils.isEmpty(context.getTermLogDOS()));
        Assert.assertTrue(CollectionUtils.isEmpty(context.getSubLoanLogDOS()));
        Assert.assertTrue(CollectionUtils.isEmpty(context.getSubTermLogDOS()));
        context.getTermDOList().forEach(
                termDO -> Assert.assertEquals(OverDueStage.M0, termDO.getOverdueStage())
        );
    }

    @Test
    public void testJointProcess() {
        CutDayContext context = loanInfoService.loadCutDayContext(new CutDayContext(), "1", 1L);
        context.setBizDate(DateUtil.convertLocalDate("2025-06-30"));
        context = processShiftOverDueStage(context);
        Assert.assertEquals(18, context.getLoanCodeDOS().size());
        Assert.assertEquals(2, context.getSubLoanLogDOS().size());
        Assert.assertEquals(2, context.getSubTemMap().size());
        Assert.assertEquals(1, context.getLoanLogDOs().size());
        Assert.assertEquals(1, context.getTermLogDOS().size());
        context.getSubTemMap().values().forEach(
                terms -> terms.forEach(
                        termDO -> {
                            if(termDO.getTermNo() == 1){
                                Assert.assertEquals(OverDueStage.M1, termDO.getOverdueStage());
                            }else{
                                Assert.assertEquals(OverDueStage.M0, termDO.getOverdueStage());
                            }
                        }
                )
        );
        context.getTermDOList().forEach(
                termDO -> {
                    if(termDO.getTermNo() == 1){
                        Assert.assertEquals(OverDueStage.M1, termDO.getOverdueStage());
                    }else{
                        Assert.assertEquals(OverDueStage.M0, termDO.getOverdueStage());
                    }
                }
        );
        LoanDO mainLoanDO = context.getLoanDO();
        Assert.assertEquals(1, (int) mainLoanDO.getOverDueTerm());
        Assert.assertEquals(19850, (int) mainLoanDO.getOverDuePrin());
        Assert.assertEquals(450, (int) mainLoanDO.getOverDueInt());
        Assert.assertEquals(0, (int) mainLoanDO.getOverDuePen());
        Assert.assertEquals(20300, (int) mainLoanDO.getOverDueAmt());
        // ~ 验证tc
        context.getLoanCodeDOS().forEach(
                loanCodeDO -> {
                    Assert.assertEquals("8001", loanCodeDO.getLoanCode());
                    Assert.assertEquals(OverDueStage.M1.name(), loanCodeDO.getBillCutDayExceedStatus());
                }
        );
    }

    @Test
    public void testUnJointProcess() {
        CutDayContext context = loanInfoService.loadCutDayContext(new CutDayContext(), "1", 1L);
        context.setBizDate(DateUtil.convertLocalDate("2025-06-30"));
        context.getLoanDO().setIsJointLoan(Indicator.N);
        context = processShiftOverDueStage(context);
        Assert.assertEquals(6, context.getLoanCodeDOS().size());
        Assert.assertTrue(CollectionUtils.isEmpty(context.getSubLoanLogDOS()));
        Assert.assertTrue(CollectionUtils.isEmpty(context.getSubTermLogDOS()));
        Assert.assertEquals(1, context.getLoanLogDOs().size());
        Assert.assertEquals(1, context.getTermLogDOS().size());
        context.getTermDOList().forEach(
                        termDO -> {
                            if(termDO.getTermNo() == 1){
                                Assert.assertEquals(OverDueStage.M1, termDO.getOverdueStage());
                            }else{
                                Assert.assertEquals(OverDueStage.M0, termDO.getOverdueStage());
                            }
                        }
        );
        // ~ 验证tc
        context.getLoanCodeDOS().forEach(
                loanCodeDO -> {
                    Assert.assertEquals("8001", loanCodeDO.getLoanCode());
                    Assert.assertEquals(OverDueStage.M1.name(), loanCodeDO.getBillCutDayExceedStatus());
                }
        );
        LoanDO mainLoanDO = context.getLoanDO();
        Assert.assertEquals(1, (int) mainLoanDO.getOverDueTerm());
        Assert.assertEquals(19850, (int) mainLoanDO.getOverDuePrin());
        Assert.assertEquals(450, (int) mainLoanDO.getOverDueInt());
        Assert.assertEquals(0, (int) mainLoanDO.getOverDuePen());
        Assert.assertEquals(20300, (int) mainLoanDO.getOverDueAmt());
    }

    /**
     * 由于doProcess是protected方法，测试代码通过process()方法调用
     */
    private CutDayContext processShiftOverDueStage(CutDayContext context) {
        try {
            ProcessData<CutDayContext, CutDayContext> processData = new ProcessData<>();
            processData.setReadData(context);
            ProcessData<CutDayContext, CutDayContext> result = shiftOverDueStageDataItemProcess.process(processData);
            return result != null ? result.getWriteDate() : null;
        } catch (Exception e) {
            throw new RuntimeException("处理失败", e);
        }
    }

}
