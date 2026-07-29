package cn.caijiajia.payment.job;

import cn.caijiajia.payment.Application;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @author wuxiaoxing
 * @date 2019-08-14 11:22
 */
@Ignore
@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class)
@ActiveProfiles("local")
public class AccountingServiceFeeJobTest {

    @Autowired
    private AccountingServiceFeeJob accountingServiceFeeJob;

    @Test
    public void execute() {
        accountingServiceFeeJob.execute(null);
    }
}