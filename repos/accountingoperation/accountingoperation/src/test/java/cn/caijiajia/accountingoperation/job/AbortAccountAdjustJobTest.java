package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.base.BaseUnitTest;
import cn.caijiajia.tradecommon.dataloader.job.DataLoaderJob;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author wuxiaoxing
 * @date 2020-04-27 16:23
 */
@Ignore
public class AbortAccountAdjustJobTest extends BaseUnitTest {

    @Autowired
    private DataLoaderJob dataLoaderJob;

    @Ignore
    @Test
    public void dataLoaderJob() {
        dataLoaderJob.execute("cas_f_refund_trial");
    }

}