package cn.caijiajia.loancore.component.service.repay;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.req.RepayIncomeReq;
import cn.caijiajia.loancore.common.resp.RepayIncomeLoanDetail;
import cn.caijiajia.loancore.common.resp.RepayIncomeResp;
import cn.caijiajia.loancore.common.resp.RepayIncomeTermDetail;
import cn.caijiajia.loancore.component.ConfigMockUtil;
import cn.caijiajia.loancore.component.base.BaseBeanMock;
import cn.caijiajia.loancore.component.bo.common.RepayGrayConfig;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayConfig;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.config.ProcessorConfig;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.mapper.RepayMapper;
import cn.caijiajia.loancore.component.processor.FeeFunctionContext;
import cn.caijiajia.loancore.component.processor.IProcessor;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.repay.*;
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContextV2;
import cn.caijiajia.loancore.component.processor.repay.v2.RepayGroupByBillProcessor;
import cn.caijiajia.loancore.component.processor.repay.v2.income.JointLoanRepayIncomeProcessor;
import cn.caijiajia.loancore.component.processor.repay.v2.income.NormalLoanRepayIncomeProcessor;
import cn.caijiajia.loancore.component.processor.repay.v2.income.RepayIncomeV2Processor;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.dal.dao.*;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.enums.processor.repay.income.RepayIncomeProcessorType;
import cn.caijiajia.loancore.function.enums.processor.repay.income.RepayIncomeProcessorTypeV2;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import cn.caijiajia.loancore.repository.LoanCodeRepositoryProxy;
import cn.caijiajia.loancore.repository.RepayRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.RepayDTO;
import cn.caijiajia.loancore.repository.dto.SubRepayDTO;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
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
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/10/16 2:12 PM
 */
public class RepayIncomeTest extends BaseTestWithoutSpring {

    @InjectMocks
    protected RepayService repayService;
    @Spy
    private LedgerManager ledgerManager;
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


    /**
     * 还款入账验证case
     * key: 用例编号
     * val: mock数据路径
     */
    private static final Map<Integer, MockDataPath> REPAY_INCOME_CASE = Maps.newHashMap();

    public static final String CASE_BASE_PATH = "repay/income/case/";

