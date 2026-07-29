package cn.caijiajia.user.job;

import cn.caijiajia.schedulerplus.client.JobManager;
import cn.caijiajia.user.BaseTest;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.mapper.UserMobileHashMapper;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.startsWith;

@RunWith(MockitoJUnitRunner.class)
public class UserMobileMd5JobTest extends BaseTest {

    @InjectMocks
    private UserMobileMd5Job userMobileMd5Job;
    @Mock
    private UserDao userDao;

    @Mock
    private UserMobileHashMapper userMobileHashMapper;

    @Test
    public void executeTest(){
        PowerMockito.mockStatic(JobManager.class);
        PowerMockito.when(JobManager.getRunningFlag(any())).thenReturn(false);
        userMobileMd5Job.execute("","");

        List<User> users = new ArrayList<>();
        PowerMockito.mockStatic(JobManager.class);
        PowerMockito.when(JobManager.getRunningFlag(any())).thenReturn(true);
        PowerMockito.when(userDao.selectUserByBatch(any(),  any())).thenReturn(users);
        userMobileMd5Job.execute("","");


        User user = new User();
        user.setUid("cb540c04-0901-44a6-b09a-fd271e1c9f32");
        user.setMobile(mobile());
        users.add(user);
        PowerMockito.when(userDao.selectUserByBatch(startsWith("0"),  any())).thenReturn(users);
        PowerMockito.when(userDao.selectUserByBatch(startsWith("c"),  any())).thenReturn(new ArrayList<>());
        String selectedUid = uid();
        PowerMockito.when(userMobileHashMapper.getUidByMobileHash(any())).thenReturn(selectedUid);
        PowerMockito.when(userMobileHashMapper.save(any(), any(), any())).thenReturn(1);
        userMobileMd5Job.execute("","");

    }

}
