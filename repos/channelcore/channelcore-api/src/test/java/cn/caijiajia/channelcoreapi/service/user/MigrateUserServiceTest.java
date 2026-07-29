package cn.caijiajia.channelcoreapi.service.user;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.*;
import cn.caijiajia.channelcore.dal.mybatis.model.*;
import cn.caijiajia.channelcore.entity.config.ChannelMigrateInterfaceGrayConfig;
import cn.caijiajia.channelcore.enums.MigrateStatus;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.config.SpringContextHelper;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.repository.CreditApplyRepository;
import cn.caijiajia.channelcoreapi.repository.LendRecordRepository;
import cn.caijiajia.channelcoreapi.repository.RepayRecordRepository;
import cn.caijiajia.channelcoreapi.repository.UserRepository;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.RepayRecord;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 迁移用户服务测试类
 *
 * @author liuchenglong
 * @date 2025-07-01 11:13
 */
@ExtendWith(MockitoExtension.class)
class MigrateUserServiceTest {
    @InjectMocks
    private MigrateUserService migrateUserService;

    @Mock
    private ChannelApiConfigs channelApiConfigs;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CreditApplyRepository creditApplyRepository;

    @Mock
    private LendRecordRepository lendRecordRepository;

    @Mock
    private RepayRecordRepository repayRecordRepository;

    // Mapper mocks
    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;

    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private LendOrderWrapMapper lendOrderWrapMapper;

    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Mock
    private RepayOrderWrapMapper repayOrderWrapMapper;

    @Mock
    private MigrateUserWrapMapper migrateUserWrapMapper;

    private AutoCloseable closeable;
    private final String channel = "testChannel";
    private final String uid = "testUid";
    private final Date updatedAt = Date.from(
            LocalDateTime.of(2025, 8, 26, 0, 0, 0)
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
    );

    @BeforeEach
    void setUp() {
        // Mock 静态方法 SpringContextHelper.getBean
        closeable = Mockito.mockStatic(SpringContextHelper.class);

        // 配置静态方法返回值
        when(SpringContextHelper.getBean("userInfoWrapMapper")).thenReturn(userInfoWrapMapper);
        when(SpringContextHelper.getBean("userApplyLogWrapMapper")).thenReturn(userApplyLogWrapMapper);
        when(SpringContextHelper.getBean("userApplyWrapMapper")).thenReturn(userApplyWrapMapper);
        when(SpringContextHelper.getBean("lendOrderWrapMapper")).thenReturn(lendOrderWrapMapper);
        when(SpringContextHelper.getBean("lendOrderExtWrapMapper")).thenReturn(lendOrderExtWrapMapper);
        when(SpringContextHelper.getBean("repayOrderWrapMapper")).thenReturn(repayOrderWrapMapper);
        when(SpringContextHelper.getBean("migrateUserWrapMapper")).thenReturn(migrateUserWrapMapper);
    }


    @AfterEach
    void tearDown() throws Exception {
        // 清理静态 mock
        closeable.close();
    }


    @Test
    void testSaveMigrateUser_WhenGrayConfigIsEmpty() {
        // Arrange
        when(channelApiConfigs.getMigrateInterfaceGrayMap()).thenReturn(null);

        // Act
        migrateUserService.saveMigrateUser(channel, uid);

        // Assert
        verify(channelApiConfigs, times(1)).getMigrateInterfaceGrayMap();
    }

    @Test
    void testSaveMigrateUser_WhenChannelConfigNotExist() {
        // Arrange
        Map<String, ChannelMigrateInterfaceGrayConfig> grayConfigMap = new HashMap<>();
        when(channelApiConfigs.getMigrateInterfaceGrayMap()).thenReturn(grayConfigMap);

        // Act
        migrateUserService.saveMigrateUser(channel, uid);

        // Assert
        verify(channelApiConfigs, times(1)).getMigrateInterfaceGrayMap();
    }

