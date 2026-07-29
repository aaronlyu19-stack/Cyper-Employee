package cn.caijiajia.fundcore.job.reconciliation.xishbank;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.xishbank.XishbankCompensatoryReconService;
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
public class XishbankCompensatoryReconJobTest extends BaseMockTest {

    @InjectMocks
    private XishbankCompensatoryReconJob xishbankCompensatoryReconJob;

    @Mock
    protected XishbankCompensatoryReconService xishbankCompensatoryReconService;

    @Test
    public void testAnalysisDbKey(){
        String s = xishbankCompensatoryReconJob.analysisDbKey("20200707");
        Assert.assertEquals(s,"20200707");
    }


    @Test
    public void testExecuteInternal(){
        Mockito.doNothing().when(xishbankCompensatoryReconService).begin(Mockito.any(Date.class),Mockito.anyString());
        Date date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        xishbankCompensatoryReconJob.executeInternal(null);
        Mockito.verify(xishbankCompensatoryReconService,Mockito.times(1)).begin(date, ReconciliationConstant.TYPE_COMPENSATORY);
    }

    @Test
    public void testExecuteInternalDate(){
        Mockito.doNothing().when(xishbankCompensatoryReconService).begin(Mockito.any(Date.class),Mockito.anyString());
        String time = "20200707";
        Date date = DateUtils.stringToDate(time, DateStyle.YYYYMMDD);
        xishbankCompensatoryReconJob.executeInternal(time);
        Mockito.verify(xishbankCompensatoryReconService,Mockito.times(1)).begin(date, ReconciliationConstant.TYPE_COMPENSATORY);
    }
}
