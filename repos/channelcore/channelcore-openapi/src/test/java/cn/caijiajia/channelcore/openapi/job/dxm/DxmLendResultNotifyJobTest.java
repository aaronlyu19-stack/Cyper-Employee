package cn.caijiajia.channelcore.openapi.job.dxm;

import cn.caijiajia.channelcore.openapi.service.dxm.DxmLendService;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/5/17 13:59
 */
@Ignore
public class DxmLendResultNotifyJobTest {

    @InjectMocks
    private DxmLendResultNotifyJob dxmLendResultNotifyJob;
    @Mock
    private DxmLendService dxmLendService;
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }


    @Test
    public void execute() {
        dxmLendResultNotifyJob.execute("{\"serialList\":[\"1111\"]}");
    }
}