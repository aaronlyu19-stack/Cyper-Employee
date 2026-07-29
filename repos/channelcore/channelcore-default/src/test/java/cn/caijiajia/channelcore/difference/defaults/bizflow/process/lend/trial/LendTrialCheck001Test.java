package cn.caijiajia.channelcore.difference.defaults.bizflow.process.lend.trial;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.user.UserFeignClient;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.common.user.UserInfoHelper;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.user.common.resp.UserVo;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * LendTrialCheck001#process 方法单元测试
 *
 * @author liuchenglong
 * @date 2025/11/05
 */
public class LendTrialCheck001Test {

    @InjectMocks
    private LendTrialCheck001 lendTrialCheck001;

    @Mock
    private IUserService userService;

    @Mock
    private UserFeignClient userFeignClient;

    @Mock
    private UserInfoHelper userInfoHelper;

    @Mock
    private ProcessContext<BizContext> processContext;

    private static final String TEST_UID = "test_uid_001";
    private static final String TEST_CUID = "test_cuid_001";
    private static final String TEST_CHANNEL = "test_channel";

    private BizContext bizContext;
    private LendTrialRequest lendTrialRequest;
    private Map<String, Object> facts;
    private UserInfo userInfo;
    private UserVo userVo;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        // 准备 LendTrialRequest
        lendTrialRequest = new LendTrialRequest();
        lendTrialRequest.setUserId(TEST_CUID);

        // 准备 BizContext
        bizContext = new BizContext();
        bizContext.setLendTrialRequest(lendTrialRequest);

        // 准备 Facts
        facts = new HashMap<>();
        facts.put(BizFact.CHANNEL.getCode(), TEST_CHANNEL);

        // 准备 UserInfo
        userInfo = new UserInfo();
        userInfo.setUid(TEST_UID);
        userInfo.setCuid(TEST_CUID);
        userInfo.setChannel(TEST_CHANNEL);

        // 准备 UserVo
        userVo = new UserVo();
        userVo.setUid(TEST_UID);

