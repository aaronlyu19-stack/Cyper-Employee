package cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.BlockCodeRabbitMqRequest;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.difference.RestFulServiceContext;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;
import cn.caijiajia.channelcore.service.difference.lend.IBlockCodeService;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit test for BlockCodeRabbitMqHandler
 *
 * @author Generated Test
 */
public class BlockCodeRabbitMqHandlerTest {

    @InjectMocks
    private BlockCodeRabbitMqHandler blockCodeRabbitMqHandler;

    @Mock
    private IUserService userService;

    @Mock
    private RestFulServiceContext restFulServiceContext;

    @Mock
    private IBlockCodeService blockCodeService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试场景：成功处理管制码消息 - 单个用户单个渠道
     */
    @Test
    public void testHandle_Success_SingleUserSingleChannel() throws ServiceException {
        // Arrange
        String uid = "test-uid-001";
        String channel = "TEST_CHANNEL";

        BlockCodeRabbitMqRequest request = createBlockCodeRequest(uid, "ADD", "BLOCK001");

        UserInfo userInfo = createUserInfo(uid, channel);
        List<UserInfo> userInfoList = Lists.newArrayList(userInfo);

        when(userService.queryListByUid(uid)).thenReturn(userInfoList);
        when(restFulServiceContext.fetchRestFulService(channel, RestFulServices.BLOCK_CODE.getServiceId()))
                .thenReturn(blockCodeService);

        // Act
        RabbitMqProcessResponse response = blockCodeRabbitMqHandler.handle(request);

        // Assert
        assertNotNull(response);
        verify(userService, times(1)).queryListByUid(uid);
        verify(restFulServiceContext, times(1)).fetchRestFulService(channel, RestFulServices.BLOCK_CODE.getServiceId());
        verify(blockCodeService, times(1)).blockCodeNotify(request);
    }

    /**
     * 测试场景：成功处理管制码消息 - 单个用户多个渠道
     */
    @Test
    public void testHandle_Success_SingleUserMultipleChannels() throws ServiceException {
        // Arrange
        String uid = "test-uid-002";
        String channel1 = "CHANNEL_A";
        String channel2 = "CHANNEL_B";

        BlockCodeRabbitMqRequest request = createBlockCodeRequest(uid, "UPDATE", "BLOCK002");

        UserInfo userInfo1 = createUserInfo(uid, channel1);
        UserInfo userInfo2 = createUserInfo(uid, channel2);
        List<UserInfo> userInfoList = Lists.newArrayList(userInfo1, userInfo2);

        IBlockCodeService blockCodeService2 = mock(IBlockCodeService.class);

        when(userService.queryListByUid(uid)).thenReturn(userInfoList);
        when(restFulServiceContext.fetchRestFulService(channel1, RestFulServices.BLOCK_CODE.getServiceId()))
                .thenReturn(blockCodeService);
        when(restFulServiceContext.fetchRestFulService(channel2, RestFulServices.BLOCK_CODE.getServiceId()))
                .thenReturn(blockCodeService2);

        // Act
        RabbitMqProcessResponse response = blockCodeRabbitMqHandler.handle(request);

        // Assert
        assertNotNull(response);
        verify(userService, times(1)).queryListByUid(uid);
        verify(restFulServiceContext, times(1)).fetchRestFulService(channel1, RestFulServices.BLOCK_CODE.getServiceId());
        verify(restFulServiceContext, times(1)).fetchRestFulService(channel2, RestFulServices.BLOCK_CODE.getServiceId());
        verify(blockCodeService, times(1)).blockCodeNotify(request);
        verify(blockCodeService2, times(1)).blockCodeNotify(request);
    }

    /**
     * 测试场景：用户渠道信息为空 - 应该记录警告日志并跳过
     */
    @Test
    public void testHandle_UserWithEmptyChannel() throws ServiceException {
        // Arrange
        String uid = "test-uid-003";

        BlockCodeRabbitMqRequest request = createBlockCodeRequest(uid, "DELETE", "BLOCK003");

        UserInfo userInfoWithEmptyChannel = createUserInfo(uid, "");
        List<UserInfo> userInfoList = Lists.newArrayList(userInfoWithEmptyChannel);

        when(userService.queryListByUid(uid)).thenReturn(userInfoList);

        // Act
        RabbitMqProcessResponse response = blockCodeRabbitMqHandler.handle(request);

        // Assert
        assertNotNull(response);
        verify(userService, times(1)).queryListByUid(uid);
        verify(restFulServiceContext, never()).fetchRestFulService(anyString(), anyString());
        verify(blockCodeService, never()).blockCodeNotify(any());
    }

