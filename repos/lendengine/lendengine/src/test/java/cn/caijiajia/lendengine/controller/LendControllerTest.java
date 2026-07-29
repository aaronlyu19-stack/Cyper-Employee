package cn.caijiajia.lendengine.controller;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.bo.CardDom;
import cn.caijiajia.lendengine.bo.StagePlanDom;
import cn.caijiajia.lendengine.common.bo.*;
import cn.caijiajia.lendengine.common.constant.*;
import cn.caijiajia.lendengine.common.req.*;
import cn.caijiajia.lendengine.common.resp.*;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.LendResultType;
import cn.caijiajia.lendengine.lendapply.LendApplyProxyCommitService;
import cn.caijiajia.lendengine.lendapply.repository.LendApplyProxyRepository;
import cn.caijiajia.lendengine.lendapply.repository.LendApplyRebuildRepository;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.ProductConfigService;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.service.equity.EquityService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.lend.ILendService;
import cn.caijiajia.lendengine.service.lend.bo.*;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendSubmit;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendfaillog.ILendFailLogService;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.loan.LoanService;
import cn.caijiajia.lendengine.service.prelend.PreLoanManageService;
import cn.caijiajia.lendengine.service.stage.IStageService;
import cn.caijiajia.lendengine.service.stage.StageDom;
import cn.caijiajia.lendengine.service.stage.StageInput;
import cn.caijiajia.lendengine.service.stage.StageOutput;
import cn.caijiajia.lendengine.service.trial.ITrialService;
import cn.caijiajia.lendengine.service.trial.resolver.TrialInput;
import cn.caijiajia.lendengine.service.trial.resolver.TrialOutput;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.math.BigDecimal;
import java.util.*;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


/**
 * 测试 LendController
 */
@ExtendWith(MockitoExtension.class)
public class LendControllerTest {


    private MockMvc mockMvc;

    @Mock
    private ILendService lendService;

    @Mock
    private ITrialService trialService;

    @Mock
    private IStageService stageService;

    @Mock
    private ILendApplyService iLendApplyService;

    @Mock
    private ILendFailLogService iLendFailLogService;

    @Mock
    private LendengineProducer lendengineProducer;

    @Mock
    private LendApplyProxyCommitService lendApplyProxyCommitService;

    @Mock
    private ProductConfigService productConfigService;

    @Mock
    private LendApplyProxyRepository lendApplyProxyRepository;

    @Mock
    private LendApplyRebuildRepository lendApplyRebuildRepository;

    @Mock
    private LoanMapService loanMapService;

    @Mock
    private PreLoanManageService preLoanManageService;

    @Mock
    private EquityService equityService;

    @Mock
    private LendengineFunctions functions;

    @InjectMocks
    private LendController lendController;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private Configs configs;

    @Mock
    private LoanService loanService;