    @Test
    void testSaveMigrateUser_WhenGraySwitchOff() {
        // Arrange
        Map<String, ChannelMigrateInterfaceGrayConfig> grayConfigMap = new HashMap<>();
        ChannelMigrateInterfaceGrayConfig config = mock(ChannelMigrateInterfaceGrayConfig.class);
        when(config.getGraySwitch()).thenReturn(false);

        grayConfigMap.put(channel, config);
        when(channelApiConfigs.getMigrateInterfaceGrayMap()).thenReturn(grayConfigMap);

        // Act
        migrateUserService.saveMigrateUser(channel, uid);

        // Assert
        verify(channelApiConfigs, times(1)).getMigrateInterfaceGrayMap();
        verify(config, times(1)).getGraySwitch();
    }

    @Test
    void testSaveMigrateUser_Success() {
        // Arrange
        Map<String, ChannelMigrateInterfaceGrayConfig> grayConfigMap = new HashMap<>();
        ChannelMigrateInterfaceGrayConfig config = mock(ChannelMigrateInterfaceGrayConfig.class);
        when(config.getGraySwitch()).thenReturn(true);

        grayConfigMap.put(channel, config);
        when(channelApiConfigs.getMigrateInterfaceGrayMap()).thenReturn(grayConfigMap);

        // Act
        migrateUserService.saveMigrateUser(channel, uid);

        // Assert
        verify(channelApiConfigs, times(1)).getMigrateInterfaceGrayMap();
        verify(config, times(1)).getGraySwitch();
        verify(migrateUserWrapMapper, times(1)).insertSelective(any(MigrateUser.class));
    }

    @Test
    void testSaveMigrateUser_ExceptionThrown() {
        // Arrange
        Map<String, ChannelMigrateInterfaceGrayConfig> grayConfigMap = new HashMap<>();
        ChannelMigrateInterfaceGrayConfig config = mock(ChannelMigrateInterfaceGrayConfig.class);
        when(config.getGraySwitch()).thenReturn(true);

        grayConfigMap.put(channel, config);
        when(channelApiConfigs.getMigrateInterfaceGrayMap()).thenReturn(grayConfigMap);
        doThrow(new RuntimeException("Database error")).when(migrateUserWrapMapper).insertSelective(any(MigrateUser.class));

        // Act
        migrateUserService.saveMigrateUser(channel, uid);

        // Assert
        verify(channelApiConfigs, times(1)).getMigrateInterfaceGrayMap();
        verify(config, times(1)).getGraySwitch();
        verify(migrateUserWrapMapper, times(1)).insertSelective(any(MigrateUser.class));
    }

    /**
     * 测试用例1: 正常迁移流程
     */
    @Test
    void testMigrateUserData_NormalFlow_Success() {
        // 准备测试数据
        UserInfo userInfo = createUserInfo(1L);
        List<UserApplyLog> userApplyLogList = createUserApplyLogList();
        List<UserApply> userApplyList = createUserApplyList();
        List<LendOrder> lendOrderList = createLendOrderList();
        List<LendOrderExt> lendOrderExtList = createLendOrderExtList();
        List<RepayOrder> repayOrderList = createRepayOrderList();

        // 配置调用 getUserMigrateDataBO 的返回值
        when(userInfoWrapMapper.queryByUidAndChannel(uid, channel)).thenReturn(userInfo);
        when(userApplyLogWrapMapper.getUserApplyLogByChannelAndUid(channel, uid)).thenReturn(userApplyLogList);
        when(userApplyWrapMapper.getUserApplyByChannelAndUid(channel, uid)).thenReturn(userApplyList);
        when(lendOrderWrapMapper.queryByChannelAndUid(channel, uid)).thenReturn(lendOrderList);
        when(lendOrderExtWrapMapper.selectByChannelAndSerials(eq(channel), anyList())).thenReturn(lendOrderExtList);
        when(repayOrderWrapMapper.queryByChannelAndOrderNos(eq(channel), anyList())).thenReturn(repayOrderList);

        // 配置 saveToApiTable 相关的 mock
        doNothing().when(userRepository).saveIfAbsent(any(UserMapping.class));
        doNothing().when(creditApplyRepository).saveIfAbsent(any(CreditApplyRecord.class));
        doNothing().when(lendRecordRepository).saveIfAbsent(any(LendRecord.class));
        doNothing().when(repayRecordRepository).saveIfAbsent(any(RepayRecord.class));

        // 配置更新迁移状态
        when(migrateUserWrapMapper.updateMigrateStatus(channel, uid, MigrateStatus.MIGRATING.name(), MigrateStatus.MIGRATED.name()))
                .thenReturn(1);

        // 执行测试
        assertDoesNotThrow(() -> migrateUserService.migrateUserData(channel, uid));

        // 验证方法调用
        verify(userRepository).saveIfAbsent(any(UserMapping.class));
        verify(creditApplyRepository).saveIfAbsent(any(CreditApplyRecord.class));
        verify(lendRecordRepository).saveIfAbsent(any(LendRecord.class));
        verify(repayRecordRepository).saveIfAbsent(any(RepayRecord.class));
        verify(migrateUserWrapMapper).updateMigrateStatus(channel, uid, MigrateStatus.MIGRATING.name(), MigrateStatus.MIGRATED.name());
    }

