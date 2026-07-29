package cn.caijiajia.fundcore.job.offlineRepay;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.xishbank.XishbankOfflineRepayService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import org.joda.time.DateTime;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Date;

/**
 * @author 胡彪
 * @date 2020-07-08
 */

public class XishbankOfflineRepayJobTest extends BaseMockTest {

    @InjectMocks
    private XishbankOfflineRepayJob xishbankOfflineRepayJob;
    @Mock
    private XishbankOfflineRepayService xishbankOfflineRepayService;


    @Test
    public void testExecuteDateIsNull() {
        Mockito.doNothing().when(xishbankOfflineRepayService).execute(Mockito.any(Date.class));
        Date date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        xishbankOfflineRepayJob.executeInternal(null);
        Mockito.verify(xishbankOfflineRepayService, Mockito.times(1)).execute(date);
    }

    @Test
    public void testExecuteDateNotNull() {
        Mockito.doNothing().when(xishbankOfflineRepayService).execute(Mockito.any(Date.class));
        String time = "2020-07-07";
        Date date = DateUtils.stringToDate(time, DateStyle.YYYY_MM_DD);
        xishbankOfflineRepayJob.executeInternal(time);
        Mockito.verify(xishbankOfflineRepayService, Mockito.times(1)).execute(date);
    }

    @Test
    public void testAnalysisDbKey(){
        String s = xishbankOfflineRepayJob.analysisDbKey("20200707");
        Assert.assertEquals(s,"20200707");
        Assert.assertEquals("XISHBANK", DbKeyThreadlocalStore.getBankThreadLocal());
    }
}
