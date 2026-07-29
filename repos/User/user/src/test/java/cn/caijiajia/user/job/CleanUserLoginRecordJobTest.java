package cn.caijiajia.user.job;

import cn.caijiajia.schedulerplus.client.JobManager;
import cn.caijiajia.user.BaseTest;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.service.UserService;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;

@RunWith(MockitoJUnitRunner.class)
public class CleanUserLoginRecordJobTest extends BaseTest {

    @InjectMocks
    private CleanUserLoginRecordJob cleanUserLoginRecordJob;

    @Mock
    private UserDao userDao;

    @Mock
    private UserService userService;

    @Test
    public void executeTest(){
        try {
            List<String> uids = new ArrayList<>();
            PowerMockito.when(userDao.selectUidsByPage(any(), any(), any())).thenReturn(uids);
            cleanUserLoginRecordJob.execute("","");

            uids.add(uid());

            PowerMockito.mockStatic(JobManager.class);
            PowerMockito.when(JobManager.getRunningFlag(any())).thenReturn(false);

            PowerMockito.when(userDao.selectUidsByPage(any(), any(), any())).thenReturn(uids);
            cleanUserLoginRecordJob.execute("","");
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }
}
