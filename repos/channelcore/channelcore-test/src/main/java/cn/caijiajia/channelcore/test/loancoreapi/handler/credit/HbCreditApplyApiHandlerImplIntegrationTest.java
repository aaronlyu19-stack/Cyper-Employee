package cn.caijiajia.channelcore.test.loancoreapi.handler.credit;

import cn.caijiajia.applycenter.common.resp.ApplySubmitRecordResp;
import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.applycenter.feignclient.ApplycenterFeignClient;
import cn.caijiajia.channelcore.test.loancoreapi.BaseIntegrationTest;
import cn.caijiajia.channelcore.test.loancoreapi.util.RandomGeneratorUtils;
import cn.caijiajia.channelcoreapi.api.ChannelCoreMainApi;
import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditApplyReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditApplyResp;
import cn.caijiajia.channelcoreapi.config.*;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.domain.channelgw.ChannelGwProperties;
import cn.caijiajia.channelcoreapi.domain.credit.CreditResultBO;
import cn.caijiajia.channelcoreapi.domain.credit.FaceInfo;
import cn.caijiajia.channelcoreapi.domain.credit.IdentificationInfo;
import cn.caijiajia.channelcoreapi.domain.credit.UserBaseInfo;
import cn.caijiajia.channelcoreapi.integration.applycenter.impl.HbApplyCenterDelegator;
import cn.caijiajia.channelcoreapi.integration.channelgw.impl.HbChannelGwDelegatorImpl;
import cn.caijiajia.channelcoreapi.integration.customercenter.impl.HbCustomerCenterDelegator;
import cn.caijiajia.channelcoreapi.integration.etunnel.feignclient.EtunnelFeignClient;
import cn.caijiajia.channelcoreapi.integration.etunnel.impl.HbEtunnelDelegator;
import cn.caijiajia.channelcoreapi.integration.imagedata.impl.HbImageDataDelegator;
import cn.caijiajia.channelcoreapi.integration.oss.OssDelegator;
import cn.caijiajia.channelcoreapi.integration.riskbizcore.feignclient.AuditApiResp;
import cn.caijiajia.channelcoreapi.integration.riskbizcore.feignclient.RiskBizCoreFeignClient;
import cn.caijiajia.channelcoreapi.integration.riskbizcore.impl.HbRiskDelegator;
import cn.caijiajia.channelcoreapi.integration.user.impl.HbUserDelegator;
import cn.caijiajia.channelcoreapi.api.handler.CreditApplySubmitJob;
import cn.caijiajia.channelcoreapi.processor.access.AccessPrepare;
import cn.caijiajia.channelcoreapi.repository.UserRepository;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import cn.caijiajia.channelcoreapi.service.trackaction.TrackActionUploadService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.util.RandomUtil;
import cn.caijiajia.customercenter.base.resp.CustomerHashDto;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.feignclient.CustomerFeignClient;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.fundgwfeign.send.service.TransmissionSendService;
import cn.caijiajia.imagedata.feignclient.ImagedataFeignClient;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.feignclient.UserFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import com.google.gson.reflect.TypeToken;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2025/3/1.
 */
public class HbCreditApplyApiHandlerImplIntegrationTest extends BaseIntegrationTest {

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
    @Autowired
    private UserService userService;
    @Autowired
    private CreditApplySubmitJob creditApplySubmitJob;
    @Autowired
    private ChannelConfigService channelConfigService;
    @Mock
    private OssDelegator ossDelegator;
    @Autowired
    private HbImageDataDelegator hbImageDataDelegator;
    @Autowired
    private HbApplyCenterDelegator hbApplyCenterDelegator;
    @Autowired
    private HbChannelGwDelegatorImpl hbChannelGwDelegator;
    @Autowired
    private CreditApplyService creditApplyService;

