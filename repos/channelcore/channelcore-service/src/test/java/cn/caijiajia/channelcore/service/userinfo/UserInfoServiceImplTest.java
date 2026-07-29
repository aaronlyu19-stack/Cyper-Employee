package cn.caijiajia.channelcore.service.userinfo;

import cn.caijiajia.channelcore.integration.http.feign.customercenter.CustomerCenterDelegator;
import cn.caijiajia.channelcore.integration.http.feign.user.UserDelegator;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.productbase.common.resp.UserInfoResp;
import cn.caijiajia.productbase.common.resp.UserProductInfoResp;
import cn.caijiajia.productbase.common.resp.user.ApiUserDetailResp;
import cn.caijiajia.user.common.resp.UserVo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * UserInfoServiceImpl 单元测试
 *
 * @author wangtaotao
 */
public class UserInfoServiceImplTest {

    private static final String TEST_UID = "test-uid-123";
    private static final String TEST_CHANNEL = "RD_VIVO";
    private static final String TEST_NAME = "张三";
    private static final String TEST_MOBILE = "13800138000";
    private static final String TEST_ID_CARD = "110101199001011234";
    @InjectMocks
    private UserInfoServiceImpl userInfoService;
    @Mock
    private IUserService userService;
    @Mock
    private UserDelegator userDelegator;
    @Mock
    private CustomerCenterDelegator customerCenterDelegator;
    @Mock
    private ConfigsUtil configsUtil;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试 getUserProductInfo - 正常场景
     */
    @Test
    public void testGetUserProductInfo_Success() {
        // Given: 准备测试数据
        cn.caijiajia.channelcore.dal.mybatis.model.proce.UserProductInfoResp mockUserProductInfo =
            new cn.caijiajia.channelcore.dal.mybatis.model.proce.UserProductInfoResp();
        mockUserProductInfo.setUid(TEST_UID);
        mockUserProductInfo.setChannel(TEST_CHANNEL);
        mockUserProductInfo.setMobile(TEST_MOBILE);

        when(userService.getUserProductInfo(TEST_UID)).thenReturn(mockUserProductInfo);

        // When: 执行测试
        UserProductInfoResp result = userInfoService.getUserProductInfo(TEST_UID);

        // Then: 验证结果
        assertNotNull("返回结果不应为null", result);
        assertEquals("UID应该匹配", TEST_UID, result.getUid());
        assertEquals("渠道应该匹配", TEST_CHANNEL, result.getChannel());
        verify(userService, times(1)).getUserProductInfo(TEST_UID);
    }

    /**
     * 测试 getUserProductInfo - 用户不存在
     */
    @Test
    public void testGetUserProductInfo_UserNotFound() {
        // Given: 模拟用户不存在
        when(userService.getUserProductInfo(TEST_UID)).thenReturn(null);

        // When: 执行测试
        UserProductInfoResp result = userInfoService.getUserProductInfo(TEST_UID);

        // Then: 验证结果
        assertNull("用户不存在时应返回null", result);
        verify(userService, times(1)).getUserProductInfo(TEST_UID);
    }

    /**
     * 测试 getUserInfo - 正常场景 (API渠道)
     */
    @Test
    public void testGetUserInfo_ApiChannel() {
        // Given: 准备测试数据
        UserVo mockUserVo = new UserVo();
        mockUserVo.setUid(TEST_UID);
        mockUserVo.setFromAppName(TEST_CHANNEL);
        mockUserVo.setMobile(TEST_MOBILE);

        when(userDelegator.getUserInfo(TEST_UID)).thenReturn(mockUserVo);
        when(configsUtil.checkIsApi(TEST_CHANNEL)).thenReturn(true);

        // When: 执行测试
        UserInfoResp result = userInfoService.getUserInfo(TEST_UID);

        // Then: 验证结果
        assertNotNull("返回结果不应为null", result);
        assertEquals("UID应该匹配", TEST_UID, result.getUid());
        assertTrue("API渠道标识应为true", result.getIsApi());
        verify(userDelegator, times(1)).getUserInfo(TEST_UID);
        verify(configsUtil, times(1)).checkIsApi(TEST_CHANNEL);
    }

