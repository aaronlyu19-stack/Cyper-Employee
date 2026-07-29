package cn.caijiajia.fundcore.job.reconciliation.xishbank;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.xishbank.XishbankRepayReconService;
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
public class XishbankRepayJobTest extends BaseMockTest {

    @InjectMocks
    private XishbankRepayReconJob xishbankRepayReconJob;

    @Mock
    protected XishbankRepayReconService xishbankRepayReconService;

    @Test
    public void testAnalysisDbKey(){
        String s = xishbankRepayReconJob.analysisDbKey("20200707");
        Assert.assertEquals(s,"20200707");
    }


    @Test
    public void testExecuteInternal(){
        Mockito.doNothing().when(xishbankRepayReconService).begin(Mockito.any(Date.class),Mockito.anyString());
        Date date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        xishbankRepayReconJob.executeInternal(null);
        Mockito.verify(xishbankRepayReconService,Mockito.times(1)).begin(date, ReconciliationConstant.TYPE_REPAY);
    }

    @Test
    public void testExecuteInternalDate(){
        Mockito.doNothing().when(xishbankRepayReconService).begin(Mockito.any(Date.class),Mockito.anyString());
        String time = "20200707";
        Date date = DateUtils.stringToDate(time, DateStyle.YYYYMMDD);
        xishbankRepayReconJob.executeInternal(time);
        Mockito.verify(xishbankRepayReconService,Mockito.times(1)).begin(date, ReconciliationConstant.TYPE_REPAY);
    }
}