    /**
     * 进件-撞库通过-url下载影像件-风险审核成功
     */
    @Test
    public void testUrlImage() {
        final String messageBody = super.getResource("credit_apply/param_normal.json");
        final CreditApplyReq creditApplyReq = JSON.parseObject(messageBody, CreditApplyReq.class);
        creditApplyReq.setChannelCreditApplySerial(RandomUtil.uuid());
        // mock身份证和手机号
        final UserBaseInfo userBaseInfo = creditApplyReq.getUserBaseInfo();
        userBaseInfo.setIdentificationNo(RandomGeneratorUtils.generateRandomIdNumber());
        userBaseInfo.setMobile(RandomGeneratorUtils.generateRandomPhoneNumber());

        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        gateWayMessageRequest.setMessageBody(JSON.toJSONString(creditApplyReq));
        // mock撞库通过
        this.mockAccessPass();
        // mock进件配置
        final ChannelApiConfigs channelApiConfigs = mock(ChannelApiConfigs.class);
        ReflectionTestUtils.setField(channelConfigService, "channelApiConfigs", channelApiConfigs);
        final CreditConfig creditConfig = JSON.parseObject(super.getResource("credit_apply/config_urlimg.json"), CreditConfig.class);
        ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setCreditConfig(creditConfig);
        Map<String, ChannelConfig> channelConfigMap = Maps.newHashMap();
        channelConfigMap.put(creditApplyReq.getChannel(), channelConfig);
        when(channelApiConfigs.getChannelConfig()).thenReturn(channelConfigMap);
        // mock用户注册
        final UserRepository userRepository = mock(UserRepository.class);
        ReflectionTestUtils.setField(userService, "userRepository", userRepository);
        UserMapping userMappingByChannelAndUid = new UserMapping();
        userMappingByChannelAndUid.setCuid(creditApplyReq.getCuid());
        when(userRepository.findByChannelAndUid(any(), any())).thenReturn(userMappingByChannelAndUid);
        // mock影像件推送
        final ImagedataFeignClient imagedataFeignClient = mock(ImagedataFeignClient.class);
        when(imagedataFeignClient.checkPhotoValid(any())).thenReturn(true);
        ReflectionTestUtils.setField(hbImageDataDelegator, "imagedataFeignClient", imagedataFeignClient);
        // mock AC提交成功
        final ApplycenterFeignClient applycenterFeignClient = mock(ApplycenterFeignClient.class);
        when(applycenterFeignClient.channelApply(any())).thenReturn(super.parseObject("credit_apply/resp_applycenter_submit_success.json", ApplyResp.class));
        // mock AC查询风险审核拒绝
        when(applycenterFeignClient.getApplySubmitRecord(any(), any())).thenReturn(super.parseObject("credit_apply/resp_applycenter_query_accept.json", ApplySubmitRecordResp.class));
        ReflectionTestUtils.setField(hbApplyCenterDelegator, "applycenterFeignClient", applycenterFeignClient);
        // mock渠道归因
        final TrackActionUploadService trackActionUploadService = mock(TrackActionUploadService.class);
        ReflectionTestUtils.setField(creditApplyService, "trackActionUploadService", trackActionUploadService);
        // mock 授信结果查询
        final CreditQueryService creditQueryService = mock(CreditQueryService.class);
        CreditResultBO creditResultBO = new CreditResultBO();
        creditResultBO.setCreditStatus(CreditApplyStatus.ACCEPTED);
        when(creditQueryService.queryCreditResult(any(), any(), any())).thenReturn(creditResultBO);
        ReflectionTestUtils.setField(creditApplyService, "creditQueryService", creditQueryService);

        // mock 报文网关通过
        final TransmissionSendService transmissionSendService = mock(TransmissionSendService.class);
        when(transmissionSendService.send(any())).thenReturn(super.parseObject("credit_apply/resp_gw_download_img_success.json", GateWayMessageResponse.class));
        ReflectionTestUtils.setField(hbChannelGwDelegator, "transmissionSendService", transmissionSendService);
        final ChannelGwConfig channelGwConfig = mock(ChannelGwConfig.class);
        when(channelGwConfig.getChannelGwProperties()).thenReturn(new ChannelGwProperties());
        ReflectionTestUtils.setField(hbChannelGwDelegator, "channelGwConfig", channelGwConfig);

        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        final CreditApplyResp creditApplyResp = JSON.parseObject(responseBody, CreditApplyResp.class);
        Assertions.assertNotNull(creditApplyResp);
        Assertions.assertEquals(creditApplyResp.getCode(), ResponseEnum.SUCCESS.getCode());

        // 加载异步任务
//        creditApplySubmitJob.execute("{\"limit\":1}");
    }

