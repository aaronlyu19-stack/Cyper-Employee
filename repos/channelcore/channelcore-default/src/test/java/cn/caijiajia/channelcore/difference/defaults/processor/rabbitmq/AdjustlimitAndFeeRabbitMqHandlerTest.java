package cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq;

import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.constants.enums.AdjustLimitChangeTypeEnum;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.RabbitTriggerWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.AdjustLimitList;
import cn.caijiajia.channelcore.entity.mqdto.AdjustLimitMsg;
import cn.caijiajia.channelcore.entity.mqdto.AdjustPriceList;
import cn.caijiajia.channelcore.entity.mqdto.AvailableQuotaChangeRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.integration.http.feign.user.UserFeignClient;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.user.UserInfoHelper;
import cn.caijiajia.pricing.common.req.UserPricingInfoReq;
import cn.caijiajia.pricing.common.resp.UserPricingInfoResp;
import cn.caijiajia.pricing.common.vo.UserPricingInfoBo;
import cn.caijiajia.pricing.feignclient.PricingFeignClient;
import cn.caijiajia.realrisk.common.resp.UserBlockResp;
import cn.caijiajia.realrisk.feignclient.BlockCodeFeignClient;
import cn.caijiajia.user.common.resp.UserVo;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * 调额调价消息处理器单元测试
 *
 * @author Claude Code
 * @date 2025-11-05
 */
public class AdjustlimitAndFeeRabbitMqHandlerTest {

    @InjectMocks
    private AdjustlimitAndFeeRabbitMqHandler handler;

    @Mock
    private ChannelcoreProductImpl channelcoreProductImpl;

    @Mock
    private RabbitTriggerWrapMapper rabbitTriggerWrapMapper;

    @Mock
    private PricingFeignClient pricingFeignClient;

    @Mock
    private UserFeignClient userFeignClient;

    @Mock
    private BlockCodeFeignClient blockCodeFeignClient;

    @Mock
    private ICreditQueryService creditQueryService;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private UserInfoHelper userInfoHelper;

    private static final String TEST_UID = "test_uid_123";
    private static final String TEST_CHANNEL = "TEST_CHANNEL";
    private static final String TEST_BIZ_SERIAL_NO = "BIZ_123456";

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试场景：用户列表为空
     * 预期：抛出BizException异常
     */
    @Test(expected = BizException.class)
    public void testHandle_UserListEmpty_ThrowsException() throws Exception {
        // Given
        AdjustLimitMsg request = buildAdjustLimitMsg();
        when(rabbitTriggerWrapMapper.findByUid(TEST_UID)).thenReturn(null);

        // When
        handler.handle(request);

        // Then - 期望抛出异常
    }

    /**
     * 测试场景：用户列表为空集合
     * 预期：抛出BizException异常
     */
    @Test(expected = BizException.class)
    public void testHandle_UserListEmptyCollection_ThrowsException() {
        // Given
        AdjustLimitMsg request = buildAdjustLimitMsg();
        when(rabbitTriggerWrapMapper.findByUid(TEST_UID)).thenReturn(Collections.emptyList());

        // When
        handler.handle(request);

        // Then - 期望抛出异常
    }

