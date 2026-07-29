package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.repayengine.domain.bill.deduct.extend.LoanTagCalcExport;
import cn.caijiajia.repayengine.domain.bo.route.RepayChannelStrategyResp;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tfc.IncomePlanTrialFeign;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;



@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayApplyBizFlowPH160026V1ServiceImplTest {
    @InjectMocks
    private RepayApplyBizFlowPH160026V1ServiceImpl repayApplyBizFlowPH160026V1Service;


    @Test
    public void testProcess() {
        // Setup
        final RepayChannelStrategyResp repayChannelStrategyResp = new RepayChannelStrategyResp();
        repayChannelStrategyResp.setRepayComponentInfoMap(new HashMap<>());
        repayChannelStrategyResp.setThreeSplitAccount(false);
        repayChannelStrategyResp.setPaymentDeductForFailed(false);
        repayChannelStrategyResp.setNeedFundCheckDeduct(false);
        repayChannelStrategyResp.setDdkBizCode("ddkBizCode");
        repayChannelStrategyResp.setSplitAmountForPaymentLimit(false);
        repayChannelStrategyResp.setSplitProfitsType("splitProfitsType");
        final LoanTagCalcExport loanTagCalcExport = new LoanTagCalcExport();
        loanTagCalcExport.setBizCodeFlag("bizCodeFlag");
        loanTagCalcExport.setSplitAmountFlag("splitAmountFlag");
        final LoanTagCalcExport loanTagCalcExport1 = new LoanTagCalcExport();
        loanTagCalcExport1.setBizCodeFlag("bizCodeFlag");
        loanTagCalcExport1.setSplitAmountFlag("splitAmountFlag");
        final LoanTagCalcExport loanTagCalcExport2 = new LoanTagCalcExport();
        loanTagCalcExport2.setBizCodeFlag("bizCodeFlag");
        loanTagCalcExport2.setSplitAmountFlag("splitAmountFlag");
        final LoanTagCalcExport loanTagCalcExport3 = new LoanTagCalcExport();
        loanTagCalcExport3.setBizCodeFlag("bizCodeFlag");
        loanTagCalcExport3.setSplitAmountFlag("splitAmountFlag");
        final IncomeOrderTrialFeign incomeOrderTrialFeign = new IncomeOrderTrialFeign();
        incomeOrderTrialFeign.setBillNo("billNo");
        incomeOrderTrialFeign.setEarlySettleAmount(0);
        incomeOrderTrialFeign.setStmtNo("stmtNo");
        incomeOrderTrialFeign.setAmount(0);
        incomeOrderTrialFeign.setLeftAmount(0);
        incomeOrderTrialFeign.setRepayAmount(0);
        final IncomePlanTrialFeign incomePlanTrialFeign = new IncomePlanTrialFeign();
        incomePlanTrialFeign.setTermId("termId");
        incomePlanTrialFeign.setStmtNo("stmtNo");
        incomePlanTrialFeign.setAmount(0);
        incomePlanTrialFeign.setLeftAmount(0);
        incomePlanTrialFeign.setRepayAmount(0);
        incomePlanTrialFeign.setAdjustAmountInfoMap(new HashMap<>());
        incomePlanTrialFeign.setTermNo("termNo");
        incomePlanTrialFeign.setRepayScene("repayScene");
        incomePlanTrialFeign.setSubAdjustAmountInfoMap(new HashMap<>());
        incomeOrderTrialFeign.setIncomePlanTrialList(Arrays.asList(incomePlanTrialFeign));
        incomeOrderTrialFeign.setLoanTerm(0);
        incomeOrderTrialFeign.setLastSettleDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        incomeOrderTrialFeign.setLastSettlePaidInt(0);
        final RepayChannelStrategyResp repayChannelStrategyResp1 = new RepayChannelStrategyResp();
        repayChannelStrategyResp1.setRepayComponentInfoMap(new HashMap<>());
        repayChannelStrategyResp1.setThreeSplitAccount(false);
        repayChannelStrategyResp1.setPaymentDeductForFailed(false);
        repayChannelStrategyResp1.setNeedFundCheckDeduct(false);
        repayChannelStrategyResp1.setDdkBizCode("ddkBizCode");
        repayChannelStrategyResp1.setSplitAmountForPaymentLimit(false);
        repayChannelStrategyResp1.setSplitProfitsType("splitProfitsType");
        final LoanTagCalcExport loanTagCalcExport4 = new LoanTagCalcExport();
        loanTagCalcExport4.setBizCodeFlag("bizCodeFlag");
        loanTagCalcExport4.setSplitAmountFlag("splitAmountFlag");
        final LoanTagCalcExport loanTagCalcExport5 = new LoanTagCalcExport();
        loanTagCalcExport5.setBizCodeFlag("bizCodeFlag");
        loanTagCalcExport5.setSplitAmountFlag("splitAmountFlag");
        final RepayApplyContext repayContext = new RepayApplyContext();
        final ProcessResult expectedResult = new ProcessResult();

        // Run the test
        final ProcessResult result = repayApplyBizFlowPH160026V1Service.process(repayContext);

        // Verify the results
        Assert.assertNotNull(result);
    }
}