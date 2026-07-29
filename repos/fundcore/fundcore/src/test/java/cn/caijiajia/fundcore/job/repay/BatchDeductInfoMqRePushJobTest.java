package cn.caijiajia.fundcore.job.repay;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class BatchDeductInfoMqRePushJobTest extends BaseTest {

    @Autowired
    private BatchDeductInfoMqRePushJob batchDeductInfoMqRePushJob;

    @Test
    public void testBuildMq() {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.FMFR.name());
        batchDeductInfoMqRePushJob.buildRepayMq("d7b4592a-47d6-4092-9128-ddf71eb4d998");
    }
}
