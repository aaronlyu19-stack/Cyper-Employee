package cn.caijiajia.loancore.component.processor.repay;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.component.base.BaseBeanMock;
import cn.caijiajia.loancore.component.bo.common.*;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.bo.repay.*;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.mapper.LoanCodeMapperProxy;
import cn.caijiajia.loancore.component.mapper.RepayMapperProxy;
import cn.caijiajia.loancore.component.monitor.LogMonitorService;
import cn.caijiajia.loancore.component.processor.adapter.repay.RepayIncomeAdapter;
import cn.caijiajia.loancore.component.processor.repay.context.RepayContext;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import cn.caijiajia.loancore.component.service.repay.income.IPackageRepayIncomeService;
import cn.caijiajia.loancore.component.service.repay.income.IncomeService;
import cn.caijiajia.loancore.component.service.repay.income.RepayIncomeFactory;
import cn.caijiajia.loancore.component.service.repay.income.impl.EarlySettleIncomeServiceImpl;
import cn.caijiajia.loancore.component.service.repay.income.impl.NormalIncomeServiceImpl;
import cn.caijiajia.loancore.component.service.repay.trial.RepayIncomeImplType;
import cn.caijiajia.loancore.config.parameter.bean.*;
import cn.caijiajia.loancore.config.parameter.type.EarlySettleType;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 订单：两个订单
 * BT001  每一期本金 100 利息10 【期数1 逾期 期数2 3提前结清】
 * BT002  每一期本金 100 利息10 【期数1 逾期 期数2 3提前结清】
 */
public class RepayAmountIncomeProcessorTest extends BaseTestWithoutSpring {
    @InjectMocks
    private RepayAmountIncomeProcessor repayAmountIncomeProcessor;
    @InjectMocks
    private RepayMapperProxy repayMapperProxy;
    @InjectMocks
    private LoanCodeMapperProxy loanCodeMapperProxy;
    @InjectMocks
    private RepayIncomeAdapter repayIncomeAdapter;
    @InjectMocks
    private RepayIncomeFactory repayIncomeFactory;
    @InjectMocks
    private NormalIncomeServiceImpl normalIncomeService;
    @InjectMocks
    private EarlySettleIncomeServiceImpl earlySettleIncomeService;
    @InjectMocks
    private IncomeService incomeService;
    @Spy
    private RepayUtilService repayUtilService;
    @Spy
    private LogMonitorService logMonitorService;
    @Spy
    private ConfigsProxy configs;

    @Override
    public void initData() {
        repayAmountIncomeProcessor = BaseBeanMock.mockRepayAmountIncomeProcessor();
        ReflectionTestUtils.setField(repayAmountIncomeProcessor, "repayUtilService", repayUtilService);
        ReflectionTestUtils.setField(repayUtilService, "repayMapperProxy", repayMapperProxy);
        ReflectionTestUtils.setField(repayAmountIncomeProcessor, "repayMapperProxy", repayMapperProxy);
        ReflectionTestUtils.setField(repayMapperProxy, "loanCodeMapperProxy", loanCodeMapperProxy);
        ReflectionTestUtils.setField(repayAmountIncomeProcessor, "repayIncomeAdapter", repayIncomeAdapter);
        ReflectionTestUtils.setField(repayAmountIncomeProcessor, "logMonitorService", logMonitorService);
        ReflectionTestUtils.setField(repayIncomeAdapter, "repayIncomeFactory", repayIncomeFactory);
        ReflectionTestUtils.setField(normalIncomeService, "incomeService", incomeService);
        ReflectionTestUtils.setField(earlySettleIncomeService, "incomeService", incomeService);

        ReflectionTestUtils.setField(logMonitorService, "configs", configs);

        Map<RepayIncomeImplType, IPackageRepayIncomeService> repayCalculatorServiceMap = ImmutableMap.of(
                RepayIncomeImplType.NORMAL, normalIncomeService,
                RepayIncomeImplType.EARLY_SETTLE,earlySettleIncomeService);
        ReflectionTestUtils.setField(repayIncomeFactory, "repayCalculatorServiceMap", repayCalculatorServiceMap);
    }

