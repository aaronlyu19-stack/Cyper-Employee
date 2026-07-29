package cn.caijiajia.user.channeluser;

import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.user.BaseTest;
import cn.caijiajia.user.channeluser.migration.service.ChannelUserMigrationService;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.channeluser.dao.ChannelUserDao;
import cn.caijiajia.user.channeluser.domain.ChannelUser;
import cn.caijiajia.user.domain.UserRegistry;
import cn.caijiajia.user.mapper.UserRegistryMapper;
import cn.caijiajia.user.zhx.dao.ZhxUserDao;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.core.task.AsyncTaskExecutor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ChannelUserMigrationService单元测试
 *
 * @author : claude
 * @date : 2025/10/29
 */
@RunWith(MockitoJUnitRunner.class)
public class ChannelUserMigrationServiceTest extends BaseTest {

    @InjectMocks
    private ChannelUserMigrationService migrationService;

    @Mock
    private ChannelUserDao channelUserDao;

    @Mock
    private UserRegistryMapper userRegistryMapper;

    @Mock
    private ZhxUserDao zhxUserDao;

    @Mock
    private DistributedLock distributedLock;

    @Mock
    private SwitchConfig switchConfig;

    @Mock
    private AsyncTaskExecutor migrationThreadPoolExecutor;

    private String testChannel = "test_channel";
    private String testMobile;
    private String testUid;

    @Before
    public void setUp() {
        testMobile = mobile();
        testUid = uid();
    }


    /**
     * 测试开关检查 - 开启
     */
    @Test
    public void testIsSwitchOn_On() {
        when(switchConfig.getChannelUserMigrationSwitch()).thenReturn(1);

        boolean result = migrationService.isSwitchOn();

        Assert.assertTrue(result);
    }

    /**
     * 测试开关检查 - 关闭
     */
    @Test
    public void testIsSwitchOn_Off() {
        when(switchConfig.getChannelUserMigrationSwitch()).thenReturn(0);

        boolean result = migrationService.isSwitchOn();

        Assert.assertFalse(result);
    }

    /**
     * 测试处理行 - CSV格式错误
     */
    @Test
    public void testProcessLine_InvalidCsv() {
        // CSV格式错误，应该只记录警告日志，不抛异常
        migrationService.processLine("invalid_line", "test.csv");

        // 验证没有调用线程池submit
        verify(migrationThreadPoolExecutor, never()).submit(any(Runnable.class));
    }

    /**
     * 测试处理行 - 正常CSV
     */
    @Test
    public void testProcessLine_ValidCsv() {
        String line = testUid + "," + testChannel;

        migrationService.processLine(line, "test.csv");

        // 验证调用了线程池submit
        verify(migrationThreadPoolExecutor, times(1)).submit(any(Runnable.class));
    }

    /**
     * 测试迁移用户 - 用户不存在
     */
    @Test
    public void testMigrateUser_UserNotExists() {
        when(userRegistryMapper.selectByUid(testUid)).thenReturn(Collections.emptyList());

        migrationService.migrateUser(testUid, testChannel);

        // 验证没有尝试获取锁和保存数据
        verify(distributedLock, never()).lock(anyString());
        verify(channelUserDao, never()).save(any());
    }

    /**
     * 测试迁移用户 - 成功新增
     */
    @Test
    public void testMigrateUser_Success_Insert() {
        // 准备数据
        List<UserRegistry> userList = new ArrayList<>();
        UserRegistry oldUser = new UserRegistry();
        oldUser.setUid(testUid);
        oldUser.setMobile(testMobile);
        oldUser.setMobileMd5("test_md5");
        oldUser.setStatus(Meta.Status.NORMAL.name());
        oldUser.setCreatedAt(new Date());
        userList.add(oldUser);

        when(userRegistryMapper.selectByUid(testUid)).thenReturn(userList);
        when(zhxUserDao.findByUid(testUid)).thenReturn(null);
        when(channelUserDao.getOneByChannelAndUid(testChannel, testUid)).thenReturn(null);
        doNothing().when(distributedLock).lock(anyString());
        doNothing().when(distributedLock).unlock(anyString());
        doNothing().when(channelUserDao).save(any(ChannelUser.class));

        migrationService.migrateUser(testUid, testChannel);

        verify(channelUserDao, times(1)).save(any(ChannelUser.class));
        verify(distributedLock, times(1)).lock(anyString());
        verify(distributedLock, times(1)).unlock(anyString());
    }

    /**
     * 测试迁移用户 - 已存在且数据一致
     */
    @Test
    public void testMigrateUser_AlreadyExists_Consistent() {
        // 准备数据
        List<UserRegistry> userList = new ArrayList<>();
        UserRegistry oldUser = new UserRegistry();
        oldUser.setUid(testUid);
        oldUser.setMobile(testMobile);
        oldUser.setMobileMd5("test_md5");
        oldUser.setStatus(Meta.Status.NORMAL.name());
        oldUser.setCreatedAt(new Date());
        userList.add(oldUser);

        ChannelUser existUser = new ChannelUser();
        existUser.setUid(testUid);
        existUser.setChannel(testChannel);
        existUser.setMobile(testMobile);
        existUser.setMobileMd5("test_md5");
        existUser.setStatus(Meta.Status.NORMAL.name());

        when(userRegistryMapper.selectByUid(testUid)).thenReturn(userList);
        when(zhxUserDao.findByUid(testUid)).thenReturn(null);
        when(channelUserDao.getOneByChannelAndUid(testChannel, testUid)).thenReturn(existUser);
        doNothing().when(distributedLock).lock(anyString());
        doNothing().when(distributedLock).unlock(anyString());

        migrationService.migrateUser(testUid, testChannel);

        // 验证不会重复插入
        verify(channelUserDao, never()).save(any());
        verify(distributedLock, times(1)).lock(anyString());
        verify(distributedLock, times(1)).unlock(anyString());
    }

    /**
     * 测试迁移用户 - 已存在但数据不一致
     */
    @Test
    public void testMigrateUser_AlreadyExists_Inconsistent() {
        // 准备数据
        List<UserRegistry> userList = new ArrayList<>();
        UserRegistry oldUser = new UserRegistry();
        oldUser.setUid(testUid);
        oldUser.setMobile(testMobile);
        oldUser.setMobileMd5("test_md5");
        oldUser.setStatus(Meta.Status.NORMAL.name());
        oldUser.setCreatedAt(new Date());
        userList.add(oldUser);

        ChannelUser existUser = new ChannelUser();
        existUser.setUid(testUid);
        existUser.setChannel(testChannel);
        existUser.setMobile(testMobile);
        existUser.setMobileMd5("test_md5");
        existUser.setStatus("CLOSED"); // 状态不一致

        when(userRegistryMapper.selectByUid(testUid)).thenReturn(userList);
        when(zhxUserDao.findByUid(testUid)).thenReturn(null);
        when(channelUserDao.getOneByChannelAndUid(testChannel, testUid)).thenReturn(existUser);
        doNothing().when(distributedLock).lock(anyString());
        doNothing().when(distributedLock).unlock(anyString());

        migrationService.migrateUser(testUid, testChannel);

        // 验证不会覆盖已存在的数据
        verify(channelUserDao, never()).save(any());
        verify(distributedLock, times(1)).lock(anyString());
        verify(distributedLock, times(1)).unlock(anyString());
        // 应该记录ERROR日志，但这里无法验证日志
    }
}
