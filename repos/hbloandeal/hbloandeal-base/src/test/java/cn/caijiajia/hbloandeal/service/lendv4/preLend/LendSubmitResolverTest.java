package cn.caijiajia.hbloandeal.service.lendv4.preLend;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.global.ErrorResponse;
import cn.caijiajia.hbloandeal.bo.ConvenientLendConfig;
import cn.caijiajia.hbloandeal.bo.LendV4SupplementControlBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.contants.LendSubmitNextStep;
import cn.caijiajia.hbloandeal.delegator.LendEngineFeignClient;
import cn.caijiajia.hbloandeal.lend.v2.common.AlertInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.ConfirmInfo;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import cn.caijiajia.hbloandeal.lend.v3.MatchErrorCodeMsgInfo;
import cn.caijiajia.hbloandeal.lend.v4.LendLimitCacheBo;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.LogMonitorService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.lendApplet.AppletSupportService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv3.prelend.PreLendManage;
import cn.caijiajia.hbloandeal.service.lendv4.LoanProductCdService;
import cn.caijiajia.hbloandeal.service.lendv4.riskBlock.LendBlockService;
import cn.caijiajia.hbloandeal.service.lendv4.tryLend.TryLendV4Manage;
import cn.caijiajia.hbloandeal.util.LendSupplementGrayUtils;
import cn.caijiajia.lendengine.common.bo.ExecutionItemV2;
import cn.caijiajia.lendengine.common.constant.LendRiskBlockType;
import cn.caijiajia.lendengine.common.resp.LendSubmitResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import com.google.common.collect.Maps;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static cn.caijiajia.hbloandeal.common.constants.CommonConstants.CODE_MSG_TYPE_ALERT;
import static cn.caijiajia.hbloandeal.common.constants.CommonConstants.CODE_MSG_TYPE_CONFIRM;
import static cn.caijiajia.hbloandeal.common.constants.ErrorResponseConstants.CONVENIENT_LEND_LEND_SUBMIT_BLOCK_ERROR_CODE;
import static cn.caijiajia.hbloandeal.common.constants.ErrorResponseConstants.CONVENIENT_LEND_LEND_SUBMIT_SUPPLEMENT_ERROR_CODE;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class LendSubmitResolverTest extends BaseMockTest {

    @InjectMocks
    private LendSubmitResolver lendSubmitResolver;

    @Mock
    private Configs configs;

    @Mock
    private LendEngineFeignClient lendEngineFeignClient;

    @Mock
    private LendV2CacheService lendV2CacheService;

    @Mock
    private LendBlockService lendBlockService;

    @Mock
    private LendSupplementGrayUtils lendSupplementGrayUtils;

    @Mock
    private LendPrepositionRecordService recordService;

    @Mock
    private AppletSupportService appletSupportService;

    @Mock
    private LogMonitorService logMonitorService;

    @Mock
    private TryLendV4Manage tryLendV4Manage;

    @Mock
    private LoanProductCdService loanProductCdService;

    @Mock
    private PreLendManage preLendManage;

    private PreLendV2Req buildMockRequest() {
        return toObject("mockData/PreLendReq.json", PreLendV2Req.class);
    }

    private LendSubmitResp buildLendV4SubmitResp() {
        return toObject("mockData/LendV4SubmitPassResp.json", LendSubmitResp.class);
    }

    @Test
    public void resolveLendProcess() {
        PreLendV2Req req = buildMockRequest();
        when(lendV2CacheService.getAssetBank(Mockito.any())).thenReturn("XIANBANK");
        when(lendV2CacheService.getBizType(Mockito.any())).thenReturn("CASH");
        when(lendV2CacheService.getAssetProductId(Mockito.any())).thenReturn("XIANBANK");
        LendSubmitResp lendSubmitResp = buildLendV4SubmitResp();
        when(lendEngineFeignClient.submitLend(Mockito.any())).thenReturn(lendSubmitResp);
        List<ExecutionItemV2> executionItemV2List = lendSubmitResp.getLendRiskBlockResp().getExecutionItemV2List();
        when(lendBlockService.filterGetRiskItems(Mockito.any())).thenReturn(executionItemV2List);
        when(lendBlockService.isSupportRiskAndBlock(executionItemV2List, "PASS")).thenReturn(true);
        PreLendV2Resp resp = lendSubmitResolver.resolveLendProcess(req);
        Assert.assertEquals(resp.getLendSubmitNextStep(), LendSubmitNextStep.TRANSACTION_CODE);
    }


    @Test
    public void handLendSubmitExceptionForMSXF() {
        String loanLifeToken = UUID.randomUUID().toString();
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setCode(8428);
        HttpClientException httpClientException = new HttpClientException(1001, errorResponse);
        try {
            lendSubmitResolver.handLendSubmitException(BankEnum.MSXF.name(), loanLifeToken, httpClientException, LendSchemeSceneEnum.HOME_PAGE);
        } catch (Exception e) {
            if (e instanceof HttpClientException) {
                Assert.assertEquals(((HttpClientException) e).getErrorResponse().getCode(), 8428);
            }
        }
    }

    @Test
    public void handLendSubmitExceptionTest1() {
        String loanLifeToken = UUID.randomUUID().toString();
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setCode(4357);
        HttpClientException httpClientException = new HttpClientException(1001, errorResponse);
        LendV4SupplementControlBo lendV4SupplementControlBo = new LendV4SupplementControlBo();
        lendV4SupplementControlBo.setLendV4SupportLendSubmitExceptionAlert(1);
        when(configs.getLendV4SupplementControlBo()).thenReturn(lendV4SupplementControlBo);
        Map<String, MatchErrorCodeMsgInfo> errorCodeMessage = Maps.newHashMap();
        MatchErrorCodeMsgInfo matchErrorCodeMsgInfo = new MatchErrorCodeMsgInfo();
        errorCodeMessage.put("5555", matchErrorCodeMsgInfo);
        when(configs.getLendV3ErrorCodeMessage()).thenReturn(errorCodeMessage);
        try {
            lendSubmitResolver.handLendSubmitException(BankEnum.MSXF.name(), loanLifeToken, httpClientException, LendSchemeSceneEnum.HOME_PAGE);
        } catch (Exception e) {
            if (e instanceof HttpClientException) {
                Assert.assertEquals(((HttpClientException) e).getErrorResponse().getCode(), 422);
            }
        }
    }

    @Test
    public void handLendSubmitExceptionTest2() {
        String loanLifeToken = UUID.randomUUID().toString();
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setCode(102014087);
        HttpClientException httpClientException = new HttpClientException(1001, errorResponse);
        LendV4SupplementControlBo lendV4SupplementControlBo = new LendV4SupplementControlBo();
        lendV4SupplementControlBo.setLendV4SupportLendSubmitExceptionAlert(1);
        when(configs.getLendV4SupplementControlBo()).thenReturn(lendV4SupplementControlBo);
        Map<String, MatchErrorCodeMsgInfo> errorCodeMessage = Maps.newHashMap();
        MatchErrorCodeMsgInfo matchErrorCodeMsgInfo = new MatchErrorCodeMsgInfo();
        errorCodeMessage.put("102014087", matchErrorCodeMsgInfo);
        matchErrorCodeMsgInfo.setType(CODE_MSG_TYPE_CONFIRM);
        ConfirmInfo confirmInfo = new ConfirmInfo();
        confirmInfo.setMessage("messageTest");
        confirmInfo.setTitle("titleTest");
        matchErrorCodeMsgInfo.setConfirmInfo(confirmInfo);
        when(configs.getLendV3ErrorCodeMessage()).thenReturn(errorCodeMessage);
        LendLimitCacheBo lendLimitCacheBo = new LendLimitCacheBo();
        lendLimitCacheBo.setAvailableLimit(4357);
        when(lendV2CacheService.queryLendLimitCache(Mockito.any())).thenReturn(lendLimitCacheBo);
        PreLendV2Resp preLendV2Resp = lendSubmitResolver.handLendSubmitException(BankEnum.BQD.name(), loanLifeToken, httpClientException, LendSchemeSceneEnum.HOME_PAGE);
        Assert.assertEquals(preLendV2Resp.getConfirmInfo().getMessage(), "messageTest");
    }


    @Test
    public void handLendSubmitExceptionTest3() {
        String loanLifeToken = UUID.randomUUID().toString();
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setCode(102014087);
        HttpClientException httpClientException = new HttpClientException(1001, errorResponse);
        LendV4SupplementControlBo lendV4SupplementControlBo = new LendV4SupplementControlBo();
        lendV4SupplementControlBo.setLendV4SupportLendSubmitExceptionAlert(1);
        when(configs.getLendV4SupplementControlBo()).thenReturn(lendV4SupplementControlBo);
        Map<String, MatchErrorCodeMsgInfo> errorCodeMessage = Maps.newHashMap();
        MatchErrorCodeMsgInfo matchErrorCodeMsgInfo = new MatchErrorCodeMsgInfo();
        errorCodeMessage.put("102014087", matchErrorCodeMsgInfo);
        matchErrorCodeMsgInfo.setType(CODE_MSG_TYPE_ALERT);
        AlertInfo alertInfo = new AlertInfo();
        alertInfo.setMessage("messageTest");
        alertInfo.setTitle("titleTest");
        matchErrorCodeMsgInfo.setAlertInfo(alertInfo);
        when(configs.getLendV3ErrorCodeMessage()).thenReturn(errorCodeMessage);
        PreLendV2Resp preLendV2Resp = lendSubmitResolver.handLendSubmitException(BankEnum.BQD.name(), loanLifeToken, httpClientException, LendSchemeSceneEnum.HOME_PAGE);
        Assert.assertEquals(preLendV2Resp.getBlockAlertInfo().getMessage(), "messageTest");
    }

    @Test
    public void handLendSubmitExceptionTest4() {
        String loanLifeToken = UUID.randomUUID().toString();
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setCode(102014087);
        CjjServerException httpClientException = new CjjServerException(422, "error");
        try {
            lendSubmitResolver.handLendSubmitException(BankEnum.BQD.name(), loanLifeToken, httpClientException, LendSchemeSceneEnum.HOME_PAGE);
        } catch (Exception e) {
            if (e instanceof HttpClientException) {
                Assert.assertEquals(((HttpClientException) e).getErrorResponse().getCode(), 422);
            }
        }
    }

    @Test
    public void convenientSubmitCheck() {
        PreLendV2Req req = buildMockRequest();
        req.setScene(null);
        PreLendV2Resp blockResp = new PreLendV2Resp();
        PreLendV2Resp preLendV2RespNull = lendSubmitResolver.convenientSubmitCheck(req, blockResp);
        Assert.assertNull(preLendV2RespNull);

        req.setScene(LendSchemeSceneEnum.CALLBOX);
        PreLendV2Resp preLendV2ResCallBox = lendSubmitResolver.convenientSubmitCheck(req, blockResp);
        Assert.assertNull(preLendV2ResCallBox);

        req.setScene(LendSchemeSceneEnum.HOME_PAGE);
        PreLendV2Resp preLendV2BlockNull = lendSubmitResolver.convenientSubmitCheck(req, null);
        Assert.assertNull(preLendV2BlockNull);

        blockResp.setLendSubmitNextStep(LendSubmitNextStep.NEXT_STEP_BLOCK_ALERT_TOOLTIP);
        ConvenientLendConfig convenientLendConfig = new ConvenientLendConfig();
        when(configs.getConvenientLendInfo()).thenReturn(convenientLendConfig);
        ConfirmInfo confirmInfo = ConfirmInfo.builder().message("messageTest").build();
        when(preLendManage.buildConvenientConfirm(Mockito.any())).thenReturn(confirmInfo);
        doNothing().when(logMonitorService).metricsLogJson(Mockito.any());
        PreLendV2Resp preLendV2BlockBlock = lendSubmitResolver.convenientSubmitCheck(req, blockResp);
        Assert.assertEquals(CONVENIENT_LEND_LEND_SUBMIT_BLOCK_ERROR_CODE, preLendV2BlockBlock.getReasonCode());

        blockResp.setLendSubmitNextStep(LendSubmitNextStep.OPEN_ACCOUNT);
        PreLendV2Resp preLendV2BlockAlert = lendSubmitResolver.convenientSubmitCheck(req, blockResp);
        Assert.assertEquals(CONVENIENT_LEND_LEND_SUBMIT_SUPPLEMENT_ERROR_CODE, preLendV2BlockAlert.getReasonCode());

        when(preLendManage.buildConvenientConfirm(Mockito.any())).thenReturn(null);
        PreLendV2Resp preLendV2BlockNul = lendSubmitResolver.convenientSubmitCheck(req, blockResp);
        Assert.assertNull(preLendV2BlockNul);
    }

    @Test
    public void dealAppletPostContactRiskBlock() {
        LendSubmitResp.LendRiskBlockRespForLendSubmit lendRiskBlockResp = new LendSubmitResp.LendRiskBlockRespForLendSubmit();
        PreLendV2Req preLendV2Req = new PreLendV2Req();
        preLendV2Req.setUid("UID");
        preLendV2Req.setLoanLifeToken(UUID.randomUUID().toString());
        when(appletSupportService.isHitGray()).thenReturn(true);
        List<ExecutionItemV2> executionItemV2List = Lists.newArrayList();
        ExecutionItemV2 executionItemV2 = new ExecutionItemV2();
        executionItemV2.setCode(BlockSupplementInfoType.CONTACT_INFO.name());
        executionItemV2List.add(executionItemV2);
        when(lendSupplementGrayUtils.getLendV4SupportPostBlock()).thenReturn(0);
        // 场景一
        Map<String, Object> result = lendSubmitResolver.dealAppletPostContactRiskBlock(lendRiskBlockResp, preLendV2Req, executionItemV2List, LendRiskBlockType.BLOCK.name());
        Assert.assertNull(result.get("resp"));

        // 场景二
        when(lendSupplementGrayUtils.getLendV4SupportPostBlock()).thenReturn(1);
        PreLendV2Resp preLendV2Resp = new PreLendV2Resp();
        when(lendBlockService.dealPostForceBlock(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(preLendV2Resp);
        Map<String, Object> result2 = lendSubmitResolver.dealAppletPostContactRiskBlock(lendRiskBlockResp, preLendV2Req, executionItemV2List, LendRiskBlockType.BLOCK.name());
        Assert.assertNotNull(result2.get("resp"));

        // 场景三
        Map<String, Object> result3 = lendSubmitResolver.dealAppletPostContactRiskBlock(lendRiskBlockResp, preLendV2Req, executionItemV2List, LendRiskBlockType.PASS.name());
        Assert.assertNull(result3.get("resp"));

        // 场景四
        List<ExecutionItemV2> executionItemV2List2 = Lists.newArrayList();
        ExecutionItemV2 executionItem = new ExecutionItemV2();
        executionItem.setCode(BlockSupplementInfoType.FACE_INFO.name());
        executionItemV2List2.add(executionItem);
        Map<String, Object> result4 = lendSubmitResolver.dealAppletPostContactRiskBlock(lendRiskBlockResp, preLendV2Req, executionItemV2List2, LendRiskBlockType.PASS.name());
        Assert.assertTrue(Boolean.parseBoolean(String.valueOf(result4.get("isContinue"))));

        // 场景五
        executionItemV2List2.add(executionItemV2);
        Map<String, Object> result5 = lendSubmitResolver.dealAppletPostContactRiskBlock(lendRiskBlockResp, preLendV2Req, executionItemV2List2, LendRiskBlockType.PASS.name());
        Assert.assertTrue(Boolean.parseBoolean(String.valueOf(result5.get("isContinue"))));
    }

    @Test
    public void testDealLimitLessProcess() throws Exception {
        // 准备测试数据
        Integer errCode = 1001; // 假设的错误码
        String errMsg = "额度不足:可用限额 1000"; // 假设的错误信息
        Map<String, MatchErrorCodeMsgInfo> errorCodeMessage = new HashMap<>();
        LendSchemeSceneEnum scene = LendSchemeSceneEnum.HOME_PAGE; // 假设的借款场景
        String loanLifeToken = "testToken"; // 假设的借款生命周期令牌
        // 使用反射调用私有方法
        Method method = LendSubmitResolver.class.getDeclaredMethod("dealLimitLessProcess", Integer.class, String.class, Map.class, LendSchemeSceneEnum.class, String.class);
        method.setAccessible(true);
        PreLendV2Resp response = (PreLendV2Resp) method.invoke(lendSubmitResolver, errCode, errMsg, errorCodeMessage, scene, loanLifeToken);
    }

    @Test
    void testParseAvailableLimitCorrectFormat() throws Exception {
        String errMsg = "Error message: 12345";
        Method method = LendSubmitResolver.class.getDeclaredMethod("parseAvailableLimit", String.class);
        method.setAccessible(true);
        int result = (Integer) method.invoke(lendSubmitResolver, errMsg);
        Assert.assertEquals(12345, result);
    }

    @Test
    void testParseAvailableLimitIncorrectFormat() throws Exception {
        String errMsg = "Error message without colon";
        Method method = LendSubmitResolver.class.getDeclaredMethod("parseAvailableLimit", String.class);
        method.setAccessible(true);
        Assert.assertThrows(IndexOutOfBoundsException.class, () -> method.invoke(lendSubmitResolver, errMsg));
    }

    @Test
    void testParseAvailableLimitEmptyString() throws Exception {
        String errMsg = "";
        Method method = LendSubmitResolver.class.getDeclaredMethod("parseAvailableLimit", String.class);
        method.setAccessible(true);
        Assert.assertThrows(IndexOutOfBoundsException.class, () -> method.invoke(lendSubmitResolver, errMsg));
    }

    @Test
    void testParseAvailableLimitNull() throws Exception {
        String errMsg = null;
        Method method = LendSubmitResolver.class.getDeclaredMethod("parseAvailableLimit", String.class);
        method.setAccessible(true);
        Assert.assertThrows(NullPointerException.class, () -> method.invoke(lendSubmitResolver, errMsg));
    }

    @Test
    void testGetErrorCodeMsgInfoWithExistingCode() throws Exception {
        // 创建错误码信息映射
        Map<String, MatchErrorCodeMsgInfo> errorCodeMessage = new HashMap<>();
        MatchErrorCodeMsgInfo expectedInfo = MatchErrorCodeMsgInfo.builder()
                .type("errorType")
                .confirmInfo(new ConfirmInfo()) // 假设ConfirmInfo有一个默认构造函数
                .alertInfo(new AlertInfo()) // 假设AlertInfo有一个默认构造函数
                .spareField(Maps.newHashMap())
                .build();
        errorCodeMessage.put("LEND_LESS_AVAILABLE_CODE", expectedInfo);

        // 通过反射调用私有方法
        Method method = LendSubmitResolver.class.getDeclaredMethod("getErrorCodeMsgInfo", Map.class);
        method.setAccessible(true);
        MatchErrorCodeMsgInfo result = (MatchErrorCodeMsgInfo) method.invoke(lendSubmitResolver, errorCodeMessage);

        // 验证返回值是否匹配预期
        Assert.assertNotNull(result);
        Assert.assertEquals(expectedInfo.getType(), result.getType());
        Assert.assertEquals(expectedInfo.getConfirmInfo(), result.getConfirmInfo());
        Assert.assertEquals(expectedInfo.getAlertInfo(), result.getAlertInfo());
        Assert.assertEquals(expectedInfo.getSpareField(), result.getSpareField());
    }

    @Test
    void testGetErrorCodeMsgInfoWithDefaultCode() throws Exception {
        // 创建错误码信息映射，但不包含任何特定的错误码
        Map<String, MatchErrorCodeMsgInfo> errorCodeMessage = new HashMap<>();

        // 通过反射调用私有方法
        Method method = LendSubmitResolver.class.getDeclaredMethod("getErrorCodeMsgInfo", Map.class);
        method.setAccessible(true);
        MatchErrorCodeMsgInfo result = (MatchErrorCodeMsgInfo) method.invoke(lendSubmitResolver, errorCodeMessage);

        // 验证返回值是否是一个空的MatchErrorCodeMsgInfo实例
        Assert.assertNotNull(result);
        Assert.assertNull(result.getType());
        Assert.assertNull(result.getConfirmInfo());
        Assert.assertNull(result.getAlertInfo());
        Assert.assertTrue(result.getSpareField().isEmpty());
    }

    @Test
    public void testBuildPreLendV2Resp() throws Exception {
        // 通过反射获取私有方法
        Method buildPreLendV2RespMethod = LendSubmitResolver.class.getDeclaredMethod("buildPreLendV2Resp", Integer.class);
        buildPreLendV2RespMethod.setAccessible(true);

        // 调用私有方法并传入参数
        Integer availableLimit = 10000; // 可借额度
        PreLendV2Resp response = (PreLendV2Resp) buildPreLendV2RespMethod.invoke(lendSubmitResolver, availableLimit);

        // 验证返回结果是否符合预期
        Assert.assertEquals(LendSubmitNextStep.NEXT_STEP_AUTO_RETRY_TRIAL_SCHEME, response.getLendSubmitNextStep());
        Assert.assertEquals(availableLimit, response.getAvailableMaxLend());
        Assert.assertEquals(true, response.isAmountOverSecondReRouteFlag());
    }

    @Test
    public void testCreateErrorResp() {
        // 构建错误代码信息映射
        Map<String, MatchErrorCodeMsgInfo> errorCodeMessage = new HashMap<>();
        MatchErrorCodeMsgInfo errorInfo = MatchErrorCodeMsgInfo.builder()
                .alertInfo(AlertInfo.builder().message("Error occurred").build())
                .build();
        errorCodeMessage.put("ERROR_001", errorInfo);

        // 使用反射调用私有方法
        PreLendV2Resp response = (PreLendV2Resp) ReflectionTestUtils.invokeMethod(
                lendSubmitResolver, "createErrorResp", errorCodeMessage);

        // 校验返回结果是否符合预期
        Assert.assertNotNull(response);
        Assert.assertEquals(LendSubmitNextStep.NEXT_STEP_BLOCK_ALERT_TOOLTIP, response.getLendSubmitNextStep());
        Assert.assertNotNull(response.getBlockAlertInfo());
        Assert.assertEquals("Error occurred", response.getBlockAlertInfo().getMessage());
    }

}