    /**
     * 测试场景：用户已注销
     * 预期：直接返回，不处理调额调价消息
     */
    @Test
    public void testHandle_UserCancelled_ReturnsDirectly() throws Exception {
        // Given
        AdjustLimitMsg request = buildAdjustLimitMsg();
        List<UserInfo> userInfoList = buildUserInfoList();
        UserVo userVo = new UserVo();

        when(rabbitTriggerWrapMapper.findByUid(TEST_UID)).thenReturn(userInfoList);
        when(userFeignClient.getUserInfo(TEST_UID)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(true);

        // When
        RabbitMqProcessResponse response = handler.handle(request);

        // Then
        assertNotNull(response);
        verify(userInfoHelper).isUserCancelled(userVo);
        verify(blockCodeFeignClient, never()).getUserBlockCodes(anyString());
        verify(channelcoreProductImpl, never()).sendRouterEventExceedMsg(anyString(), anyString(), any());
    }

    /**
     * 测试场景：用户被管制
     * 预期：直接返回，不处理调额调价消息
     */
    @Test
    public void testHandle_UserBlocked_ReturnsDirectly() throws Exception {
        // Given
        AdjustLimitMsg request = buildAdjustLimitMsg();
        List<UserInfo> userInfoList = buildUserInfoList();
        UserVo userVo = new UserVo();
        UserBlockResp userBlockResp = new UserBlockResp();
        userBlockResp.setCodeList(Lists.newArrayList("BLOCK_CODE_1"));

        when(rabbitTriggerWrapMapper.findByUid(TEST_UID)).thenReturn(userInfoList);
        when(userFeignClient.getUserInfo(TEST_UID)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);
        when(blockCodeFeignClient.getUserBlockCodes(TEST_UID)).thenReturn(userBlockResp);

        // When
        RabbitMqProcessResponse response = handler.handle(request);

        // Then
        assertNotNull(response);
        verify(blockCodeFeignClient).getUserBlockCodes(TEST_UID);
        verify(channelcoreProductImpl, never()).sendRouterEventExceedMsg(anyString(), anyString(), any());
    }

    /**
     * 测试场景：调额上调且可用额度为0
     * 预期：更新用户申请额度，不转发消息
     */
    @Test
    public void testHandle_AdjustLimitUp_AvailableAmountZero_UpdatesLimit() throws Exception {
        // Given
        AdjustLimitMsg request = buildAdjustLimitMsg();
        request.setAdjustLimitList(buildAdjustLimitListWithZeroAmount());

        List<UserInfo> userInfoList = buildUserInfoList();
        UserVo userVo = new UserVo();
        UserBlockResp userBlockResp = new UserBlockResp();
        QueryCreditResponse creditResponse = buildQueryCreditResponseWithZeroAmount();

        when(rabbitTriggerWrapMapper.findByUid(TEST_UID)).thenReturn(userInfoList);
        when(userFeignClient.getUserInfo(TEST_UID)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);
        when(blockCodeFeignClient.getUserBlockCodes(TEST_UID)).thenReturn(userBlockResp);
        when(creditQueryService.creditQuery(TEST_UID, TEST_CHANNEL)).thenReturn(creditResponse);

        // When
        RabbitMqProcessResponse response = handler.handle(request);

        // Then
        assertNotNull(response);
        verify(userApplyWrapMapper).updateByPrimaryKeySelective(any(UserApply.class));
        verify(channelcoreProductImpl, never()).sendRouterEventExceedMsg(anyString(), anyString(), any());
    }

    /**
     * 测试场景：调额上调且可用额度大于0
     * 预期：转发调额消息
     */
    @Test
    public void testHandle_AdjustLimitUp_AvailableAmountPositive_SendsMessage() throws Exception {
        // Given
        AdjustLimitMsg request = buildAdjustLimitMsg();
        request.setAdjustLimitList(buildAdjustLimitListWithPositiveAmount());

        List<UserInfo> userInfoList = buildUserInfoList();
        UserVo userVo = new UserVo();
        UserBlockResp userBlockResp = new UserBlockResp();
        QueryCreditResponse creditResponse = buildQueryCreditResponseWithPositiveAmount();

        when(rabbitTriggerWrapMapper.findByUid(TEST_UID)).thenReturn(userInfoList);
        when(userFeignClient.getUserInfo(TEST_UID)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);
        when(blockCodeFeignClient.getUserBlockCodes(TEST_UID)).thenReturn(userBlockResp);
        when(creditQueryService.creditQuery(TEST_UID, TEST_CHANNEL)).thenReturn(creditResponse);

        // When
        RabbitMqProcessResponse response = handler.handle(request);

        // Then
        assertNotNull(response);
        ArgumentCaptor<AvailableQuotaChangeRabbitMqRequest> captor =
                ArgumentCaptor.forClass(AvailableQuotaChangeRabbitMqRequest.class);
        verify(channelcoreProductImpl).sendRouterEventExceedMsg(
                eq(TEST_CHANNEL),
                eq("channelcore.queue.availableQuota.change"),
                captor.capture()
        );

        AvailableQuotaChangeRabbitMqRequest capturedRequest = captor.getValue();
        assertEquals(TEST_CHANNEL, capturedRequest.getChannel());
        assertEquals(TEST_UID, capturedRequest.getUid());
        assertNotNull(capturedRequest.getAdjustLimitList());
    }

    /**
     * 测试场景：调额下调
     * 预期：直接转发调额消息，不查询额度
     */
    @Test
    public void testHandle_AdjustLimitDown_SendsMessage() throws Exception {
        // Given
        AdjustLimitMsg request = buildAdjustLimitMsg();
        request.setAdjustLimitList(buildAdjustLimitListDown());

        List<UserInfo> userInfoList = buildUserInfoList();
        UserVo userVo = new UserVo();
        UserBlockResp userBlockResp = new UserBlockResp();

        when(rabbitTriggerWrapMapper.findByUid(TEST_UID)).thenReturn(userInfoList);
        when(userFeignClient.getUserInfo(TEST_UID)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);
        when(blockCodeFeignClient.getUserBlockCodes(TEST_UID)).thenReturn(userBlockResp);

        // When
        RabbitMqProcessResponse response = handler.handle(request);

        // Then
        assertNotNull(response);
        verify(creditQueryService, never()).creditQuery(anyString(), anyString());
        verify(channelcoreProductImpl).sendRouterEventExceedMsg(
                eq(TEST_CHANNEL),
                eq("channelcore.queue.availableQuota.change"),
                any(AvailableQuotaChangeRabbitMqRequest.class)
        );
    }

    /**
     * 测试场景：调价上调
     * 预期：查询历史定价并转发调价消息
     */
    @Test
    public void testHandle_AdjustPriceUp_SendsMessage() throws Exception {
        // Given
        AdjustLimitMsg request = buildAdjustLimitMsg();
        request.setAdjustPriceList(buildAdjustPriceListUp());

        List<UserInfo> userInfoList = buildUserInfoList();
        UserVo userVo = new UserVo();
        UserBlockResp userBlockResp = new UserBlockResp();
        UserPricingInfoResp pricingResp = buildUserPricingInfoResp();

        when(rabbitTriggerWrapMapper.findByUid(TEST_UID)).thenReturn(userInfoList);
        when(userFeignClient.getUserInfo(TEST_UID)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);
        when(blockCodeFeignClient.getUserBlockCodes(TEST_UID)).thenReturn(userBlockResp);
        when(pricingFeignClient.queryPricingInfo(any(UserPricingInfoReq.class))).thenReturn(pricingResp);

        // When
        RabbitMqProcessResponse response = handler.handle(request);

        // Then
        assertNotNull(response);
        verify(pricingFeignClient).queryPricingInfo(any(UserPricingInfoReq.class));
        ArgumentCaptor<AvailableQuotaChangeRabbitMqRequest> captor =
                ArgumentCaptor.forClass(AvailableQuotaChangeRabbitMqRequest.class);
        verify(channelcoreProductImpl).sendRouterEventExceedMsg(
                eq(TEST_CHANNEL),
                eq("channelcore.queue.availableQuota.change"),
                captor.capture()
        );

        AvailableQuotaChangeRabbitMqRequest capturedRequest = captor.getValue();
        assertNotNull(capturedRequest.getAdjustPriceList());
    }

    /**
     * 测试场景：调价下调
     * 预期：查询历史定价并转发调价消息
     */
    @Test
    public void testHandle_AdjustPriceDown_SendsMessage() {
        // Given
        AdjustLimitMsg request = buildAdjustLimitMsg();
        request.setAdjustPriceList(buildAdjustPriceListDown());

        List<UserInfo> userInfoList = buildUserInfoList();
        UserVo userVo = new UserVo();
        UserBlockResp userBlockResp = new UserBlockResp();
        UserPricingInfoResp pricingResp = buildUserPricingInfoResp();

        when(rabbitTriggerWrapMapper.findByUid(TEST_UID)).thenReturn(userInfoList);
        when(userFeignClient.getUserInfo(TEST_UID)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);
        when(blockCodeFeignClient.getUserBlockCodes(TEST_UID)).thenReturn(userBlockResp);
        when(pricingFeignClient.queryPricingInfo(any(UserPricingInfoReq.class))).thenReturn(pricingResp);

        // When
        RabbitMqProcessResponse response = handler.handle(request);

        // Then
        assertNotNull(response);
        verify(pricingFeignClient).queryPricingInfo(any(UserPricingInfoReq.class));
        verify(channelcoreProductImpl).sendRouterEventExceedMsg(
                eq(TEST_CHANNEL),
                eq("channelcore.queue.availableQuota.change"),
                any(AvailableQuotaChangeRabbitMqRequest.class)
        );
    }

    /**
     * 测试场景：同时有调额和调价
     * 预期：两条消息都转发
     */
    @Test
    public void testHandle_BothAdjustLimitAndPrice_SendsBothMessages() {
        // Given
        AdjustLimitMsg request = buildAdjustLimitMsg();
        request.setAdjustLimitList(buildAdjustLimitListDown());
        request.setAdjustPriceList(buildAdjustPriceListUp());

        List<UserInfo> userInfoList = buildUserInfoList();
        UserVo userVo = new UserVo();
        UserBlockResp userBlockResp = new UserBlockResp();
        UserPricingInfoResp pricingResp = buildUserPricingInfoResp();

        when(rabbitTriggerWrapMapper.findByUid(TEST_UID)).thenReturn(userInfoList);
        when(userFeignClient.getUserInfo(TEST_UID)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);
        when(blockCodeFeignClient.getUserBlockCodes(TEST_UID)).thenReturn(userBlockResp);
        when(pricingFeignClient.queryPricingInfo(any(UserPricingInfoReq.class))).thenReturn(pricingResp);

        // When
        RabbitMqProcessResponse response = handler.handle(request);

        // Then
        assertNotNull(response);
        verify(channelcoreProductImpl, times(2)).sendRouterEventExceedMsg(
                eq(TEST_CHANNEL),
                eq("channelcore.queue.availableQuota.change"),
                any(AvailableQuotaChangeRabbitMqRequest.class)
        );
    }

    /**
     * 测试场景：调额列表为空
     * 预期：不转发调额消息
     */
    @Test
    public void testHandle_EmptyAdjustLimitList_NoMessage() {
        // Given
        AdjustLimitMsg request = buildAdjustLimitMsg();
        request.setAdjustLimitList(Collections.emptyList());

        List<UserInfo> userInfoList = buildUserInfoList();
        UserVo userVo = new UserVo();
        UserBlockResp userBlockResp = new UserBlockResp();

        when(rabbitTriggerWrapMapper.findByUid(TEST_UID)).thenReturn(userInfoList);
        when(userFeignClient.getUserInfo(TEST_UID)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);
        when(blockCodeFeignClient.getUserBlockCodes(TEST_UID)).thenReturn(userBlockResp);

        // When
        RabbitMqProcessResponse response = handler.handle(request);

        // Then
        assertNotNull(response);
        verify(channelcoreProductImpl, never()).sendRouterEventExceedMsg(anyString(), anyString(), any());
    }

    /**
     * 测试场景：调价列表为空
     * 预期：不转发调价消息
     */
    @Test
    public void testHandle_EmptyAdjustPriceList_NoMessage() {
        // Given
        AdjustLimitMsg request = buildAdjustLimitMsg();
        request.setAdjustPriceList(Collections.emptyList());

        List<UserInfo> userInfoList = buildUserInfoList();
        UserVo userVo = new UserVo();
        UserBlockResp userBlockResp = new UserBlockResp();

        when(rabbitTriggerWrapMapper.findByUid(TEST_UID)).thenReturn(userInfoList);
        when(userFeignClient.getUserInfo(TEST_UID)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);
        when(blockCodeFeignClient.getUserBlockCodes(TEST_UID)).thenReturn(userBlockResp);

        // When
        RabbitMqProcessResponse response = handler.handle(request);

        // Then
        assertNotNull(response);
        verify(channelcoreProductImpl, never()).sendRouterEventExceedMsg(anyString(), anyString(), any());
    }

    /**
     * 测试场景：调额列表中没有匹配的channel
     * 预期：不转发调额消息
     */
    @Test
    public void testHandle_NoMatchingChannelInAdjustLimit_NoMessage() {
        // Given
        AdjustLimitMsg request = buildAdjustLimitMsg();
        request.setAdjustLimitList(buildAdjustLimitListWithDifferentChannel());

        List<UserInfo> userInfoList = buildUserInfoList();
        UserVo userVo = new UserVo();
        UserBlockResp userBlockResp = new UserBlockResp();

        when(rabbitTriggerWrapMapper.findByUid(TEST_UID)).thenReturn(userInfoList);
        when(userFeignClient.getUserInfo(TEST_UID)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);
        when(blockCodeFeignClient.getUserBlockCodes(TEST_UID)).thenReturn(userBlockResp);

        // When
        RabbitMqProcessResponse response = handler.handle(request);

        // Then
        assertNotNull(response);
        verify(channelcoreProductImpl, never()).sendRouterEventExceedMsg(anyString(), anyString(), any());
    }

    /**
     * 测试场景：调价历史接口返回空
     * 预期：仍然转发调价消息，但不设置历史费率
     */
    @Test
    public void testHandle_EmptyPricingHistory_StillSendsMessage() {
        // Given
        AdjustLimitMsg request = buildAdjustLimitMsg();
        request.setAdjustPriceList(buildAdjustPriceListUp());

        List<UserInfo> userInfoList = buildUserInfoList();
        UserVo userVo = new UserVo();
        UserBlockResp userBlockResp = new UserBlockResp();
        UserPricingInfoResp pricingResp = new UserPricingInfoResp();
        pricingResp.setUserPricingInfos(null);

        when(rabbitTriggerWrapMapper.findByUid(TEST_UID)).thenReturn(userInfoList);
        when(userFeignClient.getUserInfo(TEST_UID)).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);
        when(blockCodeFeignClient.getUserBlockCodes(TEST_UID)).thenReturn(userBlockResp);
        when(pricingFeignClient.queryPricingInfo(any(UserPricingInfoReq.class))).thenReturn(pricingResp);

        // When
        RabbitMqProcessResponse response = handler.handle(request);

        // Then
        assertNotNull(response);
        verify(channelcoreProductImpl).sendRouterEventExceedMsg(
                eq(TEST_CHANNEL),
                eq("channelcore.queue.availableQuota.change"),
                any(AvailableQuotaChangeRabbitMqRequest.class)
        );
    }

