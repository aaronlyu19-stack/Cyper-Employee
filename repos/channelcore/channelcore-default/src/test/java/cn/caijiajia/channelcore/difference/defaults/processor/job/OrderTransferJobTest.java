package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.channelcore.service.file.OrderTransferFilePushService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/11/1 15:25
 */
public class OrderTransferJobTest {

    @InjectMocks
    private OrderTransferJob orderTransferJob;

    @Mock
    private OrderTransferFilePushService orderTransferFilePushService;
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void execute() {
        orderTransferJob.execute("{\n" +
                "        \"channel\": \"BRYC\",\n" +
                "        \"batchNo\": \"20241031\",\n" +
                "        \"fileType\": \"transferFile\",\n" +
                "        \"dayDiff\": 0\n" +
                "    }");

    }
}