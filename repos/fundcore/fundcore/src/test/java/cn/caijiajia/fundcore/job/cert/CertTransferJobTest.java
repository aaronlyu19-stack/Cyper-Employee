package cn.caijiajia.fundcore.job.cert;

import cn.caijiajia.fundcore.BaseTest;
import junit.framework.TestCase;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class CertTransferJobTest extends BaseTest {

    @Autowired
    private CertTransferJob certTransferJob;


    @Test
    public void testExecute() {
        certTransferJob.execute("LINSHANGBANK");
    }
}