    /**
     * 测试场景：用户渠道信息为null - 应该记录警告日志并跳过
     */
    @Test
    public void testHandle_UserWithNullChannel() throws ServiceException {
        // Arrange
        String uid = "test-uid-004";

        BlockCodeRabbitMqRequest request = createBlockCodeRequest(uid, "ADD", "BLOCK004");

        UserInfo userInfoWithNullChannel = createUserInfo(uid, null);
        List<UserInfo> userInfoList = Lists.newArrayList(userInfoWithNullChannel);

        when(userService.queryListByUid(uid)).thenReturn(userInfoList);

        // Act
        RabbitMqProcessResponse response = blockCodeRabbitMqHandler.handle(request);

        // Assert
        assertNotNull(response);
        verify(userService, times(1)).queryListByUid(uid);
        verify(restFulServiceContext, never()).fetchRestFulService(anyString(), anyString());
        verify(blockCodeService, never()).blockCodeNotify(any());
    }

    /**
     * 测试场景：部分用户有渠道信息，部分用户无渠道信息
     */
    @Test
    public void testHandle_MixedChannelInfo() throws ServiceException {
        // Arrange
        String uid = "test-uid-005";
        String validChannel = "VALID_CHANNEL";

        BlockCodeRabbitMqRequest request = createBlockCodeRequest(uid, "UPDATE", "BLOCK005");

        UserInfo userInfoWithChannel = createUserInfo(uid, validChannel);
        UserInfo userInfoWithoutChannel1 = createUserInfo(uid, "");
        UserInfo userInfoWithoutChannel2 = createUserInfo(uid, null);

        List<UserInfo> userInfoList = Lists.newArrayList(
                userInfoWithChannel,
                userInfoWithoutChannel1,
                userInfoWithoutChannel2
        );

        when(userService.queryListByUid(uid)).thenReturn(userInfoList);
        when(restFulServiceContext.fetchRestFulService(validChannel, RestFulServices.BLOCK_CODE.getServiceId()))
                .thenReturn(blockCodeService);

        // Act
        RabbitMqProcessResponse response = blockCodeRabbitMqHandler.handle(request);

        // Assert
        assertNotNull(response);
        verify(userService, times(1)).queryListByUid(uid);
        verify(restFulServiceContext, times(1)).fetchRestFulService(validChannel, RestFulServices.BLOCK_CODE.getServiceId());
        verify(blockCodeService, times(1)).blockCodeNotify(request);
    }

    /**
     * 测试场景：RestFulService返回null - 应该跳过不调用blockCodeNotify
     */
    @Test
    public void testHandle_RestFulServiceReturnsNull() throws ServiceException {
        // Arrange
        String uid = "test-uid-006";
        String channel = "NO_SERVICE_CHANNEL";

        BlockCodeRabbitMqRequest request = createBlockCodeRequest(uid, "ADD", "BLOCK006");

        UserInfo userInfo = createUserInfo(uid, channel);
        List<UserInfo> userInfoList = Lists.newArrayList(userInfo);

        when(userService.queryListByUid(uid)).thenReturn(userInfoList);
        when(restFulServiceContext.fetchRestFulService(channel, RestFulServices.BLOCK_CODE.getServiceId()))
                .thenReturn(null);

        // Act
        RabbitMqProcessResponse response = blockCodeRabbitMqHandler.handle(request);

        // Assert
        assertNotNull(response);
        verify(userService, times(1)).queryListByUid(uid);
        verify(restFulServiceContext, times(1)).fetchRestFulService(channel, RestFulServices.BLOCK_CODE.getServiceId());
        verify(blockCodeService, never()).blockCodeNotify(any());
    }

    /**
     * 测试场景：用户列表为空
     */
    @Test
    public void testHandle_EmptyUserList() throws ServiceException {
        // Arrange
        String uid = "test-uid-007";

        BlockCodeRabbitMqRequest request = createBlockCodeRequest(uid, "DELETE", "BLOCK007");

        when(userService.queryListByUid(uid)).thenReturn(new ArrayList<>());

        // Act
        RabbitMqProcessResponse response = blockCodeRabbitMqHandler.handle(request);

        // Assert
        assertNotNull(response);
        verify(userService, times(1)).queryListByUid(uid);
        verify(restFulServiceContext, never()).fetchRestFulService(anyString(), anyString());
        verify(blockCodeService, never()).blockCodeNotify(any());
    }

    /**
     * 测试场景：用户列表为null
     */
    @Test
    public void testHandle_NullUserList() throws ServiceException {
        // Arrange
        String uid = "test-uid-008";

        BlockCodeRabbitMqRequest request = createBlockCodeRequest(uid, "ADD", "BLOCK008");

        when(userService.queryListByUid(uid)).thenReturn(null);

        // Act & Assert - 应该抛出NullPointerException
        try {
            blockCodeRabbitMqHandler.handle(request);
            fail("Should throw NullPointerException when userInfoList is null");
        } catch (NullPointerException e) {
            // Expected exception
            verify(userService, times(1)).queryListByUid(uid);
        }
    }

