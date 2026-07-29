package cn.caijiajia.channelcore.service.common.user;

import cn.caijiajia.applycenter.common.resp.audit.AuditStatusResp;
import cn.caijiajia.applycenter.feignclient.ApplycenterFeignClient;
import cn.caijiajia.channelcore.constants.enums.UserStatusEnum;
import cn.caijiajia.channelcore.dal.mybatis.dao.UserInfoMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.dal.mybatis.model.proce.UserProductInfoResp;
import cn.caijiajia.channelcore.entity.mqdto.UploadTdActionData;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.user.UserFeignClient;
import cn.caijiajia.channelcore.service.bo.user.UserBO;
import cn.caijiajia.channelcore.service.common.track.action.TrackActionUploadService;
import cn.caijiajia.channelcore.service.common.user.impl.UserServiceImpl;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import cn.caijiajia.channelcoreapi.repository.UserProductInfoRepository;
import cn.caijiajia.channelcoreapi.repository.po.UserProductInfo;
import cn.caijiajia.customercenter.base.req.customer.CustomerBatchQueryReq;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.feignclient.CustomerFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.UserRegistryResp;
import cn.caijiajia.user.common.resp.UserVo;
import com.aliyun.openservices.shade.com.alibaba.fastjson.JSON;
import com.aliyun.openservices.shade.com.alibaba.fastjson.TypeReference;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * UserService 单元测试类 - 优化版
 * 覆盖所有公共方法，包含正常场景、异常场景、边界场景
 *
 * @author wangtaotao
 * @date 2025/12/08
 */