    static {
        // 提前结清场景，按定价按日计息，单扣款单，全部还款
        REPAY_INCOME_CASE.put(1, new MockDataPath("case1"));

// ====================================================暂不支持多扣款单场景=====================================================
        // 提前结清场景，按定价按日计息，多扣款单，全部还款，第一个扣款单覆盖第一期部分本金
//        REPAY_INCOME_CASE.put(2, new MockDataPath("more_deduct01", "more_deduct01_resp", "case1_loan", "case1_term", "case1_order", "case1_lendConfig", "case1_repayConfig"));
        // 提前结清场景，按定价按日计息，多扣款单，全部还款，第一个扣款单大于第一期本金，横向入账
//        REPAY_INCOME_CASE.put(3, new MockDataPath("more_deduct02", "more_deduct02_resp", "case1_loan", "case1_term", "case1_order", "case1_lendConfig", "case1_repayConfig"));
        // 提前结清场景，按定价按日计息，多扣款单，全部还款，第一个扣款单大于第一期本金，纵向入账
//        REPAY_INCOME_CASE.put(4, new MockDataPath("more_deduct02", "more_deduct02_2_resp", "case1_loan", "case1_term", "case1_order", "case1_lendConfig", "repayConfig_incomeOrder_component"));
        // 提前结清场景，按定价按日计息，多扣款单，部分还款，第一个扣款单大于第一期本金，纵向入账
//        REPAY_INCOME_CASE.put(5, new MockDataPath("more_deduct03", "more_deduct03_resp", "case1_loan", "case1_term", "case1_order", "case1_lendConfig", "repayConfig_incomeOrder_component"));
        // 3期订单 逾期提前结清场景，按定价按日计息，多扣款单，部分还款，第一个扣款单大于逾期部分金额【实际不存在，多场景多扣款单时，上游会分别入账】，逾期提前结清纵向
//        REPAY_INCOME_CASE.put(6, new MockDataPath("more_deduct04", "more_deduct04_resp", "case1_loan", "case1_term", "case4_order", "case1_lendConfig", "repayConfig_incomeOrder_component"));
        // 同场景6，提前结清计算按计提金额
//        REPAY_INCOME_CASE.put(7, new MockDataPath("more_deduct04", "more_deduct04_accting_resp", "case1_loan", "case1_term", "case4_order", "case1_lendConfig", "repayConfig_accting_settle"));
// ====================================================暂不支持多扣款单场景=====================================================

        // 按计提提前结清，出账触发计提冲销
        REPAY_INCOME_CASE.put(8, new MockDataPath("accting_case1_req", "accting_case1_resp", "case1_loan", "accting_case1_term", "case1_order", "case1_lendConfig", "repayConfig_accting_settle","accting_case1_result_dto"));
        // 分期已逾期出账， 然后 逾期+提前结清，按计提金额
        REPAY_INCOME_CASE.put(9, new MockDataPath("accting_case1_req", "accting_case2_resp", "case1_loan", "accting_case2_term", "case4_order", "case1_lendConfig", "repayConfig_accting_settle","accting_case2_result_dto"));

        // 单联合贷订单提前结清还款入账
        REPAY_INCOME_CASE.put(10, new MockDataPath("joint_case1"));

        // 分期预代偿后，实际代偿前，发生还款：此时term表代偿状态字段不变，仍然为P，term_log中处理为N
        REPAY_INCOME_CASE.put(11, new MockDataPath("accting_case3_req", "accting_case3_resp", "case1_loan", "accting_case3_term", "case4_order", "case1_lendConfig", "repayConfig_accting_settle","accting_case3_result_dto"));

    }

    @Override
    public void initData() {
        ProcessorConfig processorConfig = BaseBeanMock.mockProcessorConfig("config-processor.properties");
        processorChain = mockRepayIncomeProcessMap(processorConfig, configsProxy);
        ReflectionTestUtils.setField(repayService, "processorChain", processorChain);
    }

    @Test
    public void testRepayIncome() {
        int key = 11;
        MockDataPath mockDataPath = REPAY_INCOME_CASE.get(key);
        repayIncomeCheck(mockDataPath);

    }

    @Test
    public void testAllRepayIncome() {
        boolean allPass = true;
        for (Map.Entry<Integer, MockDataPath> entry : REPAY_INCOME_CASE.entrySet()) {
            MockDataPath mockDataPath = entry.getValue();
            try {
                repayIncomeCheck(mockDataPath);
//                System.out.println("校验通过，" + entry.getKey());
            } catch (Throwable e) {
                System.out.printf("校验异常，%s path：%s，msg:【%s】", entry.getKey(), mockDataPath.getCaseNo(), e);
                allPass = false;
            }
        }
        Assert.assertTrue(allPass);
    }

    /**
     * 还款入账V2流程测试，验证全部数据库DO
     */
    @Test
    public void testRepayIncomeV2Process() {
        int key = 11;
        MockDataPath mockDataPath = REPAY_INCOME_CASE.get(key);
        processCheck(mockDataPath);
    }

    /**
     * 还款入账V2流程测试，验证全部数据库DO
     */
    @Test
    public void testAllRepayIncomeV2Process() {
        boolean allPass = true;
        for (Map.Entry<Integer, MockDataPath> entry : REPAY_INCOME_CASE.entrySet()) {
            MockDataPath mockDataPath = entry.getValue();
            try {
                processCheck(mockDataPath);
//                System.out.println("校验通过，" + entry.getKey());
            } catch (Throwable e) {
                System.out.printf("校验异常，%s path：%s，msg:【%s】", entry.getKey(), mockDataPath.getCaseNo(), e);
                allPass = false;
            }
        }
        Assert.assertTrue(allPass);
    }

