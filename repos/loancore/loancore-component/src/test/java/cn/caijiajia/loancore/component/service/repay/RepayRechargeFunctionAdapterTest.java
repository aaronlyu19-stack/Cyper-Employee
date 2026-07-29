package cn.caijiajia.loancore.component.service.repay;

import cn.caijiajia.loancore.common.type.OverDueStage;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermRechargeBO;
import cn.caijiajia.loancore.component.processor.adapter.repay.RepayRechargeFunctionAdapter;
import cn.caijiajia.loancore.component.processor.repay.context.RepayOrderContext;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.List;

public class RepayRechargeFunctionAdapterTest {
    @InjectMocks
    private RepayRechargeFunctionAdapter repayRechargeFunctionAdapter;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testRechargeSchdAmt() {
        RepayOrderContext orderContext = new RepayOrderContext();
        orderContext.setCurrentTermBOList(Lists.newArrayList(buildTermBO("BT001", 1),
                buildTermBO("BT001", 2)));
        orderContext.setRepayLoanBO(repayLoanBO());
        List<TermBO> termBOS = repayRechargeFunctionAdapter.rechargeSchdAmt(orderContext);
        Assert.assertNotNull(termBOS);
        termBOS.forEach(termBO -> {
            Assert.assertEquals(99, (int) termBO.getUnpaidPrincipal());
            Assert.assertEquals(9, (int) termBO.getUnpaidInterest());
            Assert.assertEquals(19, (int) termBO.getUnpaidGuaranteeFee());
        });
    }

    private RepayLoanBO repayLoanBO() {
        RepayLoanBO repayLoanBO = new RepayLoanBO();
        repayLoanBO.setRepayTermRechargeList(Lists.newArrayList(buildRepayTermRechargeBO(1),
                buildRepayTermRechargeBO(2)));
        return repayLoanBO;
    }

    private RepayTermRechargeBO buildRepayTermRechargeBO(int termNo) {
        RepayTermRechargeBO repayTermRechargeBO = new RepayTermRechargeBO();
        repayTermRechargeBO.setTermNo(termNo);
        repayTermRechargeBO.setPrincipal(99);
        repayTermRechargeBO.setInterest(9);
        repayTermRechargeBO.setGuaranteeFee(19);
        repayTermRechargeBO.setRepayPrincipal(99);
        repayTermRechargeBO.setRepayInterest(9);
        repayTermRechargeBO.setRepayGuaranteeFee(19);
        return repayTermRechargeBO;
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