    @Test
    public void deductOneFull() {
        RepayContext repayContext = buildRepayOrderContext(Indicator.N, 660, null);
        repayAmountIncomeProcessor.doProcess(repayContext);
        System.out.println(JSONObject.toJSONString(repayContext.getCurrentTermMap()));
        System.out.println(JSONObject.toJSONString(repayContext.getRepayIncomeResult()));
        validateTerm(repayContext.getCurrentTermMap(), 100, 10, 0, 0);
        validateChangeBo(repayContext.getRepayIncomeResult(), 100, 10, 0, 0);
    }

    @Test
    public void deductOneFull1() {
        RepayContext repayContext = buildRepayOrderContext(Indicator.N, 661, null);
        repayAmountIncomeProcessor.doProcess(repayContext);
        System.out.println(JSONObject.toJSONString(repayContext.getCurrentTermMap()));
        System.out.println(JSONObject.toJSONString(repayContext.getRepayIncomeResult()));
        validateTerm(repayContext.getCurrentTermMap(), 100, 10, 0, 0);
        validateChangeBo(repayContext.getRepayIncomeResult(), 100, 10, 0, 0);
    }

    @Test
    public void deductTwoFull() {
        /**
         * 扣款单1:600
         * 逾期横冲 220 订单1 分期1 入 110 订单2 分期1 入 110
         * 提前结清竖冲：380 订单1 分期2本金 100 利息10 分期3本金 100 利息10 订单2 分期2本金 100 分期3本金 60
         * 扣款单2 60
         *  提前结清竖冲：60 订单2 分期2利息 10 分期3本金 40 利息10
         */
        RepayContext repayContext = buildRepayOrderContext(Indicator.N, 600, 60);
        repayAmountIncomeProcessor.doProcess(repayContext);
        System.out.println(JSONObject.toJSONString(repayContext.getCurrentTermMap()));
        System.out.println(JSONObject.toJSONString(repayContext.getRepayIncomeResult()));
        validateTerm(repayContext.getCurrentTermMap(), 100, 10, 0, 0);
        Map<String, List<LoanChangeBO>> repayIncomeResult = repayContext.getRepayIncomeResult();
        List<LoanChangeBO> changeBOS = repayIncomeResult.get("D0");
        TermChangeBO bt001_1 = findTermChangeBO(changeBOS, "BT001", 1);
        validateTermPost(bt001_1, 100, 10, 0, 0);
        TermChangeBO bt001_2 = findTermChangeBO(changeBOS, "BT001", 2);
        validateTermPost(bt001_2, 100, 10, 0, 0);
        TermChangeBO bt001_3 = findTermChangeBO(changeBOS, "BT001", 3);
        validateTermPost(bt001_3, 100, 10, 0, 0);

        TermChangeBO bt002_1 = findTermChangeBO(changeBOS, "BT002", 1);
        validateTermPost(bt002_1, 100, 10, 0, 0);
        TermChangeBO bt002_2 = findTermChangeBO(changeBOS, "BT002", 2);
        validateTermPost(bt002_2, 100, 0, 0, 10);
        TermChangeBO bt002_3 = findTermChangeBO(changeBOS, "BT002", 3);
        validateTermPost(bt002_3, 60, 0, 40, 10);

        changeBOS = repayIncomeResult.get("D1");
        bt002_2 = findTermChangeBO(changeBOS, "BT002", 2);
        validateTermPost(bt002_2, 100, 10, 0, 0);
        bt002_3 = findTermChangeBO(changeBOS, "BT002", 3);
        validateTermPost(bt002_3, 100, 10, 0, 0);
    }