    public void processCheck(MockDataPath mockDataPath) {
        mockData(mockDataPath);
        RepayIncomeReq req = readFile(CASE_BASE_PATH + mockDataPath.getCaseNo(), RepayIncomeReq.class);
        RepayBO repayBO = RepayMapper.INSTANCE.convertRepay(req);
        final SystemStatusDO systemStatusDO = new SystemStatusDO().setBusinessDate(LocalDate.now()).setProcessDate(LocalDate.now());
        RepayIncomeContextV2 context = new RepayIncomeContextV2();
        context.setOrg(systemStatusDO.getOrg());
        context.setBusinessDate(systemStatusDO.getBusinessDate());
        context.setRepayBO(repayBO);
        processorChain.doProcess(context, RepayIncomeProcessorTypeV2.getProcessorList());
        checkResult(mockDataPath, context);
    }

    public void checkResult(MockDataPath mockDataPath, RepayIncomeContextV2 context) {
        checkTrialResp(mockDataPath.getResp(), RepayIncomeResp.newSuccessResp(new RepayIncomeResp()).setRepayIncomeLoanMap(context.getRepayIncomeLoanMap()));
        checkDTO(mockDataPath.getDto(), context.getRepayDTO());
        checkSubDTO(mockDataPath.getSubDto(), context.getSubRepayDTO());
    }

    private void checkDTO(String path, RepayDTO actualResp) {
        RepayDTO exceptResp = readFile(CASE_BASE_PATH + path, RepayDTO.class);
        if (exceptResp == null) {
            return;
        }
        try {
            checkLoanCodeList(exceptResp.getLoanCodeDOS(), actualResp.getLoanCodeDOS());
            checkLoanList(exceptResp.getLoanList(), actualResp.getLoanList());
            checkLoanList(exceptResp.getLoanLogDOS(), actualResp.getLoanLogDOS());
            checkTermList(exceptResp.getTermList(), actualResp.getTermList());
            checkTermList(exceptResp.getTermLogList(), actualResp.getTermLogList());
            checkLoanList(exceptResp.getOrderList(), actualResp.getOrderList());
        } catch (Throwable e) {
            System.out.println("异常：" + path + "，exceptResp:" + JSONObject.toJSONString(exceptResp));
            System.out.println("异常：" + path + "，actualResp:" + JSONObject.toJSONString(actualResp));
            throw e;
        }
    }


    private <T> void checkLoanList(List<T> exceptList, List<T> actualList) {
        exceptList.forEach(exceptObj -> {
            T actualObj = actualList.stream().filter(actual -> getBillNo(exceptObj).equals(getBillNo(actual))).findFirst().orElseThrow(() -> new RuntimeException(String.format("无对应数据：%s", getBillNo(exceptObj))));
            try {
                check(exceptObj, actualObj);
            } catch (Exception e) {
                throw new RuntimeException(StringUtils.joinWith(",", getBillNo(exceptObj), e.getMessage()), e);
            }
        });
        Assert.assertEquals(exceptList.size(), actualList.size());
    }
    private <T> void checkTermList(List<T> exceptList, List<T> actualList) {
        exceptList.forEach(exceptObj -> {
            T actualObj = actualList.stream().filter(actual -> getTermId(exceptObj).equals(getTermId(actual))).findFirst().orElseThrow(() -> new RuntimeException(String.format("无对应数据：%s", getTermId(exceptObj))));
            try {
                check(exceptObj, actualObj);
            } catch (Throwable e) {
                throw new RuntimeException(StringUtils.joinWith(",", getTermId(exceptObj), e.getMessage()), e);
            }
        });
        Assert.assertEquals(exceptList.size(), actualList.size());
    }
    private void checkLoanCodeList(List<LoanCodeDO> exceptList, List<LoanCodeDO> actualList) {
        exceptList.forEach(exceptObj -> {
            LoanCodeDO actualObj = actualList.stream().filter(actual -> exceptObj.getTermId().equals(actual.getTermId()) &&
                    exceptObj.getLoanCode().equals(actual.getLoanCode()) &&
                    exceptObj.getBalanceComponent().equals(actual.getBalanceComponent())).findFirst().orElseThrow(() -> new RuntimeException(String.format("无对应数据：%s,%s,%s", exceptObj.getTermId(), exceptObj.getLoanCode(), exceptObj.getBalanceComponent())));
            try {
                check(exceptObj, actualObj);
            } catch (Exception e) {
                throw new RuntimeException(StringUtils.joinWith(",", exceptObj.getTermId(),exceptObj.getLoanCode(), e.getMessage()), e);
            }
        });
        Assert.assertEquals(exceptList.size(), actualList.size());
    }