    /**
     * 测试 getUserInfo - 非API渠道
     */
    @Test
    public void testGetUserInfo_NonApiChannel() {
        // Given: 准备测试数据
        UserVo mockUserVo = new UserVo();
        mockUserVo.setUid(TEST_UID);
        mockUserVo.setFromAppName("H5_CHANNEL");

        when(userDelegator.getUserInfo(TEST_UID)).thenReturn(mockUserVo);
        when(configsUtil.checkIsApi("H5_CHANNEL")).thenReturn(false);

        // When: 执行测试
        UserInfoResp result = userInfoService.getUserInfo(TEST_UID);

        // Then: 验证结果
        assertNotNull("返回结果不应为null", result);
        assertEquals("UID应该匹配", TEST_UID, result.getUid());
        assertFalse("非API渠道标识应为false", result.getIsApi());
        verify(configsUtil, times(1)).checkIsApi("H5_CHANNEL");
    }

    /**
     * 测试 apiUserDetail - 正常场景 (完整数据)
     */
    @Test
    public void testApiUserDetail_FullData() {
        // Given: 准备用户产品信息
        cn.caijiajia.channelcore.dal.mybatis.model.proce.UserProductInfoResp mockUserProductInfo =
            new cn.caijiajia.channelcore.dal.mybatis.model.proce.UserProductInfoResp();
        mockUserProductInfo.setUid(TEST_UID);
        mockUserProductInfo.setChannel(TEST_CHANNEL);

        when(userService.getUserProductInfo(TEST_UID)).thenReturn(mockUserProductInfo);

        // 准备用户申请信息
        UserApplyInfoResp mockUserApplyInfo = new UserApplyInfoResp();
        mockUserApplyInfo.setUid(TEST_UID);
        mockUserApplyInfo.setName(TEST_NAME);
        mockUserApplyInfo.setMobile(TEST_MOBILE);

        List<UserApplyInfoResp> mockUserApplyInfoList = Collections.singletonList(mockUserApplyInfo);
        when(customerCenterDelegator.getUserApplyInfo(TEST_UID)).thenReturn(mockUserApplyInfoList);

        // When: 执行测试
        String result = userInfoService.apiUserDetail(TEST_UID);

        // Then: 验证结果
        assertNotNull("返回结果不应为null", result);

        ApiUserDetailResp apiUserDetailResp = JSON.parseObject(result, ApiUserDetailResp.class);
        assertNotNull("解析后的对象不应为null", apiUserDetailResp);
        assertEquals("渠道应该匹配", TEST_CHANNEL, apiUserDetailResp.getChannel());

        verify(userService, times(1)).getUserProductInfo(TEST_UID);
        verify(customerCenterDelegator, times(1)).getUserApplyInfo(TEST_UID);
    }

    /**
     * 测试 apiUserDetail - 用户产品信息不存在
     */
    @Test
    public void testApiUserDetail_UserProductInfoNotFound() {
        // Given: 模拟用户产品信息不存在
        when(userService.getUserProductInfo(TEST_UID)).thenReturn(null);

        // When: 执行测试
        String result = userInfoService.apiUserDetail(TEST_UID);

        // Then: 验证结果
        assertNull("用户产品信息不存在时应返回null", result);
        verify(userService, times(1)).getUserProductInfo(TEST_UID);
    }

    /**
     * 测试 apiUserDetail - 用户申请信息为空
     */
    @Test
    public void testApiUserDetail_UserApplyInfoEmpty() {
        // Given: 准备用户产品信息
        cn.caijiajia.channelcore.dal.mybatis.model.proce.UserProductInfoResp mockUserProductInfo =
            new cn.caijiajia.channelcore.dal.mybatis.model.proce.UserProductInfoResp();
        mockUserProductInfo.setUid(TEST_UID);
        mockUserProductInfo.setChannel(TEST_CHANNEL);

        when(userService.getUserProductInfo(TEST_UID)).thenReturn(mockUserProductInfo);
        when(customerCenterDelegator.getUserApplyInfo(TEST_UID)).thenReturn(new ArrayList<>());

        // When: 执行测试
        String result = userInfoService.apiUserDetail(TEST_UID);

        // Then: 验证结果
        assertNotNull("结果不应为null", result);

        ApiUserDetailResp apiUserDetailResp = JSON.parseObject(result, ApiUserDetailResp.class);
        assertNotNull("解析后的对象不应为null", apiUserDetailResp);
        assertEquals("UID应该匹配", TEST_UID, apiUserDetailResp.getUid());
        assertEquals("渠道应该匹配", TEST_CHANNEL, apiUserDetailResp.getChannel());

        verify(customerCenterDelegator, times(1)).getUserApplyInfo(TEST_UID);
    }

