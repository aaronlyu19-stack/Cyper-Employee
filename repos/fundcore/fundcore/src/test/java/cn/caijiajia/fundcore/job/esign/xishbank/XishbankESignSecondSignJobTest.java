package cn.caijiajia.fundcore.job.esign.xishbank;

import cn.caijiajia.fundcore.BaseMockTest;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;

/**
 * @author 胡彪
 * @date 2020-07-08
 */
public class XishbankESignSecondSignJobTest extends BaseMockTest {
    @InjectMocks
    private XishbankESignSecondSignJob xishbankESignSecondSignJob;

    @Test
    public void test(){
        String s = xishbankESignSecondSignJob.analysisDbKey("20200707");
        Assert.assertEquals(s,"20200707");
    }
}
