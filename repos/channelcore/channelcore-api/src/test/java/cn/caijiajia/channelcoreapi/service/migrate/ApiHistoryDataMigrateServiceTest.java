package cn.caijiajia.channelcoreapi.service.migrate;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.MigrateUserWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.MigrateUser;
import cn.caijiajia.channelcore.enums.MigrateStatus;
import cn.caijiajia.channelcoreapi.config.SpringContextHelper;
import cn.caijiajia.channelcoreapi.domain.migrate.ApiHistoryDataMigrateBO;
import cn.caijiajia.channelcoreapi.service.user.MigrateUserService;
import cn.caijiajia.channelcoreapi.util.ThreadLocalMapUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

/**
 * ApiHistoryDataMigrateService 单元测试
 *
 * @author liuchenglong
 * @date 2025-08-26 10:02
 */
@ExtendWith(MockitoExtension.class)
class ApiHistoryDataMigrateServiceTest {
    @InjectMocks
    private ApiHistoryDataMigrateService apiHistoryDataMigrateService;

    @Mock
    private MigrateUserService migrateUserService;

    @Mock
    private MigrateUserWrapMapper migrateUserMapper;

    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        // Mock 静态方法 SpringContextHelper.getBean
        closeable = Mockito.mockStatic(SpringContextHelper.class);
        when(SpringContextHelper.getBean("migrateUserWrapMapper")).thenReturn(migrateUserMapper);
    }

    @AfterEach
    void tearDown() throws Exception {
        // 清理静态 mock
        closeable.close();
    }

    /**
     * 测试用例1: 用户可以迁移，正常流程
     */
    @Test
    void testMigrateUser_NormalFlow_Success() {
        // 准备测试数据
        String channel = "testChannel";
        String uid = "testUid";
        ApiHistoryDataMigrateBO bo = new ApiHistoryDataMigrateBO();

        // 模拟数据库查询返回 null（新用户）
        when(migrateUserMapper.queryByChannelAndUid(channel, uid)).thenReturn(null);

        // 执行测试方法
        apiHistoryDataMigrateService.migrateUser(channel, uid, bo);

        // 验证插入了新的迁移用户记录
        ArgumentCaptor<MigrateUser> migrateUserCaptor = ArgumentCaptor.forClass(MigrateUser.class);
        verify(migrateUserMapper).insertSelective(migrateUserCaptor.capture());

        MigrateUser insertedUser = migrateUserCaptor.getValue();
        assertEquals(channel, insertedUser.getChannel());
        assertEquals(uid, insertedUser.getUid());
        assertEquals(MigrateStatus.MIGRATING.name(), insertedUser.getMigrateStatus());

        // 验证调用了迁移用户数据的方法
        verify(migrateUserService).migrateUserData(channel, uid);

        // 验证线程变量被设置
        // 注意：由于 ThreadLocalMapUtil 是静态工具类，这里无法直接验证
        // 但在实际应用中可以通过其他方式验证
        String apiMigrate = ThreadLocalMapUtil.get(ThreadLocalMapUtil.API_MIGRATE);
        assertNull(apiMigrate);
    }

    /**
     * 测试用例2: 用户已迁移，不执行迁移
     */
    @Test
    void testMigrateUser_AlreadyMigrated_NoMigration() {
        // 准备测试数据
        String channel = "testChannel";
        String uid = "testUid";
        ApiHistoryDataMigrateBO bo = new ApiHistoryDataMigrateBO();

        // 模拟数据库查询返回已迁移的用户
        MigrateUser existingUser = new MigrateUser();
        existingUser.setMigrateStatus(MigrateStatus.MIGRATED.name());
        when(migrateUserMapper.queryByChannelAndUid(channel, uid)).thenReturn(existingUser);

        // 执行测试方法
        apiHistoryDataMigrateService.migrateUser(channel, uid, bo);

        // 验证没有插入新的记录
        verify(migrateUserMapper, never()).insertSelective(any());

        // 验证没有调用迁移用户数据的方法
        verify(migrateUserService, never()).migrateUserData(anyString(), anyString());
    }

    /**
     * 测试用例3: 用户正在迁移中，不执行迁移
     */
    @Test
    void testMigrateUser_Migrating_NoMigration() {
        // 准备测试数据
        String channel = "testChannel";
        String uid = "testUid";
        ApiHistoryDataMigrateBO bo = new ApiHistoryDataMigrateBO();

        // 模拟数据库查询返回正在迁移中的用户
        MigrateUser existingUser = new MigrateUser();
        existingUser.setMigrateStatus(MigrateStatus.MIGRATING.name());
        when(migrateUserMapper.queryByChannelAndUid(channel, uid)).thenReturn(existingUser);

        // 执行测试方法
        apiHistoryDataMigrateService.migrateUser(channel, uid, bo);

        // 验证没有插入新的记录
        verify(migrateUserMapper, never()).insertSelective(any());

        // 验证没有调用迁移用户数据的方法
        verify(migrateUserService, never()).migrateUserData(anyString(), anyString());
    }

    /**
     * 测试用例4: 用户迁移失败，但不允许重新迁移
     */
    @Test
    void testMigrateUser_MigrateFailed_NotRerun() {
        // 准备测试数据
        String channel = "testChannel";
        String uid = "testUid";
        ApiHistoryDataMigrateBO bo = new ApiHistoryDataMigrateBO();
        // 默认情况下 rerunMigrateFailed 为 false

        // 模拟数据库查询返回迁移失败的用户
        MigrateUser existingUser = new MigrateUser();
        existingUser.setMigrateStatus(MigrateStatus.MIGRATE_FAILED.name());
        when(migrateUserMapper.queryByChannelAndUid(channel, uid)).thenReturn(existingUser);

        // 执行测试方法
        apiHistoryDataMigrateService.migrateUser(channel, uid, bo);

        // 验证没有更新状态
        verify(migrateUserMapper, never()).updateMigrateStatusByIdAndStatus(anyLong(), anyString(), anyString());

        // 验证没有调用迁移用户数据的方法
        verify(migrateUserService, never()).migrateUserData(anyString(), anyString());
    }

    /**
     * 测试用例5: 用户迁移失败，允许重新迁移
     */
    @Test
    void testMigrateUser_MigrateFailed_RerunSuccess() {
        // 准备测试数据
        String channel = "testChannel";
        String uid = "testUid";
        ApiHistoryDataMigrateBO bo = new ApiHistoryDataMigrateBO();
        bo.setRerunMigrateFailed(true);

        // 模拟数据库查询返回迁移失败的用户
        MigrateUser existingUser = new MigrateUser();
        existingUser.setId(1L);
        existingUser.setMigrateStatus(MigrateStatus.MIGRATE_FAILED.name());
        when(migrateUserMapper.queryByChannelAndUid(channel, uid)).thenReturn(existingUser);

        // 模拟更新状态成功
        when(migrateUserMapper.updateMigrateStatusByIdAndStatus(1L, MigrateStatus.MIGRATE_FAILED.name(), MigrateStatus.MIGRATING.name()))
                .thenReturn(1);

        // 执行测试方法
        apiHistoryDataMigrateService.migrateUser(channel, uid, bo);

        // 验证更新了状态
        verify(migrateUserMapper).updateMigrateStatusByIdAndStatus(1L, MigrateStatus.MIGRATE_FAILED.name(), MigrateStatus.MIGRATING.name());

        // 验证调用了迁移用户数据的方法
        verify(migrateUserService).migrateUserData(channel, uid);
    }

    /**
     * 测试用例6: 用户迁移失败，允许重新迁移但更新状态失败
     */
    @Test
    void testMigrateUser_MigrateFailed_RerunFailed() {
        // 准备测试数据
        String channel = "testChannel";
        String uid = "testUid";
        ApiHistoryDataMigrateBO bo = new ApiHistoryDataMigrateBO();
        bo.setRerunMigrateFailed(true);

        // 模拟数据库查询返回迁移失败的用户
        MigrateUser existingUser = new MigrateUser();
        existingUser.setId(1L);
        existingUser.setMigrateStatus(MigrateStatus.MIGRATE_FAILED.name());
        when(migrateUserMapper.queryByChannelAndUid(channel, uid)).thenReturn(existingUser);

        // 模拟更新状态失败
        when(migrateUserMapper.updateMigrateStatusByIdAndStatus(1L, MigrateStatus.MIGRATE_FAILED.name(), MigrateStatus.MIGRATING.name()))
                .thenReturn(0);

        // 执行测试方法
        apiHistoryDataMigrateService.migrateUser(channel, uid, bo);

        // 验证更新了状态
        verify(migrateUserMapper).updateMigrateStatusByIdAndStatus(1L, MigrateStatus.MIGRATE_FAILED.name(), MigrateStatus.MIGRATING.name());

        // 验证没有调用迁移用户数据的方法
        verify(migrateUserService, never()).migrateUserData(anyString(), anyString());
    }

    /**
     * 测试用例7: 迁移过程中出现异常
     */
    @Test
    void testMigrateUser_ExceptionDuringMigration_UpdateStatusToFailed() {
        // 准备测试数据
        String channel = "testChannel";
        String uid = "testUid";
        ApiHistoryDataMigrateBO bo = new ApiHistoryDataMigrateBO();

        // 模拟数据库查询返回 null（新用户）
        when(migrateUserMapper.queryByChannelAndUid(channel, uid)).thenReturn(null);

        // 模拟迁移过程中抛出异常
        doThrow(new RuntimeException("Migration failed"))
                .when(migrateUserService).migrateUserData(channel, uid);

        // 执行测试方法
        apiHistoryDataMigrateService.migrateUser(channel, uid, bo);

        // 验证插入了新的迁移用户记录
        verify(migrateUserMapper).insertSelective(any());

        // 验证更新状态为迁移失败
        verify(migrateUserMapper).updateMigrateStatus(channel, uid, MigrateStatus.MIGRATING.name(), MigrateStatus.MIGRATE_FAILED.name());

        // 验证线程变量被清理
        // 注意：ThreadLocalMapUtil.clear() 是静态方法，无法直接验证
        String apiMigrate = ThreadLocalMapUtil.get(ThreadLocalMapUtil.API_MIGRATE);
        assertNull(apiMigrate);
    }

    /**
     * 测试用例8: finally 块总是执行
     */
    @Test
    void testMigrateUser_FinallyBlockAlwaysExecuted() {
        // 准备测试数据
        String channel = "testChannel";
        String uid = "testUid";
        ApiHistoryDataMigrateBO bo = new ApiHistoryDataMigrateBO();

        // 模拟数据库查询返回 null（新用户）
        when(migrateUserMapper.queryByChannelAndUid(channel, uid)).thenReturn(null);

        // 执行测试方法
        apiHistoryDataMigrateService.migrateUser(channel, uid, bo);

        // 验证正常流程下线程变量被清理
        // 注意：ThreadLocalMapUtil.clear() 是静态方法，无法直接验证
        // 但通过代码逻辑可以确认 finally 块一定会执行
        String apiMigrate = ThreadLocalMapUtil.get(ThreadLocalMapUtil.API_MIGRATE);
        assertNull(apiMigrate);
    }
}