    @Test
    public void deductTwoFull2() {
        /**
         * 订单1分期3，所有成分均调整为0，无还款金额
         * 扣款单2无入账
         *
         * 扣款单1:600
         * 逾期横冲 220 订单1 分期1 入 110 订单2 分期1 入 110
         * 提前结清竖冲：330 订单1 分期2本金 100 利息10 分期3本金 0 利息0 订单2 分期2：本金 100 利息 10，分期3：本金 100 利息 10
         * 扣款单2 60
         *  不入账
         */
        Map<String, List<LoanChangeBO>> repayIncomeResult = run(600, 60);
        List<LoanChangeBO> changeBOS = repayIncomeResult.get("D0");
        TermChangeBO bt001_1 = findTermChangeBO(changeBOS, "BT001", 1);
        validateTermPost(bt001_1, 100, 10, 0, 0);
        TermChangeBO bt001_2 = findTermChangeBO(changeBOS, "BT001", 2);
        validateTermPost(bt001_2, 100, 10, 0, 0);
        TermChangeBO bt001_3 = findTermChangeBO(changeBOS, "BT001", 3);
        validateTermPost(bt001_3, 0, 0, 0, 0,100,10);

        TermChangeBO bt002_1 = findTermChangeBO(changeBOS, "BT002", 1);
        validateTermPost(bt002_1, 100, 10, 0, 0);
        TermChangeBO bt002_2 = findTermChangeBO(changeBOS, "BT002", 2);
        validateTermPost(bt002_2, 100, 10, 0, 0);
        TermChangeBO bt002_3 = findTermChangeBO(changeBOS, "BT002", 3);
        validateTermPost(bt002_3, 100, 10, 0, 0);

        changeBOS = repayIncomeResult.get("D1");
        Assert.assertTrue(CollectionUtils.isEmpty(changeBOS) || changeBOS.stream().noneMatch(LoanChangeBO::isLoanChange));
    }


    @Test
    public void deductTwoPart1() {
        /**
         * 多扣款单部分还款，扣款单1还分期2、3，2、3均部分还款；扣款单2还分期2、3
         *
         * 扣款单1：【500】
         * 逾期横冲 220 订单1 分期1 入 110 订单2 分期1 入 110
         * 提前结清竖冲：280 订单1 分期2本金 100 利息10 分期3本金 0 利息0 订单2【 分期2：本金 100 利息 0，分期3：本金 70 利息 0】
         * 扣款单2：【50】
         * 提前结清竖冲：30 订单2 【分期2：利息 10，分期3：本金 30 利息 10】
         */
        Map<String, List<LoanChangeBO>> repayIncomeResult = run(500, 50);
        List<LoanChangeBO> changeBOS = repayIncomeResult.get("D0");
        TermChangeBO bt001_1 = findTermChangeBO(changeBOS, "BT001", 1);
        validateTermPost(bt001_1, 100, 10, 0, 0);
        TermChangeBO bt001_2 = findTermChangeBO(changeBOS, "BT001", 2);
        validateTermPost(bt001_2, 100, 10, 0, 0);
        TermChangeBO bt001_3 = findTermChangeBO(changeBOS, "BT001", 3);
        validateTermPost(bt001_3, 0, 0, 0, 0,100,10);

        TermChangeBO bt002_1 = findTermChangeBO(changeBOS, "BT002", 1);
        validateTermPost(bt002_1, 100, 10, 0, 0);
        TermChangeBO bt002_2 = findTermChangeBO(changeBOS, "BT002", 2);
        validateTermPost(bt002_2, 100, 0, 0, 10);
        TermChangeBO bt002_3 = findTermChangeBO(changeBOS, "BT002", 3);
        validateTermPost(bt002_3, 70, 0, 30, 10);

        changeBOS = repayIncomeResult.get("D1");
        bt002_2 = findTermChangeBO(changeBOS, "BT002", 2);
        validateTermPre(bt002_2, 100, 0, 0, 10);
        validateTermPost(bt002_2, 100, 10, 0, 0);
        bt002_3 = findTermChangeBO(changeBOS, "BT002", 3);
        validateTermPre(bt002_3, 70, 0, 30, 10);
        validateTermPost(bt002_3, 100, 10, 0, 0);
    }

