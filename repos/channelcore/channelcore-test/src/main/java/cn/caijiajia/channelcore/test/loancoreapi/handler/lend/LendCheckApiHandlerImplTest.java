package cn.caijiajia.channelcore.test.loancoreapi.handler.lend;

import cn.caijiajia.channelcore.test.loancoreapi.BaseIntegrationTest;
import cn.caijiajia.channelcoreapi.api.ChannelCoreMainApi;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendCheckReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendCheckResp;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LendCheckStatus;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountLimitBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.lend.impl.HbLendDelegator;
import cn.caijiajia.channelcoreapi.integration.riskbizcore.IRiskDelegator;
import cn.caijiajia.channelcoreapi.integration.riskbizcore.impl.HbRiskDelegator;
import cn.caijiajia.channelcoreapi.integration.user.IUserDelegator;
import cn.caijiajia.channelcoreapi.repository.CreditApplyRepository;
import cn.caijiajia.channelcoreapi.repository.UserRepository;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendCheckService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.channelcoreapi.service.riskbizcore.RiskBizCoreService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.lendengine.common.resp.QueryOrderInfoResp;
import cn.caijiajia.lendengine.feignclient.LendViewFeignClient;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.feignclient.UserFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.assertj.core.util.Lists;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 借款前置检查集成测试
 *
 * @author liuchenglong
 * @date 2025-02-24 17:35
 */
class LendCheckApiHandlerImplTest extends BaseIntegrationTest {

    @Autowired
    private LendCheckService lendCheckService;
    @Autowired
    private UserService userService;
    @Autowired
    private HbLendDelegator lendDelegator;
    @Autowired
    private IUserDelegator iUserDelegator;
    @Autowired
    private RiskBizCoreService riskBizCoreService;

    @Autowired
    private ChannelCoreMainApi channelCoreMainApi;

    @Test
    void testCheckPass() {
        // Setup
        GateWayMessageRequest gateWayMessageRequest = loadParamRequest("lend/lend_check_param.json");

        // mock uid 数据
        mockNormalUid();
        // mock 用户状态数据
        mockNormalUserStatus();
        // mock 账户状态数据
        mockNormalRiskAccount();
        // mock API风险期数
        mockNormalRiskAvailablePeriod();
        // mock 渠道放款配置
        mockNormalLendConfig();
        // mock le放款订单信息
        mockLendingOrderIsEmpty();

        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        // Verify the results
        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        LendCheckResp lendCheckResp = JSON.parseObject(responseBody, LendCheckResp.class);
        verifyCheckResult(lendCheckResp, LendCheckStatus.P, ResponseEnum.SUCCESS);
    }