    /**
     * 测试场景：多个用户信息
     * 预期：处理所有用户
     */
    @Test
    public void testHandle_MultipleUsers_ProcessesAll() {
        // Given
        AdjustLimitMsg request = buildAdjustLimitMsg();
        request.setAdjustLimitList(buildAdjustLimitListForMultipleChannels());

        List<UserInfo> userInfoList = buildMultipleUserInfoList();
        UserVo userVo = new UserVo();
        UserBlockResp userBlockResp = new UserBlockResp();

        when(rabbitTriggerWrapMapper.findByUid(TEST_UID)).thenReturn(userInfoList);
        when(userFeignClient.getUserInfo(anyString())).thenReturn(userVo);
        when(userInfoHelper.isUserCancelled(userVo)).thenReturn(false);
        when(blockCodeFeignClient.getUserBlockCodes(anyString())).thenReturn(userBlockResp);

        // When
        RabbitMqProcessResponse response = handler.handle(request);

        // Then
        assertNotNull(response);
        verify(userFeignClient, times(2)).getUserInfo(anyString());
        verify(channelcoreProductImpl, times(2)).sendRouterEventExceedMsg(
                anyString(),
                eq("channelcore.queue.availableQuota.change"),
                any(AvailableQuotaChangeRabbitMqRequest.class)
        );
    }