    /**
     * 测试用例2: 用户信息不存在
     */
    @Test
    void testMigrateUserData_UserInfoNotFound_ThrowsException() {
        // 配置用户信息不存在
        when(userInfoWrapMapper.queryByUidAndChannel(uid, channel)).thenReturn(null);

        // 执行测试并验证异常
        ApiBizException exception = assertThrows(ApiBizException.class, () -> migrateUserService.migrateUserData(channel, uid));

        assertEquals(ResponseEnum.USER_NOT_EXIST.getCode(), exception.getErrorCode());
    }

    /**
     * 测试用例3: 存在处理中的授信申请日志
     */
    @Test
    void testMigrateUserData_ProcessingUserApplyLog_ThrowsException() {
        // 准备测试数据，包含处理中的授信申请日志
        UserInfo userInfo = createUserInfo(1L);
        List<UserApplyLog> userApplyLogList = new ArrayList<>();
        UserApplyLog processingApplyLog = new UserApplyLog();
        processingApplyLog.setId(1L);
        // 处理中状态
        processingApplyLog.setStatus("SUBMITING");
        userApplyLogList.add(processingApplyLog);

        // 配置 mock
        when(userInfoWrapMapper.queryByUidAndChannel(uid, channel)).thenReturn(userInfo);
        when(userApplyLogWrapMapper.getUserApplyLogByChannelAndUid(channel, uid)).thenReturn(userApplyLogList);

        // 执行测试并验证异常
        ApiBizException exception = assertThrows(ApiBizException.class, () -> {
            migrateUserService.migrateUserData(channel, uid);
        });

        assertEquals(ResponseEnum.MIGRATE_USER_ERROR.getCode(), exception.getErrorCode());
        assertTrue(exception.getMessage().contains("bus_user_apply_log"));
    }

    /**
     * 测试用例4: 存在处理中的授信申请
     */
    @Test
    void testMigrateUserData_ProcessingUserApply_ThrowsException() {
        // 准备测试数据
        UserInfo userInfo = createUserInfo(1L);
        List<UserApplyLog> userApplyLogList = createUserApplyLogList();
        List<UserApply> userApplyList = new ArrayList<>();
        UserApply processingApply = new UserApply();
        processingApply.setId(1L);
        // 处理中状态
        processingApply.setStatus("AUDITING");
        userApplyList.add(processingApply);

        // 配置 mock
        when(userInfoWrapMapper.queryByUidAndChannel(uid, channel)).thenReturn(userInfo);
        when(userApplyLogWrapMapper.getUserApplyLogByChannelAndUid(channel, uid)).thenReturn(userApplyLogList);
        when(userApplyWrapMapper.getUserApplyByChannelAndUid(channel, uid)).thenReturn(userApplyList);

        // 执行测试并验证异常
        ApiBizException exception = assertThrows(ApiBizException.class, () -> {
            migrateUserService.migrateUserData(channel, uid);
        });

        assertEquals(ResponseEnum.MIGRATE_USER_ERROR.getCode(), exception.getErrorCode());
        assertTrue(exception.getMessage().contains("bus_user_apply"));
    }

