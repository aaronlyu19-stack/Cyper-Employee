package cn.caijiajia.fundcore.job.clearing;

import cn.caijiajia.fundcore.BaseTest;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class ClearingBenefitPlanFileJobTest extends BaseTest {

    @Autowired
    private ClearingBenefitPlanFileJob clearingBenefitPlanFileJob;


    @Test
    public void testExecute() {
        clearingBenefitPlanFileJob.execute("ZYXFBANKV4,,1");
    }
}