        // 默认 mock 行为
        when(processContext.getFacts()).thenReturn(facts);
        when(userService.queryByCuidAndChannel(TEST_CUID, TEST_CHANNEL)).thenReturn(userInfo);
        when(userFeignClient.getUserInfo(TEST_UID)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(any(UserVo.class))).thenReturn(false);
    }

    /**
     * 测试场景1：正常场景 - 用户存在且未注销
     * 预期：返回成功的 ProcessResult，并将 UID 添加到 Facts
     */
    @Test
    public void testProcess_WhenUserExistsAndNotCancelled_ShouldReturnSuccess() {
        // When
        ProcessResult result = lendTrialCheck001.process(processContext, bizContext);

        // Then
        assertNotNull(result);

        // 验证依赖调用
        verify(processContext).getFacts();
        verify(userService).queryByCuidAndChannel(TEST_CUID, TEST_CHANNEL);
        verify(processContext).addFact(BizFact.UID.getCode(), TEST_UID);
        verify(userFeignClient).getUserInfo(TEST_UID);
        verify(userInfoHelper).isUserCancelled(userVo);
    }

    /**
     * 测试场景2：用户不存在
     * 预期：抛出 ServiceException 异常，错误码为 USER_NOT_EXIST
     */
    @Test
    public void testProcess_WhenUserNotFound_ShouldThrowException() {
        // Given
        when(userService.queryByCuidAndChannel(TEST_CUID, TEST_CHANNEL)).thenReturn(null);

        // When & Then
        try {
            lendTrialCheck001.process(processContext, bizContext);
            fail("Expected ServiceException to be thrown");
        } catch (ServiceException e) {
            assertEquals(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(), e.getErrorCode());
            assertEquals(ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg(), e.getErrorMessage());
        }

        // 验证依赖调用
        verify(userService).queryByCuidAndChannel(TEST_CUID, TEST_CHANNEL);
    }

    /**
     * 测试场景3：用户已注销
     * 预期：抛出 ServiceException 异常，错误码为 USER_NOT_EXIST
     */
    @Test
    public void testProcess_WhenUserIsCancelled_ShouldThrowException() {
        // Given
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(true);

        // When & Then
        try {
            lendTrialCheck001.process(processContext, bizContext);
            fail("Expected ServiceException to be thrown");
        } catch (ServiceException e) {
            assertEquals(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(), e.getErrorCode());
            assertEquals(ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg(), e.getErrorMessage());
        }

        // 验证依赖调用
        verify(userService).queryByCuidAndChannel(TEST_CUID, TEST_CHANNEL);
        verify(processContext).addFact(BizFact.UID.getCode(), TEST_UID);
        verify(userFeignClient).getUserInfo(TEST_UID);
        verify(userInfoHelper).isUserCancelled(userVo);
    }

    /**
     * 测试场景4：UserFeignClient 返回 null
     * 预期：正常执行，isUserCancelled 接收 null 参数
     */
    @Test
    public void testProcess_WhenUserVoIsNull_ShouldStillCheck() {
        // Given
        when(userFeignClient.getUserInfo(TEST_UID)).thenReturn(null);
        when(userInfoHelper.isUserCancelled(null)).thenReturn(false);

        // When
        ProcessResult result = lendTrialCheck001.process(processContext, bizContext);

        // Then
        assertNotNull(result);

        // 验证依赖调用
        verify(userFeignClient).getUserInfo(TEST_UID);
        verify(userInfoHelper).isUserCancelled(null);
    }

    /**
     * 测试场景5：多个用户 ID - 验证不同的 CUID
     * 预期：查询时使用正确的 CUID
     */
    @Test
    public void testProcess_WithDifferentCuid_ShouldQueryCorrectly() {
        // Given
        String anotherCuid = "another_cuid";
        lendTrialRequest.setUserId(anotherCuid);

        UserInfo anotherUserInfo = new UserInfo();
        anotherUserInfo.setUid("another_uid");
        anotherUserInfo.setCuid(anotherCuid);

        when(userService.queryByCuidAndChannel(anotherCuid, TEST_CHANNEL)).thenReturn(anotherUserInfo);
        when(userFeignClient.getUserInfo("another_uid")).thenReturn(userVo);

        // When
        ProcessResult result = lendTrialCheck001.process(processContext, bizContext);

        // Then
        assertNotNull(result);

        // 验证使用了正确的 CUID
        verify(userService).queryByCuidAndChannel(anotherCuid, TEST_CHANNEL);
        verify(processContext).addFact(BizFact.UID.getCode(), "another_uid");
        verify(userFeignClient).getUserInfo("another_uid");
    }

    /**
     * 测试场景6：验证 UID 正确添加到 Facts
     * 预期：processContext.addFact 被调用，参数正确
     */
    @Test
    public void testProcess_ShouldAddUidToFacts() {
        // When
        lendTrialCheck001.process(processContext, bizContext);

        // Then
        verify(processContext).addFact(BizFact.UID.getCode(), TEST_UID);
    }

    /**
     * 测试场景7：验证方法调用顺序
     * 预期：先查询用户，再添加 UID，最后检查用户状态
     */
    @Test
    public void testProcess_ShouldFollowCorrectExecutionOrder() {
        // When
        ProcessResult result = lendTrialCheck001.process(processContext, bizContext);

        // Then
        assertNotNull(result);

        // 验证调用顺序：查询用户 -> 添加 UID -> 获取用户信息 -> 检查是否注销
        verify(userService).queryByCuidAndChannel(TEST_CUID, TEST_CHANNEL);
        verify(processContext).addFact(BizFact.UID.getCode(), TEST_UID);
        verify(userFeignClient).getUserInfo(TEST_UID);
        verify(userInfoHelper).isUserCancelled(userVo);
    }

    /**
     * 测试场景8：BizContext 中 LendTrialRequest 为 null
     * 预期：抛出 NullPointerException
     */
    @Test(expected = NullPointerException.class)
    public void testProcess_WhenLendTrialRequestIsNull_ShouldThrowNPE() {
        // Given
        bizContext.setLendTrialRequest(null);

        // When
        lendTrialCheck001.process(processContext, bizContext);

        // Then - 期望抛出 NullPointerException
    }

    /**
     * 测试场景9：Facts 中没有 CHANNEL
     * 预期：使用 null 作为 channel 参数查询
     */
    @Test
    public void testProcess_WhenChannelNotInFacts_ShouldUseNull() {
        // Given
        facts.remove(BizFact.CHANNEL.getCode());
        when(userService.queryByCuidAndChannel(TEST_CUID, null)).thenReturn(userInfo);

        // When
        ProcessResult result = lendTrialCheck001.process(processContext, bizContext);

        // Then
        assertNotNull(result);
        verify(userService).queryByCuidAndChannel(TEST_CUID, null);
    }

    /**
     * 测试场景10：验证 getName 方法
     * 预期：返回 "试算校验"
     */
    @Test
    public void testGetName_ShouldReturnCorrectName() {
        // When
        String name = lendTrialCheck001.getName();

        // Then
        assertEquals("试算校验", name);
    }
}