    /**
     * 测试用例5: 存在处理中的借款订单
     */
    @Test
    void testMigrateUserData_ProcessingLendOrder_ThrowsException() {
        // 准备测试数据
        UserInfo userInfo = createUserInfo(1L);
        List<UserApplyLog> userApplyLogList = createUserApplyLogList();
        List<UserApply> userApplyList = createUserApplyList();
        List<LendOrder> lendOrderList = new ArrayList<>();
        LendOrder processingLendOrder = new LendOrder();
        processingLendOrder.setId(1L);
        // 处理中状态
        processingLendOrder.setLoanStatus("PROCESSING");
        lendOrderList.add(processingLendOrder);

        // 配置 mock
        when(userInfoWrapMapper.queryByUidAndChannel(uid, channel)).thenReturn(userInfo);
        when(userApplyLogWrapMapper.getUserApplyLogByChannelAndUid(channel, uid)).thenReturn(userApplyLogList);
        when(userApplyWrapMapper.getUserApplyByChannelAndUid(channel, uid)).thenReturn(userApplyList);
        when(lendOrderWrapMapper.queryByChannelAndUid(channel, uid)).thenReturn(lendOrderList);

        // 执行测试并验证异常
        ApiBizException exception = assertThrows(ApiBizException.class, () -> {
            migrateUserService.migrateUserData(channel, uid);
        });

        assertEquals(ResponseEnum.MIGRATE_USER_ERROR.getCode(), exception.getErrorCode());
        assertTrue(exception.getMessage().contains("bus_lend_order"));
    }

    /**
     * 测试用例6: 存在处理中的借款扩展记录
     */
    @Test
    void testMigrateUserData_ProcessingLendOrderExt_ThrowsException() {
        // 准备测试数据
        UserInfo userInfo = createUserInfo(1L);
        List<UserApplyLog> userApplyLogList = createUserApplyLogList();
        List<UserApply> userApplyList = createUserApplyList();
        List<LendOrder> lendOrderList = createLendOrderList();
        List<LendOrderExt> lendOrderExtList = new ArrayList<>();
        LendOrderExt processingLendOrderExt = new LendOrderExt();
        processingLendOrderExt.setId(1L);
        // 处理中状态
        processingLendOrderExt.setStatus("PROCESSING");
        lendOrderExtList.add(processingLendOrderExt);

        // 配置 mock
        when(userInfoWrapMapper.queryByUidAndChannel(uid, channel)).thenReturn(userInfo);
        when(userApplyLogWrapMapper.getUserApplyLogByChannelAndUid(channel, uid)).thenReturn(userApplyLogList);
        when(userApplyWrapMapper.getUserApplyByChannelAndUid(channel, uid)).thenReturn(userApplyList);
        when(lendOrderWrapMapper.queryByChannelAndUid(channel, uid)).thenReturn(lendOrderList);
        when(lendOrderExtWrapMapper.selectByChannelAndSerials(eq(channel), anyList())).thenReturn(lendOrderExtList);

        // 执行测试并验证异常
        ApiBizException exception = assertThrows(ApiBizException.class, () -> migrateUserService.migrateUserData(channel, uid));

        assertEquals(ResponseEnum.MIGRATE_USER_ERROR.getCode(), exception.getErrorCode());
        assertTrue(exception.getMessage().contains("bus_lend_order_ext"));
    }

    /**
     * 测试用例7: 存在处理中的还款订单
     */
    @Test
    void testMigrateUserData_ProcessingRepayOrder_ThrowsException() {
        // 准备测试数据
        UserInfo userInfo = createUserInfo(1L);
        List<UserApplyLog> userApplyLogList = createUserApplyLogList();
        List<UserApply> userApplyList = createUserApplyList();
        List<LendOrder> lendOrderList = new ArrayList<>();
        LendOrder successLendOrder = new LendOrder();
        successLendOrder.setId(1L);
        successLendOrder.setLoanStatus("LEND_SUCCESS");
        successLendOrder.setOrderNo("order1");
        lendOrderList.add(successLendOrder);

        List<RepayOrder> repayOrderList = new ArrayList<>();
        RepayOrder processingRepayOrder = new RepayOrder();
        processingRepayOrder.setId(1L);
        // 处理中状态
        processingRepayOrder.setStatus("PROCESSING");
        processingRepayOrder.setOrderNo("order1");
        repayOrderList.add(processingRepayOrder);

        // 配置 mock
        when(userInfoWrapMapper.queryByUidAndChannel(uid, channel)).thenReturn(userInfo);
        when(userApplyLogWrapMapper.getUserApplyLogByChannelAndUid(channel, uid)).thenReturn(userApplyLogList);
        when(userApplyWrapMapper.getUserApplyByChannelAndUid(channel, uid)).thenReturn(userApplyList);
        when(lendOrderWrapMapper.queryByChannelAndUid(channel, uid)).thenReturn(lendOrderList);
        when(repayOrderWrapMapper.queryByChannelAndOrderNos(eq(channel), anyList())).thenReturn(repayOrderList);

        // 执行测试并验证异常
        ApiBizException exception = assertThrows(ApiBizException.class, () -> migrateUserService.migrateUserData(channel, uid));

        assertEquals(ResponseEnum.MIGRATE_USER_ERROR.getCode(), exception.getErrorCode());
        assertTrue(exception.getMessage().contains("bus_repay_order"));
    }

