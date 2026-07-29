package cn.caijiajia.channelcoreapi.service.user;

import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.constants.CommonGraySwitch;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.customer.CustomerMainStatus;
import cn.caijiajia.channelcoreapi.constants.trackaction.UploadTdActionType;
import cn.caijiajia.channelcoreapi.constants.user.CloseStatusEnum;
import cn.caijiajia.channelcoreapi.constants.user.UserStatus;
import cn.caijiajia.channelcoreapi.domain.applycenter.AuditStatusBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.UserBaseInfo;
import cn.caijiajia.channelcoreapi.domain.customer.CustomerMainBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.domain.user.UserCloseBo;
import cn.caijiajia.channelcoreapi.domain.user.UserRegistryBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.applycenter.IApplyCenterDelegator;
import cn.caijiajia.channelcoreapi.integration.customercenter.ICustomerCenterDelegator;
import cn.caijiajia.channelcoreapi.integration.rocketmq.IRocketMqProductDelegator;
import cn.caijiajia.channelcoreapi.integration.user.IUserDelegator;
import cn.caijiajia.channelcoreapi.repository.CreditApplyRepository;
import cn.caijiajia.channelcoreapi.repository.UserCloseRepo;
import cn.caijiajia.channelcoreapi.repository.UserRepository;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.repository.po.UserCloseRecord;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.customer.CustomerService;
import cn.caijiajia.channelcoreapi.util.ConfigUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * UserService Test类
 *
 * @author liuchenglong
 * @date 2025-08-14 10:48
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @InjectMocks
    private UserService userService;

    @Mock
    private DelegatorFactory delegatorFactory;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerService customerService;

    @Mock
    private IUserDelegator userDelegator;

    @Mock
    private IApplyCenterDelegator applyCenterDelegator;

    @Mock
    private IRocketMqProductDelegator rocketMqProductDelegator;

    @Mock
    private CreditApplyRepository creditApplyRepository;

    @Mock
    private UserCloseRepo userCloseRepo;

    @Mock
    private ChannelApiConfigs channelApiConfigs;

    @Mock
    private ConfigUtil configUtil;

    @Mock
    private ICustomerCenterDelegator customerCenterDelegator;

    private final String channel = "testChannel";

    private CreditApplyBO creditApplyBO;
    private UserBaseInfo userBaseInfo;
    private final String cuid = "testCuid";
    private final String applySerial = "testApplySerial";
    private final String testUid = "testUid123";
    @Spy
    @InjectMocks
    private UserService spyUserService;
    private UserBO mockUserBO;

    @BeforeEach
    void setUp() {
        // 初始化测试数据
        userBaseInfo = new UserBaseInfo();
        userBaseInfo.setMobile("13800138000");
        userBaseInfo.setIdentificationNo("110101199003072113");
        userBaseInfo.setName("张三");

        creditApplyBO = new CreditApplyBO();
        creditApplyBO.setUserBaseInfo(userBaseInfo);
        creditApplyBO.setChannel("testChannel");
        creditApplyBO.setCuid("testCuid");

        mockUserBO = new UserBO().setUid(testUid).setMobile("13800138000").setStatus(null);

    }

    /**
     * 测试手机号或身份证号为空的情况
     */
    @Test
    void testOneIdCardMultiMobileUserRegister_MobileOrIdCardEmpty() {
        // 手机号为空
        userBaseInfo.setMobile(null);
        ApiBizException exception = assertThrows(ApiBizException.class,
                () -> userService.oneIdCardMultiMobileUserRegister(creditApplyBO));
        assertEquals(ResponseEnum.USER_REAL_NAME_ERROR.getCode(), exception.getErrorCode());
        assertEquals("手机号和身份证号不能为空", exception.getMessage());

        // 身份证号为空
        userBaseInfo.setMobile("13800138000");
        userBaseInfo.setIdentificationNo(null);
        exception = assertThrows(ApiBizException.class, () -> {
            userService.oneIdCardMultiMobileUserRegister(creditApplyBO);
        });
        assertEquals(ResponseEnum.USER_REAL_NAME_ERROR.getCode(), exception.getCode());
        assertEquals("手机号和身份证号不能为空", exception.getMessage());
    }

    /**
     * 测试身份证号无实名记录的情况
     */
    @Test
    void testOneIdCardMultiMobileUserRegister_NoIdCardRealNameRecord() {
        when(delegatorFactory.getDelegator(IUserDelegator.class)).thenReturn(userDelegator);
        when(customerService.queryCustomerMainByIdNos(anyList())).thenReturn(Collections.emptyList());
        doCallRealMethod().when(customerService).idCardRealNameCheck(anyList());
        when(userDelegator.getUserRegistryByMobile(anyString())).thenReturn(null);

        // 由于 isNewUserOrNotMeetRealName 返回 true，会调用 userRegister
        UserBO expectedUserBO = new UserBO().setUid("testUid").setMobile("13800138000");
        when(userDelegator.getUserByMobileAndChannel(anyString(), anyString())).thenReturn(expectedUserBO);
        when(userRepository.findByChannelAndUid(anyString(), anyString())).thenReturn(null);
        when(userRepository.findByChannelAndCuidAndMobile(anyString(), anyString(), anyString())).thenReturn(null);

        when(delegatorFactory.getDelegator(IRocketMqProductDelegator.class)).thenReturn(rocketMqProductDelegator);
        doNothing().when(rocketMqProductDelegator).uploadAction(anyString(), anyString(), anyString(), any(UploadTdActionType.class));

        UserBO result = userService.oneIdCardMultiMobileUserRegister(creditApplyBO);

        assertEquals(expectedUserBO.getUid(), result.getUid());
        assertEquals(expectedUserBO.getMobile(), result.getMobile());
        verify(userDelegator, times(1)).getUserByMobileAndChannel(anyString(), anyString());
        verify(userRepository, times(1)).save(any(UserMapping.class));
    }

    /**
     * 测试手机号已被其他身份证实名的情况
     */
    @Test
    void testOneIdCardMultiMobileUserRegister_MobileAlreadyRealNameByOtherIdCard() {
        // 身份证实名信息
        CustomerMainBO idCardCustomerMainBO = new CustomerMainBO();
        idCardCustomerMainBO.setUid("uid1");
        idCardCustomerMainBO.setRealname(true);
        idCardCustomerMainBO.setStatus(CustomerMainStatus.ACTIVE.name());
        when(customerService.queryCustomerMainByIdNos(anyList()))
                .thenReturn(Collections.singletonList(idCardCustomerMainBO));
        doCallRealMethod().when(customerService).idCardRealNameCheck(anyList());

        // 手机号注册信息
        UserRegistryBO userRegistryBO = new UserRegistryBO();
        userRegistryBO.setUid("uid2");
        when(delegatorFactory.getDelegator(IUserDelegator.class)).thenReturn(userDelegator);
        when(userDelegator.getUserRegistryByMobile(anyString())).thenReturn(userRegistryBO);

        // 手机号实名信息
        CustomerMainBO mobileCustomerMainBO = new CustomerMainBO();
        mobileCustomerMainBO.setUid("uid2");
        mobileCustomerMainBO.setRealname(true);
        when(customerService.queryMainInfo(anyString())).thenReturn(mobileCustomerMainBO);

        ApiBizException exception = assertThrows(ApiBizException.class,
                () -> userService.oneIdCardMultiMobileUserRegister(creditApplyBO));
        assertEquals(ResponseEnum.USER_REAL_NAME_ERROR.getCode(), exception.getCode());
        assertEquals("进件手机号已经被其他身份证实名", exception.getMessage());
    }

    /**
     * 测试身份证实名用户正在审核中的情况
     */
    @Test
    void testOneIdCardMultiMobileUserRegister_IdCardRealNameUserAuditing() {
        // 身份证实名信息
        CustomerMainBO idCardCustomerMainBO = new CustomerMainBO();
        idCardCustomerMainBO.setUid("uid1");
        idCardCustomerMainBO.setRealname(true);
        idCardCustomerMainBO.setStatus(CustomerMainStatus.ACTIVE.name());
        when(customerService.queryCustomerMainByIdNos(anyList()))
                .thenReturn(Collections.singletonList(idCardCustomerMainBO));
        doCallRealMethod().when(customerService).idCardRealNameCheck(anyList());

        // 手机号注册信息
        UserRegistryBO userRegistryBO = new UserRegistryBO();
        userRegistryBO.setUid("uid2");
        when(delegatorFactory.getDelegator(IUserDelegator.class)).thenReturn(userDelegator);
        when(userDelegator.getUserRegistryByMobile(anyString())).thenReturn(userRegistryBO);

        // 手机号实名信息
        CustomerMainBO mobileCustomerMainBO = new CustomerMainBO();
        mobileCustomerMainBO.setRealname(false);
        when(customerService.queryMainInfo(anyString())).thenReturn(mobileCustomerMainBO);

        // 审核状态
        AuditStatusBO auditStatusBO = AuditStatusBO.builder()
                .heavyStatus(CustomerMainStatus.AUDITING.name())
                .build();
        when(delegatorFactory.getDelegator(IApplyCenterDelegator.class)).thenReturn(applyCenterDelegator);
        when(applyCenterDelegator.auditStatus(anyString())).thenReturn(auditStatusBO);

        ApiBizException exception = assertThrows(ApiBizException.class,
                () -> userService.oneIdCardMultiMobileUserRegister(creditApplyBO));
        assertEquals(ResponseEnum.USER_REAL_NAME_ERROR.getCode(), exception.getCode());
        assertEquals("进件身份证号正在审核中", exception.getMessage());
    }

    /**
     * 测试用户映射不存在的情况
     */
    @Test
    void testOneIdCardMultiMobileUserRegister_UserMappingNotExists() {
        // 身份证实名信息
        CustomerMainBO idCardCustomerMainBO = new CustomerMainBO();
        idCardCustomerMainBO.setUid("uid1");
        idCardCustomerMainBO.setRealname(true);
        idCardCustomerMainBO.setStatus(CustomerMainStatus.ACTIVE.name());
        when(customerService.queryCustomerMainByIdNos(anyList()))
                .thenReturn(Collections.singletonList(idCardCustomerMainBO));
        doCallRealMethod().when(customerService).idCardRealNameCheck(anyList());

        // 手机号注册信息
        UserRegistryBO userRegistryBO = new UserRegistryBO();
        userRegistryBO.setUid("uid2");
        when(delegatorFactory.getDelegator(IUserDelegator.class)).thenReturn(userDelegator);
        when(userDelegator.getUserRegistryByMobile(anyString())).thenReturn(userRegistryBO);

        // 手机号实名信息
        CustomerMainBO mobileCustomerMainBO = new CustomerMainBO();
        mobileCustomerMainBO.setRealname(false);
        when(customerService.queryMainInfo(anyString())).thenReturn(mobileCustomerMainBO);

        // 审核状态
        when(delegatorFactory.getDelegator(IApplyCenterDelegator.class)).thenReturn(applyCenterDelegator);
        when(applyCenterDelegator.auditStatus(anyString())).thenReturn(null);

        // 用户映射
        when(userRepository.findByChannelAndCuidAndMobile(anyString(), anyString(), anyString())).thenReturn(null);
        when(userRepository.findByChannelAndCuid(anyString(), anyString())).thenReturn(null);

        when(delegatorFactory.getDelegator(IRocketMqProductDelegator.class)).thenReturn(rocketMqProductDelegator);

        UserBO result = userService.oneIdCardMultiMobileUserRegister(creditApplyBO);

        assertEquals("uid1", result.getUid());
        assertEquals("13800138000", result.getMobile());
        verify(userRepository, times(1)).save(any(UserMapping.class));
        verify(rocketMqProductDelegator, times(1))
                .uploadAction(anyString(), anyString(), anyString(), any(UploadTdActionType.class));
    }

    /**
     * 测试用户映射存在但 UID 不一致的情况
     */
    @Test
    void testOneIdCardMultiMobileUserRegister_UserMappingExistsButUidMismatch() {
        // 身份证实名信息
        CustomerMainBO idCardCustomerMainBO = new CustomerMainBO();
        idCardCustomerMainBO.setUid("uid1");
        idCardCustomerMainBO.setRealname(true);
        idCardCustomerMainBO.setStatus(CustomerMainStatus.ACTIVE.name());
        when(customerService.queryCustomerMainByIdNos(anyList()))
                .thenReturn(Collections.singletonList(idCardCustomerMainBO));
        doCallRealMethod().when(customerService).idCardRealNameCheck(anyList());

        // 手机号注册信息
        UserRegistryBO userRegistryBO = new UserRegistryBO();
        userRegistryBO.setUid("uid2");
        when(delegatorFactory.getDelegator(IUserDelegator.class)).thenReturn(userDelegator);
        when(userDelegator.getUserRegistryByMobile(anyString())).thenReturn(userRegistryBO);

        // 手机号实名信息
        CustomerMainBO mobileCustomerMainBO = new CustomerMainBO();
        mobileCustomerMainBO.setRealname(false);
        when(customerService.queryMainInfo(anyString())).thenReturn(mobileCustomerMainBO);

        // 审核状态
        when(delegatorFactory.getDelegator(IApplyCenterDelegator.class)).thenReturn(applyCenterDelegator);
        when(applyCenterDelegator.auditStatus(anyString())).thenReturn(null);

        // 用户映射
        UserMapping userMapping = new UserMapping();
        userMapping.setId(1L);
        userMapping.setUid("uid2");
        userMapping.setMobile("13800138000");
        when(userRepository.findByChannelAndCuidAndMobile(anyString(), anyString(), anyString()))
                .thenReturn(userMapping);

        UserBO result = userService.oneIdCardMultiMobileUserRegister(creditApplyBO);

        assertEquals("uid1", result.getUid());
        assertEquals("13800138000", result.getMobile());
        ArgumentCaptor<UserMapping> captor = ArgumentCaptor.forClass(UserMapping.class);
        verify(userRepository, times(1)).updateByPrimaryKey(captor.capture());
        assertEquals("uid1", captor.getValue().getUid());
        assertEquals("13800138000", captor.getValue().getMobile());
    }

    /**
     * 测试 applySerial 不为空，能查到 uid
     */
    @Test
    void testGetUidWithClosedOrThrow_ApplySerialExists() {
        String channel = "channelA";
        String applySerial = "serial123";
        String cuid = null;
        String expectedUid = "uid123";

        // 使用 doReturn().when() 模拟私有方法 getUidWithClosed 的行为
        doReturn(Optional.of(expectedUid))
                .when(spyUserService)
                .getUidWithClosed(channel, cuid, applySerial);

        String result = spyUserService.getUidWithClosedOrThrow(channel, cuid, applySerial);
        assertEquals(expectedUid, result);
    }

    /**
     * 测试 cuid 不为空，能查到 uid
     */
    @Test
    void testGetUidWithClosedOrThrow_CuidExists() {
        String channel = "channelA";
        String applySerial = null;
        String cuid = "cuid456";
        String expectedUid = "uid456";

        // 使用 doReturn().when() 模拟私有方法 getUidWithClosed 的行为
        doReturn(Optional.of(expectedUid))
                .when(spyUserService)
                .getUidWithClosed(channel, cuid, applySerial);

        String result = spyUserService.getUidWithClosedOrThrow(channel, cuid, applySerial);
        assertEquals(expectedUid, result);
    }

    /**
     * 测试 applySerial 和 cuid 都为空，抛出异常
     */
    @Test
    void testGetUidWithClosedOrThrow_BothEmpty() {
        String channel = "channelA";
        String applySerial = null;
        String cuid = null;

        ApiBizException exception = assertThrows(ApiBizException.class, () -> {
            spyUserService.getUidWithClosedOrThrow(channel, cuid, applySerial);
        });

        assertEquals(ResponseEnum.USER_NOT_EXIST.getCode(), exception.getErrorCode());
        assertEquals(ResponseEnum.USER_NOT_EXIST.getMsg(), exception.getMessage());
    }

    /**
     * 测试 applySerial 不为空，查不到 uid，抛出异常
     */
    @Test
    void testGetUidWithClosedOrThrow_ApplySerialNotFound() {
        String channel = "channelA";
        String applySerial = "invalid";
        String cuid = null;

        // 模拟 getUidWithClosed 返回 Optional.empty()
        doReturn(Optional.empty())
                .when(spyUserService)
                .getUidWithClosed(channel, cuid, applySerial);

        ApiBizException exception = assertThrows(ApiBizException.class, () -> {
            spyUserService.getUidWithClosedOrThrow(channel, cuid, applySerial);
        });

        assertEquals(ResponseEnum.USER_NOT_EXIST.getCode(), exception.getErrorCode());
        assertEquals(ResponseEnum.USER_NOT_EXIST.getMsg(), exception.getMessage());
    }

    /**
     * 测试 cuid 不为空，查不到 uid，抛出异常
     */
    @Test
    void testGetUidWithClosedOrThrow_CuidNotFound() {
        String channel = "channelA";
        String applySerial = null;
        String cuid = "invalid";

        // 模拟 getUidWithClosed 返回 Optional.empty()
        doReturn(Optional.empty())
                .when(spyUserService)
                .getUidWithClosed(channel, cuid, applySerial);

        ApiBizException exception = assertThrows(ApiBizException.class, () -> {
            spyUserService.getUidWithClosedOrThrow(channel, cuid, applySerial);
        });

        assertEquals(ResponseEnum.USER_NOT_EXIST.getCode(), exception.getErrorCode());
        assertEquals(ResponseEnum.USER_NOT_EXIST.getMsg(), exception.getMessage());
    }


    /**
     * TC1: cuid 和 applySerial 都为空，应返回 Optional.empty()
     */
    @Test
    void testGetUidWithClosed_BothEmpty() {
        Optional<String> result = spyUserService.getUidWithClosed(channel, null, null);
        assertEquals(Optional.empty(), result);
    }

    /**
     * TC2: cuid 有效，返回 UID，applySerial 无效，应返回 cuid 对应的 UID
     */
    @Test
    void testGetUidWithClosed_CuidValidWithApplySerial() {
        doReturn(Optional.of("uid1")).when(spyUserService).getUidWithClosed(channel, cuid);
        Optional<String> result = spyUserService.getUidWithClosed(channel, cuid, null);
        assertEquals(Optional.of("uid1"), result);
    }

    /**
     * TC3: cuid 无效，applySerial 无效，应返回 Optional.empty()
     */
    @Test
    void testGetUidWithClosed_CuidInvalid_ApplySerialInvalid() {
        doReturn(Optional.empty()).when(spyUserService).getUidWithClosed(channel, cuid);
        Optional<String> result = spyUserService.getUidWithClosed(channel, cuid, null);
        assertEquals(Optional.empty(), result);
    }

    /**
     * 测试正常获取用户信息
     */
    @Test
    void testGetUserInfoUid_Success() {
        // 模拟 delegatorFactory 返回 userDelegator
        when(delegatorFactory.getDelegator(IUserDelegator.class)).thenReturn(userDelegator);
        // 模拟 userDelegator.getUserByUidAndChannel 返回 mockUserBO
        when(userDelegator.getUserByUidAndChannel(testUid, channel)).thenReturn(mockUserBO);

        // 调用被测方法
        UserBO result = userService.getUserInfoUidAndChannel(testUid, channel);

        // 断言结果
        assertNotNull(result);
        assertEquals(mockUserBO, result);
        assertEquals(testUid, result.getUid());
        assertEquals("13800138000", result.getMobile());

        // 验证调用次数
        verify(delegatorFactory, times(1)).getDelegator(IUserDelegator.class);
        verify(userDelegator, times(1)).getUserByUidAndChannel(testUid, channel);
    }

    /**
     * 测试 uid 为 null 的情况
     */
    @Test
    void testGetUserInfoUid_UidIsNull() {
        // 模拟 delegatorFactory 返回 userDelegator
        when(delegatorFactory.getDelegator(IUserDelegator.class)).thenReturn(userDelegator);
        // 模拟 userDelegator.getUserByUidAndChannel 返回 null
        when(userDelegator.getUserByUidAndChannel(null, channel)).thenReturn(null);

        // 调用被测方法
        UserBO result = userService.getUserInfoUidAndChannel(null, channel);

        // 断言结果
        assertNull(result);

        // 验证调用次数
        verify(delegatorFactory, times(1)).getDelegator(IUserDelegator.class);
        verify(userDelegator, times(1)).getUserByUidAndChannel(null, channel);
    }

    /**
     * 测试 delegatorFactory.getDelegator 返回 null 的情况
     */
    @Test
    void testGetUserInfoUid_DelegatorIsNull() {
        // 模拟 delegatorFactory 返回 null
        when(delegatorFactory.getDelegator(IUserDelegator.class)).thenReturn(null);

        // 调用被测方法并断言抛出 NullPointerException
        assertThrows(NullPointerException.class, () -> {
            userService.getUserInfoUidAndChannel(testUid, channel);
        });

        // 验证调用次数
        verify(delegatorFactory, times(1)).getDelegator(IUserDelegator.class);
        // getUserByUidAndChannel 不会被调用
        verify(userDelegator, never()).getUserByUidAndChannel(anyString(), anyString());
    }

    /**
     * 测试 getUid - cuid 不为空，能查到 uid
     */
    @Test
    void testGetUid_CuidExists() {
        UserMapping userMapping = new UserMapping();
        userMapping.setUid("uid1");
        when(userRepository.findByChannelAndCuid(channel, cuid)).thenReturn(userMapping);

        Optional<String> result = userService.getUid(channel, cuid);
        assertEquals(Optional.of("uid1"), result);
    }

    /**
     * 测试 getUid - cuid 不为空，查不到 uid
     */
    @Test
    void testGetUid_CuidNotFound() {
        when(userRepository.findByChannelAndCuid(channel, cuid)).thenReturn(null);

        Optional<String> result = userService.getUid(channel, cuid);
        assertEquals(Optional.empty(), result);
    }

    /**
     * 测试 getUid - cuid 和 applySerial 都为空
     */
    @Test
    void testGetUid_BothEmpty() {
        Optional<String> result = userService.getUid(channel, null, null);
        assertEquals(Optional.empty(), result);
    }

    /**
     * 测试 getUid - cuid 有效，返回 UID
     */
    @Test
    void testGetUid_CuidValid() {
        UserMapping userMapping = new UserMapping();
        userMapping.setUid("uid1");
        when(userRepository.findByChannelAndCuid(channel, cuid)).thenReturn(userMapping);

        Optional<String> result = userService.getUid(channel, cuid, null);
        assertEquals(Optional.of("uid1"), result);
    }

    /**
     * 测试 getUid - cuid 无效，applySerial 有效
     */
    @Test
    void testGetUid_CuidInvalid_ApplySerialValid() {
        when(userRepository.findByChannelAndCuid(channel, cuid)).thenReturn(null);
        CreditApplyRecord creditApplyRecord = new CreditApplyRecord();
        creditApplyRecord.setUid("uid2");
        when(creditApplyRepository.findByChannelAndRequestSerial(channel, applySerial)).thenReturn(creditApplyRecord);

        Optional<String> result = userService.getUid(channel, cuid, applySerial);
        assertEquals(Optional.of("uid2"), result);
    }

    /**
     * 测试 getUidWithClosed - cuid 有效
     */
    @Test
    void testGetUidWithClosed_CuidValid() {
        UserMapping userMapping = new UserMapping();
        userMapping.setUid("uid1");
        when(userRepository.findByChannelAndCuidWithClosed(channel, cuid)).thenReturn(userMapping);

        Optional<String> result = userService.getUidWithClosed(channel, cuid);
        assertEquals(Optional.of("uid1"), result);
    }

    /**
     * 测试 getUidWithClosed - cuid 无效，applySerial 有效
     */
    @Test
    void testGetUidWithClosed_CuidInvalid_ApplySerialValid() {
        when(userRepository.findByChannelAndCuidWithClosed(channel, cuid)).thenReturn(null);
        CreditApplyRecord creditApplyRecord = new CreditApplyRecord();
        creditApplyRecord.setUid("uid2");
        when(creditApplyRepository.findByChannelAndRequestSerial(channel, applySerial)).thenReturn(creditApplyRecord);

        Optional<String> result = userService.getUidWithClosed(channel, cuid, applySerial);
        assertEquals(Optional.of("uid2"), result);
    }

    /**
     * 测试 getUidOrThrow - cuid 不为空，能查到 uid
     */
    @Test
    void testGetUidOrThrow_CuidExists() {
        UserMapping userMapping = new UserMapping();
        userMapping.setUid("uid1");
        when(userRepository.findByChannelAndCuid(channel, cuid)).thenReturn(userMapping);

        String result = userService.getUidOrThrow(channel, cuid, null);
        assertEquals("uid1", result);
    }

    /**
     * 测试 getUidOrThrow - applySerial 不为空，能查到 uid
     */
    @Test
    void testGetUidOrThrow_ApplySerialExists() {
        CreditApplyRecord creditApplyRecord = new CreditApplyRecord();
        creditApplyRecord.setUid("uid2");
        when(creditApplyRepository.findByChannelAndRequestSerial(channel, applySerial)).thenReturn(creditApplyRecord);

        String result = userService.getUidOrThrow(channel, null, applySerial);
        assertEquals("uid2", result);
    }

    /**
     * 测试 getUidOrThrow - 查不到 uid，抛出异常
     */
    @Test
    void testGetUidOrThrow_NotFound() {
        when(userRepository.findByChannelAndCuid(channel, cuid)).thenReturn(null);
        when(creditApplyRepository.findByChannelAndRequestSerial(channel, applySerial)).thenReturn(null);

        ApiBizException exception = assertThrows(ApiBizException.class, () -> {
            userService.getUidOrThrow(channel, cuid, applySerial);
        });

        assertEquals(ResponseEnum.USER_NOT_EXIST.getCode(), exception.getErrorCode());
        assertEquals(ResponseEnum.USER_NOT_EXIST.getMsg(), exception.getMessage());
    }

    /**
     * 测试 getUserMapping - cuid 不为空，能查到映射
     */
    @Test
    void testGetUserMapping_CuidExists() {
        UserMapping userMapping = new UserMapping();
        userMapping.setUid("uid1");
        userMapping.setCuid(cuid);
        when(userRepository.findByChannelAndCuid(channel, cuid)).thenReturn(userMapping);

        UserMapping result = userService.getUserMapping(channel, cuid, null);
        assertNotNull(result);
        assertEquals("uid1", result.getUid());
        assertEquals(cuid, result.getCuid());
    }

    /**
     * 测试 getUserMapping - cuid 无效，applySerial 有效
     */
    @Test
    void testGetUserMapping_CuidInvalid_ApplySerialValid() {
        when(userRepository.findByChannelAndCuid(channel, cuid)).thenReturn(null);
        CreditApplyRecord creditApplyRecord = new CreditApplyRecord();
        creditApplyRecord.setCuid("cuid2");
        when(creditApplyRepository.findByChannelAndRequestSerial(channel, applySerial)).thenReturn(creditApplyRecord);

        UserMapping userMapping = new UserMapping();
        userMapping.setUid("uid2");
        when(userRepository.findByChannelAndCuid(channel, "cuid2")).thenReturn(userMapping);

        UserMapping result = userService.getUserMapping(channel, cuid, applySerial);
        assertNotNull(result);
        assertEquals("uid2", result.getUid());
    }

    /**
     * 测试 getUserMappingOrThrow - cuid 不为空，能查到映射
     */
    @Test
    void testGetUserMappingOrThrow_CuidExists() {
        UserMapping userMapping = new UserMapping();
        userMapping.setUid("uid1");
        when(userRepository.findByChannelAndCuid(channel, cuid)).thenReturn(userMapping);

        UserMapping result = userService.getUserMappingOrThrow(channel, cuid, null);
        assertNotNull(result);
        assertEquals("uid1", result.getUid());
    }

    /**
     * 测试 getUserMappingOrThrow - 查不到映射，抛出异常
     */
    @Test
    void testGetUserMappingOrThrow_NotFound() {
        when(userRepository.findByChannelAndCuid(channel, cuid)).thenReturn(null);
        when(creditApplyRepository.findByChannelAndRequestSerial(channel, applySerial)).thenReturn(null);

        assertThrows(ApiBizException.class, () -> {
            userService.getUserMappingOrThrow(channel, cuid, applySerial);
        });
    }

    /**
     * 测试 getUserMapping - channel 和 uid
     */
    @Test
    void testGetUserMapping_ByChannelAndUid() {
        UserMapping userMapping = new UserMapping();
        userMapping.setUid(testUid);
        when(userRepository.findByChannelAndUid(channel, testUid)).thenReturn(userMapping);

        UserMapping result = userService.getUserMapping(channel, testUid);
        assertNotNull(result);
        assertEquals(testUid, result.getUid());
    }

    /**
     * 测试 getUserMappingOrThrow - channel 和 uid，能查到映射
     */
    @Test
    void testGetUserMappingOrThrow_ByChannelAndUid() {
        UserMapping userMapping = new UserMapping();
        userMapping.setUid(testUid);
        when(userRepository.findByChannelAndUid(channel, testUid)).thenReturn(userMapping);

        UserMapping result = userService.getUserMappingOrThrow(channel, testUid);
        assertNotNull(result);
        assertEquals(testUid, result.getUid());
    }

    /**
     * 测试 getUserMappingOrThrow - channel 和 uid，查不到映射，抛出异常
     */
    @Test
    void testGetUserMappingOrThrow_ByChannelAndUid_NotFound() {
        when(userRepository.findByChannelAndUid(channel, testUid)).thenReturn(null);

        assertThrows(ApiBizException.class, () -> {
            userService.getUserMappingOrThrow(channel, testUid);
        });
    }

    /**
     * 测试 getUserByCuidAndChannel
     */
    @Test
    void testGetUserByCuidAndChannel() {
        UserMapping userMapping = new UserMapping();
        userMapping.setCuid(cuid);
        userMapping.setUid("uid1");
        when(userRepository.findByChannelAndCuid(channel, cuid)).thenReturn(userMapping);

        UserMapping result = userService.getUserByCuidAndChannel(channel, cuid);
        assertNotNull(result);
        assertEquals(cuid, result.getCuid());
        assertEquals("uid1", result.getUid());
    }

    /**
     * 测试 getListByUid
     */
    @Test
    void testGetListByUid() {
        List<UserMapping> mappings = new ArrayList<>();
        UserMapping mapping1 = new UserMapping();
        mapping1.setUid(testUid);
        mapping1.setChannel("channel1");
        UserMapping mapping2 = new UserMapping();
        mapping2.setUid(testUid);
        mapping2.setChannel("channel2");
        mappings.add(mapping1);
        mappings.add(mapping2);

        when(userRepository.findListByUid(testUid)).thenReturn(mappings);

        List<UserMapping> result = userService.getListByUid(testUid);
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    /**
     * 测试 userRegister - 正常注册流程
     */
    @Test
    void testUserRegister_Success() {
        when(delegatorFactory.getDelegator(IUserDelegator.class)).thenReturn(userDelegator);
        UserBO userBO = new UserBO().setUid("uid1").setMobile("13800138000");
        when(userDelegator.getUserByMobileAndChannel("13800138000", channel)).thenReturn(userBO);
        when(userRepository.findByChannelAndUid(channel, "uid1")).thenReturn(null);
        when(userRepository.findByChannelAndCuidAndMobile(channel, cuid, "13800138000")).thenReturn(null);
        when(delegatorFactory.getDelegator(IRocketMqProductDelegator.class)).thenReturn(rocketMqProductDelegator);
        doNothing().when(rocketMqProductDelegator).uploadAction(anyString(), anyString(), anyString(), any());

        UserBO result = userService.userRegister(creditApplyBO);

        assertNotNull(result);
        assertEquals("uid1", result.getUid());
        verify(userRepository, times(1)).save(any(UserMapping.class));
    }

    /**
     * 测试 userRegister - 用户不存在，需要创建
     */
    @Test
    void testUserRegister_UserNotExists() {
        when(delegatorFactory.getDelegator(IUserDelegator.class)).thenReturn(userDelegator);
        when(userDelegator.getUserByMobileAndChannel("13800138000", channel)).thenReturn(null);
        UserBO newUserBO = new UserBO().setUid("uid1").setMobile("13800138000");
        when(userDelegator.userRegistry(channel, "13800138000", null)).thenReturn(newUserBO);
        when(userRepository.findByChannelAndUid(channel, "uid1")).thenReturn(null);
        when(userRepository.findByChannelAndCuidAndMobile(channel, cuid, "13800138000")).thenReturn(null);
        when(delegatorFactory.getDelegator(IRocketMqProductDelegator.class)).thenReturn(rocketMqProductDelegator);
        doNothing().when(rocketMqProductDelegator).uploadAction(anyString(), anyString(), anyString(), any());

        UserBO result = userService.userRegister(creditApplyBO);

        Assertions.assertNotNull(result);
        assertEquals("uid1", result.getUid());
        verify(userDelegator, times(1)).userRegistry(channel, "13800138000", null);
    }

    /**
     * 测试 userRegister - uid已存在映射，但cuid不一致
     */
    @Test
    void testUserRegister_UidMappingExistsButCuidMismatch() {
        when(delegatorFactory.getDelegator(IUserDelegator.class)).thenReturn(userDelegator);
        UserBO userBO = new UserBO().setUid("uid1").setMobile("13800138000");
        when(userDelegator.getUserByMobileAndChannel("13800138000", channel)).thenReturn(userBO);

        UserMapping existingMapping = new UserMapping();
        existingMapping.setUid("uid1");
        existingMapping.setCuid("otherCuid");
        when(userRepository.findByChannelAndUid(channel, "uid1")).thenReturn(existingMapping);

        ApiBizException exception = assertThrows(ApiBizException.class, () -> {
            userService.userRegister(creditApplyBO);
        });

        assertEquals(ResponseEnum.USER_MAPPING_ERROR.getCode(), exception.getErrorCode());
        assertEquals("手机号已注册其他cuid", exception.getMessage());
    }

    /**
     * 测试 userRegister - cuid已存在映射，但uid不一致且原uid未注销
     */
    @Test
    void testUserRegister_CuidMappingExistsButUidMismatch() {
        when(delegatorFactory.getDelegator(IUserDelegator.class)).thenReturn(userDelegator);
        UserBO userBO = new UserBO().setUid("uid1").setMobile("13800138000");
        when(userDelegator.getUserByMobileAndChannel("13800138000", channel)).thenReturn(userBO);
        when(userRepository.findByChannelAndUid(channel, "uid1")).thenReturn(null);

        UserMapping existingMapping = new UserMapping();
        existingMapping.setUid("uid2");
        existingMapping.setCuid(cuid);
        existingMapping.setChannel(channel);
        when(userRepository.findByChannelAndCuidAndMobile(channel, cuid, "13800138000")).thenReturn(existingMapping);

        UserBO oldUserBO = new UserBO().setUid("uid2").setStatus(null);
        when(userDelegator.getUserByUidAndChannel("uid2", channel)).thenReturn(oldUserBO);

        ApiBizException exception = assertThrows(ApiBizException.class, () -> {
            userService.userRegister(creditApplyBO);
        });
        assertEquals(ResponseEnum.USER_MAPPING_ERROR.getCode(), exception.getErrorCode());
        assertEquals("cuid已注册其他手机号", exception.getMessage());
    }

    /**
     * 测试 checkAndCloseUser - 幂等成功
     */
    @Test
    void testCheckAndCloseUser_SuccessAlreadyClosed() {
        UserCloseBo userCloseBo = new UserCloseBo();
        userCloseBo.setChannel(channel);
        userCloseBo.setRequestSerial("serial123");
        userCloseBo.setUid(testUid);
        userCloseBo.setCuid(cuid);
        userCloseBo.setMobile("13800138000");

        UserCloseRecord existingRecord = new UserCloseRecord();
        existingRecord.setUid(testUid);
        existingRecord.setStatus(CloseStatusEnum.SUCCESS.name());
        when(userCloseRepo.findOneBySerialAndChannel(channel, "serial123")).thenReturn(existingRecord);

        userService.checkAndCloseUser(userCloseBo);

        assertEquals(CloseStatusEnum.SUCCESS, userCloseBo.getStatus());
    }

    /**
     * 测试 checkAndCloseUser - 正常关闭流程
     */
    @Test
    void testCheckAndCloseUser_NormalClose() {
        UserCloseBo userCloseBo = new UserCloseBo();
        userCloseBo.setChannel(channel);
        userCloseBo.setRequestSerial("serial123");
        userCloseBo.setUid(testUid);
        userCloseBo.setCuid(cuid);
        userCloseBo.setMobile("13800138000");

        when(userCloseRepo.findOneBySerialAndChannel(channel, "serial123")).thenReturn(null);
        when(configUtil.commonInGray(CommonGraySwitch.ZHX_ONE_ID_MULTI_MOBILE, channel, "13800138000")).thenReturn(false);

        // Mock checkCloseStatus configuration
        java.util.Map<String, Indicator> checkCloseStatusMap = new java.util.HashMap<>();
        checkCloseStatusMap.put(channel, Indicator.N);
        when(channelApiConfigs.getCheckCloseStatus()).thenReturn(checkCloseStatusMap);

        when(delegatorFactory.getDelegator(IUserDelegator.class)).thenReturn(userDelegator);
        when(delegatorFactory.getDelegator(ICustomerCenterDelegator.class)).thenReturn(customerCenterDelegator);
        doNothing().when(userDelegator).closeUser(testUid);
        doNothing().when(customerCenterDelegator).closeUser(testUid);
        doNothing().when(userRepository).closed(channel, testUid);
        doNothing().when(userCloseRepo).updateUserCloseStatus(anyString(), anyString(), anyString(), anyString(), any(), any());
        doNothing().when(userCloseRepo).insertUserCloseRecord(anyString(), anyString(), anyString(), anyString(), anyString());

        userService.checkAndCloseUser(userCloseBo);

        assertEquals(CloseStatusEnum.SUCCESS, userCloseBo.getStatus());
        verify(userDelegator, times(1)).closeUser(testUid);
        verify(customerCenterDelegator, times(1)).closeUser(testUid);
    }

    /**
     * 测试 zhxUserRegister - 正常注册流程(身份证未实名)
     */
    @Test
    void testZhxUserRegister_NoRealName() {
        when(delegatorFactory.getDelegator(ICustomerCenterDelegator.class)).thenReturn(customerCenterDelegator);
        when(delegatorFactory.getDelegator(IUserDelegator.class)).thenReturn(userDelegator);
        when(delegatorFactory.getDelegator(IRocketMqProductDelegator.class)).thenReturn(rocketMqProductDelegator);

        when(customerCenterDelegator.queryCustomerMainByIdNo("110101199003072113")).thenReturn(null);

        UserBO mockUserBO = new UserBO().setUid("newUid").setMobile("13800138000");
        when(userDelegator.userRegistry(channel, "13800138000", null)).thenReturn(mockUserBO);

        when(userRepository.findByChannelAndUid(channel, "newUid")).thenReturn(null);
        when(userRepository.findByChannelAndCuidAndMobile(channel, cuid, "13800138000")).thenReturn(null);
        doNothing().when(rocketMqProductDelegator).uploadAction(anyString(), anyString(), anyString(), any(UploadTdActionType.class));

        UserBO result = userService.zhxUserRegister(creditApplyBO);

        assertNotNull(result);
        assertEquals("newUid", result.getUid());
        verify(userDelegator, times(1)).userRegistry(channel, "13800138000", null);
        verify(userRepository, times(1)).save(any(UserMapping.class));
    }

    /**
     * 测试 zhxUserRegister - 身份证已实名
     */
    @Test
    void testZhxUserRegister_WithRealName() {
        when(delegatorFactory.getDelegator(ICustomerCenterDelegator.class)).thenReturn(customerCenterDelegator);
        when(delegatorFactory.getDelegator(IUserDelegator.class)).thenReturn(userDelegator);
        when(delegatorFactory.getDelegator(IRocketMqProductDelegator.class)).thenReturn(rocketMqProductDelegator);

        CustomerMainBO customerMainBO = new CustomerMainBO();
        customerMainBO.setUid("realNameUid");
        customerMainBO.setRealname(true);
        when(customerCenterDelegator.queryCustomerMainByIdNo("110101199003072113")).thenReturn(customerMainBO);

        UserBO mockUserBO = new UserBO().setUid("newUid").setMobile("13800138000");
        when(userDelegator.userRegistry(channel, "13800138000", "realNameUid")).thenReturn(mockUserBO);

        when(userRepository.findByChannelAndUid(channel, "newUid")).thenReturn(null);
        when(userRepository.findByChannelAndCuidAndMobile(channel, cuid, "13800138000")).thenReturn(null);
        doNothing().when(rocketMqProductDelegator).uploadAction(anyString(), anyString(), anyString(), any(UploadTdActionType.class));

        UserBO result = userService.zhxUserRegister(creditApplyBO);

        assertNotNull(result);
        assertEquals("newUid", result.getUid());
        verify(userDelegator, times(1)).userRegistry(channel, "13800138000", "realNameUid");
        verify(userRepository, times(1)).save(any(UserMapping.class));
    }

    /**
     * 测试 zhxUserRegister - 用户注册失败
     */
    @Test
    void testZhxUserRegister_RegistryFailed() {
        when(delegatorFactory.getDelegator(ICustomerCenterDelegator.class)).thenReturn(customerCenterDelegator);
        when(delegatorFactory.getDelegator(IUserDelegator.class)).thenReturn(userDelegator);

        when(customerCenterDelegator.queryCustomerMainByIdNo("110101199003072113")).thenReturn(null);
        when(userDelegator.userRegistry(channel, "13800138000", null)).thenReturn(null);

        ApiBizException exception = assertThrows(ApiBizException.class, () -> {
            userService.zhxUserRegister(creditApplyBO);
        });

        assertEquals(ResponseEnum.USER_REGISTER_ERROR.getCode(), exception.getErrorCode());
    }

    /**
     * 测试 isClosed - 用户已注销
     */
    @Test
    void testIsClosed_UserClosed() {
        when(delegatorFactory.getDelegator(IUserDelegator.class)).thenReturn(userDelegator);
        UserBO closedUser = new UserBO().setUid(testUid).setStatus(UserStatus.CLOSED);
        when(userDelegator.getUserByUidAndChannel(testUid, channel)).thenReturn(closedUser);

        boolean result = userService.isClosed(testUid, channel);

        assertEquals(true, result);
    }

    /**
     * 测试 isClosed - 用户未注销
     */
    @Test
    void testIsClosed_UserNotClosed() {
        when(delegatorFactory.getDelegator(IUserDelegator.class)).thenReturn(userDelegator);
        UserBO activeUser = new UserBO().setUid(testUid).setStatus(null);
        when(userDelegator.getUserByUidAndChannel(testUid, channel)).thenReturn(activeUser);

        boolean result = userService.isClosed(testUid, channel);

        assertFalse(result);
    }

    /**
     * 测试 isClosed - 用户不存在
     */
    @Test
    void testIsClosed_UserNotExists() {
        when(delegatorFactory.getDelegator(IUserDelegator.class)).thenReturn(userDelegator);
        when(userDelegator.getUserByUidAndChannel(testUid, channel)).thenReturn(null);

        boolean result = userService.isClosed(testUid, channel);

        assertEquals(true, result);
    }

    // ==================== isUserCancelled() 边界测试 ====================

    /**
     * 测试 isUserCancelled - 灰度开关开启 + userAvailable=false
     * 预期: 返回 true (用户已注销)
     */
    @Test
    void testIsUserCancelled_GraySwitchEnabled_UserAvailableFalse() {
        // 模拟灰度开关开启
        when(configUtil.commonInGray(CommonGraySwitch.USER_STATUS_ADAPTED, null, null))
                .thenReturn(true);

        boolean result = userService.isUserCancelled(UserStatus.NORMAL, Boolean.FALSE);

        // userAvailable=false 时,认为用户已注销
        assertTrue(result, "灰度开关开启时,userAvailable=false应该返回true");
    }

    /**
     * 测试 isUserCancelled - 灰度开关开启 + userAvailable=true
     * 预期: 返回 false (用户可用)
     */
    @Test
    void testIsUserCancelled_GraySwitchEnabled_UserAvailableTrue() {
        when(configUtil.commonInGray(CommonGraySwitch.USER_STATUS_ADAPTED, null, null))
                .thenReturn(true);

        boolean result = userService.isUserCancelled(UserStatus.NORMAL, Boolean.TRUE);

        assertFalse(result, "灰度开关开启时,userAvailable=true应该返回false");
    }

    /**
     * 测试 isUserCancelled - 灰度开关开启 + userAvailable=null
     * 预期: 返回 false (默认认为用户可用)
     */
    @Test
    void testIsUserCancelled_GraySwitchEnabled_UserAvailableNull() {
        when(configUtil.commonInGray(CommonGraySwitch.USER_STATUS_ADAPTED, null, null))
                .thenReturn(true);

        boolean result = userService.isUserCancelled(UserStatus.CLOSED, null);

        // 即使 status=CLOSED,灰度开关开启时也优先使用 userAvailable
        // userAvailable=null 时,Boolean.FALSE.equals(null) 返回 false
        assertFalse(result, "灰度开关开启时,userAvailable=null应该返回false(默认可用)");
    }

    /**
     * 测试 isUserCancelled - 灰度开关未开启 + status=CLOSED
     * 预期: 返回 true (用户已注销)
     */
    @Test
    void testIsUserCancelled_GraySwitchDisabled_StatusClosed() {
        when(configUtil.commonInGray(CommonGraySwitch.USER_STATUS_ADAPTED, null, null))
                .thenReturn(false);

        boolean result = userService.isUserCancelled(UserStatus.CLOSED, Boolean.TRUE);

        // 灰度开关未开启时,使用 UserStatus.isClosed() 判断
        // 即使 userAvailable=true,也不使用该字段
        assertTrue(result, "灰度开关未开启时,status=CLOSED应该返回true");
    }

    /**
     * 测试 isUserCancelled - 灰度开关未开启 + status=CHANGE_MOBILE
     * 预期: 返回 true (用户已注销)
     */
    @Test
    void testIsUserCancelled_GraySwitchDisabled_StatusChangeMobile() {
        when(configUtil.commonInGray(CommonGraySwitch.USER_STATUS_ADAPTED, null, null))
                .thenReturn(false);

        boolean result = userService.isUserCancelled(UserStatus.CHANGE_MOBILE, Boolean.TRUE);

        assertTrue(result, "灰度开关未开启时,status=CHANGE_MOBILE应该返回true");
    }

    /**
     * 测试 isUserCancelled - 灰度开关未开启 + status=NORMAL
     * 预期: 返回 false (用户可用)
     */
    @Test
    void testIsUserCancelled_GraySwitchDisabled_StatusNormal() {
        when(configUtil.commonInGray(CommonGraySwitch.USER_STATUS_ADAPTED, null, null))
                .thenReturn(false);

        boolean result = userService.isUserCancelled(UserStatus.NORMAL, Boolean.FALSE);

        // 灰度开关未开启时,即使 userAvailable=false,也不使用该字段
        assertFalse(result, "灰度开关未开启时,status=NORMAL应该返回false");
    }

    /**
     * 测试 isUserCancelled - 灰度开关未开启 + status=API_REPLACE
     * 预期: 返回 false (新增状态不在 isClosed() 判断中)
     */
    @Test
    void testIsUserCancelled_GraySwitchDisabled_StatusApiReplace() {
        when(configUtil.commonInGray(CommonGraySwitch.USER_STATUS_ADAPTED, null, null))
                .thenReturn(false);

        boolean result = userService.isUserCancelled(UserStatus.API_REPLACE, Boolean.FALSE);

        // 注意:API_REPLACE 不在 UserStatus.isClosed() 的判断中
        // 只有 CLOSED 和 CHANGE_MOBILE 会返回 true
        assertFalse(result, "灰度开关未开启时,status=API_REPLACE不应该被识别为注销(兜底逻辑)");
    }

    /**
     * 测试 isUserCancelled - 灰度开关未开启 + status=MOBILE_INVALID
     * 预期: 返回 false (新增状态不在 isClosed() 判断中)
     */
    @Test
    void testIsUserCancelled_GraySwitchDisabled_StatusMobileInvalid() {
        when(configUtil.commonInGray(CommonGraySwitch.USER_STATUS_ADAPTED, null, null))
                .thenReturn(false);

        boolean result = userService.isUserCancelled(UserStatus.MOBILE_INVALID, Boolean.FALSE);

        assertFalse(result, "灰度开关未开启时,status=MOBILE_INVALID不应该被识别为注销(兜底逻辑)");
    }

    // ==================== isUserUnavailable() 边界测试 ====================

    /**
     * 测试 isUserUnavailable - userBO=null
     * 预期: 返回 false (当前代码逻辑)
     */
    @Test
    void testIsUserUnavailable_UserBONull() {
        boolean result = userService.isUserUnavailable(null);

        // 当前代码: return userBO != null && ...
        // 所以 userBO=null 时返回 false
        assertFalse(result, "userBO=null时应该返回false");
    }

    /**
     * 测试 isUserUnavailable - 灰度开关开启 + userAvailable=false
     * 预期: 返回 true (用户不可用)
     */
    @Test
    void testIsUserUnavailable_GraySwitchEnabled_UserAvailableFalse() {
        when(configUtil.commonInGray(CommonGraySwitch.USER_STATUS_ADAPTED, null, null))
                .thenReturn(true);

        UserBO userBO = new UserBO()
                .setUid("testUid")
                .setStatus(UserStatus.NORMAL)
                .setUserAvailable(Boolean.FALSE);

        boolean result = userService.isUserUnavailable(userBO);

        assertTrue(result, "灰度开关开启时,userAvailable=false应该返回true(不可用)");
    }

    /**
     * 测试 isUserUnavailable - 灰度开关开启 + userAvailable=true
     * 预期: 返回 false (用户可用)
     */
    @Test
    void testIsUserUnavailable_GraySwitchEnabled_UserAvailableTrue() {
        when(configUtil.commonInGray(CommonGraySwitch.USER_STATUS_ADAPTED, null, null))
                .thenReturn(true);

        UserBO userBO = new UserBO()
                .setUid("testUid")
                .setStatus(UserStatus.CLOSED)  // 即使状态是 CLOSED
                .setUserAvailable(Boolean.TRUE);  // userAvailable=true 时认为可用

        boolean result = userService.isUserUnavailable(userBO);

        assertFalse(result, "灰度开关开启时,userAvailable=true应该返回false(可用)");
    }

    /**
     * 测试 isUserUnavailable - 灰度开关开启 + userAvailable=null
     * 预期: 返回 false (默认认为用户可用)
     * 这是最重要的边界测试!
     */
    @Test
    void testIsUserUnavailable_GraySwitchEnabled_UserAvailableNull() {
        when(configUtil.commonInGray(CommonGraySwitch.USER_STATUS_ADAPTED, null, null))
                .thenReturn(true);

        UserBO userBO = new UserBO()
                .setUid("testUid")
                .setStatus(UserStatus.CLOSED)  // 即使状态是 CLOSED
                .setUserAvailable(null);  // userAvailable=null 时默认可用

        boolean result = userService.isUserUnavailable(userBO);

        // Boolean.FALSE.equals(null) 返回 false,即认为用户可用
        assertFalse(result, "灰度开关开启时,userAvailable=null应该返回false(默认可用)");
    }

    /**
     * 测试 isUserUnavailable - 灰度开关未开启 + status=CLOSED
     * 预期: 返回 true (用户不可用)
     */
    @Test
    void testIsUserUnavailable_GraySwitchDisabled_StatusClosed() {
        when(configUtil.commonInGray(CommonGraySwitch.USER_STATUS_ADAPTED, null, null))
                .thenReturn(false);

        UserBO userBO = new UserBO()
                .setUid("testUid")
                .setStatus(UserStatus.CLOSED)
                .setUserAvailable(Boolean.TRUE);  // 即使 userAvailable=true

        boolean result = userService.isUserUnavailable(userBO);

        // 灰度开关未开启时,不使用 userAvailable 字段,只看 status
        assertTrue(result, "灰度开关未开启时,status=CLOSED应该返回true(不可用)");
    }

    /**
     * 测试 isUserUnavailable - 灰度开关未开启 + status=CHANGE_MOBILE
     * 预期: 返回 true (用户不可用)
     */
    @Test
    void testIsUserUnavailable_GraySwitchDisabled_StatusChangeMobile() {
        when(configUtil.commonInGray(CommonGraySwitch.USER_STATUS_ADAPTED, null, null))
                .thenReturn(false);

        UserBO userBO = new UserBO()
                .setUid("testUid")
                .setStatus(UserStatus.CHANGE_MOBILE)
                .setUserAvailable(Boolean.TRUE);

        boolean result = userService.isUserUnavailable(userBO);

        assertTrue(result, "灰度开关未开启时,status=CHANGE_MOBILE应该返回true(不可用)");
    }

    /**
     * 测试 isUserUnavailable - 灰度开关未开启 + status=NORMAL
     * 预期: 返回 false (用户可用)
     */
    @Test
    void testIsUserUnavailable_GraySwitchDisabled_StatusNormal() {
        when(configUtil.commonInGray(CommonGraySwitch.USER_STATUS_ADAPTED, null, null))
                .thenReturn(false);

        UserBO userBO = new UserBO()
                .setUid("testUid")
                .setStatus(UserStatus.NORMAL)
                .setUserAvailable(Boolean.FALSE);  // 即使 userAvailable=false

        boolean result = userService.isUserUnavailable(userBO);

        // 灰度开关未开启时,不使用 userAvailable 字段
        assertFalse(result, "灰度开关未开启时,status=NORMAL应该返回false(可用)");
    }

    /**
     * 测试 isUserUnavailable - 灰度开关未开启 + status=API_REPLACE
     * 预期: 返回 false (新增状态不在 isClosed() 判断中)
     */
    @Test
    void testIsUserUnavailable_GraySwitchDisabled_StatusApiReplace() {
        when(configUtil.commonInGray(CommonGraySwitch.USER_STATUS_ADAPTED, null, null))
                .thenReturn(false);

        UserBO userBO = new UserBO()
                .setUid("testUid")
                .setStatus(UserStatus.API_REPLACE)
                .setUserAvailable(Boolean.FALSE);

        boolean result = userService.isUserUnavailable(userBO);

        // API_REPLACE 不在 UserStatus.isClosed() 的判断中
        assertFalse(result, "灰度开关未开启时,status=API_REPLACE不应该被识别为不可用(兜底逻辑)");
    }

    /**
     * 测试 isUserUnavailable - 灰度开关未开启 + status=MOBILE_INVALID
     * 预期: 返回 false (新增状态不在 isClosed() 判断中)
     */
    @Test
    void testIsUserUnavailable_GraySwitchDisabled_StatusMobileInvalid() {
        when(configUtil.commonInGray(CommonGraySwitch.USER_STATUS_ADAPTED, null, null))
                .thenReturn(false);

        UserBO userBO = new UserBO()
                .setUid("testUid")
                .setStatus(UserStatus.MOBILE_INVALID)
                .setUserAvailable(Boolean.FALSE);

        boolean result = userService.isUserUnavailable(userBO);

        assertFalse(result, "灰度开关未开启时,status=MOBILE_INVALID不应该被识别为不可用(兜底逻辑)");
    }

    /**
     * 测试 isUserUnavailable - 灰度开关未开启 + status=null
     * 预期: 返回 false (状态为null时,isClosed()返回false)
     */
    @Test
    void testIsUserUnavailable_GraySwitchDisabled_StatusNull() {
        when(configUtil.commonInGray(CommonGraySwitch.USER_STATUS_ADAPTED, null, null))
                .thenReturn(false);

        UserBO userBO = new UserBO()
                .setUid("testUid")
                .setStatus(null)
                .setUserAvailable(Boolean.FALSE);

        boolean result = userService.isUserUnavailable(userBO);

        // UserStatus.isClosed(null) 返回 false
        assertFalse(result, "灰度开关未开启时,status=null应该返回false(可用)");
    }
}

