package cn.caijiajia.fundcore.job.reconciliation.dyccb;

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
public class DyccbLendReconJobTest extends BaseMockTest {
    @InjectMocks
    private DyccbLendReconJob dyccbLendReconJob;

    @Test
    public void analysisDbKeyTest(){
        dyccbLendReconJob.analysisDbKey("111");
        Assert.assertEquals(DbKeyThreadlocalStore.getBankThreadLocal(), BankEnum.DYCCB.toString());
    }
}