    private Map<String, List<LoanChangeBO>> run(int repayAmount1, int repayAmount2) {
        RepayContext repayContext = buildAdjRepayOrderContext(Indicator.N, repayAmount1, repayAmount2);
        repayAmountIncomeProcessor.doProcess(repayContext);
        System.out.println("repayIncomeResult:" + JSONObject.toJSONString(repayContext.getRepayIncomeResult()));
        return repayContext.getRepayIncomeResult();
    }

    @Test
    public void deductTwoPart2() {
        /**
         * 多扣款单部分还款，扣款单1还分期2、3，2、3均部分还款；扣款单2还分期3
         *
         * 扣款单1：【500】
         * 逾期横冲 220 订单1 分期1 入 110 订单2 分期1 入 110
         * 提前结清竖冲：280 订单1 分期2本金 100 利息10 分期3本金 0 利息0 订单2【 分期2：本金 100 利息 0，分期3：本金 70 利息 0】
         * 扣款单2：【30】
         * 提前结清竖冲：30 订单2 【分期2：利息 0，分期3：本金 30 利息 0】
         */
        Map<String, List<LoanChangeBO>> repayIncomeResult = run(500, 30);
        List<LoanChangeBO> changeBOS = repayIncomeResult.get("D0");
        TermChangeBO bt001_1 = findTermChangeBO(changeBOS, "BT001", 1);
        validateTermPost(bt001_1, 100, 10, 0, 0);
        TermChangeBO bt001_2 = findTermChangeBO(changeBOS, "BT001", 2);
        validateTermPost(bt001_2, 100, 10, 0, 0);
        TermChangeBO bt001_3 = findTermChangeBO(changeBOS, "BT001", 3);
        validateTermPost(bt001_3, 0, 0, 0, 0,100,10);

        TermChangeBO bt002_1 = findTermChangeBO(changeBOS, "BT002", 1);
        validateTermPost(bt002_1, 100, 10, 0, 0);
        TermChangeBO bt002_2 = findTermChangeBO(changeBOS, "BT002", 2);
        validateTermPost(bt002_2, 100, 0, 0, 10);
        TermChangeBO bt002_3 = findTermChangeBO(changeBOS, "BT002", 3);
        validateTermPost(bt002_3, 70, 0, 30, 10);

        changeBOS = repayIncomeResult.get("D1");
        bt002_1 = findTermChangeBO(changeBOS, "BT002", 1);
        Assert.assertTrue(bt002_1.getTermComponentChangeBOS().stream().noneMatch(TermComponentChangeBO::isAmountChange));
        bt002_2 = findTermChangeBO(changeBOS, "BT002", 2);
        Assert.assertTrue(bt002_2.getTermComponentChangeBOS().stream().noneMatch(TermComponentChangeBO::isAmountChange));
        bt002_3 = findTermChangeBO(changeBOS, "BT002", 3);
        validateTermPre(bt002_3, 70, 0, 30, 10);
        validateTermPost(bt002_3, 100, 0, 0, 10);
    }



    private TermChangeBO findTermChangeBO(List<LoanChangeBO> changeBOS, String billNo, int termNo) {
        for (LoanChangeBO item : changeBOS) {
            for (TermChangeBO term : item.getTermChangeBOS()) {
                if (item.getBillNo().equals(billNo) && term.getTermNo() == termNo) {
                    return term;
                }
            }
        }
        throw new RuntimeException();
    }

    private void validateChangeBo(Map<String, List<LoanChangeBO>> map,
                                  Integer paidPrin,
                                  Integer paidInt,
                                  Integer unpaidPrin,
                                  Integer unpaidInt) {
        Assert.assertTrue(MapUtils.isNotEmpty(map));
        for (List<LoanChangeBO> item : map.values()) {
            validateLoan(item, paidPrin, paidInt, unpaidPrin, unpaidInt);
        }
    }

    private void validateLoan(List<LoanChangeBO> changeBOS,
                              Integer paidPrin,
                              Integer paidInt,
                              Integer unpaidPrin,
                              Integer unpaidInt) {
        Assert.assertTrue(CollectionUtils.isNotEmpty(changeBOS));
        for (LoanChangeBO loan : changeBOS) {
            List<TermChangeBO> termChangeBOS = loan.getTermChangeBOS();
            for (TermChangeBO subItem : termChangeBOS) {
                validateTermPost(subItem, paidPrin, paidInt, unpaidPrin, unpaidInt);
            }
        }
    }

