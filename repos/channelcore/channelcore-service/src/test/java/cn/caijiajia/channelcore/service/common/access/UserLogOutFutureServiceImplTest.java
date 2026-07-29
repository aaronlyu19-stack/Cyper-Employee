package cn.caijiajia.channelcore.service.common.access;

import cn.caijiajia.channelcore.enums.AccessTargetBizFlowEnum;
import cn.caijiajia.channelcore.integration.http.feign.user.UserFeignClient;
import cn.caijiajia.channelcore.service.common.user.UserInfoHelper;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.UserVo;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.Map;

import static cn.caijiajia.channelcore.service.common.access.AccessTargetInterface.*;
import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit test for UserLogOutFutureServiceImpl
 *
 * @author liuchenglong
 */
public class UserLogOutFutureServiceImplTest {

    @InjectMocks
    private UserLogOutFutureServiceImpl userLogOutFutureService;

    @Mock
    private UserFeignClient userFeignClient;

    @Mock
    private UserInfoHelper userInfoHelper;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * TC01: UID参数为null，应该返回 ACCESS_TARGE_DEFAULT
     */
    @Test
    public void testThen_UidIsNull_ReturnsDefault() {
        // Arrange
        Map<String, Object> fact = new HashMap<>();
        fact.put(ACCESS_RUN_ARGUMENT_UID, null);

        // Act
        String result = userLogOutFutureService.then(fact);

        // Assert
        assertEquals(ACCESS_TARGE_DEFAULT, result);
        verify(userFeignClient, never()).getUserInfo(anyString());
        verify(userInfoHelper, never()).isUserCancelled(any(UserVo.class));
    }

    /**
     * TC02: UID参数不存在于Map中，应该返回 ACCESS_TARGE_DEFAULT
     */
    @Test
    public void testThen_UidNotInMap_ReturnsDefault() {
        // Arrange
        Map<String, Object> fact = new HashMap<>();

        // Act
        String result = userLogOutFutureService.then(fact);

        // Assert
        assertEquals(ACCESS_TARGE_DEFAULT, result);
        verify(userFeignClient, never()).getUserInfo(anyString());
        verify(userInfoHelper, never()).isUserCancelled(any(UserVo.class));
    }