    private static <T> String getBillNo(T exceptLoan) {
        String billNo = null;
        try {
            billNo = (String) ReflectionTestUtils.getField(exceptLoan, "billNo");
        } catch (Exception ignore) {
            // ignore
        }
        if (billNo == null) {
            try {
                billNo = (String) ReflectionTestUtils.getField(exceptLoan, "subBillNo");
            } catch (Exception ignore) {
                // ignore
            }
        }
        return billNo;
    }
    private static <T> String getTermId(T term) {
        return (String) ReflectionTestUtils.getField(term, "termId");
    }

    private void checkSubDTO(String path, SubRepayDTO actualResp) {
        SubRepayDTO exceptResp = readFile(CASE_BASE_PATH + path, SubRepayDTO.class);
        if (exceptResp == null) {
            return;
        }

        try {
            checkLoanList(exceptResp.getLoanList(), actualResp.getLoanList());
            checkLoanList(exceptResp.getLoanLogDOS(), actualResp.getLoanLogDOS());
            checkTermList(exceptResp.getTermList(), actualResp.getTermList());
            checkTermList(exceptResp.getTermLogList(), actualResp.getTermLogList());
            checkLoanCodeList(exceptResp.getLoanCodeDOS(), actualResp.getLoanCodeDOS());
        } catch (Throwable e) {
            System.out.println("异常：" + path + "，exceptResp:" + JSONObject.toJSONString(exceptResp));
            System.out.println("异常：" + path + "，actualResp:" + JSONObject.toJSONString(actualResp));
            throw e;
        }

    }
    private void repayIncomeCheck(MockDataPath mockDataPath) {
        RepayIncomeReq req = readFile(CASE_BASE_PATH + mockDataPath.getCaseNo(), RepayIncomeReq.class);
        RepayBO repayBO = RepayMapper.INSTANCE.convertRepay(req);

        mockData(mockDataPath);
        Mockito.doAnswer(invocation -> {
            System.out.println(JSONObject.toJSONString(invocation.getArguments()));
            return invocation.getArguments();
        }).when(repayRepositoryProxy).repayIncome(Mockito.any(), Mockito.any());

        RepayIncomeResp actualResp = repayService.repayIncome(repayBO);

        System.out.println("actualResp:" + JSONObject.toJSONString(actualResp));
        checkTrialResp(mockDataPath.getResp(), actualResp);
    }

