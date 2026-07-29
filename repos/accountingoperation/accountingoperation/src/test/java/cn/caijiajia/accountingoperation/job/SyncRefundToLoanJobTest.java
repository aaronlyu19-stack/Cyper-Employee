package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.base.BaseUnitTest;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author wuxiaoxing
 * @date 2020-04-24 15:47
 */
@Ignore
public class SyncRefundToLoanJobTest extends BaseUnitTest {

    @Autowired
    private SyncRefundToLoanJob syncRefundToLoanJob;

    @Ignore
    @Test
    public void execute() {
        syncRefundToLoanJob.execute(null);
    }

}