    /**
     * 测试用例8: 迁移过程中数据发生变更
     */
    @Test
    void testMigrateUserData_DataChanged_ThrowsException() {
        // 准备测试数据
        UserInfo userInfo1 = createUserInfo(1L);
        // ID 不同，表示数据已变更
        UserInfo userInfo2 = createUserInfo(2L);

        List<UserApplyLog> userApplyLogList1 = createUserApplyLogList();
        List<UserApplyLog> userApplyLogList2 = new ArrayList<>(userApplyLogList1);
        UserApplyLog updatedApplyLog = new UserApplyLog();
        updatedApplyLog.setId(1L);
        // 更新时间不同
        updatedApplyLog.setUpdatedAt(new Date(System.currentTimeMillis() + 1000));
        userApplyLogList2.set(0, updatedApplyLog);

        // 配置第一次调用
        when(userInfoWrapMapper.queryByUidAndChannel(uid, channel))
                .thenReturn(userInfo1)
                // 第二次调用返回变更后的数据
                .thenReturn(userInfo2);

        when(userApplyLogWrapMapper.getUserApplyLogByChannelAndUid(channel, uid))
                .thenReturn(userApplyLogList1)
                // 第二次调用返回变更后的数据
                .thenReturn(userApplyLogList2);

        when(userApplyWrapMapper.getUserApplyByChannelAndUid(channel, uid)).thenReturn(createUserApplyList());
        when(lendOrderWrapMapper.queryByChannelAndUid(channel, uid)).thenReturn(createLendOrderList());
        when(lendOrderExtWrapMapper.selectByChannelAndSerials(eq(channel), anyList())).thenReturn(createLendOrderExtList());
        when(repayOrderWrapMapper.queryByChannelAndOrderNos(eq(channel), anyList())).thenReturn(createRepayOrderList());

        // 配置 saveToApiTable 相关的 mock
        doNothing().when(userRepository).saveIfAbsent(any(UserMapping.class));
        doNothing().when(creditApplyRepository).saveIfAbsent(any(CreditApplyRecord.class));
        doNothing().when(lendRecordRepository).saveIfAbsent(any(LendRecord.class));
        doNothing().when(repayRecordRepository).saveIfAbsent(any(RepayRecord.class));

        // 执行测试并验证异常
        ApiBizException exception = assertThrows(ApiBizException.class, () -> migrateUserService.migrateUserData(channel, uid));

        assertEquals(ResponseEnum.MIGRATE_USER_ERROR.getCode(), exception.getErrorCode());
        assertTrue(exception.getMessage().contains("迁移数据发生变更"));
    }