    /**
     * 进件-撞库通过-渠道直接传Base64影像件-风险审核失败
     */
    @Test
    public void testBase64Image() {
        final String messageBody = super.getResource("credit_apply/param_normal.json");
        final CreditApplyReq creditApplyReq = JSON.parseObject(messageBody, CreditApplyReq.class);
        creditApplyReq.setChannelCreditApplySerial(RandomUtil.uuid());
        // mock身份证和手机号
        final UserBaseInfo userBaseInfo = creditApplyReq.getUserBaseInfo();
        userBaseInfo.setIdentificationNo(RandomGeneratorUtils.generateRandomIdNumber());
        userBaseInfo.setMobile(RandomGeneratorUtils.generateRandomPhoneNumber());
        // mock身份证照片
        final IdentificationInfo identificationInfo = creditApplyReq.getIdentificationInfo();
        identificationInfo.setIdCardFrontBase64(super.getResource("credit_apply/idcardFrontBase64.txt"));
        identificationInfo.setIdCardBackBase64(super.getResource("credit_apply/idcardBackBase64.txt"));
        // mock人脸照片
        final FaceInfo faceInfo = creditApplyReq.getFaceInfo();
        faceInfo.setFacePhotoBase64(super.getResource("credit_apply/faceBase64.txt"));

        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        gateWayMessageRequest.setMessageBody(JSON.toJSONString(creditApplyReq));
        // mock撞库通过
        this.mockAccessPass();
        // mock进件配置
        final ChannelApiConfigs channelApiConfigs = mock(ChannelApiConfigs.class);
        ReflectionTestUtils.setField(channelConfigService, "channelApiConfigs", channelApiConfigs);
        final CreditConfig creditConfig = JSON.parseObject(super.getResource("credit_apply/config_base64img.json"), CreditConfig.class);
        ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setCreditConfig(creditConfig);
        Map<String, ChannelConfig> channelConfigMap = Maps.newHashMap();
        channelConfigMap.put(creditApplyReq.getChannel(), channelConfig);
        when(channelApiConfigs.getChannelConfig()).thenReturn(channelConfigMap);
        // mock用户注册
        final UserRepository userRepository = mock(UserRepository.class);
        ReflectionTestUtils.setField(userService, "userRepository", userRepository);
        UserMapping userMappingByChannelAndUid = new UserMapping();
        userMappingByChannelAndUid.setCuid(creditApplyReq.getCuid());
        when(userRepository.findByChannelAndUid(any(), any())).thenReturn(userMappingByChannelAndUid);
        // mock影像件推送
        final ImagedataFeignClient imagedataFeignClient = mock(ImagedataFeignClient.class);
        when(imagedataFeignClient.checkPhotoValid(any())).thenReturn(true);
        ReflectionTestUtils.setField(hbImageDataDelegator, "imagedataFeignClient", imagedataFeignClient);
        // mock AC提交成功
        final ApplycenterFeignClient applycenterFeignClient = mock(ApplycenterFeignClient.class);
        when(applycenterFeignClient.channelApply(any())).thenReturn(super.parseObject("credit_apply/resp_applycenter_submit_success.json", ApplyResp.class));
        // mock AC查询风险审核拒绝
        when(applycenterFeignClient.getApplySubmitRecord(any(), any())).thenReturn(super.parseObject("credit_apply/resp_applycenter_query_deined.json", ApplySubmitRecordResp.class));
        ReflectionTestUtils.setField(hbApplyCenterDelegator, "applycenterFeignClient", applycenterFeignClient);
        // mock渠道归因
        final TrackActionUploadService trackActionUploadService = mock(TrackActionUploadService.class);
        ReflectionTestUtils.setField(creditApplyService, "trackActionUploadService", trackActionUploadService);

        // mock 报文网关通过
        final TransmissionSendService transmissionSendService = mock(TransmissionSendService.class);
        when(transmissionSendService.send(any())).thenReturn(super.parseObject("credit_apply/resp_gw_success.json", GateWayMessageResponse.class));
        ReflectionTestUtils.setField(hbChannelGwDelegator, "transmissionSendService", transmissionSendService);
        final ChannelGwConfig channelGwConfig = mock(ChannelGwConfig.class);
        when(channelGwConfig.getChannelGwProperties()).thenReturn(new ChannelGwProperties());
        ReflectionTestUtils.setField(hbChannelGwDelegator, "channelGwConfig", channelGwConfig);

        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        final CreditApplyResp creditApplyResp = JSON.parseObject(responseBody, CreditApplyResp.class);
        Assertions.assertNotNull(creditApplyResp);
        Assertions.assertEquals(creditApplyResp.getCode(), ResponseEnum.SUCCESS.getCode());

        // 加载异步任务
//        creditApplySubmitJob.execute("{\"limit\":1}");
    }