    private void validateTermPost(TermChangeBO subItem,
                                  Integer paidPrin,
                                  Integer paidInt,
                                  Integer unpaidPrin,
                                  Integer unpaidInt) {
        validateTermPost(subItem, paidPrin, paidInt, unpaidPrin, unpaidInt, 0, 0);
    }
    private void validateTermPost(TermChangeBO subItem,
                                  Integer paidPrin,
                                  Integer paidInt,
                                  Integer unpaidPrin,
                                  Integer unpaidInt, Integer adjPrin, Integer adjInt) {
        Assert.assertTrue(CollectionUtils.isNotEmpty(subItem.getTermComponentChangeBOS()));

        Integer actualAmt = getPostVal(subItem, TermComponentType.PRINCIPAL, ComponentAmountType.PAID);
        Assert.assertEquals(paidPrin , actualAmt);
        actualAmt = getPostVal(subItem, TermComponentType.INTEREST, ComponentAmountType.PAID);
        Assert.assertEquals(paidInt , actualAmt);
        actualAmt = getPostVal(subItem, TermComponentType.PRINCIPAL, ComponentAmountType.UNPAID);
        Assert.assertEquals(unpaidPrin , actualAmt);
        actualAmt = getPostVal(subItem, TermComponentType.INTEREST, ComponentAmountType.UNPAID);
        Assert.assertEquals(unpaidInt , actualAmt);
        actualAmt = getPostVal(subItem, TermComponentType.PRINCIPAL, ComponentAmountType.ADJUST);
        Assert.assertEquals(adjPrin , actualAmt);
        actualAmt = getPostVal(subItem, TermComponentType.INTEREST, ComponentAmountType.ADJUST);
        Assert.assertEquals(adjInt , actualAmt);
    }

    private static Integer getPostVal(TermChangeBO subItem, TermComponentType termComponentType, ComponentAmountType componentAmountType) {
        return subItem.getTermComponentChangeBOS().stream()
                .filter(component -> component.getTermComponentType() == termComponentType && component.getComponentAmountType() == componentAmountType)
                .map(e -> e.getAmountBO().getPostVal()).findFirst().orElse(0);
    }

    private static Integer getPreVal(TermChangeBO subItem, TermComponentType termComponentType, ComponentAmountType componentAmountType) {
        return subItem.getTermComponentChangeBOS().stream()
                .filter(component -> component.getTermComponentType() == termComponentType && component.getComponentAmountType() == componentAmountType)
                .map(e -> e.getAmountBO().getPreVal()).findFirst().orElse(0);
    }

    private void validateTermPre(TermChangeBO subItem,
                                  Integer paidPrin,
                                  Integer paidInt,
                                  Integer unpaidPrin,
                                  Integer unpaidInt) {
        validateTermPre(subItem, paidPrin, paidInt, unpaidPrin, unpaidInt, 0, 0);
    }
    private void validateTermPre(TermChangeBO subItem,
                                  Integer paidPrin,
                                  Integer paidInt,
                                  Integer unpaidPrin,
                                  Integer unpaidInt, Integer adjPrin, Integer adjInt) {
        Assert.assertTrue(CollectionUtils.isNotEmpty(subItem.getTermComponentChangeBOS()));

        Integer actualAmt = getPreVal(subItem, TermComponentType.PRINCIPAL, ComponentAmountType.PAID);
        Assert.assertEquals(paidPrin , actualAmt);
        actualAmt = getPreVal(subItem, TermComponentType.INTEREST, ComponentAmountType.PAID);
        Assert.assertEquals(paidInt , actualAmt);
        actualAmt = getPreVal(subItem, TermComponentType.PRINCIPAL, ComponentAmountType.UNPAID);
        Assert.assertEquals(unpaidPrin , actualAmt);
        actualAmt = getPreVal(subItem, TermComponentType.INTEREST, ComponentAmountType.UNPAID);
        Assert.assertEquals(unpaidInt , actualAmt);
        actualAmt = getPreVal(subItem, TermComponentType.PRINCIPAL, ComponentAmountType.ADJUST);
        Assert.assertEquals(adjPrin , actualAmt);
        actualAmt = getPreVal(subItem, TermComponentType.INTEREST, ComponentAmountType.ADJUST);
        Assert.assertEquals(adjInt , actualAmt);
    }