    /**
     * 测试用例9: 更新迁移状态失败
     */
    @Test
    void testMigrateUserData_UpdateStatusFailed_ThrowsException() {
        // 准备测试数据
        UserInfo userInfo = createUserInfo(1L);
        List<UserApplyLog> userApplyLogList = createUserApplyLogList();
        List<UserApply> userApplyList = createUserApplyList();
        List<LendOrder> lendOrderList = createLendOrderList();
        List<LendOrderExt> lendOrderExtList = createLendOrderExtList();
        List<RepayOrder> repayOrderList = createRepayOrderList();

        // 配置 mock
        when(userInfoWrapMapper.queryByUidAndChannel(uid, channel)).thenReturn(userInfo);
        when(userApplyLogWrapMapper.getUserApplyLogByChannelAndUid(channel, uid)).thenReturn(userApplyLogList);
        when(userApplyWrapMapper.getUserApplyByChannelAndUid(channel, uid)).thenReturn(userApplyList);
        when(lendOrderWrapMapper.queryByChannelAndUid(channel, uid)).thenReturn(lendOrderList);
        when(lendOrderExtWrapMapper.selectByChannelAndSerials(eq(channel), anyList())).thenReturn(lendOrderExtList);
        when(repayOrderWrapMapper.queryByChannelAndOrderNos(eq(channel), anyList())).thenReturn(repayOrderList);

        // 配置 saveToApiTable 相关的 mock
        doNothing().when(userRepository).saveIfAbsent(any(UserMapping.class));
        doNothing().when(creditApplyRepository).saveIfAbsent(any(CreditApplyRecord.class));
        doNothing().when(lendRecordRepository).saveIfAbsent(any(LendRecord.class));
        doNothing().when(repayRecordRepository).saveIfAbsent(any(RepayRecord.class));

        // 配置更新迁移状态失败
        when(migrateUserWrapMapper.updateMigrateStatus(channel, uid, MigrateStatus.MIGRATING.name(), MigrateStatus.MIGRATED.name()))
                // 返回0表示更新失败
                .thenReturn(0);

        // 执行测试并验证异常
        ApiBizException exception = assertThrows(ApiBizException.class, () -> migrateUserService.migrateUserData(channel, uid));

        assertEquals(ResponseEnum.MIGRATE_USER_ERROR.getCode(), exception.getErrorCode());
        assertTrue(exception.getMessage().contains("更新迁移中的migrate_user数据为已迁移操作失败"));
    }

    // 辅助方法：创建测试数据
    private UserInfo createUserInfo(Long id) {
        UserInfo userInfo = new UserInfo();
        userInfo.setId(id);
        userInfo.setUid(uid);
        userInfo.setChannel(channel);
        userInfo.setUpdatedAt(updatedAt);
        return userInfo;
    }

    private List<UserApplyLog> createUserApplyLogList() {
        List<UserApplyLog> list = new ArrayList<>();
        UserApplyLog applyLog = new UserApplyLog();
        applyLog.setId(1L);
        applyLog.setStatus("SUBMIT_SUCCESS");
        applyLog.setSerial("serial1");
        applyLog.setUpdatedAt(updatedAt);
        list.add(applyLog);
        return list;
    }

    private List<UserApply> createUserApplyList() {
        List<UserApply> list = new ArrayList<>();
        UserApply apply = new UserApply();
        apply.setId(1L);
        apply.setStatus("AUDIT_PASS");
        apply.setSerial("serial1");
        apply.setUpdatedAt(updatedAt);
        list.add(apply);
        return list;
    }

    private List<LendOrder> createLendOrderList() {
        List<LendOrder> list = new ArrayList<>();
        LendOrder lendOrder = new LendOrder();
        lendOrder.setId(1L);
        lendOrder.setLoanStatus("LEND_SUCCESS");
        lendOrder.setOrderNo("order1");
        lendOrder.setSerial("serial1");
        lendOrder.setUpdatedAt(updatedAt);
        list.add(lendOrder);
        return list;
    }

    private List<LendOrderExt> createLendOrderExtList() {
        List<LendOrderExt> list = new ArrayList<>();
        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setId(1L);
        lendOrderExt.setStatus("SUCCESS");
        lendOrderExt.setSerial("serial1");
        lendOrderExt.setUpdatedAt(updatedAt);
        list.add(lendOrderExt);
        return list;
    }

    private List<RepayOrder> createRepayOrderList() {
        List<RepayOrder> list = new ArrayList<>();
        RepayOrder repayOrder = new RepayOrder();
        repayOrder.setId(1L);
        repayOrder.setStatus("REPAY_SUCCESS");
        repayOrder.setOrderNo("order1");
        repayOrder.setSerial("repay_serial1");
        repayOrder.setUpdatedAt(updatedAt);
        list.add(repayOrder);
        return list;
    }
}
