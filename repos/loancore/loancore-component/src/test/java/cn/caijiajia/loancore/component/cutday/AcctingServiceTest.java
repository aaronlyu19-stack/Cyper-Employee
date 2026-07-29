package cn.caijiajia.loancore.component.cutday;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.component.ConfigMockUtil;
import cn.caijiajia.loancore.component.base.BaseBeanMock;
import cn.caijiajia.loancore.component.bo.cutday.AcctingBO;
import cn.caijiajia.loancore.component.bo.cutday.CutDayResult;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.config.ProcessorConfig;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.processor.FeeFunctionContext;
import cn.caijiajia.loancore.component.processor.IProcessor;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.accting.*;
import cn.caijiajia.loancore.component.service.cutday.AcctingService;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeOperationService;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.component.service.repay.RepayService;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.repository.LoanCodeRepositoryProxy;
import cn.caijiajia.loancore.repository.RepayRepositoryProxy;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/11/18 7:19 PM
 */
@Slf4j
public class AcctingServiceTest extends BaseTestWithoutSpring {

    @InjectMocks
    private AcctingService acctingService;
    @Spy
    private LedgerManager ledgerManager;
    @InjectMocks
    protected RepayService repayService;
    @Spy
    private LoanQueryService loanQueryService;
    @Spy
    private TermQueryService termQueryService;
    @Mock
    private ConfigsProxy configsProxy;
    @Mock
    private ParameterGatewayProxy parameterGatewayProxy;
    @Mock
    private LoanCodeRepositoryProxy loanCodeRepositoryProxy;
    @Mock
    private RepayRepositoryProxy repayRepositoryProxy;
    @Mock
    private ProcessorChain processorChain;


    @Override
    public void initData() {
        ReflectionTestUtils.setField(acctingService, "ledgerManager", ledgerManager);
        ProcessorConfig processorConfig = BaseBeanMock.mockProcessorConfig("config-processor.properties");
        processorChain = mockAcctingIncomeProcessMap(processorConfig, configsProxy);
        ReflectionTestUtils.setField(acctingService, "processorChain", processorChain);
        ReflectionTestUtils.setField(repayService, "processorChain", processorChain);
    }
    @Test
    public void accting1() {
        // 首期提前还清，首期内计提
        LocalDate bizDate = LocalDate.of(2024, 9, 11);
        AcctingBO acctingBO = mockData("cutday/case1", bizDate);
        CutDayResult cutDayResult = acctingService.accting(acctingBO);
        Assert.assertTrue(CollectionUtils.isEmpty(cutDayResult.getTermLogDOS()));
        Assert.assertTrue(CollectionUtils.isEmpty(cutDayResult.getLoanCodeDOS()));
        Assert.assertNull(cutDayResult.getLoanLogDO());
    }
    @Test
    public void accting2() {
        // 借款日第二天计提
        LocalDate bizDate = LocalDate.of(2024, 9, 11);
        AcctingBO acctingBO = mockData("cutday/accting/case_no_repay", bizDate);
        CutDayResult cutDayResult = acctingService.accting(acctingBO);
        System.out.println(JSONObject.toJSONString(cutDayResult));
        Assert.assertEquals(1, cutDayResult.getLoanCodeDOS().size());
        Assert.assertEquals(1, cutDayResult.getTermLogDOS().size());
        Assert.assertEquals(117, cutDayResult.getLoanCodeDOS().get(0).getAmount());
        Assert.assertEquals(acctingBO.getBizDate(), acctingBO.getLoanDO().getLastAcctingDate());
        Assert.assertEquals(acctingBO.getBizDate(), acctingBO.getTermDOList().get(0).getLastAcctingAt());
        Assert.assertEquals((Integer) 117, acctingBO.getTermDOList().get(0).getAcctingInt());
    }

