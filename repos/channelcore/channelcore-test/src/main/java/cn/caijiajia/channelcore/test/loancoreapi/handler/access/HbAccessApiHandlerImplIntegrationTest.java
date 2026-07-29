package cn.caijiajia.channelcore.test.loancoreapi.handler.access;

import cn.caijiajia.channelcore.test.loancoreapi.BaseIntegrationTest;
import cn.caijiajia.channelcoreapi.api.ChannelCoreMainApi;
import cn.caijiajia.channelcoreapi.api.handler.bean.access.AccessReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.access.AccessResp;
import cn.caijiajia.channelcoreapi.config.AccessConfig;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.integration.customercenter.impl.HbCustomerCenterDelegator;
import cn.caijiajia.channelcoreapi.integration.etunnel.feignclient.EtunnelFeignClient;
import cn.caijiajia.channelcoreapi.integration.etunnel.impl.HbEtunnelDelegator;
import cn.caijiajia.channelcoreapi.integration.riskbizcore.feignclient.AuditApiResp;
import cn.caijiajia.channelcoreapi.integration.riskbizcore.feignclient.RiskBizCoreFeignClient;
import cn.caijiajia.channelcoreapi.integration.riskbizcore.impl.HbRiskDelegator;
import cn.caijiajia.channelcoreapi.integration.user.impl.HbUserDelegator;
import cn.caijiajia.channelcoreapi.processor.access.AccessPrepare;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.util.RandomUtil;
import cn.caijiajia.customercenter.base.resp.CustomerHashDto;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.feignclient.CustomerFeignClient;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.feignclient.UserFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import com.google.gson.reflect.TypeToken;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 撞库集成测试
 *
 * @author wangtaotao
 * @date 2025/1/24
 */
public class HbAccessApiHandlerImplIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private ChannelCoreMainApi channelCoreMainApi;
    @Autowired
    private HbRiskDelegator hbRiskDelegator;
    @Autowired
    private AccessPrepare accessPrepare;
    @Autowired
    private HbEtunnelDelegator hbEtunnelDelegator;
    @Autowired
    private HbCustomerCenterDelegator hbCustomerCenterDelegator;
    @Autowired
    private HbUserDelegator hbUserDelegator;

    @Test
    public void testRiskPass() {
        final AccessReq accessReq = super.parseObject("access/param_normal.json", AccessReq.class);
        accessReq.setChannelAccessSerial(RandomUtil.uuid());
        accessReq.setIdNoMd5(RandomUtil.uuid());
        accessReq.setMobileMd5(RandomUtil.uuid());
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        gateWayMessageRequest.setMessageBody(JSON.toJSONString(accessReq));

        // mock 撞库配置
        final ChannelConfigService channelConfigService = mock(ChannelConfigService.class);
        ReflectionTestUtils.setField(accessPrepare, "channelConfigService", channelConfigService);
        when(channelConfigService.getAccessConfig(any())).thenReturn(super.parseObject("access/config_heavy_no_strategy.json", AccessConfig.class));

        // mock mobileMd5 撞库成功
        final EtunnelFeignClient etunnelFeignClient = mock(EtunnelFeignClient.class);
        ReflectionTestUtils.setField(hbEtunnelDelegator, "etunnelFeignClient", etunnelFeignClient);
        final List<Map<String, String>> entunnelSuccess = super.parseObject("access/resp_entunnel_success.json", new TypeToken<List<Map<String, String>>>() {
        }.getType());
        when(etunnelFeignClient.getDecodeData(any(), any(), any())).thenReturn(entunnelSuccess);

        // mock idNoMd5 撞库成功
        final CustomerFeignClient customerFeignClient = mock(CustomerFeignClient.class);
        ReflectionTestUtils.setField(hbCustomerCenterDelegator, "customerFeignClient", customerFeignClient);
        final ResponseData<List<CustomerHashDto>> responseData = super.parseObject("access/config_heavy_no_strategy.json", new TypeToken<ResponseData<List<CustomerHashDto>>>() {
        }.getType());
        when(customerFeignClient.getUserHashByMd5(any(), any())).thenReturn(responseData);

        // mock user
        final UserFeignClient userFeignClient = mock(UserFeignClient.class);
        ReflectionTestUtils.setField(hbUserDelegator, "userFeignClient", userFeignClient);
        when(userFeignClient.getUserInfoByMobile(any())).thenReturn(super.parseObject("access/resp_user_info.json", UserVo.class));

        // mock 风险通过
        final RiskBizCoreFeignClient riskBizCoreFeignClient = mock(RiskBizCoreFeignClient.class);
        ReflectionTestUtils.setField(hbRiskDelegator, "riskbizcoreFeignClient", riskBizCoreFeignClient);
        when(riskBizCoreFeignClient.auditApiAccess(any())).thenReturn(super.parseObject("access/resp_risk_access_pass.json", AuditApiResp.class));

        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        final AccessResp accessResp = JSON.parseObject(responseBody, AccessResp.class);
        Assertions.assertNotNull(accessResp);
        Assertions.assertEquals(accessResp.getCode(), ResponseEnum.SUCCESS.getCode());
        Assertions.assertEquals(accessResp.getMsg(), "撞库通过");
    }

    @Test
    public void testRiskReject() {
        final AccessReq accessReq = super.parseObject("access/param_normal.json", AccessReq.class);
        accessReq.setChannelAccessSerial(RandomUtil.uuid());
        accessReq.setIdNoMd5(RandomUtil.uuid());
        accessReq.setMobileMd5(RandomUtil.uuid());
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        gateWayMessageRequest.setMessageBody(JSON.toJSONString(accessReq));

        // mock 撞库配置
        final ChannelConfigService channelConfigService = mock(ChannelConfigService.class);
        ReflectionTestUtils.setField(accessPrepare, "channelConfigService", channelConfigService);
        when(channelConfigService.getAccessConfig(any())).thenReturn(super.parseObject("access/config_heavy_no_strategy.json", AccessConfig.class));

        // mock mobileMd5 撞库成功
        final EtunnelFeignClient etunnelFeignClient = mock(EtunnelFeignClient.class);
        ReflectionTestUtils.setField(hbEtunnelDelegator, "etunnelFeignClient", etunnelFeignClient);
        final List<Map<String, String>> entunnelSuccess = super.parseObject("access/resp_entunnel_success.json", new TypeToken<List<Map<String, String>>>() {
        }.getType());
        when(etunnelFeignClient.getDecodeData(any(), any(), any())).thenReturn(entunnelSuccess);

        // mock idNoMd5 撞库成功
        final CustomerFeignClient customerFeignClient = mock(CustomerFeignClient.class);
        ReflectionTestUtils.setField(hbCustomerCenterDelegator, "customerFeignClient", customerFeignClient);
        final ResponseData<List<CustomerHashDto>> responseData = super.parseObject("access/config_heavy_no_strategy.json", new TypeToken<ResponseData<List<CustomerHashDto>>>() {
        }.getType());
        when(customerFeignClient.getUserHashByMd5(any(), any())).thenReturn(responseData);

        // mock user
        final UserFeignClient userFeignClient = mock(UserFeignClient.class);
        ReflectionTestUtils.setField(hbUserDelegator, "userFeignClient", userFeignClient);
        when(userFeignClient.getUserInfoByMobile(any())).thenReturn(super.parseObject("access/resp_user_info.json", UserVo.class));

        // mock 风险拒绝
        final RiskBizCoreFeignClient riskBizCoreFeignClient = mock(RiskBizCoreFeignClient.class);
        ReflectionTestUtils.setField(hbRiskDelegator, "riskbizcoreFeignClient", riskBizCoreFeignClient);
        when(riskBizCoreFeignClient.auditApiAccess(any())).thenReturn(super.parseObject("access/resp_risk_access_reject.json", AuditApiResp.class));

        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        final AccessResp accessResp = JSON.parseObject(responseBody, AccessResp.class);
        Assertions.assertNotNull(accessResp);
        Assertions.assertEquals(accessResp.getCode(), ResponseEnum.ACCESS_RISK_CHECK_REJECT.getCode());
        Assertions.assertEquals(accessResp.getMsg(), "撞库风险拒绝");
    }

    @Test
    public void testParamNull() {
        final String messageBody = super.getResource("access/param_null.json");
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        gateWayMessageRequest.setMessageBody(messageBody);
        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        final AccessResp accessResp = JSON.parseObject(responseBody, AccessResp.class);
        Assertions.assertNotNull(accessResp);
        Assertions.assertEquals(accessResp.getCode(), ResponseEnum.PARAM_ERROR.getCode());
        Assertions.assertEquals(accessResp.getMsg(), "撞库流水号不能为空");
    }

    @Test
    public void testParamError() {
        final String messageBody = super.getResource("access/param_error.json");
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        gateWayMessageRequest.setMessageBody(messageBody);
        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        final AccessResp accessResp = JSON.parseObject(responseBody, AccessResp.class);
        Assertions.assertNotNull(accessResp);
        Assertions.assertEquals(accessResp.getCode(), ResponseEnum.PARAM_ERROR.getCode());
        Assertions.assertEquals(accessResp.getMsg(), "idNoMd5和mobileMd5不能同时为空");
    }

}