package cn.caijiajia.fundcore.job.flow.restore;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.dockingmigration.job.NjcbBuyBackReconJob;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.BatchJobSynService;
import junit.framework.TestCase;
import org.joda.time.DateTime;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class FundCoreFlowRestoreJobTest extends BaseTest {


    @Autowired
    private BatchJobSynService batchJobSynService;

    @Test
    public void testExecuteInternal() {

        batchJobSynService.executeJobUncheck(ReconciliationConstant.TYPE_REPAY, DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate(), false);
    }
}
