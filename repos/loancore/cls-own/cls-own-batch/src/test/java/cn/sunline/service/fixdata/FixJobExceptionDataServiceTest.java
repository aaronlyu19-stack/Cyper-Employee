package cn.sunline.service.fixdata;

import cn.sunline.batch.infrastructure.shared.enums.JobStatusDef;
import cn.sunline.cls.own.batch.datafix.FixJobExceptionDataService;
import cn.sunline.cls.own.batch.datafix.confplus.BatchJobFixConfig;
import cn.sunline.cls.own.batch.logmonitor.CutDayAutoFixService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.slf4j.Logger;

import java.util.Date;

import static org.mockito.Mockito.*;


@RunWith(MockitoJUnitRunner.class)
public class FixJobExceptionDataServiceTest {

    @InjectMocks
    private FixJobExceptionDataService fixJobExceptionDataService;

    @Mock
    private CutDayAutoFixService cutDayAutoFixService;

    @Mock
    private BatchJobFixConfig batchJobFixConfig;

    @Mock
    private Logger logger;

    private static final String BATCH_JOB_FIX_INSTANCE_ID = "3";

    private static final Long TIME_OUT_MILLIS = 1000L * 60 * 60;


    @Test
    public void testFixLedgerJob_STARTFAILED() {
        Date updateTime = new Date();
        Long InstId = 3L;
        fixJobExceptionDataService.fixLedgerJob(JobStatusDef.STARTFAILED,InstId, updateTime);
        verify(cutDayAutoFixService).fixExceptionJobStatus(Long.valueOf(BATCH_JOB_FIX_INSTANCE_ID));
        verifyNoMoreInteractions(logger);
    }

    @Test
    public void testFixLedgerJob_FAILED() {
        Date updateTime = new Date();
        Long InstId = 3L;
        fixJobExceptionDataService.fixLedgerJob(JobStatusDef.FAILED, InstId, updateTime);
        verify(cutDayAutoFixService).fixExceptionJobStatus(Long.valueOf(BATCH_JOB_FIX_INSTANCE_ID));
        verifyNoMoreInteractions(logger);
    }

    @Test
    public void testFixLedgerJob_STARTING_OverTimeout() {
        Long InstId = 3L;
        Date updateTime = new Date(System.currentTimeMillis() - TIME_OUT_MILLIS - 1000); // 超出1秒
        when(batchJobFixConfig.getBatchJobFixTimeoutMillis()).thenReturn(TIME_OUT_MILLIS);
        fixJobExceptionDataService.fixLedgerJob(JobStatusDef.STARTING, InstId, updateTime);
        verify(cutDayAutoFixService).fixExceptionJobStatus(Long.valueOf(BATCH_JOB_FIX_INSTANCE_ID));
        verifyNoMoreInteractions(logger);
    }

    @Test
    public void testFixLedgerJob_STARTED_UnderTimeout() {
        Long instId = 123L;
        Date updateTime = new Date(System.currentTimeMillis() - TIME_OUT_MILLIS + 1000); // 少1秒
        when(batchJobFixConfig.getBatchJobFixTimeoutMillis()).thenReturn(TIME_OUT_MILLIS);
        fixJobExceptionDataService.fixLedgerJob(JobStatusDef.STARTED, instId, updateTime);
        verify(cutDayAutoFixService, never()).fixExceptionJobStatus(anyLong());
        verify(logger).info("批量实例id{}当前状态不为失败", instId);
    }

    @Test
    public void testFixLedgerJob_UNKNOWN_OverTimeout() {
        Long instId = 3L;
        Date updateTime = new Date(System.currentTimeMillis() - TIME_OUT_MILLIS - 1000);
        when(batchJobFixConfig.getBatchJobFixTimeoutMillis()).thenReturn(TIME_OUT_MILLIS);
        fixJobExceptionDataService.fixLedgerJob(JobStatusDef.UNKNOWN, instId, updateTime);
        verify(cutDayAutoFixService).fixExceptionJobStatus(Long.valueOf(BATCH_JOB_FIX_INSTANCE_ID));
        verifyNoMoreInteractions(logger);
    }

    @Test
    public void testFixLedgerJob_COMPLETED() {
        Long instId = 123L;
        Date updateTime = new Date();
        fixJobExceptionDataService.fixLedgerJob(JobStatusDef.COMPLETED, instId, updateTime);
        verify(cutDayAutoFixService, never()).fixExceptionJobStatus(anyLong());
        verify(logger).info("批量实例id{}当前状态不为失败", instId);
    }

    @Test
    public void testFixLedgerJob_STOPPED() {
        Long instId = 3L;
        Date updateTime = new Date();
        fixJobExceptionDataService.fixLedgerJob(JobStatusDef.STOPPED, instId, updateTime);
        verify(cutDayAutoFixService, never()).fixExceptionJobStatus(anyLong());
        verify(logger).info("批量实例id{}当前状态不为失败", instId);
    }
}