    /**
     * 测试 apiUserDetail - 用户申请信息为null
     */
    @Test
    public void testApiUserDetail_UserApplyInfoNull() {
        // Given: 准备用户产品信息
        cn.caijiajia.channelcore.dal.mybatis.model.proce.UserProductInfoResp mockUserProductInfo =
            new cn.caijiajia.channelcore.dal.mybatis.model.proce.UserProductInfoResp();
        mockUserProductInfo.setUid(TEST_UID);
        mockUserProductInfo.setChannel(TEST_CHANNEL);

        when(userService.getUserProductInfo(TEST_UID)).thenReturn(mockUserProductInfo);
        when(customerCenterDelegator.getUserApplyInfo(TEST_UID)).thenReturn(null);

        // When: 执行测试
        String result = userInfoService.apiUserDetail(TEST_UID);

        // Then: 验证结果
        assertNotNull("结果不应为null", result);

        ApiUserDetailResp apiUserDetailResp = JSON.parseObject(result, ApiUserDetailResp.class);
        assertEquals("UID应该匹配", TEST_UID, apiUserDetailResp.getUid());
        assertEquals("渠道应该匹配", TEST_CHANNEL, apiUserDetailResp.getChannel());
    }

    /**
     * 测试 getUserProductInfo - 数据库异常
     */
    @Test(expected = RuntimeException.class)
    public void testGetUserProductInfo_DatabaseException() {
        // Given: 模拟数据库异常
        when(userService.getUserProductInfo(TEST_UID))
            .thenThrow(new RuntimeException("Database connection error"));

        // When & Then: 执行测试，期望抛出异常
        userInfoService.getUserProductInfo(TEST_UID);
    }

    /**
     * 测试 getUserInfo - delegator异常
     */
    @Test(expected = RuntimeException.class)
    public void testGetUserInfo_DelegatorException() {
        // Given: 模拟delegator异常
        when(userDelegator.getUserInfo(TEST_UID))
            .thenThrow(new RuntimeException("Feign client error"));

        // When & Then: 执行测试，期望抛出异常
        userInfoService.getUserInfo(TEST_UID);
    }

    /**
     * 测试 apiUserDetail - 多个用户申请信息（取第一个）
     */
    @Test
    public void testApiUserDetail_MultipleUserApplyInfo() {
        // Given: 准备用户产品信息
        cn.caijiajia.channelcore.dal.mybatis.model.proce.UserProductInfoResp mockUserProductInfo =
            new cn.caijiajia.channelcore.dal.mybatis.model.proce.UserProductInfoResp();
        mockUserProductInfo.setUid(TEST_UID);
        mockUserProductInfo.setChannel(TEST_CHANNEL);

        when(userService.getUserProductInfo(TEST_UID)).thenReturn(mockUserProductInfo);

        // 准备多个用户申请信息
        UserApplyInfoResp mockUserApplyInfo1 = new UserApplyInfoResp();
        mockUserApplyInfo1.setUid(TEST_UID);
        mockUserApplyInfo1.setName("张三");
        mockUserApplyInfo1.setMobile(TEST_MOBILE);

        UserApplyInfoResp mockUserApplyInfo2 = new UserApplyInfoResp();
        mockUserApplyInfo2.setUid(TEST_UID);
        mockUserApplyInfo2.setName("李四");
        mockUserApplyInfo2.setMobile("13900139000");

        List<UserApplyInfoResp> mockUserApplyInfoList = new ArrayList<>();
        mockUserApplyInfoList.add(mockUserApplyInfo1);
        mockUserApplyInfoList.add(mockUserApplyInfo2);

        when(customerCenterDelegator.getUserApplyInfo(TEST_UID)).thenReturn(mockUserApplyInfoList);

        // When: 执行测试
        String result = userInfoService.apiUserDetail(TEST_UID);

        // Then: 验证结果（应该取第一个）
        assertNotNull("返回结果不应为null", result);
        ApiUserDetailResp apiUserDetailResp = JSON.parseObject(result, ApiUserDetailResp.class);
        assertEquals("渠道应该匹配", TEST_CHANNEL, apiUserDetailResp.getChannel());
    }
}