    @Test
    public void accting3() {
        // 首期提前还清，首期内计提，同一天计提后再重跑计提
        LocalDate bizDate = LocalDate.of(2024, 9, 11);
        AcctingBO acctingBO = mockData("cutday/accting/case_no_repay_2", bizDate);
        LoanDO preLoanDO = LoanQueryMapper.INSTANCE.snapshotLoanDO(acctingBO.getLoanDO());
        List<TermDO> preTermDOs = LoanQueryMapper.INSTANCE.snapshotTermDOList(acctingBO.getTermDOList());
        CutDayResult cutDayResult = acctingService.accting(acctingBO);
        System.out.println(JSONObject.toJSONString(cutDayResult));
        Assert.assertTrue(CollectionUtils.isEmpty(cutDayResult.getTermLogDOS()));
        Assert.assertTrue(CollectionUtils.isEmpty(cutDayResult.getLoanCodeDOS()));
        Assert.assertNull(cutDayResult.getLoanLogDO());
        Assert.assertEquals(preLoanDO.getLastAcctingDate(), acctingBO.getLoanDO().getLastAcctingDate());
        Assert.assertEquals(preTermDOs.get(0).getLastAcctingAt(), acctingBO.getTermDOList().get(0).getLastAcctingAt());
    }

    @Test
    public void accting7() {
        // 首期提前还清，首期内计提，再重跑历史日期计提
        LocalDate bizDate = LocalDate.of(2024, 9, 10);
        AcctingBO acctingBO = mockData("cutday/accting/case_no_repay_2", bizDate);
        LoanDO preLoanDO = LoanQueryMapper.INSTANCE.snapshotLoanDO(acctingBO.getLoanDO());
        List<TermDO> preTermDOs = LoanQueryMapper.INSTANCE.snapshotTermDOList(acctingBO.getTermDOList());
        CutDayResult cutDayResult = acctingService.accting(acctingBO);
        System.out.println(JSONObject.toJSONString(cutDayResult));
        Assert.assertTrue(CollectionUtils.isEmpty(cutDayResult.getTermLogDOS()));
        Assert.assertTrue(CollectionUtils.isEmpty(cutDayResult.getLoanCodeDOS()));
        Assert.assertNull(cutDayResult.getLoanLogDO());
        Assert.assertEquals(preLoanDO.getLastAcctingDate(), acctingBO.getLoanDO().getLastAcctingDate());
        Assert.assertEquals(preTermDOs.get(0).getLastAcctingAt(), acctingBO.getTermDOList().get(0).getLastAcctingAt());
    }
    @Test
    public void accting4() {
        // 借款日第三天计提（第二天正常跑）
        LocalDate bizDate = LocalDate.of(2024, 9, 12);
        AcctingBO acctingBO = mockData("cutday/accting/case_no_repay_2", bizDate);
        CutDayResult cutDayResult = acctingService.accting(acctingBO);
        System.out.println(JSONObject.toJSONString(cutDayResult));
        Assert.assertEquals(1, cutDayResult.getLoanCodeDOS().size());
        Assert.assertEquals(1, cutDayResult.getTermLogDOS().size());
        Assert.assertEquals(58, cutDayResult.getLoanCodeDOS().get(0).getAmount());
        Assert.assertEquals(acctingBO.getBizDate(), acctingBO.getLoanDO().getLastAcctingDate());
        Assert.assertEquals(acctingBO.getBizDate(), acctingBO.getTermDOList().get(0).getLastAcctingAt());
        Assert.assertEquals((Integer) 175, acctingBO.getTermDOList().get(0).getAcctingInt());
    }
    @Test
    public void accting4_2() {
        // 第一期到期日当天计提（前几天正常跑）
        LocalDate bizDate = LocalDate.of(2024, 10, 10);
        AcctingBO acctingBO = mockData("cutday/accting/case_no_repay_2", bizDate);
        CutDayResult cutDayResult = acctingService.accting(acctingBO);
        System.out.println(JSONObject.toJSONString(cutDayResult));
        Assert.assertEquals(1, cutDayResult.getLoanCodeDOS().size());
        Assert.assertEquals(1, cutDayResult.getTermLogDOS().size());
        Assert.assertEquals(9883, cutDayResult.getLoanCodeDOS().get(0).getAmount());
        Assert.assertEquals(acctingBO.getBizDate(), acctingBO.getLoanDO().getLastAcctingDate());
        Assert.assertEquals(acctingBO.getBizDate(), acctingBO.getTermDOList().get(0).getLastAcctingAt());
        Assert.assertEquals((Integer) 10000, acctingBO.getTermDOList().get(0).getAcctingInt());
    }
    @Test
    public void accting5() {
        // 借款日第三天计提（第二天未跑）
        LocalDate bizDate = LocalDate.of(2024, 9, 12);
        AcctingBO acctingBO = mockData("cutday/accting/case_no_repay", bizDate);
        CutDayResult cutDayResult = acctingService.accting(acctingBO);
        System.out.println(JSONObject.toJSONString(cutDayResult));
        Assert.assertEquals(1, cutDayResult.getLoanCodeDOS().size());
        Assert.assertEquals(1, cutDayResult.getTermLogDOS().size());
        Assert.assertEquals(175, cutDayResult.getLoanCodeDOS().get(0).getAmount());
        Assert.assertEquals(acctingBO.getBizDate(), acctingBO.getLoanDO().getLastAcctingDate());
        Assert.assertEquals(acctingBO.getBizDate(), acctingBO.getTermDOList().get(0).getLastAcctingAt());
        Assert.assertEquals((Integer) 175, acctingBO.getTermDOList().get(0).getAcctingInt());
    }