    private void validateTerm(Map<String, List<TermBO>> termBOMap, Integer paidPrin, Integer paidInt, Integer unpaidPrin, Integer unpaidInt) {
        Assert.assertTrue(MapUtils.isNotEmpty(termBOMap));
        for (List<TermBO> item : termBOMap.values()) {
            item.forEach(termBO -> {
                Assert.assertEquals(paidPrin, termBO.getPaidPrincipal());
                Assert.assertEquals(paidInt, termBO.getPaidInterest());
                Assert.assertEquals(unpaidPrin, termBO.getUnpaidPrincipal());
                Assert.assertEquals(unpaidInt, termBO.getUnpaidInterest());
            });
        }
    }


    public RepayContext buildRepayOrderContext(Indicator trial, Integer repayAmount1, Integer repayAmount2) {
        RepayContext context = new RepayContext();
        addLoan(context, "BT001");
        addLoan(context, "BT002");

        RepayBO repayBO = buildRepayBO(trial, repayAmount1, repayAmount2);
        repayBO.getRepayLoanList().add(buildRepayLoanBO("BT001"));
        repayBO.getRepayLoanList().add(buildRepayLoanBO("BT002"));
        context.setRepayBO(repayBO);

//        Map<String, List<TermChangeBO>> changeBOMap = repayMapperProxy.buildChangeBOMap(context.getCurrentTermMap(), context.getTermMap(), Indicator.N);
//        context.setTrialChangeAmoutMap(changeBOMap);
//        context.setTrialAmoutMap(repayMapperProxy.buildAmountChangeBOMap(context.getCurrentTermMap(), context.getTermMap()));
//        List<LoanChangeBO> list = repayMapperProxy.copyTermChangeBOMap(context.getLoanMap(), changeBOMap);
//        context.setLoanChangeBOMap(list);

        return context;
    }

    public RepayContext buildAdjRepayOrderContext(Indicator trial, Integer repayAmount1, Integer repayAmount2) {
        RepayContext context = new RepayContext();
        addLoanAdj(context, "BT001");
        addLoan(context, "BT002");

        RepayBO repayBO = buildRepayBO(trial, repayAmount1, repayAmount2);
        repayBO.getRepayLoanList().add(buildRepayLoanBO("BT001"));
        repayBO.getRepayLoanList().add(buildRepayLoanBO("BT002"));
        context.setRepayBO(repayBO);

//        Map<String, List<TermChangeBO>> changeBOMap = repayMapperProxy.buildChangeBOMap(context.getCurrentTermMap(), context.getTermMap(), Indicator.N);
//        context.setTrialChangeAmoutMap(changeBOMap);
//        context.setTrialAmoutMap(repayMapperProxy.buildAmountChangeBOMap(context.getCurrentTermMap(), context.getTermMap()));
//        List<LoanChangeBO> list = repayMapperProxy.copyTermChangeBOMap(context.getLoanMap(), changeBOMap);
//        context.setLoanChangeBOMap(list);

        return context;
    }

    private void addLoan(RepayContext context, String BT001) {
        context.getLoanMap().put(BT001, buildLoanBO(BT001));
        context.getTermMap().put(BT001, repayInterestList(BT001));
        context.getCurrentTermMap().put(BT001, repayInterestList(BT001));
        context.getLendConfigMap().put(BT001, buildLendConfig());
        context.getRepayConfigMap().put(BT001, buildRepayConfig());
    }