    /**
     * 测试场景：验证参数 - 状态不为SUCCESS
     * 预期：抛出BizException
     */
    @Test(expected = BizException.class)
    public void testVerifyParameter_StatusNotSuccess_ThrowsException() {
        // Given
        AdjustLimitMsg request = buildAdjustLimitMsg();
        request.setStatus("FAILED");

        // When
        handler.verifyParameter(request);

        // Then - 期望抛出异常
    }

    /**
     * 测试场景：验证参数 - 状态为SUCCESS
     * 预期：验证通过
     */
    @Test
    public void testVerifyParameter_StatusSuccess_Passes() {
        // Given
        AdjustLimitMsg request = buildAdjustLimitMsg();
        request.setStatus("SUCCESS");

        // When & Then - 不抛出异常
        handler.verifyParameter(request);
    }

    /**
     * 测试场景：验证参数 - 状态为空
     * 预期：验证通过
     */
    @Test
    public void testVerifyParameter_StatusEmpty_Passes() {
        // Given
        AdjustLimitMsg request = buildAdjustLimitMsg();
        request.setStatus("");

        // When & Then - 不抛出异常
        handler.verifyParameter(request);
    }

    // ========== 辅助方法 ==========

    private AdjustLimitMsg buildAdjustLimitMsg() {
        return AdjustLimitMsg.builder()
                .uid(TEST_UID)
                .bizSerialNo(TEST_BIZ_SERIAL_NO)
                .status("SUCCESS")
                .scene("AUTO_ADJUST")
                .build();
    }