    @Test
    public void accting6() {
        // 第一期逾期，第二期内计提
        LocalDate bizDate = LocalDate.of(2024, 10, 12);
        AcctingBO acctingBO = mockData("cutday/accting/case_no_repay", bizDate);
        CutDayResult cutDayResult = acctingService.accting(acctingBO);
        System.out.println(JSONObject.toJSONString(cutDayResult));
        Assert.assertEquals(1, cutDayResult.getLoanCodeDOS().size());
        Assert.assertEquals(1, cutDayResult.getTermLogDOS().size());
        Assert.assertEquals(78, cutDayResult.getLoanCodeDOS().get(0).getAmount());
        Assert.assertEquals(acctingBO.getBizDate(), acctingBO.getLoanDO().getLastAcctingDate());
        Assert.assertEquals(acctingBO.getBizDate(), acctingBO.getTermDOList().get(1).getLastAcctingAt());
    }

    @Test
    public void acctingWithAcctingAccuracyAmt() {
        LocalDate bizDate = LocalDate.of(2024, 10, 12);
        int acctCalcAmt = 1000;
        BigDecimal intRate = BigDecimal.valueOf(0.12);
        int usedDays = 1;
        TermDO termDO = new TermDO();
        termDO.setLastAcctingAt(bizDate);
        termDO.setSchdTotalInt(5);
        termDO.setPmtDueDate(bizDate.plusDays(3));
        LoanExtDO loanExtDO = new LoanExtDO();
        // 第一天计提，0.3333元，四舍五入为0。总误差0.333
        int acctingAmt = testCalcAcctingAmt(bizDate, acctCalcAmt, intRate, usedDays, termDO, loanExtDO);
        termDO.setAcctingInt(IntegerUtil.plus(termDO.getAcctingInt(), acctingAmt));
        System.out.println(loanExtDO.getExtension().getAcctingAccuracyAmt());
        Assert.assertEquals(0, acctingAmt);
        Assert.assertTrue(BigDecimal.valueOf(0.333333333333).compareTo(loanExtDO.getExtension().getAcctingAccuracyAmt()) == 0);

        // 第二天计提，累计0.666，四舍五入到1，总误差-0.333
        bizDate = bizDate.plusDays(1);
        acctingAmt = testCalcAcctingAmt(bizDate, acctCalcAmt, intRate, usedDays, termDO, loanExtDO);
        termDO.setAcctingInt(IntegerUtil.plus(termDO.getAcctingInt(), acctingAmt));
        System.out.println(loanExtDO.getExtension().getAcctingAccuracyAmt());
        Assert.assertEquals(1, acctingAmt);
        Assert.assertTrue(BigDecimal.valueOf(-0.333333333334).compareTo(loanExtDO.getExtension().getAcctingAccuracyAmt()) == 0);
        // 第三天计提，累计1，四舍五入到1，总误差0
        bizDate = bizDate.plusDays(1);
        acctingAmt = testCalcAcctingAmt(bizDate, acctCalcAmt, intRate, usedDays, termDO, loanExtDO);
        termDO.setAcctingInt(IntegerUtil.plus(termDO.getAcctingInt(), acctingAmt));
        System.out.println(loanExtDO.getExtension().getAcctingAccuracyAmt());
        Assert.assertEquals(0, acctingAmt);
        Assert.assertTrue(BigDecimal.valueOf(-0.000000000001).compareTo(loanExtDO.getExtension().getAcctingAccuracyAmt()) == 0);
        // 第四天到期日计提，累计1，四舍五入到1，总误差0
        bizDate = bizDate.plusDays(1);
        acctingAmt = testCalcAcctingAmt(bizDate, acctCalcAmt, intRate, usedDays, termDO, loanExtDO);
        termDO.setAcctingInt(IntegerUtil.plus(termDO.getAcctingInt(), acctingAmt));
        System.out.println(loanExtDO.getExtension().getAcctingAccuracyAmt());
        Assert.assertEquals(4, acctingAmt);
    }