    /**
     * 测试场景：blockCodeService调用抛出异常
     */
    @Test(expected = ServiceException.class)
    public void testHandle_BlockCodeServiceThrowsException() throws ServiceException {
        // Arrange
        String uid = "test-uid-009";
        String channel = "ERROR_CHANNEL";

        BlockCodeRabbitMqRequest request = createBlockCodeRequest(uid, "UPDATE", "BLOCK009");

        UserInfo userInfo = createUserInfo(uid, channel);
        List<UserInfo> userInfoList = Lists.newArrayList(userInfo);

        when(userService.queryListByUid(uid)).thenReturn(userInfoList);
        when(restFulServiceContext.fetchRestFulService(channel, RestFulServices.BLOCK_CODE.getServiceId()))
                .thenReturn(blockCodeService);
        doThrow(new ServiceException("SVC_ERR", "服务调用失败"))
                .when(blockCodeService).blockCodeNotify(request);

        // Act - 应该抛出ServiceException
        blockCodeRabbitMqHandler.handle(request);
    }

    /**
     * 测试场景：多个渠道，部分渠道调用成功，部分失败
     */
    @Test(expected = ServiceException.class)
    public void testHandle_PartialFailure() throws ServiceException {
        // Arrange
        String uid = "test-uid-010";
        String successChannel = "SUCCESS_CHANNEL";
        String failureChannel = "FAILURE_CHANNEL";

        BlockCodeRabbitMqRequest request = createBlockCodeRequest(uid, "ADD", "BLOCK010");

        UserInfo userInfo1 = createUserInfo(uid, successChannel);
        UserInfo userInfo2 = createUserInfo(uid, failureChannel);
        List<UserInfo> userInfoList = Lists.newArrayList(userInfo1, userInfo2);

        IBlockCodeService blockCodeService2 = mock(IBlockCodeService.class);

        when(userService.queryListByUid(uid)).thenReturn(userInfoList);
        when(restFulServiceContext.fetchRestFulService(successChannel, RestFulServices.BLOCK_CODE.getServiceId()))
                .thenReturn(blockCodeService);
        when(restFulServiceContext.fetchRestFulService(failureChannel, RestFulServices.BLOCK_CODE.getServiceId()))
                .thenReturn(blockCodeService2);

        // First call succeeds, second call fails
        doNothing().when(blockCodeService).blockCodeNotify(request);
        doThrow(new ServiceException("SVC_ERR", "第二个渠道调用失败"))
                .when(blockCodeService2).blockCodeNotify(request);

        // Act - 应该抛出ServiceException
        blockCodeRabbitMqHandler.handle(request);
    }

    /**
     * 测试场景：处理包含所有字段的完整请求
     */
    @Test
    public void testHandle_FullRequest() throws ServiceException {
        // Arrange
        String uid = "test-uid-011";
        String channel = "FULL_CHANNEL";

        BlockCodeRabbitMqRequest request = new BlockCodeRabbitMqRequest();
        request.setUid(uid);
        request.setOperateType("ADD");
        request.setOperateDate(new Date());
        request.setBlockCode("BLOCK011");
        request.setBlockCodeNew("BLOCK011_NEW");
        request.setRemark("测试备注");
        request.setBlockCodeType("TYPE_A");
        request.setBlockReasonCode("REASON_001");

        UserInfo userInfo = createUserInfo(uid, channel);
        List<UserInfo> userInfoList = Lists.newArrayList(userInfo);

        when(userService.queryListByUid(uid)).thenReturn(userInfoList);
        when(restFulServiceContext.fetchRestFulService(channel, RestFulServices.BLOCK_CODE.getServiceId()))
                .thenReturn(blockCodeService);

        // Act
        RabbitMqProcessResponse response = blockCodeRabbitMqHandler.handle(request);

        // Assert
        assertNotNull(response);
        verify(userService, times(1)).queryListByUid(uid);
        verify(restFulServiceContext, times(1)).fetchRestFulService(channel, RestFulServices.BLOCK_CODE.getServiceId());
        verify(blockCodeService, times(1)).blockCodeNotify(request);
    }

    // ==================== Helper Methods ====================

    /**
     * 创建BlockCodeRabbitMqRequest对象
     */
    private BlockCodeRabbitMqRequest createBlockCodeRequest(String uid, String operateType, String blockCode) {
        BlockCodeRabbitMqRequest request = new BlockCodeRabbitMqRequest();
        request.setUid(uid);
        request.setOperateType(operateType);
        request.setBlockCode(blockCode);
        request.setOperateDate(new Date());
        return request;
    }

    /**
     * 创建UserInfo对象
     */
    private UserInfo createUserInfo(String uid, String channel) {
        UserInfo userInfo = new UserInfo();
        userInfo.setUid(uid);
        userInfo.setChannel(channel);
        return userInfo;
    }
}