    private List<UserInfo> buildUserInfoList() {
        UserInfo userInfo = new UserInfo();
        userInfo.setUid(TEST_UID);
        userInfo.setChannel(TEST_CHANNEL);
        return Lists.newArrayList(userInfo);
    }

    private List<UserInfo> buildMultipleUserInfoList() {
        UserInfo userInfo1 = new UserInfo();
        userInfo1.setUid(TEST_UID);
        userInfo1.setChannel(TEST_CHANNEL);

        UserInfo userInfo2 = new UserInfo();
        userInfo2.setUid(TEST_UID);
        userInfo2.setChannel("TEST_CHANNEL_2");

        return Lists.newArrayList(userInfo1, userInfo2);
    }

    private List<AdjustLimitList> buildAdjustLimitListWithZeroAmount() {
        AdjustLimitList adjustLimit = new AdjustLimitList();
        adjustLimit.setBusinessType("API_ASSET_" + TEST_CHANNEL);
        adjustLimit.setChangeType(AdjustLimitChangeTypeEnum.CHANGE_LIMIT_UP.name());
        adjustLimit.setAdjustReason(Constants.QUOTA_ADJUST_REASON + "_test");
        return Lists.newArrayList(adjustLimit);
    }

    private List<AdjustLimitList> buildAdjustLimitListWithPositiveAmount() {
        AdjustLimitList adjustLimit = new AdjustLimitList();
        adjustLimit.setBusinessType("API_ASSET_" + TEST_CHANNEL);
        adjustLimit.setChangeType(AdjustLimitChangeTypeEnum.CHANGE_LIMIT_UP.name());
        adjustLimit.setAdjustReason(Constants.QUOTA_ADJUST_REASON + "_test");
        return Lists.newArrayList(adjustLimit);
    }