    /**
     * TC03: 用户已注销，应该返回 ACCESS_TARGE_FALSE
     */
    @Test
    public void testThen_UserCancelled_ReturnsFalse() {
        // Arrange
        String uid = "testUid123";
        Map<String, Object> fact = new HashMap<>();
        fact.put(ACCESS_RUN_ARGUMENT_UID, uid);

        UserVo userVo = new UserVo();
        userVo.setStatus(Meta.Status.CLOSED);

        when(userFeignClient.getUserInfo(uid)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(true);

        // Act
        String result = userLogOutFutureService.then(fact);

        // Assert
        assertEquals(ACCESS_TARGE_FALSE, result);
        verify(userFeignClient, times(1)).getUserInfo(uid);
        verify(userInfoHelper, times(1)).isUserCancelled(userVo);
    }

    /**
     * TC04: 用户未注销，应该返回 ACCESS_TARGE_TRUE
     */
    @Test
    public void testThen_UserNotCancelled_ReturnsTrue() {
        // Arrange
        String uid = "testUid456";
        Map<String, Object> fact = new HashMap<>();
        fact.put(ACCESS_RUN_ARGUMENT_UID, uid);

        UserVo userVo = new UserVo();
        userVo.setStatus(Meta.Status.NORMAL);

        when(userFeignClient.getUserInfo(uid)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);

        // Act
        String result = userLogOutFutureService.then(fact);

        // Assert
        assertEquals(ACCESS_TARGE_TRUE, result);
        verify(userFeignClient, times(1)).getUserInfo(uid);
        verify(userInfoHelper, times(1)).isUserCancelled(userVo);
    }

    /**
     * TC05: getUserInfo返回null，应该返回 ACCESS_TARGE_TRUE
     */
    @Test
    public void testThen_UserInfoReturnsNull_ReturnsTrue() {
        // Arrange
        String uid = "testUid789";
        Map<String, Object> fact = new HashMap<>();
        fact.put(ACCESS_RUN_ARGUMENT_UID, uid);

        when(userFeignClient.getUserInfo(uid)).thenReturn(null);
        when(userInfoHelper.isUserCancelled(null)).thenReturn(false);

        // Act
        String result = userLogOutFutureService.then(fact);

        // Assert
        assertEquals(ACCESS_TARGE_TRUE, result);
        verify(userFeignClient, times(1)).getUserInfo(uid);
    }

    /**
     * TC06: userFeignClient抛出异常，应该返回 ACCESS_TARGE_TRUE
     */
    @Test
    public void testThen_UserFeignClientThrowsException_ReturnsTrue() {
        // Arrange
        String uid = "testUid999";
        Map<String, Object> fact = new HashMap<>();
        fact.put(ACCESS_RUN_ARGUMENT_UID, uid);

        when(userFeignClient.getUserInfo(uid)).thenThrow(new RuntimeException("Feign client error"));

        // Act
        String result = userLogOutFutureService.then(fact);

        // Assert
        assertEquals(ACCESS_TARGE_TRUE, result);
        verify(userFeignClient, times(1)).getUserInfo(uid);
        verify(userInfoHelper, never()).isUserCancelled(any(UserVo.class));
    }

    /**
     * TC07: userInfoHelper抛出异常，应该返回 ACCESS_TARGE_TRUE
     */
    @Test
    public void testThen_UserInfoHelperThrowsException_ReturnsTrue() {
        // Arrange
        String uid = "testUid888";
        Map<String, Object> fact = new HashMap<>();
        fact.put(ACCESS_RUN_ARGUMENT_UID, uid);

        UserVo userVo = new UserVo();
        userVo.setStatus(Meta.Status.NORMAL);

        when(userFeignClient.getUserInfo(uid)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenThrow(new RuntimeException("Helper error"));

        // Act
        String result = userLogOutFutureService.then(fact);

        // Assert
        assertEquals(ACCESS_TARGE_TRUE, result);
        verify(userFeignClient, times(1)).getUserInfo(uid);
        verify(userInfoHelper, times(1)).isUserCancelled(userVo);
    }

    /**
     * TC08: UID为空字符串，应该正常处理
     */
    @Test
    public void testThen_UidIsEmptyString_CallsUserFeignClient() {
        // Arrange
        String uid = "";
        Map<String, Object> fact = new HashMap<>();
        fact.put(ACCESS_RUN_ARGUMENT_UID, uid);

        UserVo userVo = new UserVo();
        userVo.setStatus(Meta.Status.NORMAL);

        when(userFeignClient.getUserInfo(uid)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);

        // Act
        String result = userLogOutFutureService.then(fact);

        // Assert
        assertEquals(ACCESS_TARGE_TRUE, result);
        verify(userFeignClient, times(1)).getUserInfo(uid);
    }

    /**
     * TC09: UID为Integer类型，应该转换为String正常处理
     */
    @Test
    public void testThen_UidIsInteger_ConvertsToString() {
        // Arrange
        Integer uid = 12345;
        Map<String, Object> fact = new HashMap<>();
        fact.put(ACCESS_RUN_ARGUMENT_UID, uid);

        UserVo userVo = new UserVo();
        userVo.setStatus(Meta.Status.NORMAL);

        when(userFeignClient.getUserInfo("12345")).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);

        // Act
        String result = userLogOutFutureService.then(fact);

        // Assert
        assertEquals(ACCESS_TARGE_TRUE, result);
        verify(userFeignClient, times(1)).getUserInfo("12345");
        verify(userInfoHelper, times(1)).isUserCancelled(userVo);
    }

    /**
     * TC10: 测试getTargeKey方法返回正确的key
     */
    @Test
    public void testGetTargeKey_ReturnsCorrectKey() {
        // Act
        String result = userLogOutFutureService.getTargeKey();

        // Assert
        assertEquals(AccessTargetBizFlowEnum.ACC_RULE_NOT_USER_LOGOUT.getTargetKey(), result);
    }

    /**
     * TC11: 测试when方法始终返回true
     */
    @Test
    public void testWhen_AlwaysReturnsTrue() {
        // Arrange
        Map<String, Object> fact = new HashMap<>();

        // Act
        Boolean result = userLogOutFutureService.when(fact);

        // Assert
        assertEquals(Boolean.TRUE, result);
    }
}