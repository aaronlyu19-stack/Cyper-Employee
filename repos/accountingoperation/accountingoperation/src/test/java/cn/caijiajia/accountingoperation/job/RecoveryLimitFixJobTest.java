package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.base.BaseUnitTest;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class RecoveryLimitFixJobTest extends BaseUnitTest {

    @Autowired
    private RecoveryLimitFixJob recoveryLimitFixJob;

    @Ignore
    @Test
    public void test1() {
        recoveryLimitFixJob.execute("2019-01-01 00:00:00/2021-01-01 00:00:00/SUCCESS,");
        System.out.println();

    }
}