    private List<AdjustLimitList> buildAdjustLimitListDown() {
        AdjustLimitList adjustLimit = new AdjustLimitList();
        adjustLimit.setBusinessType("API_ASSET_" + TEST_CHANNEL);
        adjustLimit.setChangeType("CHANGE_LIMIT_DOWN");
        return Lists.newArrayList(adjustLimit);
    }

    private List<AdjustLimitList> buildAdjustLimitListWithDifferentChannel() {
        AdjustLimitList adjustLimit = new AdjustLimitList();
        adjustLimit.setBusinessType("API_ASSET_DIFFERENT_CHANNEL");
        adjustLimit.setChangeType("CHANGE_LIMIT_UP");
        return Lists.newArrayList(adjustLimit);
    }

    private List<AdjustLimitList> buildAdjustLimitListForMultipleChannels() {
        AdjustLimitList adjustLimit1 = new AdjustLimitList();
        adjustLimit1.setBusinessType("API_ASSET_" + TEST_CHANNEL);
        adjustLimit1.setChangeType("CHANGE_LIMIT_DOWN");

        AdjustLimitList adjustLimit2 = new AdjustLimitList();
        adjustLimit2.setBusinessType("API_ASSET_TEST_CHANNEL_2");
        adjustLimit2.setChangeType("CHANGE_LIMIT_DOWN");

        return Lists.newArrayList(adjustLimit1, adjustLimit2);
    }

    private List<AdjustPriceList> buildAdjustPriceListUp() {
        AdjustPriceList adjustPrice = new AdjustPriceList();
        adjustPrice.setChannel(TEST_CHANNEL);
        adjustPrice.setMsgType("PRICE_UP");
        adjustPrice.setProductCd("PRODUCT_001");
        return Lists.newArrayList(adjustPrice);
    }

    private List<AdjustPriceList> buildAdjustPriceListDown() {
        AdjustPriceList adjustPrice = new AdjustPriceList();
        adjustPrice.setChannel(TEST_CHANNEL);
        adjustPrice.setMsgType("PRICE_DOWN");
        adjustPrice.setProductCd("PRODUCT_001");
        return Lists.newArrayList(adjustPrice);
    }

    private QueryCreditResponse buildQueryCreditResponseWithZeroAmount() {
        QueryCreditResponse response = new QueryCreditResponse();
        response.setMaxAmount(0);
        response.setLimit(50000);
        response.setUserApplyPrimaryId(100L);
        response.setExpiryTime(new Date());
        return response;
    }

    private QueryCreditResponse buildQueryCreditResponseWithPositiveAmount() {
        QueryCreditResponse response = new QueryCreditResponse();
        response.setMaxAmount(10000);
        response.setLimit(50000);
        response.setUserApplyPrimaryId(100L);
        response.setExpiryTime(new Date());
        return response;
    }

    private UserPricingInfoResp buildUserPricingInfoResp() {
        UserPricingInfoResp response = new UserPricingInfoResp();
        UserPricingInfoBo pricingInfo = new UserPricingInfoBo();
        pricingInfo.setPostFeeValue(0.0005);
        pricingInfo.setPreFeeValue(0.001);
        pricingInfo.setProductCd("PRODUCT_001");
        response.setUserPricingInfos(Lists.newArrayList(pricingInfo));
        return response;
    }
}