    @Test
    public void accting8() {
        // 锁单中，不计提
        LocalDate bizDate = LocalDate.of(2024, 10, 12);
        AcctingBO acctingBO = mockData("cutday/accting/case_no_repay", bizDate);
        acctingBO.getTermDOList().forEach(termDO -> termDO.setPayFlag(Indicator.Y));
        CutDayResult cutDayResult = acctingService.accting(acctingBO);
        System.out.println(JSONObject.toJSONString(cutDayResult));
        Assert.assertEquals(0, cutDayResult.getLoanCodeDOS().size());
        Assert.assertEquals(0, cutDayResult.getTermLogDOS().size());
    }

    private int testCalcAcctingAmt(LocalDate bizDate, int acctCalcAmt, BigDecimal intRate, int usedDays, TermDO thisTerm, LoanExtDO loanExtDO) {
        try {
            Method method = AcctingService.class.getDeclaredMethod("calcAcctingAmt", LocalDate.class, int.class, BigDecimal.class, int.class, TermDO.class, LoanExtDO.class);
            method.setAccessible(true);
            return (int) method.invoke(acctingService, bizDate, acctCalcAmt, intRate, usedDays, thisTerm, loanExtDO);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            log.error("", e);
        }
        return 0;
    }

    private static AcctingBO mockData(String folder, LocalDate bizDate) {
        List<LoanDO> loanBOList = readFileList(  folder + "/loan.json", LoanDO.class);
        LoanDO loanDO = loanBOList.get(0);
        List<TermDO> termList = readFileList(folder + "/term.json", TermDO.class);

        AcctingBO acctingBO = new AcctingBO();
        acctingBO.setBizDate(bizDate);
        acctingBO.setLoanDO(loanDO);
        acctingBO.setLoanExtDO(new LoanExtDO());
        acctingBO.setTermDOList(termList);
        acctingBO.setLoanCodeConfigMap(ConfigMockUtil.mockCodeConfig());
        acctingBO.setLoanEventMappingConfig(ConfigMockUtil.mockEventMappingConfig().get(LoanEventEnum.ACCTING));
        Map<String, LedgerSeqDO> ledgerSeqDOMap = new HashMap<>();
        LedgerSeqDO ledgerSeqDO = new LedgerSeqDO().setBillNo(loanDO.getBillNo()).setUid(loanDO.getUid()).setEventId(1);
        ledgerSeqDOMap.put(loanDO.getBillNo(), ledgerSeqDO);
        acctingBO.setCurrentLedgerSeqMap(ledgerSeqDOMap);
        return acctingBO;
    }