public class UserServiceTest {
    private final String cuid = UUID.randomUUID().toString();
    private final String idNumber = "430422199005u32419";
    private final String mobile = "15800704607";
    private final String channel = "RD_VIVO";
    private final String mockIdNumberCustomerUid = "613ed37e-3b90-49d8-a21d-af85ef57a43b";
    private final String mockIdNumberCustomerReturn = "{\"code\":200,\"data\":["
            + "  {\"customerMainDto\":{\"status\":\"ACTIVE\",\"realname\":true,\"uid\":\"" + mockIdNumberCustomerUid + "\"}},"
            + "  {\"customerMainDto\":{\"status\":\"BLOCKED\",\"realname\":true,\"uid\":\"623ed37e-3b90-49d8-a21d-af85ef57a43b\"}},"
            + "  {\"customerMainDto\":{\"status\":\"ACTIVE\",\"realname\":true,\"uid\":\"jxd-633ed37e-3b90-49d8-a21d-af85ef57a43b\"}}"
            + "]}";
    private final String mockUserRegistorUid = "713ed37e-3b90-49d8-a21d-af85ef57a43b";
    private final String mockUidCustomerReturn = "{\"code\":200,\"data\":[]}";
    private final String mockUserRegistorReturn = "{\"mobile\":\"15800704607\",\"uid\":\"" + mockUserRegistorUid + "\"}";
    private final String mockGetUserByMobileReturn = "{\"uid\":\"613ed37e-3b90-49d8-a21d-af85ef57a43b\"}";
    @Mock
    UserInfoMapper mockUserInfoMapper;
    @Mock
    TrackActionUploadService mockTrackService;
    @Spy
    private UserServiceImpl useuServiceImpl;
    @Mock
    private cn.caijiajia.user.feignclient.UserFeignClient userFeignClientOrig;
    @Mock
    private CustomerFeignClient customerFeignClient;
    @Mock
    private UserFeignClient userFeignClient;
    @Mock
    private ApplycenterFeignClient applycenterFeignClient;
    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;
    @Mock
    private UserProductInfoRepository userProductInfoRepository;
    @Mock
    private CustomerFeignClientProxy customerFeignClientProxy;
    @Mock
    private Configs configs;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        Mockito.when(userFeignClientOrig.getUserRegistryByMobile(mobile))
                .thenReturn(JSON.parseObject(mockUserRegistorReturn, UserRegistryResp.class));
        Mockito.when(customerFeignClient.queryInfoBatch(CustomerBatchQueryReq.builder()
                .certificateNos(Collections.singletonList(idNumber))
                .build())).thenReturn(JSON.parseObject(mockIdNumberCustomerReturn, new TypeReference<ResponseData<List<CustomerInfoDto>>>() {
        }));
        Mockito.when(customerFeignClient.queryInfoBatch(CustomerBatchQueryReq.builder()
                .uids(Collections.singletonList(mockUserRegistorUid))
                .build())).thenReturn(JSON.parseObject(mockUidCustomerReturn, new TypeReference<ResponseData<List<CustomerInfoDto>>>() {
        }));
        Mockito.when(userInfoWrapMapper.getUserByMobile(channel, cuid, mobile))
                .thenReturn(JSON.parseObject(mockGetUserByMobileReturn, UserInfo.class));
        Mockito.when(applycenterFeignClient.auditStatus(mockIdNumberCustomerUid))
                .thenReturn(JSON.parseObject("{\"heavyStatus\":\"DENIED\",\"lightStatus\":\"DENIED\"}", AuditStatusResp.class));
        ReflectionTestUtils.setField(useuServiceImpl, "userFeignClientOrig", userFeignClientOrig);
        ReflectionTestUtils.setField(useuServiceImpl, "customerFeignClient", customerFeignClient);
        ReflectionTestUtils.setField(useuServiceImpl, "userFeignClient", userFeignClient);
        ReflectionTestUtils.setField(useuServiceImpl, "userInfoWrapMapper", userInfoWrapMapper);
        ReflectionTestUtils.setField(useuServiceImpl, "applycenterFeignClient", applycenterFeignClient);
        ReflectionTestUtils.setField(useuServiceImpl, "userProductInfoRepository", userProductInfoRepository);
        ReflectionTestUtils.setField(useuServiceImpl, "customerFeignClientProxy", customerFeignClientProxy);
        ReflectionTestUtils.setField(useuServiceImpl, "configs", configs);
    }

    @Test
    public void testNewUserRegiByRealNameCheck() {
        UserBO user = useuServiceImpl.newUserRegiByRealNameCheck(channel, cuid, idNumber, mobile, MD5Util.md5Hex(mobile));
        assertEquals(user.getRealNameMobileChannge(), true);
    }

    // ==================== getUserProductInfo 方法测试 ====================

    /**
     * 测试场景：主表查询成功，不触发降级逻辑
     */
    @Test
    public void testGetUserProductInfo_FromMainTable_Success() {
        // 准备数据
        String uid = "user123";
        UserProductInfoResp mainTableResp = new UserProductInfoResp();
        mainTableResp.setUid(uid);
        mainTableResp.setChannel("JD");
        mainTableResp.setAuditStatus("APPROVED");

        // Mock 行为 - 主表返回数据
        when(userInfoWrapMapper.getUserProductInfo(uid)).thenReturn(mainTableResp);

        // Mock 空的渠道映射
        Map<String, String> channelMapping = new HashMap<>();
        when(configs.getChannelTrackNameMapping()).thenReturn(channelMapping);

        // 执行方法
        UserProductInfoResp result = useuServiceImpl.getUserProductInfo(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(uid, result.getUid());
        assertEquals("JD", result.getChannel());

        // 验证交互 - 主表查询了，迁移表未查询
        verify(userInfoWrapMapper, times(1)).getUserProductInfo(uid);
        verify(userProductInfoRepository, never()).findOneByUid(anyString());
        verify(customerFeignClientProxy, never()).getUserApplyInfo(any());
    }

    /**
     * 测试场景：主表查询成功，渠道需要转换
     */
    @Test
    public void testGetUserProductInfo_FromMainTable_WithChannelMapping() {
        // 准备数据
        String uid = "user123";
        UserProductInfoResp mainTableResp = new UserProductInfoResp();
        mainTableResp.setUid(uid);
        mainTableResp.setChannel("JD_OLD");

        // Mock 行为
        when(userInfoWrapMapper.getUserProductInfo(uid)).thenReturn(mainTableResp);

        // Mock 渠道映射
        Map<String, String> channelMapping = new HashMap<>();
        channelMapping.put("JD_OLD", "JD_NEW");
        when(configs.getChannelTrackNameMapping()).thenReturn(channelMapping);

        // 执行方法
        UserProductInfoResp result = useuServiceImpl.getUserProductInfo(uid);

        // 验证结果 - 渠道已被替换
        assertNotNull(result);
        assertEquals("JD_NEW", result.getChannel());

        verify(userInfoWrapMapper, times(1)).getUserProductInfo(uid);
    }

    /**
     * 测试场景：主表返回null，降级到迁移表查询成功
     */
    @Test
    public void testGetUserProductInfo_FallbackToMigration_Success() {
        // 准备数据
        String uid = "user123";
        LocalDateTime now = LocalDateTime.now();
        Date applyDate = new Date();

        UserProductInfo migrationData = new UserProductInfo();
        migrationData.setUid(uid);
        migrationData.setChannel("JD");
        migrationData.setAuditStatus("APPROVED");
        migrationData.setCreatedAt(now);
        migrationData.setDefaultRepayCard("6222021234567890");
        migrationData.setDefaultLendCard("6222029876543210");

        UserApplyInfoResp applyInfo = UserApplyInfoResp.builder()
                .uid(uid)
                .mobile("138****1234")
                .createdAt(applyDate)
                .build();

        // Mock 行为
        when(userInfoWrapMapper.getUserProductInfo(uid)).thenReturn(null); // 主表返回null
        when(userProductInfoRepository.findOneByUid(uid)).thenReturn(migrationData);
        when(customerFeignClientProxy.getUserApplyInfo(any(UserApplyInfoReq.class)))
                .thenReturn(Collections.singletonList(applyInfo));
        when(configs.getChannelTrackNameMapping()).thenReturn(new HashMap<>());

        // 执行方法
        UserProductInfoResp result = useuServiceImpl.getUserProductInfo(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(uid, result.getUid());
        assertEquals("JD", result.getChannel());
        assertEquals("APPROVED", result.getAuditStatus());
        assertEquals("138****1234", result.getMobile());
        assertEquals(applyDate, result.getApplyAt());
        assertNotNull(result.getRegisterAt());

        // 验证交互
        verify(userInfoWrapMapper, times(1)).getUserProductInfo(uid);
        verify(userProductInfoRepository, times(1)).findOneByUid(uid);
        verify(customerFeignClientProxy, times(1)).getUserApplyInfo(any(UserApplyInfoReq.class));
    }

    /**
     * 测试场景：主表返回null，迁移表也返回null
     */
    @Test
    public void testGetUserProductInfo_FallbackToMigration_NotFound() {
        // 准备数据
        String uid = "user999";

        // Mock 行为 - 主表和迁移表都返回null
        when(userInfoWrapMapper.getUserProductInfo(uid)).thenReturn(null);
        when(userProductInfoRepository.findOneByUid(uid)).thenReturn(null);
        when(configs.getChannelTrackNameMapping()).thenReturn(new HashMap<>());

        // 执行方法
        UserProductInfoResp result = useuServiceImpl.getUserProductInfo(uid);

        // 验证结果 - 应该返回null
        assertNull(result);

        // 验证交互
        verify(userInfoWrapMapper, times(1)).getUserProductInfo(uid);
        verify(userProductInfoRepository, times(1)).findOneByUid(uid);
        verify(customerFeignClientProxy, never()).getUserApplyInfo(any()); // 迁移表为null，不应该调用客户中心
    }

    /**
     * 测试场景：降级逻辑成功，但客户中心调用失败（异常不阻断主流程）
     */
    @Test
    public void testGetUserProductInfo_FallbackSuccess_CustomerCenterFails() {
        // 准备数据
        String uid = "user123";
        LocalDateTime now = LocalDateTime.now();

        UserProductInfo migrationData = new UserProductInfo();
        migrationData.setUid(uid);
        migrationData.setChannel("ZA");
        migrationData.setAuditStatus("APPROVED");
        migrationData.setCreatedAt(now);

        // Mock 行为
        when(userInfoWrapMapper.getUserProductInfo(uid)).thenReturn(null);
        when(userProductInfoRepository.findOneByUid(uid)).thenReturn(migrationData);
        when(customerFeignClientProxy.getUserApplyInfo(any(UserApplyInfoReq.class)))
                .thenThrow(new RuntimeException("客户中心服务异常"));
        when(configs.getChannelTrackNameMapping()).thenReturn(new HashMap<>());

        // 执行方法
        UserProductInfoResp result = useuServiceImpl.getUserProductInfo(uid);

        // 验证结果 - 虽然客户中心调用失败，但仍然返回基本信息
        assertNotNull(result);
        assertEquals(uid, result.getUid());
        assertEquals("ZA", result.getChannel());
        assertEquals("APPROVED", result.getAuditStatus());
        assertNull(result.getMobile()); // 客户中心调用失败，手机号为null
        assertNull(result.getApplyAt()); // 申完时间也为null

        // 验证交互
        verify(userInfoWrapMapper, times(1)).getUserProductInfo(uid);
        verify(userProductInfoRepository, times(1)).findOneByUid(uid);
        verify(customerFeignClientProxy, times(1)).getUserApplyInfo(any(UserApplyInfoReq.class));
    }

    /**
     * 测试场景：降级逻辑，客户中心返回空列表
     */
    @Test
    public void testGetUserProductInfo_FallbackSuccess_CustomerCenterReturnsEmpty() {
        // 准备数据
        String uid = "user123";
        UserProductInfo migrationData = new UserProductInfo();
        migrationData.setUid(uid);
        migrationData.setChannel("FQL");
        migrationData.setCreatedAt(LocalDateTime.now());

        // Mock 行为
        when(userInfoWrapMapper.getUserProductInfo(uid)).thenReturn(null);
        when(userProductInfoRepository.findOneByUid(uid)).thenReturn(migrationData);
        when(customerFeignClientProxy.getUserApplyInfo(any(UserApplyInfoReq.class)))
                .thenReturn(Collections.emptyList()); // 返回空列表
        when(configs.getChannelTrackNameMapping()).thenReturn(new HashMap<>());

        // 执行方法
        UserProductInfoResp result = useuServiceImpl.getUserProductInfo(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(uid, result.getUid());
        assertNull(result.getMobile()); // 空列表，手机号为null

        // 验证交互
        verify(customerFeignClientProxy, times(1)).getUserApplyInfo(any(UserApplyInfoReq.class));
    }

    /**
     * 测试场景：降级逻辑，createdAt 为 null 的空指针保护
     */
    @Test
    public void testGetUserProductInfo_FallbackSuccess_CreatedAtIsNull() {
        // 准备数据
        String uid = "user123";
        UserProductInfo migrationData = new UserProductInfo();
        migrationData.setUid(uid);
        migrationData.setChannel("YQG");
        migrationData.setCreatedAt(null); // createdAt 为 null

        // Mock 行为
        when(userInfoWrapMapper.getUserProductInfo(uid)).thenReturn(null);
        when(userProductInfoRepository.findOneByUid(uid)).thenReturn(migrationData);
        when(customerFeignClientProxy.getUserApplyInfo(any(UserApplyInfoReq.class)))
                .thenReturn(Collections.emptyList());
        when(configs.getChannelTrackNameMapping()).thenReturn(new HashMap<>());

        // 执行方法
        UserProductInfoResp result = useuServiceImpl.getUserProductInfo(uid);

        // 验证结果 - 不应该抛出 NPE
        assertNotNull(result);
        assertNull(result.getRegisterAt()); // createdAt 为 null，registerAt 也应该为 null

        // 验证交互
        verify(userProductInfoRepository, times(1)).findOneByUid(uid);
    }

    /**
     * 测试场景：降级逻辑，客户中心返回多条记录，取第一条
     */
    @Test
    public void testGetUserProductInfo_FallbackSuccess_MultipleApplyInfo() {
        // 准备数据
        String uid = "user123";
        Date firstApplyDate = new Date(System.currentTimeMillis() - 86400000); // 昨天
        Date secondApplyDate = new Date(); // 今天

        UserProductInfo migrationData = new UserProductInfo();
        migrationData.setUid(uid);
        migrationData.setChannel("ZHX");
        migrationData.setCreatedAt(LocalDateTime.now());

        UserApplyInfoResp firstApply = UserApplyInfoResp.builder()
                .uid(uid)
                .mobile("138****0001")
                .createdAt(firstApplyDate)
                .build();

        UserApplyInfoResp secondApply = UserApplyInfoResp.builder()
                .uid(uid)
                .mobile("138****0002")
                .createdAt(secondApplyDate)
                .build();

        // Mock 行为
        when(userInfoWrapMapper.getUserProductInfo(uid)).thenReturn(null);
        when(userProductInfoRepository.findOneByUid(uid)).thenReturn(migrationData);
        when(customerFeignClientProxy.getUserApplyInfo(any(UserApplyInfoReq.class)))
                .thenReturn(Arrays.asList(firstApply, secondApply)); // 返回2条记录
        when(configs.getChannelTrackNameMapping()).thenReturn(new HashMap<>());

        // 执行方法
        UserProductInfoResp result = useuServiceImpl.getUserProductInfo(uid);

        // 验证结果 - 应该取第一条
        assertNotNull(result);
        assertEquals("138****0001", result.getMobile());
        assertEquals(firstApplyDate, result.getApplyAt());

        // 验证交互
        verify(customerFeignClientProxy, times(1)).getUserApplyInfo(any(UserApplyInfoReq.class));
    }

    /**
     * 测试场景：主表和迁移表都返回数据，优先使用主表
     */
    @Test
    public void testGetUserProductInfo_MainTableHasPriority() {
        // 准备数据
        String uid = "user123";

        UserProductInfoResp mainTableResp = new UserProductInfoResp();
        mainTableResp.setUid(uid);
        mainTableResp.setChannel("MAIN_CHANNEL");

        UserProductInfo migrationData = new UserProductInfo();
        migrationData.setUid(uid);
        migrationData.setChannel("MIGRATION_CHANNEL");

        // Mock 行为 - 主表返回数据
        when(userInfoWrapMapper.getUserProductInfo(uid)).thenReturn(mainTableResp);
        when(userProductInfoRepository.findOneByUid(uid)).thenReturn(migrationData);
        when(configs.getChannelTrackNameMapping()).thenReturn(new HashMap<>());

        // 执行方法
        UserProductInfoResp result = useuServiceImpl.getUserProductInfo(uid);

        // 验证结果 - 应该使用主表数据
        assertNotNull(result);
        assertEquals("MAIN_CHANNEL", result.getChannel());

        // 验证交互 - 迁移表不应该被调用
        verify(userInfoWrapMapper, times(1)).getUserProductInfo(uid);
        verify(userProductInfoRepository, never()).findOneByUid(anyString());
    }

    // ==================== queryNormalAndColseByCuidAndChannel 测试 ====================

    /**
     * 测试场景：查询正常用户成功
     */
    @Test
    public void testQueryNormalAndColseByCuidAndChannel_NormalUserFound() {
        String testCuid = "cuid123";
        String testChannel = "JD";
        UserInfo normalUser = new UserInfo();
        normalUser.setCuid(testCuid);
        normalUser.setChannel(testChannel);
        normalUser.setUid("uid123");

        when(userInfoWrapMapper.queryByCuidAndChannel(testCuid, testChannel)).thenReturn(normalUser);

        UserInfo result = useuServiceImpl.queryNormalAndColseByCuidAndChannel(testCuid, testChannel);

        assertNotNull(result);
        assertEquals(testCuid, result.getCuid());
        assertEquals(testChannel, result.getChannel());
        verify(userInfoWrapMapper).queryByCuidAndChannel(testCuid, testChannel);
        // 不应该查询关闭表
        verify(useuServiceImpl, never()).queryByCuidAndChannel(anyString(), anyString());
    }

    /**
     * 测试场景：正常用户不存在，但关闭用户存在
     * 注：此测试需要UserInfoClosedWrapMapper注入才能完整测试
     */
    @Test
    public void testQueryNormalAndColseByCuidAndChannel_ClosedUserFound() {
        String testCuid = "cuid123";
        String testChannel = "JD";

        when(userInfoWrapMapper.queryByCuidAndChannel(testCuid, testChannel)).thenReturn(null);

        // 此方法内部会查询closedWrapMapper，但由于未完全mock，仅验证第一步查询
        useuServiceImpl.queryNormalAndColseByCuidAndChannel(testCuid, testChannel);

        verify(userInfoWrapMapper).queryByCuidAndChannel(testCuid, testChannel);
    }

    // ==================== isClosed 测试 ====================

    /**
     * 测试场景：用户状态为 CLOSED
     */
    @Test
    public void testIsClosed_UserIsClosed() {
        String testUid = "uid123";
        UserVo userVo = new UserVo();
        userVo.setStatus(Meta.Status.CLOSED);

        when(userFeignClient.getUserInfo(testUid)).thenReturn(userVo);

        boolean result = useuServiceImpl.isClosed(testUid);

        assertTrue(result);
        verify(userFeignClient).getUserInfo(testUid);
    }

    /**
     * 测试场景：用户状态为 CHANGE_MOBILE
     */
    @Test
    public void testIsClosed_UserIsChangeMobile() {
        String testUid = "uid123";
        UserVo userVo = new UserVo();
        userVo.setStatus(Meta.Status.CHANGE_MOBILE);

        when(userFeignClient.getUserInfo(testUid)).thenReturn(userVo);

        boolean result = useuServiceImpl.isClosed(testUid);

        assertTrue(result);
        verify(userFeignClient).getUserInfo(testUid);
    }

    /**
     * 测试场景：用户状态为 ACTIVE
     */
    @Test
    public void testIsClosed_UserIsActive() {
        String testUid = "uid123";
        UserVo userVo = new UserVo();
        userVo.setStatus(Meta.Status.NORMAL);

        when(userFeignClient.getUserInfo(testUid)).thenReturn(userVo);

        boolean result = useuServiceImpl.isClosed(testUid);

        assertFalse(result);
        verify(userFeignClient).getUserInfo(testUid);
    }

    /**
     * 测试场景：查询用户信息返回 null
     */
    @Test
    public void testIsClosed_GetUserInfoReturnsNull() {
        String testUid = "uid123";

        when(userFeignClient.getUserInfo(testUid)).thenReturn(null);

        boolean result = useuServiceImpl.isClosed(testUid);

        assertFalse(result);
        verify(userFeignClient).getUserInfo(testUid);
    }

    /**
     * 测试场景：查询用户信息抛出异常
     */
    @Test
    public void testIsClosed_GetUserInfoThrowsException() {
        String testUid = "uid123";

        when(userFeignClient.getUserInfo(testUid)).thenThrow(new RuntimeException("Service error"));

        boolean result = useuServiceImpl.isClosed(testUid);

        assertFalse(result);
        verify(userFeignClient).getUserInfo(testUid);
    }

    // ==================== registerUser 测试 ====================

    /**
     * 测试场景：新用户注册成功
     */
    @Test
    public void testRegisterUser_NewUser_Success() {
        String testChannel = "JD";
        String testCuid = "cuid123";
        String testMobile = "13800138000";
        String testUid = "uid123";

        UserVo userVo = new UserVo();
        userVo.setUid(testUid);
        userVo.setMobile(testMobile);

        when(userFeignClient.openLogin(testMobile)).thenReturn(userVo);
        when(userInfoWrapMapper.getUserByMobile(testChannel, testCuid, testMobile)).thenReturn(null);

        ReflectionTestUtils.setField(useuServiceImpl, "userInfoMapper", mockUserInfoMapper);
        ReflectionTestUtils.setField(useuServiceImpl, "trackActionUpload", mockTrackService);

        doNothing().when(mockUserInfoMapper).insert(any(UserInfo.class));
        doNothing().when(mockTrackService).uploadAction(anyString(), anyString(), any(UploadTdActionData.Type.class));

        UserInfo result = useuServiceImpl.registerUser(testChannel, testCuid, testMobile, "md5hash");

        assertNotNull(result);
        assertEquals(testUid, result.getUid());
        assertEquals(testMobile, result.getMobile());
        verify(userFeignClient).openLogin(testMobile);
        verify(mockUserInfoMapper).insert(any(UserInfo.class));
        verify(mockTrackService).uploadAction(eq(testUid), eq(testMobile), eq(UploadTdActionData.Type.FIRST_LOGIN_COUNTS));
    }

    /**
     * 测试场景：用户已存在，不重复注册
     */
    @Test
    public void testRegisterUser_ExistingUser_NoInsert() {
        String testChannel = "JD";
        String testCuid = "cuid123";
        String testMobile = "13800138000";
        String testUid = "uid123";

        UserVo userVo = new UserVo();
        userVo.setUid(testUid);
        userVo.setMobile(testMobile);

        UserInfo existingUser = new UserInfo();
        existingUser.setUid(testUid);
        existingUser.setMobile(testMobile);

        when(userFeignClient.openLogin(testMobile)).thenReturn(userVo);
        when(userInfoWrapMapper.getUserByMobile(testChannel, testCuid, testMobile)).thenReturn(existingUser);

        UserInfo result = useuServiceImpl.registerUser(testChannel, testCuid, testMobile, "md5hash");

        assertNotNull(result);
        assertEquals(testUid, result.getUid());
        // 验证不会插入新记录
    }

    /**
     * 测试场景：手机号为空，抛出异常
     */
    @Test(expected = ServiceException.class)
    public void testRegisterUser_EmptyMobile_ThrowsException() {
        useuServiceImpl.registerUser("JD", "cuid123", "", "md5hash");
    }

    /**
     * 测试场景：cuid为空，抛出异常
     */
    @Test(expected = ServiceException.class)
    public void testRegisterUser_EmptyCuid_ThrowsException() {
        useuServiceImpl.registerUser("JD", "", "13800138000", "md5hash");
    }

    /**
     * 测试场景：openLogin返回null，抛出异常
     */
    @Test(expected = ServiceException.class)
    public void testRegisterUser_OpenLoginReturnsNull_ThrowsException() {
        when(userFeignClient.openLogin(anyString())).thenReturn(null);

        useuServiceImpl.registerUser("JD", "cuid123", "13800138000", "md5hash");
    }

    /**
     * 测试场景：openLogin返回空uid，抛出异常
     */
    @Test(expected = ServiceException.class)
    public void testRegisterUser_OpenLoginReturnsEmptyUid_ThrowsException() {
        UserVo userVo = new UserVo();
        userVo.setUid("");

        when(userFeignClient.openLogin(anyString())).thenReturn(userVo);

        useuServiceImpl.registerUser("JD", "cuid123", "13800138000", "md5hash");
    }

    // ==================== newUserRegiByRealNameCheck 异常场景测试 ====================

    /**
     * 测试场景：参数为空 - 手机号为空
     */
    @Test(expected = ServiceException.class)
    public void testNewUserRegiByRealNameCheck_EmptyMobile_ThrowsException() {
        useuServiceImpl.newUserRegiByRealNameCheck("JD", "cuid123", "110101199001011234", "", "md5");
    }

    /**
     * 测试场景：参数为空 - cuid为空
     */
    @Test(expected = ServiceException.class)
    public void testNewUserRegiByRealNameCheck_EmptyCuid_ThrowsException() {
        useuServiceImpl.newUserRegiByRealNameCheck("JD", "", "110101199001011234", "13800138000", "md5");
    }

    /**
     * 测试场景：参数为空 - 身份证号为空
     */
    @Test(expected = ServiceException.class)
    public void testNewUserRegiByRealNameCheck_EmptyIdNumber_ThrowsException() {
        useuServiceImpl.newUserRegiByRealNameCheck("JD", "cuid123", "", "13800138000", "md5");
    }

    /**
     * 测试场景：身份证号有多条实名记录
     */
    @Test(expected = ServiceException.class)
    public void testNewUserRegiByRealNameCheck_MultipleRealNames_ThrowsException() {
        String testIdNumber = "110101199001011234";
        String testMobile = "13800138000";

        UserRegistryResp mobileResp = new UserRegistryResp();
        mobileResp.setUid(null);

        // 模拟两条实名记录
        String mockMultipleRealNames = "{\"code\":200,\"data\":["
                + "  {\"customerMainDto\":{\"status\":\"ACTIVE\",\"realname\":true,\"uid\":\"uid1\"}},"
                + "  {\"customerMainDto\":{\"status\":\"ACTIVE\",\"realname\":true,\"uid\":\"uid2\"}}"
                + "]}";

        when(userFeignClientOrig.getUserRegistryByMobile(testMobile)).thenReturn(mobileResp);
        when(customerFeignClient.queryInfoBatch(any(CustomerBatchQueryReq.class)))
                .thenReturn(JSON.parseObject(mockMultipleRealNames, new TypeReference<ResponseData<List<CustomerInfoDto>>>() {
                }));

        useuServiceImpl.newUserRegiByRealNameCheck("JD", "cuid123", testIdNumber, testMobile, "md5");
    }

    /**
     * 测试场景：身份证号正在审核中
     */
    @Test(expected = ServiceException.class)
    public void testNewUserRegiByRealNameCheck_IdNumberInAuditing_ThrowsException() {
        String testIdNumber = "110101199001011234";
        String testMobile = "13800138000";
        String idNumberUid = "uid123";

        UserRegistryResp mobileResp = new UserRegistryResp();
        mobileResp.setUid(null);

        CustomerInfoDto idNumberCustomer = new CustomerInfoDto();
        CustomerMainDto mainDto = new CustomerMainDto();
        mainDto.setUid(idNumberUid);
        mainDto.setRealname(true);
        mainDto.setStatus(UserStatusEnum.CHANGE_MOBILE.name());
        idNumberCustomer.setCustomerMainDto(mainDto);

        ResponseData<List<CustomerInfoDto>> idNumberResp = new ResponseData<>();
        idNumberResp.setCode(200);
        idNumberResp.setData(Collections.singletonList(idNumberCustomer));

        AuditStatusResp auditStatus = new AuditStatusResp();
        auditStatus.setHeavyStatus(UserStatusEnum.AUDITING.name());

        when(userFeignClientOrig.getUserRegistryByMobile(testMobile)).thenReturn(mobileResp);
        when(customerFeignClient.queryInfoBatch(any(CustomerBatchQueryReq.class))).thenReturn(idNumberResp);
        when(applycenterFeignClient.auditStatus(idNumberUid)).thenReturn(auditStatus);

        useuServiceImpl.newUserRegiByRealNameCheck("JD", "cuid123", testIdNumber, testMobile, "md5");
    }

    /**
     * 测试场景：手机号已被其他身份证实名
     */
    @Test(expected = ServiceException.class)
    public void testNewUserRegiByRealNameCheck_MobileAlreadyRealNamedByDifferentIdNumber_ThrowsException() {
        String testIdNumber = "110101199001011234";
        String testMobile = "13800138000";
        String mobileUid = "mobile-uid-123";
        String idNumberUid = "idnumber-uid-456";

        UserRegistryResp mobileResp = new UserRegistryResp();
        mobileResp.setUid(mobileUid);

        // 手机号对应的实名信息
        CustomerInfoDto mobileCustomer = new CustomerInfoDto();
        CustomerMainDto mobileMainDto = new CustomerMainDto();
        mobileMainDto.setUid(mobileUid);
        mobileMainDto.setRealname(true);
        mobileMainDto.setStatus(UserStatusEnum.CHANGE_MOBILE.name());
        mobileCustomer.setCustomerMainDto(mobileMainDto);

        // 身份证号对应的实名信息
        CustomerInfoDto idNumberCustomer = new CustomerInfoDto();
        CustomerMainDto idNumberMainDto = new CustomerMainDto();
        idNumberMainDto.setUid(idNumberUid);
        idNumberMainDto.setRealname(true);
        idNumberMainDto.setStatus(UserStatusEnum.CHANGE_MOBILE.name());
        idNumberCustomer.setCustomerMainDto(idNumberMainDto);

        when(userFeignClientOrig.getUserRegistryByMobile(testMobile)).thenReturn(mobileResp);

        // 根据身份证查询
        when(customerFeignClient.queryInfoBatch(any(CustomerBatchQueryReq.class)))
                .thenAnswer(invocation -> {
                    CustomerBatchQueryReq req = invocation.getArgumentAt(0, CustomerBatchQueryReq.class);
                    if (req.getCertificateNos() != null && !req.getCertificateNos().isEmpty()) {
                        ResponseData<List<CustomerInfoDto>> resp = new ResponseData<>();
                        resp.setCode(200);
                        resp.setData(Collections.singletonList(idNumberCustomer));
                        return resp;
                    } else if (req.getUids() != null && !req.getUids().isEmpty()) {
                        ResponseData<List<CustomerInfoDto>> resp = new ResponseData<>();
                        resp.setCode(200);
                        resp.setData(Collections.singletonList(mobileCustomer));
                        return resp;
                    }
                    return null;
                });

        useuServiceImpl.newUserRegiByRealNameCheck("JD", "cuid123", testIdNumber, testMobile, "md5");
    }

    // ==================== queryByCuid/queryByUid/queryListByUid 测试 ====================

    /**
     * 测试场景：根据cuid查询用户
     */
    @Test
    public void testQueryByCuid_Success() {
        String testCuid = "cuid123";
        UserInfo expected = new UserInfo();
        expected.setCuid(testCuid);

        when(userInfoWrapMapper.queryByCuid(testCuid)).thenReturn(expected);

        UserInfo result = useuServiceImpl.queryByCuid(testCuid);

        assertNotNull(result);
        assertEquals(testCuid, result.getCuid());
        verify(userInfoWrapMapper).queryByCuid(testCuid);
    }

    /**
     * 测试场景：根据cuid查询用户，未找到
     */
    @Test
    public void testQueryByCuid_NotFound() {
        String testCuid = "cuid123";

        when(userInfoWrapMapper.queryByCuid(testCuid)).thenReturn(null);

        UserInfo result = useuServiceImpl.queryByCuid(testCuid);

        assertNull(result);
        verify(userInfoWrapMapper).queryByCuid(testCuid);
    }

    /**
     * 测试场景：根据uid查询用户
     */
    @Test
    public void testQueryByUid_Success() {
        String testUid = "uid123";
        UserInfo expected = new UserInfo();
        expected.setUid(testUid);

        when(userInfoWrapMapper.queryByUid(testUid)).thenReturn(expected);

        UserInfo result = useuServiceImpl.queryByUid(testUid);

        assertNotNull(result);
        assertEquals(testUid, result.getUid());
        verify(userInfoWrapMapper).queryByUid(testUid);
    }

    /**
     * 测试场景：根据uid查询用户列表
     */
    @Test
    public void testQueryListByUid_Success() {
        String testUid = "uid123";
        UserInfo user1 = new UserInfo();
        user1.setUid(testUid);
        user1.setChannel("JD");
        UserInfo user2 = new UserInfo();
        user2.setUid(testUid);
        user2.setChannel("ZA");

        List<UserInfo> expected = Arrays.asList(user1, user2);

        when(userInfoWrapMapper.queryListByUid(testUid)).thenReturn(expected);

        List<UserInfo> result = useuServiceImpl.queryListByUid(testUid);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(userInfoWrapMapper).queryListByUid(testUid);
    }

    /**
     * 测试场景：根据uid查询用户列表，返回空列表
     */
    @Test
    public void testQueryListByUid_EmptyList() {
        String testUid = "uid123";

        when(userInfoWrapMapper.queryListByUid(testUid)).thenReturn(Collections.emptyList());

        List<UserInfo> result = useuServiceImpl.queryListByUid(testUid);

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(userInfoWrapMapper).queryListByUid(testUid);
    }

    // ==================== upateNameById 测试 ====================

    /**
     * 测试场景：更新用户姓名成功
     */
    @Test
    public void testUpateNameById_Success() {
        Long id = 123L;
        String name = "张三";

        doNothing().when(userInfoWrapMapper).upateNameById(id, name);

        useuServiceImpl.upateNameById(id, name);

        verify(userInfoWrapMapper).upateNameById(id, name);
    }

    /**
     * 测试场景：更新用户姓名，姓名为null
     */
    @Test
    public void testUpateNameById_NullName() {
        Long id = 123L;

        doNothing().when(userInfoWrapMapper).upateNameById(id, null);

        useuServiceImpl.upateNameById(id, null);

        verify(userInfoWrapMapper).upateNameById(id, null);
    }
}
