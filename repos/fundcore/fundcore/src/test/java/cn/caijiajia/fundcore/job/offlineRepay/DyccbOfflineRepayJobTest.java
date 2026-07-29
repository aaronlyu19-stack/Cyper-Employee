package cn.caijiajia.fundcore.job.offlineRepay;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;

/**
 * @author 胡彪
 * @date 2020-08-18
 */
public class DyccbOfflineRepayJobTest extends BaseMockTest {
    @InjectMocks
    private DyccbOfflineRepayJob dyccbOfflineRepayJob;

    @Test
    public void analysisDbKeyTest(){
        dyccbOfflineRepayJob.analysisDbKey("111");
        Assert.assertEquals(DbKeyThreadlocalStore.getBankThreadLocal(), BankEnum.DYCCB.toString());
    }
}