    /**
     * mock无担保数据
     *
     * @param folder 文件夹
     * @param bizDate 业务日
     * @return AcctingBO
     */
    private static AcctingBO mockNoGuaranteeData(String folder, LocalDate bizDate) {
        LoanDO loanDO = readFile(  folder + "/loan.json", LoanDO.class);
        LoanExtDO loanExtDO = readFile(  folder + "/loanExtDo.json", LoanExtDO.class);
        List<TermDO> termList = readFileList(folder + "/term.json", TermDO.class);

        List<TermExtDO> termExtDOS = readFileList(folder + "/termExt.json", TermExtDO.class);


        AcctingBO acctingBO = new AcctingBO();
        acctingBO.setBizDate(bizDate);
        acctingBO.setLoanDO(loanDO);
        acctingBO.setLoanExtDO(new LoanExtDO());
        acctingBO.setTermDOList(termList);
        acctingBO.setTermExtDOList(termExtDOS);
        acctingBO.setLoanCodeConfigMap(ConfigMockUtil.mockCodeConfig());
        acctingBO.setLoanEventMappingConfig(ConfigMockUtil.mockEventMappingConfig().get(LoanEventEnum.ACCTING));
        acctingBO.setLoanExtDO(loanExtDO);
        Map<String, LedgerSeqDO> ledgerSeqDOMap = new HashMap<>();
        LedgerSeqDO ledgerSeqDO = new LedgerSeqDO().setBillNo(loanDO.getBillNo()).setUid(loanDO.getUid()).setEventId(1);
        ledgerSeqDOMap.put(loanDO.getBillNo(), ledgerSeqDO);
        acctingBO.setCurrentLedgerSeqMap(ledgerSeqDOMap);
        return acctingBO;
    }

    /**
     * 测试无担保数据_未调账_未计提充足
     */
    @Test
    public void acctingNoGuarantee_withoutAdjust_unAcctingEnough() {
        // 借款日第10天计提
        LocalDate bizDate = LocalDate.of(2025, 8, 16);
        AcctingBO acctingBO = mockNoGuaranteeData("cutday/accting/case_no_guarantee/no_repay", bizDate);
        CutDayResult cutDayResult = acctingService.accting(acctingBO);
        Assert.assertEquals(acctingBO.getBizDate(), acctingBO.getLoanDO().getLastAcctingDate());
        Assert.assertEquals(2, cutDayResult.getLoanCodeDOS().size());
        Assert.assertEquals(1, cutDayResult.getTermLogDOS().size());
        LoanCodeDO loanCode1 = this.getLoanCodeDo(cutDayResult.getLoanCodeDOS(), "0005", TermComponentType.ACCTING);
        Assert.assertEquals(220, loanCode1.getAmount());
        Assert.assertEquals("XDCH2025120610000060300", loanCode1.getTermId());
        LoanCodeDO loanCode2 = this.getLoanCodeDo(cutDayResult.getLoanCodeDOS(), "0012", TermComponentType.UN_ACCTING);
        Assert.assertEquals(220, loanCode2.getAmount());
        TermExtLogDO termExtLogDO = this.getTermExtLogDO(LoanEventEnum.ACCTING,
                cutDayResult.getTermExtLogDOList(), "XDCH2025120610000060300");
        Assert.assertEquals(220, termExtLogDO.getPostOriAcctingInt().intValue());
        Assert.assertEquals(313, termExtLogDO.getPostUnAcctingInt().intValue());
        Assert.assertEquals(313, termExtLogDO.getPostOriUnAcctingInt().intValue());
        CutDayResult except = readFile("cutday/accting/case_no_guarantee/no_repay/result" + "/case1.json", CutDayResult.class);
        check(except,cutDayResult);
        Assert.assertEquals(0, BigDecimal.valueOf(-0.24444444464).compareTo(acctingBO.getLoanExtDO().getExtension().getAcctingAccuracyAmt()));
    }
    /**
     * 测试无担保数据_第26天计提
     * 借款日：2025-08-06
     * 计提日：2025-09-01（第26天）
     * 第一期到期日：2025-09-06
     * 场景：第一期内，接近到期日，继续计提
     */
    @Test
    public void acctingNoGuarantee_day26() {
        // 借款日第26天计提
        LocalDate bizDate = LocalDate.of(2025, 9, 1);
        AcctingBO acctingBO = mockNoGuaranteeData("cutday/accting/case_no_guarantee/no_repay", bizDate);
        CutDayResult cutDayResult = acctingService.accting(acctingBO);
        CutDayResult except = readFile("cutday/accting/case_no_guarantee/no_repay/result" + "/case2.json", CutDayResult.class);
        check(except,cutDayResult);
        Assert.assertEquals(0, BigDecimal.valueOf(0).compareTo(acctingBO.getLoanExtDO().getExtension().getAcctingAccuracyAmt()));
    }

