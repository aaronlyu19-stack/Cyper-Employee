package cn.caijiajia.channelcore.difference.defaults.handle.userinfo;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoResponse;
import cn.caijiajia.channelcore.enums.AccountStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.integration.http.feign.user.UserFeignClient;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.common.user.UserInfoHelper;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.localized.UserApplyLocalService;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.realrisk.common.resp.UserBlockResp;
import cn.caijiajia.realrisk.feignclient.BlockCodeFeignClient;
import cn.caijiajia.user.common.resp.UserVo;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * QueryUserInfoHandlerService 单元测试
 *
 * @author liuchenglong
 * @date 2025-11-05
 */
public class QueryUserInfoHandlerServiceTest {

    @InjectMocks
    private QueryUserInfoHandlerService handler;

    @Mock
    private IUserService userService;

    @Mock
    private UserApplyLocalService userApplyLocalService;

    @Mock
    private ICreditQueryService creditQueryService;

    @Mock
    private LoanDelegator loanDelegator;

    @Mock
    private BlockCodeFeignClient blockCodeFeignClient;

    @Mock
    private UserFeignClient userFeignClient;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private UserInfoHelper userInfoHelper;

    private static final String TEST_CUID = "test_cuid_123";
    private static final String TEST_UID = "test_uid_123";
    private static final String TEST_CHANNEL = "TEST_CHANNEL";
    private static final String TEST_APPLY_NO = "APPLY_123";
    private static final String TEST_SERIAL = "SERIAL_123";

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        // 模拟静态方法获取渠道
        HttpReqContextLocal.creation();
        Map<String, Object> args = new HashMap<>();
        args.put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, TEST_CHANNEL);
        HttpReqContextLocal.getArgs().putAll(args);
    }

    /**
     * 测试场景：用户不存在
     * 预期：抛出 USER_NOT_EXIST 异常
     */
    @Test
    public void testHandle_UserNotExist_ThrowsException() {
        // Given
        QueryUserInfoRequest request = buildRequest();
        when(userService.queryByCuidAndChannel(TEST_CUID, TEST_CHANNEL)).thenReturn(null);

        // When & Then
        ServiceException exception = assertThrows(ServiceException.class, () -> handler.handle(request));

        assertEquals(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(), exception.getErrorCode());
        assertEquals(ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg(), exception.getErrorMessage());
    }

    /**
     * 测试场景：授信申请不存在
     * 预期：抛出 CREDIT_NOT_EXIST 异常
     */
    @Test
    public void testHandle_CreditNotExist_ThrowsException() {
        // Given
        QueryUserInfoRequest request = buildRequest();
        UserInfo userInfo = buildUserInfo();

        when(userService.queryByCuidAndChannel(TEST_CUID, TEST_CHANNEL)).thenReturn(userInfo);
        when(userApplyLocalService.getUserApply(TEST_CUID, TEST_CHANNEL, TEST_APPLY_NO)).thenReturn(null);

        // When & Then
        ServiceException exception = assertThrows(ServiceException.class, () -> handler.handle(request));

        assertEquals(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode(), exception.getErrorCode());
        assertEquals(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getMsg(), exception.getErrorMessage());
    }

    /**
     * 测试场景：授信查询失败
     * 预期：抛出 CREDIT_NOT_PASS 异常
     */
    @Test
    public void testHandle_CreditQueryFailed_ThrowsException() {
        // Given
        QueryUserInfoRequest request = buildRequest();
        UserInfo userInfo = buildUserInfo();
        UserApply userApply = buildUserApply();
        QueryCreditResponse creditResponse = buildQueryCreditResponse();
        creditResponse.setResult("FAILED");

        when(userService.queryByCuidAndChannel(TEST_CUID, TEST_CHANNEL)).thenReturn(userInfo);
        when(userApplyLocalService.getUserApply(TEST_CUID, TEST_CHANNEL, TEST_APPLY_NO)).thenReturn(userApply);
        when(configsUtil.commonInGray(CommonGraySwitch.CREDIT_QUERY_BY_SERIAL, TEST_CHANNEL, TEST_UID))
                .thenReturn(false);
        when(creditQueryService.creditQuery(TEST_UID, TEST_CHANNEL)).thenReturn(creditResponse);

        // When & Then
        ServiceException exception = assertThrows(ServiceException.class, () -> handler.handle(request));

        assertEquals(ChannelBusinessErrorEnum.CREDIT_NOT_PASS.getCode(), exception.getErrorCode());
        assertEquals(ChannelBusinessErrorEnum.CREDIT_NOT_PASS.getMsg(), exception.getErrorMessage());
    }

    /**
     * 测试场景：正常用户查询，账户状态正常
     * 预期：返回用户信息，账户状态为 NORMAL
     */
    @Test
    public void testHandle_NormalUser_ReturnsNormalStatus() {
        // Given
        QueryUserInfoRequest request = buildRequest();
        UserInfo userInfo = buildUserInfo();
        UserApply userApply = buildUserApply();
        QueryCreditResponse creditResponse = buildQueryCreditResponse();
        StageOrdersResp ordersResp = new StageOrdersResp();
        ordersResp.setOrdersInfoList(Collections.emptyList());
        UserBlockResp blockResp = new UserBlockResp();
        blockResp.setCodeList(Collections.emptyList());
        UserVo userVo = new UserVo();

        when(userService.queryByCuidAndChannel(TEST_CUID, TEST_CHANNEL)).thenReturn(userInfo);
        when(userApplyLocalService.getUserApply(TEST_CUID, TEST_CHANNEL, TEST_APPLY_NO)).thenReturn(userApply);
        when(configsUtil.commonInGray(CommonGraySwitch.CREDIT_QUERY_BY_SERIAL, TEST_CHANNEL, TEST_UID))
                .thenReturn(false);
        when(creditQueryService.creditQuery(TEST_UID, TEST_CHANNEL)).thenReturn(creditResponse);
        when(loanDelegator.getOrdersInfo(TEST_UID, null, null, false)).thenReturn(ordersResp);
        when(blockCodeFeignClient.getUserBlockCodes(TEST_UID)).thenReturn(blockResp);
        when(userFeignClient.getUserInfo(TEST_UID)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);

        // When
        QueryUserInfoResponse response = handler.handle(request);

        // Then
        assertNotNull(response);
        assertEquals(TEST_CUID, response.getUserId());
        assertEquals(TEST_CHANNEL, response.getChannel());
        assertEquals(AccountStatusEnum.NORMAL, response.getAccountStatus());
        assertNotNull(response.getCreditResponse());
    }

    /**
     * 测试场景：用户有逾期订单
     * 预期：返回用户信息，账户状态为 EXCEED
     */
    @Test
    public void testHandle_UserHasExceedOrder_ReturnsExceedStatus() {
        // Given
        QueryUserInfoRequest request = buildRequest();
        UserInfo userInfo = buildUserInfo();
        UserApply userApply = buildUserApply();
        QueryCreditResponse creditResponse = buildQueryCreditResponse();
        StageOrdersResp ordersResp = buildOrdersRespWithExceed();
        UserBlockResp blockResp = new UserBlockResp();
        blockResp.setCodeList(Collections.emptyList());
        UserVo userVo = new UserVo();

        when(userService.queryByCuidAndChannel(TEST_CUID, TEST_CHANNEL)).thenReturn(userInfo);
        when(userApplyLocalService.getUserApply(TEST_CUID, TEST_CHANNEL, TEST_APPLY_NO)).thenReturn(userApply);
        when(configsUtil.commonInGray(CommonGraySwitch.CREDIT_QUERY_BY_SERIAL, TEST_CHANNEL, TEST_UID))
                .thenReturn(false);
        when(creditQueryService.creditQuery(TEST_UID, TEST_CHANNEL)).thenReturn(creditResponse);
        when(loanDelegator.getOrdersInfo(TEST_UID, null, null, false)).thenReturn(ordersResp);
        when(blockCodeFeignClient.getUserBlockCodes(TEST_UID)).thenReturn(blockResp);
        when(userFeignClient.getUserInfo(TEST_UID)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);

        // When
        QueryUserInfoResponse response = handler.handle(request);

        // Then
        assertNotNull(response);
        assertEquals(AccountStatusEnum.EXCEED, response.getAccountStatus());
    }

    /**
     * 测试场景：用户被管制
     * 预期：返回用户信息，账户状态为 BLOCKED
     */
    @Test
    public void testHandle_UserBlocked_ReturnsBlockedStatus() {
        // Given
        QueryUserInfoRequest request = buildRequest();
        UserInfo userInfo = buildUserInfo();
        UserApply userApply = buildUserApply();
        QueryCreditResponse creditResponse = buildQueryCreditResponse();
        StageOrdersResp ordersResp = new StageOrdersResp();
        ordersResp.setOrdersInfoList(Collections.emptyList());
        UserBlockResp blockResp = new UserBlockResp();
        blockResp.setCodeList(Lists.newArrayList("BLOCK_CODE_1"));
        UserVo userVo = new UserVo();

        when(userService.queryByCuidAndChannel(TEST_CUID, TEST_CHANNEL)).thenReturn(userInfo);
        when(userApplyLocalService.getUserApply(TEST_CUID, TEST_CHANNEL, TEST_APPLY_NO)).thenReturn(userApply);
        when(configsUtil.commonInGray(CommonGraySwitch.CREDIT_QUERY_BY_SERIAL, TEST_CHANNEL, TEST_UID))
                .thenReturn(false);
        when(creditQueryService.creditQuery(TEST_UID, TEST_CHANNEL)).thenReturn(creditResponse);
        when(loanDelegator.getOrdersInfo(TEST_UID, null, null, false)).thenReturn(ordersResp);
        when(blockCodeFeignClient.getUserBlockCodes(TEST_UID)).thenReturn(blockResp);
        when(userFeignClient.getUserInfo(TEST_UID)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);

        // When
        QueryUserInfoResponse response = handler.handle(request);

        // Then
        assertNotNull(response);
        assertEquals(AccountStatusEnum.BLOCKED, response.getAccountStatus());
    }

    /**
     * 测试场景：账户被冻结
     * 预期：返回用户信息，账户状态为 FROZEN
     */
    @Test
    public void testHandle_AccountFrozen_ReturnsFrozenStatus() {
        // Given
        QueryUserInfoRequest request = buildRequest();
        UserInfo userInfo = buildUserInfo();
        UserApply userApply = buildUserApply();
        QueryCreditResponse creditResponse = buildQueryCreditResponse();
        creditResponse.setAccountStatus(cn.caijiajia.accountbalance.common.constant.AccountStatusEnum.FROZEN.name());
        StageOrdersResp ordersResp = new StageOrdersResp();
        ordersResp.setOrdersInfoList(Collections.emptyList());
        UserBlockResp blockResp = new UserBlockResp();
        blockResp.setCodeList(Collections.emptyList());
        UserVo userVo = new UserVo();

        when(userService.queryByCuidAndChannel(TEST_CUID, TEST_CHANNEL)).thenReturn(userInfo);
        when(userApplyLocalService.getUserApply(TEST_CUID, TEST_CHANNEL, TEST_APPLY_NO)).thenReturn(userApply);
        when(configsUtil.commonInGray(CommonGraySwitch.CREDIT_QUERY_BY_SERIAL, TEST_CHANNEL, TEST_UID))
                .thenReturn(false);
        when(creditQueryService.creditQuery(TEST_UID, TEST_CHANNEL)).thenReturn(creditResponse);
        when(loanDelegator.getOrdersInfo(TEST_UID, null, null, false)).thenReturn(ordersResp);
        when(blockCodeFeignClient.getUserBlockCodes(TEST_UID)).thenReturn(blockResp);
        when(userFeignClient.getUserInfo(TEST_UID)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);

        // When
        QueryUserInfoResponse response = handler.handle(request);

        // Then
        assertNotNull(response);
        assertEquals(AccountStatusEnum.FROZEN, response.getAccountStatus());
    }

    /**
     * 测试场景：用户已注销
     * 预期：返回用户信息，账户状态为 CANCELLATION
     */
    @Test
    public void testHandle_UserCancelled_ReturnsCancellationStatus() {
        // Given
        QueryUserInfoRequest request = buildRequest();
        UserInfo userInfo = buildUserInfo();
        UserApply userApply = buildUserApply();
        QueryCreditResponse creditResponse = buildQueryCreditResponse();
        StageOrdersResp ordersResp = new StageOrdersResp();
        ordersResp.setOrdersInfoList(Collections.emptyList());
        UserBlockResp blockResp = new UserBlockResp();
        blockResp.setCodeList(Collections.emptyList());
        UserVo userVo = new UserVo();

        when(userService.queryByCuidAndChannel(TEST_CUID, TEST_CHANNEL)).thenReturn(userInfo);
        when(userApplyLocalService.getUserApply(TEST_CUID, TEST_CHANNEL, TEST_APPLY_NO)).thenReturn(userApply);
        when(configsUtil.commonInGray(CommonGraySwitch.CREDIT_QUERY_BY_SERIAL, TEST_CHANNEL, TEST_UID))
                .thenReturn(false);
        when(creditQueryService.creditQuery(TEST_UID, TEST_CHANNEL)).thenReturn(creditResponse);
        when(loanDelegator.getOrdersInfo(TEST_UID, null, null, false)).thenReturn(ordersResp);
        when(blockCodeFeignClient.getUserBlockCodes(TEST_UID)).thenReturn(blockResp);
        when(userFeignClient.getUserInfo(TEST_UID)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(true);

        // When
        QueryUserInfoResponse response = handler.handle(request);

        // Then
        assertNotNull(response);
        assertEquals(AccountStatusEnum.CANCELLATION, response.getAccountStatus());
    }

    /**
     * 测试场景：按渠道流水查询授信（灰度开关开启）
     * 预期：调用带流水号的授信查询方法
     */
    @Test
    public void testHandle_CreditQueryBySerial_CallsWithSerial() {
        // Given
        QueryUserInfoRequest request = buildRequest();
        UserInfo userInfo = buildUserInfo();
        UserApply userApply = buildUserApply();
        QueryCreditResponse creditResponse = buildQueryCreditResponse();
        StageOrdersResp ordersResp = new StageOrdersResp();
        ordersResp.setOrdersInfoList(Collections.emptyList());
        UserBlockResp blockResp = new UserBlockResp();
        blockResp.setCodeList(Collections.emptyList());
        UserVo userVo = new UserVo();

        when(userService.queryByCuidAndChannel(TEST_CUID, TEST_CHANNEL)).thenReturn(userInfo);
        when(userApplyLocalService.getUserApply(TEST_CUID, TEST_CHANNEL, TEST_APPLY_NO)).thenReturn(userApply);
        when(configsUtil.commonInGray(CommonGraySwitch.CREDIT_QUERY_BY_SERIAL, TEST_CHANNEL, TEST_UID))
                .thenReturn(true);
        when(creditQueryService.creditQuery(TEST_UID, TEST_CHANNEL, TEST_SERIAL)).thenReturn(creditResponse);
        when(loanDelegator.getOrdersInfo(TEST_UID, null, null, false)).thenReturn(ordersResp);
        when(blockCodeFeignClient.getUserBlockCodes(TEST_UID)).thenReturn(blockResp);
        when(userFeignClient.getUserInfo(TEST_UID)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);

        // When
        QueryUserInfoResponse response = handler.handle(request);

        // Then
        assertNotNull(response);
        verify(creditQueryService).creditQuery(TEST_UID, TEST_CHANNEL, TEST_SERIAL);
        verify(creditQueryService, never()).creditQuery(TEST_UID, TEST_CHANNEL);
    }

    /**
     * 测试场景：查询管制码接口异常
     * 预期：账户状态设置为 BLOCKED
     */
    @Test
    public void testHandle_BlockCodeException_ReturnsBlockedStatus() {
        // Given
        QueryUserInfoRequest request = buildRequest();
        UserInfo userInfo = buildUserInfo();
        UserApply userApply = buildUserApply();
        QueryCreditResponse creditResponse = buildQueryCreditResponse();
        StageOrdersResp ordersResp = new StageOrdersResp();
        ordersResp.setOrdersInfoList(Collections.emptyList());
        UserVo userVo = new UserVo();

        when(userService.queryByCuidAndChannel(TEST_CUID, TEST_CHANNEL)).thenReturn(userInfo);
        when(userApplyLocalService.getUserApply(TEST_CUID, TEST_CHANNEL, TEST_APPLY_NO)).thenReturn(userApply);
        when(configsUtil.commonInGray(CommonGraySwitch.CREDIT_QUERY_BY_SERIAL, TEST_CHANNEL, TEST_UID))
                .thenReturn(false);
        when(creditQueryService.creditQuery(TEST_UID, TEST_CHANNEL)).thenReturn(creditResponse);
        when(loanDelegator.getOrdersInfo(TEST_UID, null, null, false)).thenReturn(ordersResp);
        when(blockCodeFeignClient.getUserBlockCodes(TEST_UID)).thenThrow(new RuntimeException("Block code service error"));
        when(userFeignClient.getUserInfo(TEST_UID)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);

        // When
        QueryUserInfoResponse response = handler.handle(request);

        // Then
        assertNotNull(response);
        assertEquals(AccountStatusEnum.BLOCKED, response.getAccountStatus());
    }

    /**
     * 测试场景：用户系统调用异常
     * 预期：不影响主流程，继续返回结果
     */
    @Test
    public void testHandle_UserServiceException_ContinuesExecution() {
        // Given
        QueryUserInfoRequest request = buildRequest();
        UserInfo userInfo = buildUserInfo();
        UserApply userApply = buildUserApply();
        QueryCreditResponse creditResponse = buildQueryCreditResponse();
        StageOrdersResp ordersResp = new StageOrdersResp();
        ordersResp.setOrdersInfoList(Collections.emptyList());
        UserBlockResp blockResp = new UserBlockResp();
        blockResp.setCodeList(Collections.emptyList());

        when(userService.queryByCuidAndChannel(TEST_CUID, TEST_CHANNEL)).thenReturn(userInfo);
        when(userApplyLocalService.getUserApply(TEST_CUID, TEST_CHANNEL, TEST_APPLY_NO)).thenReturn(userApply);
        when(configsUtil.commonInGray(CommonGraySwitch.CREDIT_QUERY_BY_SERIAL, TEST_CHANNEL, TEST_UID))
                .thenReturn(false);
        when(creditQueryService.creditQuery(TEST_UID, TEST_CHANNEL)).thenReturn(creditResponse);
        when(loanDelegator.getOrdersInfo(TEST_UID, null, null, false)).thenReturn(ordersResp);
        when(blockCodeFeignClient.getUserBlockCodes(TEST_UID)).thenReturn(blockResp);
        when(userFeignClient.getUserInfo(TEST_UID)).thenThrow(new RuntimeException("User service error"));

        // When
        QueryUserInfoResponse response = handler.handle(request);

        // Then
        assertNotNull(response);
        assertEquals(TEST_CUID, response.getUserId());
        // 由于逾期和冻结优先级更高，如果没有这些状态，最终应该是 NORMAL
        assertEquals(AccountStatusEnum.NORMAL, response.getAccountStatus());
    }

    /**
     * 测试场景：状态优先级测试 - 注销状态最高优先级
     * 预期：即使有逾期和管制，最终状态为 CANCELLATION
     */
    @Test
    public void testHandle_StatusPriority_CancellationHighest() {
        // Given
        QueryUserInfoRequest request = buildRequest();
        UserInfo userInfo = buildUserInfo();
        UserApply userApply = buildUserApply();
        QueryCreditResponse creditResponse = buildQueryCreditResponse();
        StageOrdersResp ordersResp = buildOrdersRespWithExceed();
        UserBlockResp blockResp = new UserBlockResp();
        blockResp.setCodeList(Lists.newArrayList("BLOCK_CODE_1"));
        UserVo userVo = new UserVo();

        when(userService.queryByCuidAndChannel(TEST_CUID, TEST_CHANNEL)).thenReturn(userInfo);
        when(userApplyLocalService.getUserApply(TEST_CUID, TEST_CHANNEL, TEST_APPLY_NO)).thenReturn(userApply);
        when(configsUtil.commonInGray(CommonGraySwitch.CREDIT_QUERY_BY_SERIAL, TEST_CHANNEL, TEST_UID))
                .thenReturn(false);
        when(creditQueryService.creditQuery(TEST_UID, TEST_CHANNEL)).thenReturn(creditResponse);
        when(loanDelegator.getOrdersInfo(TEST_UID, null, null, false)).thenReturn(ordersResp);
        when(blockCodeFeignClient.getUserBlockCodes(TEST_UID)).thenReturn(blockResp);
        when(userFeignClient.getUserInfo(TEST_UID)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(true);

        // When
        QueryUserInfoResponse response = handler.handle(request);

        // Then
        assertNotNull(response);
        // 注销状态是最后判断的，会覆盖之前的状态
        assertEquals(AccountStatusEnum.CANCELLATION, response.getAccountStatus());
    }

    // ========== 辅助方法 ==========

    private QueryUserInfoRequest buildRequest() {
        QueryUserInfoRequest request = new QueryUserInfoRequest();
        request.setUserId(TEST_CUID);
        request.setApplyNo(TEST_APPLY_NO);
        return request;
    }

    private UserInfo buildUserInfo() {
        UserInfo userInfo = new UserInfo();
        userInfo.setCuid(TEST_CUID);
        userInfo.setUid(TEST_UID);
        userInfo.setChannel(TEST_CHANNEL);
        return userInfo;
    }

    private UserApply buildUserApply() {
        UserApply userApply = new UserApply();
        userApply.setUid(TEST_UID);
        userApply.setCuid(TEST_CUID);
        userApply.setChannel(TEST_CHANNEL);
        userApply.setSerial(TEST_SERIAL);
        return userApply;
    }

    private QueryCreditResponse buildQueryCreditResponse() {
        QueryCreditResponse response = new QueryCreditResponse();
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        response.setAccountStatus(cn.caijiajia.accountbalance.common.constant.AccountStatusEnum.ACTIVE.name());
        response.setMaxAmount(10000);
        response.setLimit(50000);
        return response;
    }

    private StageOrdersResp buildOrdersRespWithExceed() {
        StageOrdersResp ordersResp = new StageOrdersResp();
        OrdersInfo orderInfo = new OrdersInfo();
        orderInfo.setLendStatus(StageOrderStatus.EXCEED.name());
        orderInfo.setCreatedAt(new Date());
        ordersResp.setOrdersInfoList(Lists.newArrayList(orderInfo));
        return ordersResp;
    }
}