    /**
     * 还款入账流程模拟
     * @see RepayIncomeProcessorType
     * @see RepayIncomeProcessorTypeV2
     */
    private ProcessorChain mockRepayIncomeProcessMap(ProcessorConfig processorConfig, ConfigsProxy configs) {
        RepayAmountIncomeProcessor repayAmountIncomeProcessor = BaseBeanMock.mockRepayAmountIncomeProcessor();
        RepayIncomeOrderLoadAndCheckProcessor repayIncomeOrderLoadAndCheckProcessor = BaseBeanMock.mockRepayIncomeOrderLoanAndCheckProcessor(loanQueryService, termQueryService);
        RepayTrialProcessor repayTrialProcessor = BaseBeanMock.mockRepayTrialProcessor(processorConfig);
        RepayIncomeProcessor repayIncomeProcessor = BaseBeanMock.mockRepayIncomeProcessor(ledgerManager,repayRepositoryProxy,loanQueryService,termQueryService);
        RepayLoanCodeGenerateProcessor repayLoanCodeGenerateProcessor = BaseBeanMock.mockRepayLoanCodeGenerateProcessor(loanCodeRepositoryProxy);
        RepaySchdLoanCodeProcessor repaySchdLoanCodeProcessor = BaseBeanMock.mockRepaySchdLoanCodeProcessor(loanCodeRepositoryProxy);

        NormalLoanRepayIncomeProcessor normalLoanRepayIncomeProcessor = BaseBeanMock.mockNormalLoanRepayIncomeProcessor(processorConfig,loanCodeRepositoryProxy,
                loanQueryService,termQueryService,ledgerManager);
        Map<String, IProcessor<? extends FeeFunctionContext>> feeFunctionProcessorMap = Maps.newHashMap();
        RepayConfigProcessor repayConfigProcessor = BaseBeanMock.mockRepayConfigProcessor(parameterGatewayProxy, configs);
        RepayIncomeV2Processor repayIncomeV2Processor = BaseBeanMock.mockRepayIncomeV2Processor();
        JointLoanRepayIncomeProcessor jointLoanRepayIncomeProcessor = BaseBeanMock.mockJointLoanRepayIncomeProcessor(processorConfig,loanCodeRepositoryProxy,
                loanQueryService,termQueryService,ledgerManager);
        feeFunctionProcessorMap.put("RepayConfigProcessor", repayConfigProcessor);
        feeFunctionProcessorMap.put("RepayIncomeOrderLoadAndCheckProcessor", repayIncomeOrderLoadAndCheckProcessor);
        feeFunctionProcessorMap.put("RepayTrialProcessor", repayTrialProcessor);
        feeFunctionProcessorMap.put("RepaySchdLoanCodeProcessor", repaySchdLoanCodeProcessor);
        feeFunctionProcessorMap.put("RepayLoanCodeGenerateProcessor", repayLoanCodeGenerateProcessor);
        feeFunctionProcessorMap.put("RepayAmountIncomeProcessor", repayAmountIncomeProcessor);
        feeFunctionProcessorMap.put("RepayIncomeProcessor", repayIncomeProcessor);
        feeFunctionProcessorMap.put("RepayGroupByBillProcessor", Mockito.spy(RepayGroupByBillProcessor.class));
        feeFunctionProcessorMap.put("JointLoanRepayIncomeProcessor", jointLoanRepayIncomeProcessor);
        feeFunctionProcessorMap.put("NormalLoanRepayIncomeProcessor", normalLoanRepayIncomeProcessor);
        feeFunctionProcessorMap.put("RepayIncomeV2Processor", repayIncomeV2Processor);

        return BaseBeanMock.mockProcessorChain(feeFunctionProcessorMap, processorConfig);
    }