    /**
     * 测试无担保数据_第26天计提
     * 借款日：2025-08-06
     * 计提日：2025-09-07（第32天）
     * 第一期到期日：2025-09-07
     * 场景：第一期内，接近到期日，继续计提
     */
    @Test
    public void acctingNoGuarantee_term2_day01() {
        // 第二期第一天
        LocalDate bizDate = LocalDate.of(2025, 9, 7);
        AcctingBO acctingBO = mockNoGuaranteeData("cutday/accting/case_no_guarantee/no_repay", bizDate);
        CutDayResult cutDayResult = acctingService.accting(acctingBO);
        CutDayResult except = readFile("cutday/accting/case_no_guarantee/no_repay/result" + "/case3.json", CutDayResult.class);
        check(except,cutDayResult);
        Assert.assertEquals(0, BigDecimal.valueOf(0.362636111099220).compareTo(acctingBO.getLoanExtDO().getExtension().getAcctingAccuracyAmt()));
    }

    /**
     * 计提流程模拟
     * @see cn.caijiajia.loancore.function.enums.processor.accting.AcctingWithoutGuaranteeProcessorType
     */
    private ProcessorChain mockAcctingIncomeProcessMap(ProcessorConfig processorConfig, ConfigsProxy configsProxy) {
        // 创建所有Accting相关的processor
        AcctingIncomeCheckProcessor acctingIncomeCheckProcessor = Mockito.spy(AcctingIncomeCheckProcessor.class);
        ReflectionTestUtils.setField(acctingIncomeCheckProcessor, "acctingService", acctingService);

        AcctingCalculatorProcessor acctingCalculatorProcessor = Mockito.spy(AcctingCalculatorProcessor.class);
        ReflectionTestUtils.setField(acctingCalculatorProcessor, "acctingService", acctingService);

        AcctingLoanCodeGenerateProcess acctingLoanCodeGenerateProcess = Mockito.spy(AcctingLoanCodeGenerateProcess.class);

        AcctingAdjustCalculatorProcessor acctingAdjustCalculatorProcessor = Mockito.spy(AcctingAdjustCalculatorProcessor.class);
        ReflectionTestUtils.setField(acctingAdjustCalculatorProcessor, "acctingService", acctingService);

        AcctingAdjustLoanCodeGenerateProcess acctingAdjustLoanCodeGenerateProcess = Mockito.spy(AcctingAdjustLoanCodeGenerateProcess.class);

        AcctingIncomeProcess acctingIncomeProcess = Mockito.spy(AcctingIncomeProcess.class);
        LoanCodeOperationService loanCodeOperationService = Mockito.spy(LoanCodeOperationService.class);
        ReflectionTestUtils.setField(acctingIncomeProcess, "loanCodeOperationService", BaseBeanMock.mockLoanCodeOperationService());
        ReflectionTestUtils.setField(acctingIncomeProcess, "ledgerManager", ledgerManager);
        // 将processor放入map
        Map<String, IProcessor<? extends FeeFunctionContext>> feeFunctionProcessorMap = Maps.newHashMap();
        feeFunctionProcessorMap.put("AcctingIncomeCheckProcessor", acctingIncomeCheckProcessor);
        feeFunctionProcessorMap.put("AcctingCalculatorProcessor", acctingCalculatorProcessor);
        feeFunctionProcessorMap.put("AcctingLoanCodeGenerateProcess", acctingLoanCodeGenerateProcess);
        feeFunctionProcessorMap.put("AcctingAdjustCalculatorProcessor", acctingAdjustCalculatorProcessor);
        feeFunctionProcessorMap.put("AcctingAdjustLoanCodeGenerateProcess", acctingAdjustLoanCodeGenerateProcess);
        feeFunctionProcessorMap.put("AcctingIncomeProcess", acctingIncomeProcess);

        return BaseBeanMock.mockProcessorChain(feeFunctionProcessorMap, processorConfig);
    }


}