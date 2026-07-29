package cn.caijiajia.user.job;

import cn.caijiajia.schedulerplus.client.JobManager;
import cn.caijiajia.user.BaseTest;
import cn.caijiajia.user.dao.DynamicDataSource;
import cn.caijiajia.user.service.UserService;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(MockitoJUnitRunner.class)
public class CleanUserPendingMessageJobTest extends BaseTest {
    @InjectMocks
    private CleanUserPendingMessageJob cleanUserPendingMessageJob;
    @Mock
    private UserService userService;

    @Test
    public void executeTest(){
        try {
            PowerMockito.doNothing().when(userService).cleanUserPendingMessage();
            cleanUserPendingMessageJob.execute("");
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }

}
