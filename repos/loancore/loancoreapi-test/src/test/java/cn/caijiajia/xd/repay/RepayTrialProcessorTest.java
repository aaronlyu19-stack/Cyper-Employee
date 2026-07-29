package cn.caijiajia.xd.repay;

import cn.caijiajia.loancore.common.type.GuaranteeFeeCalcMethod;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayConfig;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermBO;
import cn.caijiajia.loancore.component.processor.repay.RepayTrialProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.RepayContext;
import cn.caijiajia.loancore.config.parameter.bean.EarlySettleParameter;
import cn.caijiajia.loancore.config.parameter.bean.FeeParameter;
import cn.caijiajia.loancore.config.parameter.type.EarlySettleType;
import cn.caijiajia.xd.XdBaseTest;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class RepayTrialProcessorTest extends XdBaseTest {
    @Autowired
    private RepayTrialProcessor repayTrialProcessor;

    @Test
    public void testIncomeTrial() {
        RepayContext repayContext = buildRepayOrderContext(Indicator.Y, 10000);
        repayTrialProcessor.process(repayContext);
        Assert.assertNotNull(repayContext.getCurrentTermMap());

        Assert.assertEquals(repayContext.getRepayBO().getRepayLoanList().get(0).getRepayTermList().get(0).getRepaySceneEnum(), RepaySceneEnum.DUE_REPAY);
        Assert.assertEquals(repayContext.getRepayBO().getRepayLoanList().get(0).getRepayTermList().get(1).getRepaySceneEnum(), RepaySceneEnum.EARLY_SETTLE);
        List<TermBO> termBOS = repayContext.getCurrentTermMap().get("BT001");
//        assertTerm(termBOS.get(0), 5, 5, 5);
        assertTerm(termBOS.get(1), 10, 0, 0);
        assertTerm(termBOS.get(2), 10, 0, 0);

    }

    @Test
    public void testIncomeTrialAmtNotEnough() {
        RepayContext repayContext = buildRepayOrderContext(Indicator.Y, 10);
        repayTrialProcessor.process(repayContext);
        Assert.assertNotNull(repayContext.getCurrentTermMap());

        Assert.assertEquals(repayContext.getRepayBO().getRepayLoanList().get(0).getRepayTermList().get(0).getRepaySceneEnum(), RepaySceneEnum.DUE_REPAY);
        List<TermBO> termBOS = repayContext.getCurrentTermMap().get("BT001");
        assertTerm(termBOS.get(0), 0, 10, 10);
        assertTerm(termBOS.get(1), 0, 10, 10);
        assertTerm(termBOS.get(2), 0, 10, 10);

        Assert.assertEquals(repayContext.getRepayBO().getRepayLoanList().get(1).getRepayTermList().get(0).getRepaySceneEnum(), RepaySceneEnum.DUE_REPAY);
        termBOS = repayContext.getCurrentTermMap().get("BT002");
        assertTerm(termBOS.get(0), 0, 10, 10);
        assertTerm(termBOS.get(1), 0, 10, 10);
        assertTerm(termBOS.get(2), 0, 10, 10);
    }

    @Test
    public void test2OrderIncomeTrialAmtNotEnough() {
        RepayContext repayContext = buildRepayOrderContext(Indicator.Y, 10);
        repayTrialProcessor.process(repayContext);
        Assert.assertNotNull(repayContext.getCurrentTermMap());

        Assert.assertEquals(repayContext.getRepayBO().getRepayLoanList().get(0).getRepayTermList().get(0).getRepaySceneEnum(), RepaySceneEnum.DUE_REPAY);
        List<TermBO> termBOS = repayContext.getCurrentTermMap().get("BT001");
        assertTerm(termBOS.get(0), 0, 10, 10);
        assertTerm(termBOS.get(1), 0, 10, 10);
        assertTerm(termBOS.get(2), 0, 10, 10);

    }

    private void assertTerm(TermBO termBO, int adjustInt, int unpaidInt, int interest) {
        Assert.assertEquals(adjustInt, (int) termBO.getAdjustInterest());
        Assert.assertEquals(unpaidInt, (int) termBO.getUnpaidInterest());
        Assert.assertEquals(interest, (int) termBO.getInterest());
    }


    public RepayContext buildRepayOrderContext(Indicator trial, Integer repayAmount) {
        RepayContext context = new RepayContext();
        String BT001 = "BT001";
        context.getLoanMap().put(BT001, buildLoanBO(BT001));
        context.getTermMap().put(BT001, repayInterestList(BT001));
        context.getCurrentTermMap().put(BT001, repayInterestList(BT001));
        context.getLendConfigMap().put(BT001, buildLendConfig());
        context.getRepayConfigMap().put(BT001, buildRepayConfig());

        String BT002 = "BT002";
        context.getLoanMap().put(BT002, buildLoanBO(BT002));
        context.getTermMap().put(BT002, repayInterestList(BT002));
        context.getCurrentTermMap().put(BT002, repayInterestList(BT002));
        context.getLendConfigMap().put(BT002, buildLendConfig());
        context.getRepayConfigMap().put(BT002, buildRepayConfig());

        RepayBO repayBO = buildRepayBO(trial, repayAmount);
        repayBO.getRepayLoanList().add(buildRepayLoanBO(BT001));
        repayBO.getRepayLoanList().add(buildRepayLoanBO(BT002));
        context.setRepayBO(repayBO);
        return context;
    }

    private RepayBO buildRepayBO(Indicator trial, Integer repayAmount) {
        RepayBO repayBO = new RepayBO();
        repayBO.setTrial(trial);
        repayBO.setRepayDay(LocalDate.now());
        repayBO.setRepayAmount(repayAmount);
        repayBO.setRepayLoanList(Lists.newArrayList());
        return repayBO;
    }

    public RepayLoanBO buildRepayLoanBO(String billNo) {
        RepayLoanBO loanBO = new RepayLoanBO();
        loanBO.setRecharge(Indicator.N);
        loanBO.setBillNo(billNo);
        loanBO.setRepayTermList(Lists.newArrayList());
        loanBO.getRepayTermList().add(new RepayTermBO().setTermNo(1).setTermId(billNo + 1).setRepaySceneEnum(RepaySceneEnum.DUE_REPAY));
        loanBO.getRepayTermList().add(new RepayTermBO().setTermNo(2).setTermId(billNo + 2).setRepaySceneEnum(RepaySceneEnum.EARLY_SETTLE));
        loanBO.getRepayTermList().add(new RepayTermBO().setTermNo(3).setTermId(billNo + 3).setRepaySceneEnum(RepaySceneEnum.EARLY_SETTLE));
        return loanBO;
    }


    private RepayConfig buildRepayConfig() {
        return new RepayConfig()
                .setEarlySettleParameter(new EarlySettleParameter().setEarlySettleType(EarlySettleType.ORDER_RATE))
                .setEarlySettleFeeParameter(new FeeParameter());
    }

    private LendConfig buildLendConfig() {
        return new LendConfig().setGuarantee(Indicator.N)
                .setGuaranteeFeeCalcMethod(GuaranteeFeeCalcMethod.DIFF);
    }

    private LoanBO buildLoanBO(String billNo) {
        LoanBO loanBO = new LoanBO();
        loanBO.setBillNo(billNo);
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
                    .termId(billNo + "_" + i)
                    .termNo(i + 1)
                    .termId(billNo + i)
                    .pmtDueDate(LocalDate.now().plusMonths(i))
                    .originPrincipal(100)
                    .principal(100)
                    .unpaidPrincipal(100)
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

    @Override
    protected void mock() {

    }
}
