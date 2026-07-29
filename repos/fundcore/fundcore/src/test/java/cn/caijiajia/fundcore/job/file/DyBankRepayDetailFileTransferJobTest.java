package cn.caijiajia.fundcore.job.file;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.dockingmigration.job.StandRepayAdvancePushJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class DyBankRepayDetailFileTransferJobTest extends BaseTest {

    @Autowired
    private DyBankRepayDetailFileTransferJob dyBankRepayDetailFileTransferJob;

//    @Test
//    public void test() {
//
//        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.DYBANK.name());
//        dyBankRepayDetailFileTransferJob.executeInternal(null);
//
//    }

    @Autowired
    private StandRepayAdvancePushJob standRepayAdvancePushJob;

    @Test
    public void test1() {
        standRepayAdvancePushJob.execute("CZBANK,now");
    }
}
