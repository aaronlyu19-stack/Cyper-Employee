package cn.caijiajia.channelcore.test.loancoreapi.handler.lend;

import cn.caijiajia.channelcore.test.loancoreapi.BaseIntegrationTest;
import cn.caijiajia.channelcoreapi.api.ChannelCoreMainApi;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendTrialReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendTrialResp;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.lend.LendCheckResultBO;
import cn.caijiajia.channelcoreapi.integration.lend.impl.HbLendDelegator;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendCheckService;
import cn.caijiajia.channelcoreapi.service.lend.LendTrialService;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import cn.caijiajia.lendengine.feignclient.LendEngineRouteFeignClient;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 借款试算接口集成测试
 *
 * @author liuchenglong
 * @date 2025-02-25 14:43
 */
class LendTrialApiHandlerImplTest extends BaseIntegrationTest {

    @Autowired
    private LendTrialService lendTrialService;
    @Autowired
    private ChannelCoreMainApi channelCoreMainApi;

    @Autowired
    private HbLendDelegator lendDelegator;


    @Test
    void testLendTrialSuccess() {
        // mock 借款校验通过
        mockLendCheckPass();
        // mock 正常借款路由
        mockNormalLendRoute();
        // mock 正常借款试算
        mockNormalLendTrial();
        // mock 正常借款配置
        mockNormalLendConfig();

        GateWayMessageRequest gateWayMessageRequest = loadRequest("lend/lend_trial_param.json");
        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        // Verify the results
        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        LendTrialResp lendTrialResp = JSON.parseObject(responseBody, LendTrialResp.class);
        Assertions.assertNotNull(lendTrialResp);
        Assertions.assertNotNull(lendTrialResp.getCode());
        Assertions.assertEquals(ResponseEnum.SUCCESS.getCode(), lendTrialResp.getCode());
        Assertions.assertEquals(3, lendTrialResp.getTotalStage());
        Assertions.assertEquals(6000, lendTrialResp.getAmount());
        Assertions.assertEquals(6000, lendTrialResp.getPrincipal());
        Assertions.assertEquals(600, lendTrialResp.getFee());
        Assertions.assertEquals(10, lendTrialResp.getWarrantyFee());
        Assertions.assertNotNull(lendTrialResp.getRepayPlanList());
        Assertions.assertEquals(3, lendTrialResp.getRepayPlanList().size());
    }

    @Test
    void testLendCheckError() {
        // mock 借款校验不通过
        final LendCheckService lendCheckService = mock(LendCheckService.class);
        ReflectionTestUtils.setField(lendTrialService, "lendCheckService", lendCheckService);
        when(lendCheckService.lendPreCheck(any())).thenReturn(super.parseObject("lend/lend_check_not_pass_result.json", LendCheckResultBO.class));

        GateWayMessageRequest gateWayMessageRequest = loadRequest("lend/lend_trial_param.json");
        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        // Verify the results
        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        LendTrialResp lendTrialResp = JSON.parseObject(responseBody, LendTrialResp.class);
        Assertions.assertNotNull(lendTrialResp);
        Assertions.assertNotNull(lendTrialResp.getCode());
        Assertions.assertEquals(lendTrialResp.getCode(), ResponseEnum.LEND_TRIAL_CHECK_ERROR.getCode());

    }

    @Test
    void testLendRouteFail() {
        // mock 借款校验通过
        mockLendCheckPass();
        // mock 正常借款配置
        mockNormalLendConfig();

        final LendEngineRouteFeignClient lendEngineRouteFeignClient = mock(LendEngineRouteFeignClient.class);
        ReflectionTestUtils.setField(lendDelegator, "lendEngineRouteFeignClient", lendEngineRouteFeignClient);
        when(lendEngineRouteFeignClient.lendRoute(anyMap())).thenReturn(super.parseObject("lend/lend_route_fail.json", LendRouteV3Resp.class));


        GateWayMessageRequest gateWayMessageRequest = loadRequest("lend/lend_trial_param.json");
        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        // Verify the results
        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        LendTrialResp lendTrialResp = JSON.parseObject(responseBody, LendTrialResp.class);
        Assertions.assertNotNull(lendTrialResp);
        Assertions.assertNotNull(lendTrialResp.getCode());
        Assertions.assertEquals(lendTrialResp.getCode(), ResponseEnum.LEND_TRIAL_ROUTE_ERROR.getCode());
    }

    @Test
    void testLendTrialFail() {
        // mock 借款校验通过
        mockLendCheckPass();
        // mock 正常借款路由
        mockNormalLendRoute();
        // mock 正常借款配置
        mockNormalLendConfig();

        final LendFeignClient lendFeignClient = mock(LendFeignClient.class);
        ReflectionTestUtils.setField(lendDelegator, "lendFeignClient", lendFeignClient);
        when(lendFeignClient.trailLendScheme(any())).thenReturn(super.parseObject("lend/lend_trial_fail.json", LendSchemeTrailResp.class));


        GateWayMessageRequest gateWayMessageRequest = loadRequest("lend/lend_trial_param.json");
        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        // Verify the results
        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        LendTrialResp lendTrialResp = JSON.parseObject(responseBody, LendTrialResp.class);
        Assertions.assertNotNull(lendTrialResp);
        Assertions.assertNotNull(lendTrialResp.getCode());
        Assertions.assertEquals(lendTrialResp.getCode(), ResponseEnum.LEND_TRIAL_ERROR.getCode());

    }


    void mockLendCheckPass() {
        final LendCheckService lendCheckService = mock(LendCheckService.class);
        ReflectionTestUtils.setField(lendTrialService, "lendCheckService", lendCheckService);
        when(lendCheckService.lendPreCheck(any())).thenReturn(super.parseObject("lend/lend_check_pass_result.json", LendCheckResultBO.class));
        when(lendCheckService.checkCouponId(anyString(), anyString(), anyString())).thenReturn(new LendCheckResultBO().setPassCheck(true));
    }

    void mockNormalLendRoute() {
        final LendEngineRouteFeignClient lendEngineRouteFeignClient = mock(LendEngineRouteFeignClient.class);
        ReflectionTestUtils.setField(lendDelegator, "lendEngineRouteFeignClient", lendEngineRouteFeignClient);
        when(lendEngineRouteFeignClient.lendRoute(anyMap())).thenReturn(super.parseObject("lend/lend_route_success.json", LendRouteV3Resp.class));
    }

    void mockNormalLendTrial() {
        final LendFeignClient lendFeignClient = mock(LendFeignClient.class);
        ReflectionTestUtils.setField(lendDelegator, "lendFeignClient", lendFeignClient);
        when(lendFeignClient.trailLendScheme(any())).thenReturn(super.parseObject("lend/lend_trial_success.json", LendSchemeTrailResp.class));
    }

    void mockNormalLendConfig() {
        final ChannelConfigService channelConfigService = mock(ChannelConfigService.class);
        ReflectionTestUtils.setField(lendTrialService, "channelConfigService", channelConfigService);
        when(channelConfigService.getLendConfig(anyString())).thenReturn(super.parseObject("lend/lend_config.json", LendConfig.class));
    }

    GateWayMessageRequest loadRequest(String path) {
        // Setup
        final LendTrialReq lendTrialReq = super.parseObject(path, LendTrialReq.class);
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        String lendTrialReqJson = JSON.toJSONString(lendTrialReq).replace("{% mock 'guid' %}", UUID.randomUUID().toString());
        gateWayMessageRequest.setMessageBody(lendTrialReqJson);
        return gateWayMessageRequest;
    }

}
