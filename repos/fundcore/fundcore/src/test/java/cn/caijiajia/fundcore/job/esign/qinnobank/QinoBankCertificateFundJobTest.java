package cn.caijiajia.fundcore.job.esign.qinnobank;

import cn.caijiajia.fundcore.BaseTest;
import junit.framework.TestCase;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class QinoBankCertificateFundJobTest extends BaseTest {

    @Autowired
    private QinoBankCertificateFundJob qinoBankCertificateFundJob;

    @Test
    public void testExecute() {
        qinoBankCertificateFundJob.execute("{\"bank\":\"CZBANK\",\"onSettle\":\"true\",\"onLending\":\"false\",\"onSubstitute\":\"false\"}");
    }
}