    public void mockData(MockDataPath mockDataPath) {
        LendConfig lendConfig = readFile(CASE_BASE_PATH + mockDataPath.getLendConfig(), LendConfig.class);
        Mockito.when(parameterGatewayProxy.getLendConfig(Mockito.any())).thenReturn(lendConfig);

        RepayConfig repayConfig = readFile(CASE_BASE_PATH + mockDataPath.getRepayConfig(), RepayConfig.class);
        Mockito.when(parameterGatewayProxy.getRepayConfig(Mockito.any())).thenReturn(repayConfig);

        DaoFactory daoFactory = BaseBeanMock.mockDaoFactory(loanQueryService, termQueryService, ledgerManager);

        List<OrderDO> orderDOS = readFileList(CASE_BASE_PATH + mockDataPath.getOrder(), OrderDO.class);
        Mockito.when(daoFactory.getDao(IOrderDao.class).findOrderListByOrigOrderId(Mockito.any(), Mockito.any())).thenReturn(orderDOS);

        List<LoanDO> loanDOList = readFileList(CASE_BASE_PATH + mockDataPath.getLoan(), LoanDO.class);
        Mockito.when(daoFactory.getDao(ILoanDao.class).findLoanList(Mockito.any(), Mockito.anyList())).thenReturn(loanDOList);

        List<TermDO> termDOList = readFileList(CASE_BASE_PATH + mockDataPath.getTerm(), TermDO.class);
        Mockito.when(daoFactory.getDao(ITermDao.class).findTermList(Mockito.any(), Mockito.anyList())).thenReturn(termDOList);

//        List<TermDO> termDOList = readFileList(CASE_BASE_PATH + mockDataPath.getTerm(), TermDO.class);
        List<TermTagDO> termTagDOList = Lists.newArrayList();
        Mockito.when(daoFactory.getDao(ITermTagDao.class).findTermTagList(Mockito.any(), Mockito.anyList())).thenReturn(termTagDOList);



        List<SubLoanDO> subLoanDOList = readFileList(CASE_BASE_PATH + mockDataPath.getSubLoan(), SubLoanDO.class);
        Mockito.when(daoFactory.getDao(ISubLoanDao.class).findLoanByMainBillNos(Mockito.any(), Mockito.anyList())).thenReturn(subLoanDOList);
        Mockito.when(daoFactory.getDao(ISubLoanDao.class).findLoanBySubBillNos(Mockito.any(), Mockito.anyList())).thenReturn(subLoanDOList);
        List<SubTermDO> subTermDOList = readFileList(CASE_BASE_PATH + mockDataPath.getSubTerm(), SubTermDO.class);
        Mockito.when(daoFactory.getDao(ISubTermDao.class).findSubTermListByMainBillNos(Mockito.any(), Mockito.anyList())).thenReturn(subTermDOList);
        Mockito.when(daoFactory.getDao(ISubTermDao.class).findSubTermListBySubBillNos(Mockito.any(), Mockito.anyList())).thenReturn(subTermDOList);

        // LedgerSeqDO不影响最终逻辑，暂不以文件mock
        List<LedgerSeqDO> ledgerSeqDOS = loanDOList.stream().map(loanDO -> {
            LedgerSeqDO ledgerSeqDO = new LedgerSeqDO();
            ledgerSeqDO.setUid(loanDO.getUid());
            ledgerSeqDO.setBillNo(loanDO.getBillNo());
            ledgerSeqDO.setEventId(0);
            return ledgerSeqDO;
        }).collect(Collectors.toList());
        Mockito.when(daoFactory.getDao(ILedgerSeqDao.class).findLedgerSeq(Mockito.any(), Mockito.anyList())).thenReturn(ledgerSeqDOS);

        Mockito.when(configsProxy.getRepayGrayConfig()).thenAnswer(it ->
                RepayGrayConfig.builder().repayGrayType(RepayGrayConfig.RepayGrayType.BY_UID).uidPrefixes(Lists.newArrayList()).build());
        Mockito.when(configsProxy.getLoanEventMappingConfigMap()).thenReturn(ConfigMockUtil.mockEventMappingConfig());
        Mockito.when(loanCodeRepositoryProxy.queryLoanCodeConfigMap()).thenReturn(ConfigMockUtil.mockCodeConfig());

        DailyRepositoryProxy dailyRepositoryProxy = Mockito.mock(DailyRepositoryProxy.class);
        repayService.setDailyRepositoryProxy(dailyRepositoryProxy);
        Mockito.when(dailyRepositoryProxy.querySystemStatus()).thenAnswer(it -> new SystemStatusDO().setOrg("SHUHE")
                .setBusinessDate(LocalDate.now()).setProcessDate(LocalDate.now()));
    }

