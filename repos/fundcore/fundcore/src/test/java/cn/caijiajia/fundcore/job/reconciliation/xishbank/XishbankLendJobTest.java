package cn.caijiajia.fundcore.job.reconciliation.xishbank;

import cn.caijiajia.fundcore.BaseMockTest;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;

/**
 * @author 胡彪
 * @date 2020-07-08
 */
public class XishbankLendJobTest extends BaseMockTest {

    @InjectMocks
    private XishbankLendReconJob xishbankLendReconJob;

    @Test
    public void test(){
        String s = xishbankLendReconJob.analysisDbKey("20200707");
        Assert.assertEquals(s,"20200707");
    }
}