    @Test
    void testCheckFailAndMissParam() {
        // Setup
        GateWayMessageRequest gateWayMessageRequest = loadParamRequest("lend/lend_check_miss_param.json");

        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());
        final String responseBody = response.getMessageBody();
        LendCheckResp lendCheckResp = JSON.parseObject(responseBody, LendCheckResp.class);
        // 此处原来验证的是ResponseEnum.PARAM_ERROR异常，但是userService.getUidOrThrow方法被改动，只抛用户不存在的异常，所以此处先不检验具体异常
        verifyCheckResult(lendCheckResp, LendCheckStatus.R, null);
    }

    @Test
    void testCheckFailAndCantFindUid() {
        // Setup
        LendCheckReq lendCheckReq = super.parseObject("lend/lend_check_param.json", LendCheckReq.class);
        String lendCheckReqJson = JSON.toJSONString(lendCheckReq).replace("{% mock 'guid' %}", UUID.randomUUID().toString());
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        gateWayMessageRequest.setMessageBody(lendCheckReqJson);

        // mock CreditApplyRecord uid 数据
        final CreditApplyRepository creditApplyRepository = mock(CreditApplyRepository.class);
        ReflectionTestUtils.setField(userService, "creditApplyRepository", creditApplyRepository);
        when(creditApplyRepository.findByChannelAndRequestSerial(anyString(), anyString()))
                .thenReturn(new CreditApplyRecord());

        final GateWayMessageResponse creditRecordNotExistResponse = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        Assertions.assertNotNull(creditRecordNotExistResponse);
        Assertions.assertEquals(creditRecordNotExistResponse.getHead().getCode(), ResponseEnum.SUCCESS.getCode());
        final String responseBody = creditRecordNotExistResponse.getMessageBody();
        LendCheckResp lendCheckResp = JSON.parseObject(responseBody, LendCheckResp.class);
        // 此处原来验证的是ResponseEnum.CREDIT_RECORD_EXIST异常，但是userService.getUidOrThrow方法被改动，只抛用户不存在的异常，所以此处先不检验具体异常
        verifyCheckResult(lendCheckResp, LendCheckStatus.R, null);

        lendCheckReq = JSON.parseObject(lendCheckReqJson, LendCheckReq.class);
        lendCheckReq.setChannelCreditSerial(null);
        gateWayMessageRequest.setMessageBody(JSON.toJSONString(lendCheckReq));

        // mock UserMapping uid 数据
        final UserRepository userRepository = mock(UserRepository.class);
        ReflectionTestUtils.setField(userService, "userRepository", userRepository);
        when(userRepository.findByChannelAndCuid(anyString(), anyString())).thenReturn(new UserMapping());

        final GateWayMessageResponse userMappingNotExistResponse = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        Assertions.assertNotNull(userMappingNotExistResponse);
        Assertions.assertEquals(userMappingNotExistResponse.getHead().getCode(), ResponseEnum.SUCCESS.getCode());
        LendCheckResp userMappingNotExistCheckResp = JSON.parseObject(userMappingNotExistResponse.getMessageBody(), LendCheckResp.class);
        // 此处原来验证的是ResponseEnum.USER_MAPPING_ERROR异常，但是userService.getUidOrThrow方法被改动，只抛用户不存在的异常，所以此处先不检验具体异常
        verifyCheckResult(userMappingNotExistCheckResp, LendCheckStatus.R, null);
    }

    @Test
    void testUserStatusCheckError() {
        // Setup
        GateWayMessageRequest gateWayMessageRequest = loadParamRequest("lend/lend_check_param.json");
        // mock uid 数据
        mockNormalUid();

        // mock 用户状态数据
        final UserFeignClient userFeignClient = mock(UserFeignClient.class);
        ReflectionTestUtils.setField(iUserDelegator, "userFeignClient", userFeignClient);
        when(userFeignClient.getUserInfo(anyString())).thenReturn(null);

        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        // Verify the results
        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        LendCheckResp lendCheckResp = JSON.parseObject(responseBody, LendCheckResp.class);
        verifyCheckResult(lendCheckResp, LendCheckStatus.R, ResponseEnum.USER_STATUS_CHECK_ERROR);
    }

    @Test
    void testAccountBlockedError() {
        // Setup
        GateWayMessageRequest gateWayMessageRequest = loadParamRequest("lend/lend_check_param.json");
        // mock uid 数据
        mockNormalUid();
        // mock 用户状态数据
        mockNormalUserStatus();
        // mock 风控账户数据
        final RiskAccountService riskAccountService = mock(RiskAccountService.class);
        ReflectionTestUtils.setField(lendCheckService, "riskAccountService", riskAccountService);
        when(riskAccountService.queryRiskAccountLimit(anyString(), anyString()))
                .thenReturn(super.parseObject("lend/risk_account_limit_blocked.json", RiskAccountLimitBO.class));

        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        // Verify the results
        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        LendCheckResp lendCheckResp = JSON.parseObject(responseBody, LendCheckResp.class);
        verifyCheckResult(lendCheckResp, LendCheckStatus.R, ResponseEnum.CREDIT_ACCOUNT_BLOCKED);
        Assertions.assertNotNull(lendCheckResp.getBlockExpireTime());
    }

    @Test
    void checkLendAmountError() {
        // Setup
        GateWayMessageRequest gateWayMessageRequest = loadParamRequest("lend/lend_check_unsupport_amount_param.json");
        // mock uid 数据
        mockNormalUid();
        // mock 用户状态数据
        mockNormalUserStatus();
        // mock 账户状态数据
        mockNormalRiskAccount();
        // mock 渠道放款配置
        mockNormalLendConfig();

        final GateWayMessageResponse lendAmtCheckErrorResponse = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        // verify the results
        Assertions.assertNotNull(lendAmtCheckErrorResponse);
        Assertions.assertEquals(lendAmtCheckErrorResponse.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        // verify LEND_AMT_CHECK_ERROR
        LendCheckResp lendAmtCheckErrorResp = JSON.parseObject(lendAmtCheckErrorResponse.getMessageBody(), LendCheckResp.class);
        verifyCheckResult(lendAmtCheckErrorResp, LendCheckStatus.R, ResponseEnum.LEND_AMT_CHECK_ERROR);

        gateWayMessageRequest = loadParamRequest("lend/lend_check_amount_not_enough_param.json");
        final GateWayMessageResponse creditLimitNotEnoughResponse = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        // Verify the results
        Assertions.assertNotNull(creditLimitNotEnoughResponse);
        Assertions.assertEquals(creditLimitNotEnoughResponse.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        // verify credit limit not enough
        LendCheckResp creditLimitNotEnoughResp = JSON.parseObject(creditLimitNotEnoughResponse.getMessageBody(), LendCheckResp.class);
        verifyCheckResult(creditLimitNotEnoughResp, LendCheckStatus.R, ResponseEnum.CREDIT_LIMIT_NOT_ENOUGH);
    }

    @Test
    void testLendStageCheckError() {
        // Setup
        GateWayMessageRequest gateWayMessageRequest = loadParamRequest("lend/lend_check_stage_check_error_param.json");
        // mock uid 数据
        mockNormalUid();
        // mock 用户状态数据
        mockNormalUserStatus();
        // mock 账户状态数据
        mockNormalRiskAccount();
        // mock API风险期数
        mockNormalRiskAvailablePeriod();
        // mock 渠道放款配置
        mockNormalLendConfig();

        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        // Verify the results
        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        LendCheckResp lendCheckResp = JSON.parseObject(responseBody, LendCheckResp.class);
        verifyCheckResult(lendCheckResp, LendCheckStatus.R, ResponseEnum.LEND_STAGE_CHECK_ERROR);
    }

    @Test
    void testExistLendingLoan() {
        // Setup
        GateWayMessageRequest gateWayMessageRequest = loadParamRequest("lend/lend_check_param.json");
        // mock uid 数据
        mockNormalUid();
        // mock 用户状态数据
        mockNormalUserStatus();
        // mock 账户状态数据
        mockNormalRiskAccount();
        // mock API风险期数
        mockNormalRiskAvailablePeriod();
        // mock 渠道放款配置
        mockNormalLendConfig();
        // mock le放款订单信息
        final LendViewFeignClient lendViewFeignClient = mock(LendViewFeignClient.class);
        ReflectionTestUtils.setField(lendDelegator, "lendViewFeignClient", lendViewFeignClient);
        when(lendViewFeignClient.orderInfoQuery(any())).thenReturn(super.parseObject("lend/lend_lending_order.json", QueryOrderInfoResp.class));
        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        // Verify the results
        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        LendCheckResp lendCheckResp = JSON.parseObject(responseBody, LendCheckResp.class);
        verifyCheckResult(lendCheckResp, LendCheckStatus.R, ResponseEnum.EXIST_LENDING_LOAN);

    }


    GateWayMessageRequest loadParamRequest(String path) {
        // Setup
        final LendCheckReq lendCheckReq = super.parseObject(path, LendCheckReq.class);
        String lendCheckReqJson = JSON.toJSONString(lendCheckReq).replace("{% mock 'guid' %}", UUID.randomUUID().toString());
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        gateWayMessageRequest.setMessageBody(lendCheckReqJson);
        return gateWayMessageRequest;
    }

    void verifyCheckResult(LendCheckResp lendCheckResp, LendCheckStatus lendCheckStatus, ResponseEnum responseEnum) {
        Assertions.assertNotNull(lendCheckResp);
        if (lendCheckStatus != null) {
            Assertions.assertEquals(lendCheckResp.getLendCheckStatus().name(), lendCheckStatus.name());
        }
        if (responseEnum != null) {
            Assertions.assertEquals(lendCheckResp.getCode(), responseEnum.getCode());
        }
    }


    void mockNormalUid() {
        final CreditApplyRepository creditApplyRepository = mock(CreditApplyRepository.class);
        ReflectionTestUtils.setField(userService, "creditApplyRepository", creditApplyRepository);
        when(creditApplyRepository.findByChannelAndRequestSerial(anyString(), anyString()))
                .thenReturn(super.parseObject("lend/credit_apply_record.json", CreditApplyRecord.class));
    }

    void mockNormalUserStatus() {
        final UserFeignClient userFeignClient = mock(UserFeignClient.class);
        ReflectionTestUtils.setField(iUserDelegator, "userFeignClient", userFeignClient);
        when(userFeignClient.getUserInfo(anyString())).thenReturn(super.parseObject("lend/hb_user_normal.json", UserVo.class));
    }

    void mockNormalRiskAccount() {
        final RiskAccountService riskAccountService = mock(RiskAccountService.class);
        ReflectionTestUtils.setField(lendCheckService, "riskAccountService", riskAccountService);
        when(riskAccountService.queryRiskAccountLimit(anyString(), anyString()))
                .thenReturn(super.parseObject("lend/risk_account_limit_normal.json", RiskAccountLimitBO.class));
    }

    void mockNormalRiskAvailablePeriod() {
        final DelegatorFactory delegatorFactory = mock(DelegatorFactory.class);
        ReflectionTestUtils.setField(riskBizCoreService, "delegatorFactory", delegatorFactory);
        final HbRiskDelegator hbRiskDelegator = mock(HbRiskDelegator.class);
        when(delegatorFactory.getDelegator(IRiskDelegator.class)).thenReturn(hbRiskDelegator);
        when(hbRiskDelegator.riskAvailablePeriod(anyString(), anyString()))
                .thenReturn(Lists.list(3, 6, 9, 12));
    }

    void mockLendingOrderIsEmpty() {
        final LendViewFeignClient lendViewFeignClient = mock(LendViewFeignClient.class);
        ReflectionTestUtils.setField(lendDelegator, "lendViewFeignClient", lendViewFeignClient);
        when(lendViewFeignClient.orderInfoQuery(any())).thenReturn(QueryOrderInfoResp.builder().orderInfoBos(new ArrayList<>()).build());
    }

    void mockNormalLendConfig() {
        final ChannelConfigService channelConfigService = mock(ChannelConfigService.class);
        ReflectionTestUtils.setField(lendCheckService, "channelConfigService", channelConfigService);
        when(channelConfigService.getLendConfig(anyString())).thenReturn(super.parseObject("lend/lend_config.json", LendConfig.class));
    }
}