    private void checkTrialResp(String path, RepayIncomeResp actualResp) {
        RepayIncomeResp exceptResp = readFile(CASE_BASE_PATH + path, RepayIncomeResp.class);
        try {
            exceptResp.getRepayIncomeLoanMap().forEach((key, value) -> {
                Assert.assertTrue(actualResp.getRepayIncomeLoanMap().containsKey(key));
                checkTrialResp(value, actualResp.getRepayIncomeLoanMap().get(key));
            });
        } catch (Throwable e) {
            System.out.println("异常：" + path + "，exceptResp:" + JSONObject.toJSONString(exceptResp));
            System.out.println("异常：" + path + "，actualResp:" + JSONObject.toJSONString(actualResp));
            throw e;
        }
    }

    private void checkTrialResp(List<RepayIncomeLoanDetail> exceptIncomeLoanDetails, List<RepayIncomeLoanDetail> actualIncomeLoanDetails) {
        exceptIncomeLoanDetails.forEach(exceptIncomeLoanDetail -> {
            RepayIncomeLoanDetail actualIncomeLoanDetail = actualIncomeLoanDetails.stream().filter(e -> e.getBillNo().equals(exceptIncomeLoanDetail.getBillNo())).findFirst().orElseThrow(() -> new RuntimeException(String.format("无对应数据：%s", exceptIncomeLoanDetail.getBillNo())));
            try {
                checkTrialResp(exceptIncomeLoanDetail, actualIncomeLoanDetail);
            } catch (Exception e) {
                throw new RuntimeException(StringUtils.joinWith(",", exceptIncomeLoanDetail.getBillNo(), e.getMessage()), e);
            }
        });
    }

    private void checkTrialResp(RepayIncomeLoanDetail exceptLoan, RepayIncomeLoanDetail actualLoan) {
        exceptLoan.getRepayIncomeTermList().forEach(expectTerm -> {
            RepayIncomeTermDetail actualTerm = actualLoan.getRepayIncomeTermList().stream().filter(e -> e.getTermNo().equals(expectTerm.getTermNo())).findFirst().orElseThrow(() -> new RuntimeException(String.format("无对应数据：%s", expectTerm.getTermId())));
            try {
                check(expectTerm, actualTerm);
            } catch (Exception e) {
                throw new RuntimeException(StringUtils.joinWith(",", expectTerm.getTermId(), e.getMessage()), e);
            }
        });
        check(exceptLoan, actualLoan);
    }

    @Builder
    @Data
    public static class MockDataPath {
        public MockDataPath(String caseNo) {
            this.caseNo = caseNo + "_req";
            this.resp = caseNo + "_resp";
            this.loan = caseNo + "_loan";
            this.term = caseNo + "_term";
            this.order = caseNo + "_order";
            this.lendConfig = caseNo + "_lendConfig";
            this.repayConfig = caseNo + "_repayConfig";
            this.subLoan = caseNo + "_subLoan";
            this.subTerm = caseNo + "_subTerm";
            this.dto = caseNo + "_result_dto";
            this.subDto = caseNo + "_result_subDto";
        }

        public MockDataPath(String caseNo, String resp, String loan, String term, String order, String lendConfig, String repayConfig,String dto) {
            this.caseNo = caseNo;
            this.resp = resp;
            this.loan = loan;
            this.term = term;
            this.order = order;
            this.lendConfig = lendConfig;
            this.repayConfig = repayConfig;
            this.dto = dto;
        }

        public MockDataPath(String caseNo, String resp, String loan, String term, String order, String lendConfig, String repayConfig, String subLoan, String subTerm,String dto,String subDto) {
            this.caseNo = caseNo;
            this.resp = resp;
            this.loan = loan;
            this.term = term;
            this.order = order;
            this.lendConfig = lendConfig;
            this.repayConfig = repayConfig;
            this.subLoan = subLoan;
            this.subTerm = subTerm;
            this.dto = dto;
            this.subDto = subDto;
        }

        private String caseNo;
        private String loan;
        private String subLoan;
        private String term;
        private String subTerm;
        private String order;
        private String lendConfig;
        private String repayConfig;
        private String resp;
        private String dto;
        private String subDto;
    }
}