    private void addLoanAdj(RepayContext context, String BT001) {
        context.getLoanMap().put(BT001, buildLoanBO(BT001));
        context.getTermMap().put(BT001, repayInterestList(BT001));
        context.getCurrentTermMap().put(BT001, adjInterestList(BT001));
        context.getLendConfigMap().put(BT001, buildLendConfig());
        context.getRepayConfigMap().put(BT001, buildRepayConfig());
    }

    private RepayBO buildRepayBO(Indicator trial, int repayAmount1, Integer repayAmount2) {
        RepayBO repayBO = new RepayBO();
        repayBO.setTrial(trial);
        repayBO.setRepayDay(LocalDate.now());
        repayBO.setRepayLoanList(Lists.newArrayList());
        repayBO.setRepayDeductList(Lists.newArrayList());
        repayBO.getRepayDeductList().add(buildRepayDeductBO(repayAmount1, 0));
        if (repayAmount2 != null) {
            repayBO.getRepayDeductList().add(buildRepayDeductBO(repayAmount2, 1));
        }
        return repayBO;
    }

    private RepayDeductBO buildRepayDeductBO(int repayAmount1, int order) {
        RepayDeductBO repayDeductBO = new RepayDeductBO();
        repayDeductBO.setDeductBizSerialNo("D" + order);
        repayDeductBO.setOrder(order);
        repayDeductBO.setDeductAmount(repayAmount1);
        repayDeductBO.setLeftDeductAmount(repayAmount1);
        return repayDeductBO;
    }

    public RepayLoanBO buildRepayLoanBO(String billNo) {
        RepayLoanBO loanBO = new RepayLoanBO();
        loanBO.setRecharge(Indicator.N);
        loanBO.setBillNo(billNo);
        loanBO.setRepayTermList(Lists.newArrayList());
        loanBO.getRepayTermList().add(new RepayTermBO().setTermId(billNo + 1).setTermNo(1).setRepaySceneEnum(RepaySceneEnum.OVERDUE_REPAY));
        loanBO.getRepayTermList().add(new RepayTermBO().setTermId(billNo + 2).setTermNo(2).setRepaySceneEnum(RepaySceneEnum.EARLY_SETTLE));
        loanBO.getRepayTermList().add(new RepayTermBO().setTermId(billNo + 3).setTermNo(3).setRepaySceneEnum(RepaySceneEnum.EARLY_SETTLE));
        return loanBO;
    }


    private RepayConfig buildRepayConfig() {
        return new RepayConfig()
                .setEarlySettleParameter(new EarlySettleParameter().setEarlySettleType(EarlySettleType.ORDER_RATE))
                .setRepayOrderParameters(repayOrderParameters())
                .setRepayOrderParameterNos(repayOrderConditionStringMap())
                .setEarlySettleFeeParameter(new FeeParameter());
    }

    private Map<String, RepayOrderParameter> repayOrderParameters() {
        RepayOrderParameter RepayOrder001 = repayOrderParameter("RepayOrder001",
                "通用还款冲销顺序",
                "适用常规还款方式的冲销顺序",
                RepayIncomeType.TERM);

        RepayOrderParameter RepayOrder002 = repayOrderParameter("RepayOrder002",
                "纵向还款冲销顺序",
                "适用提前结清时的纵向冲销顺序",
                RepayIncomeType.COMPONENT);

        Map<String, RepayOrderParameter> map = Maps.newHashMap();
        map.put("RepayOrder001", RepayOrder001);
        map.put("RepayOrder002", RepayOrder002);
        return map;
    }

    private RepayOrderParameter repayOrderParameter(String no,
                                                    String name,
                                                    String desc,
                                                    RepayIncomeType incomeType) {
        RepayOrderParameter parameter = new RepayOrderParameter();
        parameter.setParameterNo(no);
        parameter.setParameterName(name);
        parameter.setParameterDescription(desc);
        parameter.setRepayIncomeType(incomeType);
        parameter.setRepayOrderIncomeList(repayOrderIncomeList());
        return parameter;
    }

