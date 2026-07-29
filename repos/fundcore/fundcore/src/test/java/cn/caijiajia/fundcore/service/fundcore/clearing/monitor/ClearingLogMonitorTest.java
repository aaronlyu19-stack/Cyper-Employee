package cn.caijiajia.fundcore.service.fundcore.clearing.monitor;

import cn.caijiajia.fundcore.BaseMockTest;
import org.junit.Test;
import org.mockito.InjectMocks;

import static org.junit.Assert.*;

public class ClearingLogMonitorTest extends BaseMockTest {


    @Test
    public void recordLog() {
        ClearingLogMonitor.recordLog("SRCBANK","CH111",1);
    }
}