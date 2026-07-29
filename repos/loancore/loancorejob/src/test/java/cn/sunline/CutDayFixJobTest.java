package cn.sunline;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.acm.service.OperationService;
import cn.sunline.batch.exectorJob.CutDayFixJob;
import cn.sunline.batch.infrastructure.server.repos.RKbBatchInst;
import cn.sunline.batch.infrastructure.shared.model.KbBatchInst;
import cn.sunline.cls.own.batch.logmonitor.CutDayAutoFixService;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.slf4j.Logger;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CutDayFixJobTest {

    @InjectMocks
    private CutDayFixJob cutDayFixJob;

    @Mock
    private RKbBatchInst rKbBatchInst;

    @Mock
    private OperationService operationService;

    @Mock
    private CutDayAutoFixService cutDayAutoFixService;

    @Mock
    private Logger logger;

    @Test
    public void testExecute_WithFixJobStatus_ShouldCallFixDailyJobStatus() {
        KbBatchInst mockInst = new KbBatchInst();
        mockInst.setJobExecutionId(12345L);
        when(rKbBatchInst.findById(anyLong())).thenReturn(java.util.Optional.of(mockInst));

        String externalData = "fixJobStatus";

        JobResult result = cutDayFixJob.execute(externalData);

        verify(cutDayAutoFixService, times(1)).fixDailyJobStatus(12345L, null);
        verify(operationService, never()).startBatch(any());
        assertEquals(1000, result.getCode());
    }

    @Test
    public void testExecute_WithRetryBatch_ShouldCallRunDailyJob() {
        KbBatchInst mockInst = new KbBatchInst();
        mockInst.setJobExecutionId(12345L);
        when(rKbBatchInst.findById(anyLong())).thenReturn(java.util.Optional.of(mockInst));

        String externalData = "retryBatch";

        JobResult result = cutDayFixJob.execute(externalData);

        verify(operationService, times(1)).startBatch(Collections.singletonList("1"));
        verify(cutDayAutoFixService, never()).fixDailyJobStatus(anyLong(), anyLong());
        assertEquals(1000, result.getCode());

        assertEquals(Constants.USER_ID, KC.threadLocal.getUserId());
        assertEquals(Constants.ORG, KC.threadLocal.getCurrentOrg());
    }

    @Test
    public void testExecute_WhenQueryFails_ShouldReturnError() {
        when(rKbBatchInst.findById(anyLong())).thenThrow(new RuntimeException("DB Error"));

        String externalData = "fixJobStatus";

        JobResult result = cutDayFixJob.execute(externalData);

        verify(logger).error(eq("cutDayFixJob error"), any(Throwable.class));
        assertEquals(-201, result.getCode());
        assertEquals(JobCodeMessages.FAIL_MESSAGE, result.getMessage());
    }

}