    private List<RepayOrderIncome> repayOrderIncomeList() {
        List<RepayOrderIncome> incomes = Lists.newArrayList();
        incomes.add(new RepayOrderIncome(OverDueStage.M0, OverDueStage.M7, TermComponentType.PRINCIPAL, 1));
        incomes.add(new RepayOrderIncome(OverDueStage.M0, OverDueStage.M7, TermComponentType.INTEREST, 5));
        incomes.add(new RepayOrderIncome(OverDueStage.M0, OverDueStage.M7, TermComponentType.GUARANTEE_FEE, 10));
        incomes.add(new RepayOrderIncome(OverDueStage.M0, OverDueStage.M7, TermComponentType.ADV_SETTLE_FEE, 15));

        incomes.add(new RepayOrderIncome(OverDueStage.M0, OverDueStage.M7, TermComponentType.PENALTY, 20));
        incomes.add(new RepayOrderIncome(OverDueStage.M0, OverDueStage.M7, TermComponentType.LATE_FEE, 25));
        incomes.add(new RepayOrderIncome(OverDueStage.M0, OverDueStage.M7, TermComponentType.COMPOUND, 30));

        return incomes;
    }

    protected List<RepayOrderCondition> repayOrderConditionStringMap() {
        List<RepayOrderCondition> map = org.assertj.core.util.Lists.newArrayList();
        map.add(new RepayOrderCondition(true, null, 0, "RepayOrder001"));
        map.add(new RepayOrderCondition(null, true, 10, "RepayOrder002"));
        return map;
    }

    private LendConfig buildLendConfig() {
        return new LendConfig().setGuarantee(Indicator.N)
                .setGuaranteeFeeCalcMethod(GuaranteeFeeCalcMethod.DIFF);
    }

    private LoanBO buildLoanBO(String billNo) {
        LoanBO loanBO = new LoanBO();
        loanBO.setBillNo(billNo);
        loanBO.setOverDueStage(OverDueStage.M1.name());
        loanBO.setFreeRepay(Indicator.N);
        loanBO.setInterestRate(new BigDecimal("0.20"));
        loanBO.setInterestDate(LocalDate.now());
        loanBO.setWithdrawDate(LocalDate.now().minusMonths(1));
        return loanBO;
    }

    private List<TermBO> repayInterestList(String billNo) {
        List<TermBO> result = Lists.newArrayList();
        for (int i = 0; i < 3; i++) {
            result.add(TermBO.builder()
                    .billNo(billNo)
                    .termNo(i + 1)
                    .termId(billNo + (i + 1))
                    .pmtDueDate(LocalDate.now().plusMonths(i))
                    .originPrincipal(100)
                    .principal(100)
                    .unpaidPrincipal(100)
                    .overdueStage(OverDueStage.M1)
                    .paidPrincipal(0)
                    .adjustPrincipal(0)
                    .originInterest(10)
                    .interest(10)
                    .unpaidInterest(10)
                    .paidInterest(0)
                    .adjustInterest(0)
                    .build());
        }
        return result;
    }
    private List<TermBO> adjInterestList(String billNo) {
        List<TermBO> result = Lists.newArrayList();
        for (int i = 0; i < 3; i++) {
            result.add(TermBO.builder()
                    .billNo(billNo)
                    .termNo(i + 1)
                    .termId(billNo + (i + 1))
                    .pmtDueDate(LocalDate.now().plusMonths(i))
                    .originPrincipal(100)
                    .principal(100)
                    .unpaidPrincipal(100)
                    .overdueStage(OverDueStage.M1)
                    .paidPrincipal(0)
                    .adjustPrincipal(0)
                    .originInterest(10)
                    .interest(10)
                    .unpaidInterest(10)
                    .paidInterest(0)
                    .adjustInterest(0)
                    .build());
            if (i == 2) {
                result.get(i).setPrincipal(0);
                result.get(i).setUnpaidPrincipal(0);
                result.get(i).setAdjustPrincipal(100);
                result.get(i).setInterest(0);
                result.get(i).setUnpaidInterest(0);
                result.get(i).setAdjustInterest(10);
            }
        }
        return result;
    }


}
