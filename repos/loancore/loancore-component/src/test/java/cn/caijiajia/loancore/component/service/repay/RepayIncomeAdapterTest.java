package cn.caijiajia.loancore.component.service.repay;


import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.OverDueStage;
import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.*;
import cn.caijiajia.loancore.component.gateway.ParameterGatewayProxy;
import cn.caijiajia.loancore.component.processor.adapter.repay.RepayIncomeAdapter;
import cn.caijiajia.loancore.component.service.repay.income.IncomeService;
import cn.caijiajia.loancore.component.service.repay.income.RepayIncomeFactory;
import cn.caijiajia.loancore.component.service.repay.income.impl.NormalIncomeServiceImpl;
import cn.caijiajia.loancore.component.service.repay.income.impl.RechargeIncomeServiceImpl;
import cn.caijiajia.loancore.component.service.repay.trial.RepayIncomeImplType;
import org.assertj.core.util.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;

public class RepayIncomeAdapterTest extends BaseTestWithoutSpring {
    public static final String CASE_BASE_PATH = "repay/income/case/case1_repayConfig";

    @InjectMocks
    private RepayIncomeAdapter repayIncomeAdapter;
    @Mock
    private RepayIncomeFactory repayIncomeFactory;
    @Mock
    private ParameterGatewayProxy parameterGatewayProxy;
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    public RepayLoanBO buildRepayLoanBO(String billNo, Indicator indicator) {
        RepayLoanBO loanBO = new RepayLoanBO();
        loanBO.setBillNo(billNo);
        loanBO.setRecharge(indicator);
        loanBO.setRepayTermList(Lists.newArrayList(buildRepayTermBO(billNo, 1, RepaySceneEnum.DUE_REPAY)));
        if (indicator == Indicator.Y) {
            loanBO.setRepayTermRechargeList(Lists.newArrayList(buildRepayTermRechargeBO(1)));
        }
        return loanBO;
    }

    private Map<String, LoanBO> loanMap(String bill1, String bill2) {
        Map<String, LoanBO> loanMap = new HashMap<>();
        LoanBO loan = new LoanBO();
        loan.setBillNo(bill1);
        loanMap.put(bill1, loan);

        loan = new LoanBO();
        loan.setBillNo(bill2);
        loanMap.put(bill2, loan);
        return loanMap;
    }

    private Map<String, List<TermBO>> termsMap(String bill1, String bill2) {
        Map<String, List<TermBO>> termsMap = new HashMap<>();
        TermBO termBO = buildTermBO(bill1,1);
        termsMap.put(bill1, Lists.newArrayList(termBO));

        termBO = buildTermBO(bill2,1);
        termsMap.put(bill2, Lists.newArrayList(termBO));
        return termsMap;
    }

    @Test
    public void test_incomeByDeduct_withRechargeAndLeftAmount() {
        RepayConfig repayConfig = readFile(CASE_BASE_PATH , RepayConfig.class);

        RechargeIncomeServiceImpl rechargeIncomeService = new RechargeIncomeServiceImpl();
        rechargeIncomeService.setIncomeService(new IncomeService());
        when(repayIncomeFactory.getRepayIncomeService(RepayIncomeImplType.RECHARGE)).thenReturn(rechargeIncomeService);
        NormalIncomeServiceImpl normalIncomeService = new NormalIncomeServiceImpl();
        normalIncomeService.setIncomeService(new IncomeService());
        when(repayIncomeFactory.getRepayIncomeService(RepayIncomeImplType.NORMAL)).thenReturn(normalIncomeService);
        String billRecharge = "BT001";
        String billNormal = "BT002";
        Map<String, RepayConfig> repayConfigMap = new HashMap<>();
        repayConfigMap.put(billRecharge, repayConfig);
        repayConfigMap.put(billNormal, repayConfig);
        // Arrange
        RepayIncomeByDeductBO bo = new RepayIncomeByDeductBO();
        RepayDeductBO deductBO = new RepayDeductBO();
        deductBO.setDeductAmount(260);
        deductBO.setLeftDeductAmount(260);
        bo.setDeductBO(deductBO);
        bo.setLoanMap(loanMap(billRecharge, billNormal));
        bo.setTermsMap(termsMap(billRecharge, billNormal));
        bo.setRepayConfigMap(repayConfigMap);

        //回灌的订单
        List<RepayLoanBO> rechargeList = new ArrayList<>();
        rechargeList.add(buildRepayLoanBO(billRecharge, Indicator.Y));
        bo.setRepayRechargeLoanBOList(rechargeList);

        //入账的订单
        Map<RepaySceneEnum, List<RepayLoanBO>> sceneMap = new HashMap<>();
        sceneMap.put(RepaySceneEnum.DUE_REPAY, Lists.newArrayList(buildRepayLoanBO(billNormal, Indicator.N)));
        bo.setRepaySceneEnumListMap(sceneMap);
        // Act
        repayIncomeAdapter.incomeByDeduct(bo);

    }

    private RepayTermRechargeBO buildRepayTermRechargeBO(int termNo) {
        RepayTermRechargeBO repayTermRechargeBO = new RepayTermRechargeBO();
        repayTermRechargeBO.setTermNo(termNo);
        repayTermRechargeBO.setPrincipal(100);
        repayTermRechargeBO.setInterest(10);
        repayTermRechargeBO.setGuaranteeFee(20);
        repayTermRechargeBO.setRepayPrincipal(100);
        repayTermRechargeBO.setRepayInterest(10);
        repayTermRechargeBO.setRepayGuaranteeFee(20);
        return repayTermRechargeBO;
    }

    private RepayTermBO buildRepayTermBO(String billNo, int termNo, RepaySceneEnum sceneEnum) {
        RepayTermBO repayTermBO = new RepayTermBO();
        repayTermBO.setRepaySceneEnum(sceneEnum);
        repayTermBO.setTermNo(termNo);
        repayTermBO.setTermId(billNo + "_" + termNo);
        return repayTermBO;
    }

    private TermBO buildTermBO(String billNo, int termNo) {
        TermBO termBO = new TermBO();
        termBO.setOverdueStage(OverDueStage.M0);
        termBO.setBillNo(billNo);
        termBO.setTermId(billNo + "_" + termNo);
        termBO.setTermNo(termNo);
        termBO.setPrincipal(100);
        termBO.setInterest(10);
        termBO.setGuaranteeFee(20);
        termBO.setUnpaidPrincipal(100);
        termBO.setUnpaidInterest(10);
        termBO.setUnpaidGuaranteeFee(20);
        termBO.setPaidPrincipal(0);
        termBO.setPaidInterest(0);
        termBO.setPaidGuaranteeFee(0);
        termBO.setPmtDueDate(LocalDate.now());
        return termBO;
    }

}
