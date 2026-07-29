package cn.caijiajia.fundcore.job.cert;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.job.cert.fileapply.FundCertFileApplyJob;
import cn.caijiajia.fundcore.job.cert.fileapply.FundCertFileApplyResultJob;
import cn.caijiajia.fundcore.job.cert.fileapply.service.FundCertFileApplyService;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * TODO
 *
 * @author wanweiying
 * @className FundCertFileApplyJobTest
 * @date 2025/10/27 11:34
 */
public class FundCertFileApplyJobTest extends BaseTest {

    @Autowired
    private FundCertFileApplyJob fundCertFileApplyJob;

    @Autowired
    private FundCertFileApplyResultJob fundCertFileApplyResultJob;

    @Test
    public void test() {
        fundCertFileApplyJob.execute("{\"bank\": \"YLYXBANK\"}");
    }

    @Test
    public void testFundCertFileApplyResultJob() {
        fundCertFileApplyResultJob.execute("{\"bank\": \"YLYXBANK\"}");
    }
}