    /**
     * 进件-撞库拒绝
     */
    @Test
    public void testAccessReject() {
        final String messageBody = super.getResource("credit_apply/param_normal.json");
        final CreditApplyReq creditApplyReq = JSON.parseObject(messageBody, CreditApplyReq.class);
        creditApplyReq.setChannelCreditApplySerial(RandomUtil.uuid());
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        gateWayMessageRequest.setMessageBody(JSON.toJSONString(creditApplyReq));

        this.mockAccessReject();

        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        final CreditApplyResp creditApplyResp = JSON.parseObject(responseBody, CreditApplyResp.class);
        Assertions.assertNotNull(creditApplyResp);
        Assertions.assertEquals(creditApplyResp.getCode(), ResponseEnum.CREDIT_ACCESS_RISK_REJECT.getCode());
    }

    /**
     * 进件信息-身份证有效期过期
     */
    @Test
    public void testParamIdCardDateError() {
        final String messageBody = super.getResource("credit_apply/param_idcard_date_error.json");
        final CreditApplyReq creditApplyReq = JSON.parseObject(messageBody, CreditApplyReq.class);
        creditApplyReq.setChannelCreditApplySerial(RandomUtil.uuid());
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        gateWayMessageRequest.setMessageBody(JSON.toJSONString(creditApplyReq));
        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        final CreditApplyResp creditApplyResp = JSON.parseObject(responseBody, CreditApplyResp.class);
        Assertions.assertNotNull(creditApplyResp);
        Assertions.assertEquals(creditApplyResp.getCode(), ResponseEnum.PARAM_ERROR.getCode());
        Assertions.assertEquals(creditApplyResp.getMsg(), "参数异常: 身份证有效期错误");
    }

    /**
     * 进件信息-联系人重复
     */
    @Test
    public void testParamContractError() {
        final String messageBody = super.getResource("credit_apply/param_contract_error.json");
        final CreditApplyReq creditApplyReq = JSON.parseObject(messageBody, CreditApplyReq.class);
        creditApplyReq.setChannelCreditApplySerial(RandomUtil.uuid());
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        gateWayMessageRequest.setMessageBody(JSON.toJSONString(creditApplyReq));
        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        final CreditApplyResp creditApplyResp = JSON.parseObject(responseBody, CreditApplyResp.class);
        Assertions.assertNotNull(creditApplyResp);
        Assertions.assertEquals(creditApplyResp.getCode(), ResponseEnum.PARAM_ERROR.getCode());
        Assertions.assertEquals(creditApplyResp.getMsg(), "参数异常: 联系人信息错误");
    }

    /**
     * 进件信息-渠道请求流水号为空
     */
    @Test
    public void testParamNull() {
        final String messageBody = super.getResource("credit_apply/param_null.json");
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        gateWayMessageRequest.setMessageBody(messageBody);
        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        final CreditApplyResp creditApplyResp = JSON.parseObject(responseBody, CreditApplyResp.class);
        Assertions.assertNotNull(creditApplyResp);
        Assertions.assertEquals(creditApplyResp.getCode(), ResponseEnum.PARAM_ERROR.getCode());
        Assertions.assertEquals(creditApplyResp.getMsg(), "渠道授信流水号不能为空");
    }

    private void mockAccessPass() {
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
    }

    private void mockAccessReject() {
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
    }
}