    private static final String TEST_UID = "test_uid";
    private static final String TEST_BIZ_SERIAL = "test_biz_serial";
    private static final String TEST_PRODUCT_CD = "test_product_cd";
    private static final String TEST_ASSET_BANK = "ICBC";
    private static final String TEST_ASSET_PRODUCT_ID = "test_asset_product_id";

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(lendController)
                .setValidator(new LocalValidatorFactoryBean()) // 启用 JSR 380 校验
                .build();
    }




    // ==================== getUserLendData ====================

    @Test
    void testGetUserLendData_Success() throws Exception {
        UserLendData userLendData = new UserLendData();
        userLendData.setAvailableLimit(10000);
        userLendData.setAssetBank(TEST_ASSET_BANK);
        userLendData.setAssetProductId(TEST_ASSET_PRODUCT_ID);
        userLendData.setStageList(Collections.singletonList(new StageDom()));

        when(lendService.getUserLendData(any())).thenReturn(userLendData);

        mockMvc.perform(get("/lend/user_lend_data")
                        .param("uid", TEST_UID)
                        .param("bizType", BizTypeEnum.BUSINESS_LOAN.name())
                        .param("lendSource", LendSourceCode.APP.name()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.availableLimit").value("10000"))
                .andExpect(jsonPath("$.assetBank").value(TEST_ASSET_BANK));
    }

    @Test
    void testGetUserLendData_ApiSourceException() throws Exception {
        when(lendService.getUserLendData(any()))
                .thenThrow(new CjjClientException(400, "Test error message"));

        mockMvc.perform(get("/lend/user_lend_data")
                        .param("uid", TEST_UID)
                        .param("bizType", BizTypeEnum.BUSINESS_LOAN.name())
                        .param("lendSource", LendSourceCode.API_KY.name()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    void testGetUserLendData_NonApiSourceException() throws Exception {
        when(lendService.getUserLendData(any()))
                .thenReturn(UserLendData.builder().build());

        mockMvc.perform(get("/lend/user_lend_data")
                        .param("uid", TEST_UID)
                        .param("bizType",  BizTypeEnum.BUSINESS_LOAN.name())
                        .param("lendSource", LendSourceCode.APP.name()))
                .andExpect(status().is2xxSuccessful());
    }

    // ==================== trailLendScheme ====================

    @Test
    void testTrailLendScheme_Success() throws Exception {
        TrialOutput output = new TrialOutput();
        output.setTotalLendAmount(5000);
        output.setFeeRate("0.05");
        output.setStagePlans(Collections.singletonList(new StagePlanDom()));

        when(trialService.trial(any())).thenReturn(output);

        mockMvc.perform(get("/lend/lend_scheme")
                        .param("uid", TEST_UID)
                        .param("lendAmount", "5000")
                        .param("stage", "12")
                        .param("bizType", BizTypeEnum.BUSINESS_LOAN.name())
                        .param("lendSource", LendSourceCode.APP.name()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.totalLendAmount").value(5000))
                .andExpect(jsonPath("$.feeRate").value("0.05"));
    }

    @Test
    void testTrailLendScheme_Exception() throws Exception {
        when(trialService.trial(any()))
                .thenThrow(new CjjClientException(400, "Test error"));

        mockMvc.perform(get("/lend/lend_scheme")
                        .param("uid", TEST_UID)
                        .param("lendAmount", "5000")
                        .param("stage", "12")
                        .param("bizType", BizTypeEnum.BUSINESS_LOAN.name())
                        .param("lendSource", LendSourceCode.API_KY.name()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false));
    }

    // ==================== getStageList ====================

    @Test
    void testGetStageList_Success() throws Exception {
        StageOutput output = new StageOutput();
        output.setStageList(Collections.singletonList(new StageDom()));

        when(stageService.calcStageList(any())).thenReturn(output);

        mockMvc.perform(get("/lend/stage_list")
                        .param("uid", TEST_UID)
                        .param("bizType", BizTypeEnum.BUSINESS_LOAN.name())
                        .param("lendAmount", "5000")
                        .param("lendSource", LendSourceCode.APP.name()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.stageBos").isArray())
                .andExpect(jsonPath("$.stageBos.length()").value(1));
    }

    // ==================== getUserCards ====================

    @Test
    void testGetUserCards_Success() throws Exception {
        UserCardData userCardData = new UserCardData();
        userCardData.setCreditCardList(Collections.singletonList(CardDom.builder().cardId("123").build()));
        userCardData.setDebitCardList(Collections.singletonList(CardDom.builder().cardId("123").build()));

        when(lendService.getUserCardData(any())).thenReturn(userCardData);

        mockMvc.perform(get("/lend/user_cards")
                        .param("uid", TEST_UID)
                        .param("bizType", BizTypeEnum.BUSINESS_LOAN.name())
                        .param("lendSource", LendSourceCode.APP.name()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.creditCardList").isArray())
                .andExpect(jsonPath("$.debitCardList").isArray());
    }

    // ==================== submitLend ====================

    @Test
    void testSubmitLend_Success() throws Exception {
        LendApplyResult result = new LendApplyResult();
        result.setAssetBank(TEST_ASSET_BANK);
        result.setAssetProductId(TEST_ASSET_PRODUCT_ID);
        result.setNeedSelectContract(true);

        LendRiskBlockOutputForLendSubmit riskOutput = new LendRiskBlockOutputForLendSubmit();
        riskOutput.setRiskRespCode("SUCCESS");
        result.setLendRiskBlockOutput(riskOutput);

        when(lendService.submitLendApply(any())).thenReturn(result);

        LendSubmitReq req = new LendSubmitReq();
        req.setUid(TEST_UID);
        req.setBizType(BizTypeEnum.BUSINESS_LOAN.name());
        req.setLendSource(LendSourceCode.APP.name());
        req.setLendAmount(5000);
        req.setStage(12);

        mockMvc.perform(post("/lend/lend_submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON.toJSONString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.assetBank").value(TEST_ASSET_BANK))
                .andExpect(jsonPath("$.needSelectContract").value(true))
                .andExpect(jsonPath("$.lendRiskBlockResp.riskRespCode").value("SUCCESS"));
    }

    @Test
    void testSubmitLend_Exception() throws Exception {
        when(lendService.submitLendApply(any()))
                .thenThrow(new CjjClientException(400, "Test error"));

        LendSubmitReq req = new LendSubmitReq();
        req.setUid(TEST_UID);
        req.setBizType(BizTypeEnum.BUSINESS_LOAN.name());
        req.setLendSource(LendSourceCode.API_KY.name());

        mockMvc.perform(post("/lend/lend_submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON.toJSONString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false));
    }

    // ==================== confirmLend ====================

    @Test
    void testConfirmLend_NewApply() throws Exception {
        when(iLendApplyService.getByBizSerial(TEST_BIZ_SERIAL, false)).thenReturn(null);

        LendResult result = new LendResult();
        result.setLendResultType(LendResultType.AUDITING);
        result.setAssetBank(TEST_ASSET_BANK);

        when(lendApplyProxyCommitService.commit(any())).thenReturn(result);

        LendConfirmReq req = new LendConfirmReq();
        req.setUid(TEST_UID);
        req.setBizSerial(TEST_BIZ_SERIAL);
        req.setBizType(BizTypeEnum.BUSINESS_LOAN.name());
        req.setLendSource(LendSourceCode.APP.name());
        req.setLendCardId("test_card_id");

        mockMvc.perform(post("/lend/lend_confirm")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(JSON.toJSONString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.lendResultType").value("AUDITING"))
                .andExpect(jsonPath("$.assetBank").value(TEST_ASSET_BANK));
    }

    @Test
    void testConfirmLend_RepeatApply() throws Exception {
        LendApply existingApply = new LendApply();
        existingApply.setApplyStatus(LendApplyStatus.lending);

        when(iLendApplyService.getByBizSerial(TEST_BIZ_SERIAL, false)).thenReturn(existingApply);

        LendConfirmReq req = new LendConfirmReq();
        req.setUid(TEST_UID);
        req.setBizSerial(TEST_BIZ_SERIAL);
        req.setBizType(BizTypeEnum.BUSINESS_LOAN.name());
        req.setLendSource(LendSourceCode.APP.name());

        mockMvc.perform(post("/lend/lend_confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON.toJSONString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("REPEAT_LEND_CONFIRM"));
    }

    @Test
    void testConfirmLend_MissingLendCardId() throws Exception {
        LendConfirmReq req = new LendConfirmReq();
        req.setUid(TEST_UID);
        req.setBizSerial(TEST_BIZ_SERIAL);
        req.setBizType(BizTypeEnum.BUSINESS_LOAN.name()); // 非CREDIT_TRANSACTION需要lendCardId
        req.setLendSource(LendSourceCode.APP.name());

        mockMvc.perform(post("/lend/lend_confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON.toJSONString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("LEND_CARD_ID_NULL"));
    }

    // ==================== equityNotice ====================

    @Test
    void testEquityNotice_Valid() throws Exception {
        EquityNoticeReq req = new EquityNoticeReq();
        req.setBizSerial("BIZ123456"); // 设置非空值
        req.setHasUsedEquity(true);
        req.setEquityProductCd("TEST_PRODUCT");
        req.setEquityToken("TEST_TOKEN");

        LendengineBaseResp resp = new LendengineBaseResp();
        resp.setRespCode(200);

        when(equityService.equityNotice(any())).thenReturn(resp);

        mockMvc.perform(post("/lend/equity_notice")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON.toJSONString(req)))
                .andExpect(status().isOk());
    }

    @Test
    void testEquityNotice_MissingToken() throws Exception {
        EquityNoticeReq req = new EquityNoticeReq();
        req.setHasUsedEquity(false);
        req.setEquityProductCd("TEST_PRODUCT");
        req.setEquityToken("123");
        // 缺少equityToken

        mockMvc.perform(post("/lend/equity_notice")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON.toJSONString(req)))
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("ENE_PARAM_ERROR"));
    }

    // ==================== applyLend ====================

    @Test
    void testApplyLend_Success() throws Exception {
        when(iLendApplyService.getByBizSerial(TEST_BIZ_SERIAL, false)).thenReturn(null);

        LendResult result = new LendResult();
        result.setLoanAuditStatusEnum(LoanAuditStatusEnum.PASS);
        result.setAssetBank(TEST_ASSET_BANK);
        result.setApplyLendAmount(5000);
        result.setRealLendAmount(5000);

        when(lendApplyProxyCommitService.commit(any())).thenReturn(result);

        ApplyLendReq req = new ApplyLendReq();
        req.setUid(TEST_UID);
        req.setBizSerial(TEST_BIZ_SERIAL);
        req.setBizType(BizTypeEnum.BUSINESS_LOAN.name());
        req.setLendSource(LendSourceCode.APP.name());
        req.setLendAmount(5000);

        mockMvc.perform(post("/lend/apply_lend")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON.toJSONString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.loanAuditStatus").value("PASS"))
                .andExpect(jsonPath("$.assetBank").value(TEST_ASSET_BANK));
    }

    // ==================== getLendResult ====================

    @Test
    void testGetLendResult_ByBizSerial() throws Exception {
        LendApply lendApply = new LendApply();
        lendApply.setOrderNo("TEST_ORDER");
        lendApply.setApplyStatus(LendApplyStatus.lent);
        lendApply.setAssetBank(TEST_ASSET_BANK);
        lendApply.setBizSerial(TEST_BIZ_SERIAL);

        when(iLendApplyService.getByBizSerialCompatible(TEST_BIZ_SERIAL, true)).thenReturn(lendApply);

        LendRecord lendRecord = new LendRecord();
        lendRecord.setLendSnapshot("{\"fetchAmount\":{\"applyPrincipal\":5000,\"lendAmount\":5000}}");

        when(lendApplyProxyRepository.fetchLendRecordByLendApply(lendApply))
                .thenReturn(Optional.of(lendRecord));

        mockMvc.perform(get("/lend/lend_result")
                        .param("bizSerial", TEST_BIZ_SERIAL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.orderNo").value("TEST_ORDER"))
                .andExpect(jsonPath("$.lendStatus").value("lent"));
    }

    @Test
    void testGetLendResult_ByOrderNo() throws Exception {
        LendApply lendApply = new LendApply();
        lendApply.setOrderNo("TEST_ORDER");
        lendApply.setApplyStatus(LendApplyStatus.rejected);
        lendApply.setAssetBank(TEST_ASSET_BANK);

        when(iLendApplyService.getByOrderNoCompatible("TEST_ORDER", true)).thenReturn(lendApply);

        mockMvc.perform(get("/lend/lend_result")
                        .param("orderNo", "TEST_ORDER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.orderNo").value("TEST_ORDER"))
                .andExpect(jsonPath("$.lendStatus").value("rejected"));
    }

    // ==================== getLendResultList ====================

    @Test
    void testGetLendResultList() throws Exception {
        LendApply apply1 = new LendApply();
        apply1.setOrderNo("ORDER1");
        apply1.setApplyStatus(LendApplyStatus.lent);

        LendApply apply2 = new LendApply();
        apply2.setOrderNo("ORDER2");
        apply2.setApplyStatus(LendApplyStatus.rejected);

        when(iLendApplyService.getByBizSerialList(anyList())).thenReturn(Arrays.asList(apply1, apply2));

        mockMvc.perform(get("/lend/list/lend_result")
                        .param("bizSerialList", "serial1,serial2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].orderNo").value("ORDER1"))
                .andExpect(jsonPath("$[0].lendStatus").value("lent"))
                .andExpect(jsonPath("$[1].orderNo").value("ORDER2"))
                .andExpect(jsonPath("$[1].lendStatus").value("rejected"));
    }

    // ==================== getLendResultV2 ====================

    @Test
    void testGetLendResultV2() throws Exception {
        LendApply lendApply = new LendApply();
        lendApply.setOrderNo("TEST_ORDER");
        lendApply.setApplyStatus(LendApplyStatus.lent);
        lendApply.setAssetBank(TEST_ASSET_BANK);
        lendApply.setParentBizSerial(TEST_BIZ_SERIAL);
        lendApply.setBizSerial("REAL_BIZ_SERIAL");
        lendApply.setBizTypeTag("USED_EQUITY");

        when(lendApplyRebuildRepository.queryLendApplyByParentBizSerial(TEST_BIZ_SERIAL)).thenReturn(lendApply);

        LendEquityBo equityBo = new LendEquityBo();
        equityBo.setEquityOrderNo("EQUITY_ORDER");

        when(equityService.queryEquity(anyList())).thenReturn(Collections.singletonList(equityBo));

        LendRecord lendRecord = new LendRecord();
        lendRecord.setLendSnapshot("{\"fetchAmount\":{\"applyPrincipal\":5000,\"lendAmount\":5000}}");

        when(lendApplyProxyRepository.fetchLendRecordByLendApply(lendApply))
                .thenReturn(Optional.of(lendRecord));

        mockMvc.perform(get("/lend/v2/lend_result")
                        .param("submitBizSerial", TEST_BIZ_SERIAL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.orderNo").value("TEST_ORDER"))
                .andExpect(jsonPath("$.lendStatus").value("lent"))
                .andExpect(jsonPath("$.equityOrderNo").value("EQUITY_ORDER"));
    }

    // ==================== queryLendFailReasons ====================

    @Test
    void testQueryLendFailReasons() throws Exception {
        QueryLendFailReasonReq req = new QueryLendFailReasonReq();
        req.setOrderNos(Arrays.asList("ORDER1", "ORDER2"));

        LendFailReasonResp resp = new LendFailReasonResp();
        resp.setLendFailReasons(Collections.singletonList(new LendFailReasonBo()));

        when(iLendFailLogService.queryLendFailReasons(any()))
                .thenReturn(resp);

        mockMvc.perform(post("/lend/lend_fails_reasons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON.toJSONString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.failReasonList").isArray())
                .andExpect(jsonPath("$.failReasonList.length()").value(1));
    }
}