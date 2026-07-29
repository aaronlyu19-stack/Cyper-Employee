package cn.caijiajia.feecalculator.service.repaytrial;

import cn.caijiajia.feecalculator.common.req.repay.IncomeTrialReq;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * <pre>
 *
 * </pre>
 * Created by maxinyu on 2022-05-17.
 */
@Ignore
public class SyncWithBankIncomeTrialTest extends BaseTest{

    @Autowired
    private RepayTrialService repayTrialService;

    public static final String PATH = "ccicbank";

    @Ignore
    @Test
    public void syncTest_001() {
        IncomeTrialReq incomeTrialReq = loadTestObj(PATH, "ccicbank_current_001.json", IncomeTrialReq.class);
        repayTrialService.incomeTrial(incomeTrialReq);
    }

    @Ignore
    @Test
    public void syncTest_002() {
        IncomeTrialReq incomeTrialReq = loadTestObj(PATH, "ccicbank_current_002.json", IncomeTrialReq.class);
        repayTrialService.incomeTrial(incomeTrialReq);
    }

}
