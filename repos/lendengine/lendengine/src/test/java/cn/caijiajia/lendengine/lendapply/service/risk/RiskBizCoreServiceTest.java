package cn.caijiajia.lendengine.lendapply.service.risk;

import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.audit.LeLoanAuditStatusEnum;
import cn.caijiajia.lendengine.lendapply.service.risk.dto.LeLendReAuditResp;
import cn.caijiajia.realrisk.common.req.*;
import cn.caijiajia.realrisk.common.resp.LoanAuditResp;
import cn.caijiajia.realrisk.common.resp.QueryLoanAuditResp;
import cn.caijiajia.realrisk.feignclient.BlockCodeFeignClient;
import cn.caijiajia.realrisk.feignclient.LoanAuditFeignClient;
import cn.caijiajia.riskbizcore.common.constant.LoanAuditStatusEnum;
import cn.caijiajia.riskbizcore.common.req.lend.LendReauditReq;
import cn.caijiajia.riskbizcore.common.resp.lend.LendReauditResp;
import cn.caijiajia.riskbizcore.feignclient.RealriskMigrateFeignClient;
import cn.caijiajia.riskbizcore.feignclient.RiskbizcoreFeignClient;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import lombok.extern.slf4j.Slf4j;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * RiskBizCoreService 单元测试 - 完整覆盖所有代码分支
 *
 * @author limingliang
 */
@RunWith(MockitoJUnitRunner.Silent.class)
@ActiveProfiles("local")
@Slf4j
public class RiskBizCoreServiceTest {

    @InjectMocks
    private RiskBizCoreService riskBizCoreService;

    @Mock
    private RiskbizcoreFeignClient riskbizcoreFeignClient;

    @Mock
    private RealriskMigrateFeignClient realriskMigrateFeignClient;

    @Mock
    private BlockCodeFeignClient blockCodeRpc;

    @Mock
    private LoanAuditFeignClient loanAuditFeignClient;

    @Mock
    private Configs configs;

    private FunSwitchSmartGrayConfig mockGrayConfig;

    @Before
    public void setUp() {
        mockGrayConfig = new FunSwitchSmartGrayConfig();
        when(configs.getFunGraySwitchNew()).thenReturn(mockGrayConfig);
    }

    // ===================== validateUserCode 测试 =====================

    @Test
    public void testValidateUserCode_UseMigrateApi() {
        // Given
        ChannelBlockCodeReq req = new ChannelBlockCodeReq();
        req.setUid("testUser123");

        try (MockedStatic<LEGraySwitchUtil> mockedStatic = mockStatic(LEGraySwitchUtil.class)) {
            // When
            riskBizCoreService.validateUserCode(req);

            // Then
            verify(realriskMigrateFeignClient, times(1)).validateUserCode(req);
            verify(blockCodeRpc, never()).validateUserCode(any());
        }
    }

    @Test
    public void testValidateUserCode_UseOldApi() {
        // Given
        ChannelBlockCodeReq req = new ChannelBlockCodeReq();
        req.setUid("testUser456");

        try (MockedStatic<LEGraySwitchUtil> mockedStatic = mockStatic(LEGraySwitchUtil.class)) {

            // When
            riskBizCoreService.validateUserCode(req);

            // Then
            verify(blockCodeRpc, times(1)).validateUserCode(req);
            verify(realriskMigrateFeignClient, never()).validateUserCode(any());
        }
    }

    @Test
    public void testValidateUserCode_SwitchNull() {
        // Given
        ChannelBlockCodeReq req = new ChannelBlockCodeReq();
        req.setUid("testUser789");

        try (MockedStatic<LEGraySwitchUtil> mockedStatic = mockStatic(LEGraySwitchUtil.class)) {

            // When
            riskBizCoreService.validateUserCode(req);

            // Then
            verify(blockCodeRpc, times(1)).validateUserCode(req);
            verify(realriskMigrateFeignClient, never()).validateUserCode(any());
        }
    }

    // ===================== getChannelBlockCodeResp 测试 =====================

    @Test
    public void testGetChannelBlockCodeResp_UseMigrateApi() {
        // Given
        ChannelBlockCodeReq req = new ChannelBlockCodeReq();
        req.setUid("testUser123");
        ChannelBlockCodeResp expectedResp = new ChannelBlockCodeResp();

        try (MockedStatic<LEGraySwitchUtil> mockedStatic = mockStatic(LEGraySwitchUtil.class)) {

            when(realriskMigrateFeignClient.getChannelBlockCodeResp(req)).thenReturn(expectedResp);

            // When
            ChannelBlockCodeResp actualResp = riskBizCoreService.getChannelBlockCodeResp(req);

            // Then
            assertNotNull(actualResp);
            verify(realriskMigrateFeignClient, times(1)).getChannelBlockCodeResp(req);
            verify(blockCodeRpc, never()).getChannelBlockCodeResp(any());
        }
    }

    @Test
    public void testGetChannelBlockCodeResp_UseOldApi() {
        // Given
        ChannelBlockCodeReq req = new ChannelBlockCodeReq();
        req.setUid("testUser456");
        ChannelBlockCodeResp expectedResp = new ChannelBlockCodeResp();

        try (MockedStatic<LEGraySwitchUtil> mockedStatic = mockStatic(LEGraySwitchUtil.class)) {

            when(blockCodeRpc.getChannelBlockCodeResp(req)).thenReturn(expectedResp);

            // When
            ChannelBlockCodeResp actualResp = riskBizCoreService.getChannelBlockCodeResp(req);

            // Then
            assertNotNull(actualResp);
            verify(blockCodeRpc, times(1)).getChannelBlockCodeResp(req);
            verify(realriskMigrateFeignClient, never()).getChannelBlockCodeResp(any());
        }
    }

    // ===================== queryLoanAuditExtInfo 测试 =====================

    @Test
    public void testQueryLoanAuditExtInfo_UseMigrateApi() {
        // Given
        String stageOrderNo = "ORDER123456";
        String expectedExtInfo = "{\"key\":\"value\"}";

        try (MockedStatic<LEGraySwitchUtil> mockedStatic = mockStatic(LEGraySwitchUtil.class)) {

            when(realriskMigrateFeignClient.queryLoanAuditExtInfo(stageOrderNo)).thenReturn(expectedExtInfo);

            // When
            String actualExtInfo = riskBizCoreService.queryLoanAuditExtInfo(stageOrderNo);

            // Then
            assertEquals(expectedExtInfo, actualExtInfo);
            verify(realriskMigrateFeignClient, times(1)).queryLoanAuditExtInfo(stageOrderNo);
            verify(loanAuditFeignClient, never()).queryLoanAuditExtInfo(anyString());
        }
    }

    @Test
    public void testQueryLoanAuditExtInfo_UseOldApi() {
        // Given
        String stageOrderNo = "ORDER789012";
        String expectedExtInfo = "{\"data\":\"test\"}";

        try (MockedStatic<LEGraySwitchUtil> mockedStatic = mockStatic(LEGraySwitchUtil.class)) {

            when(loanAuditFeignClient.queryLoanAuditExtInfo(stageOrderNo)).thenReturn(expectedExtInfo);

            // When
            String actualExtInfo = riskBizCoreService.queryLoanAuditExtInfo(stageOrderNo);

            // Then
            assertEquals(expectedExtInfo, actualExtInfo);
            verify(loanAuditFeignClient, times(1)).queryLoanAuditExtInfo(stageOrderNo);
            verify(realriskMigrateFeignClient, never()).queryLoanAuditExtInfo(anyString());
        }
    }

    // ===================== queryLoanAuditStatus 测试 =====================

    @Test
    public void testQueryLoanAuditStatus_UseMigrateApi() {
        // Given
        QueryLoanAuditDto queryDto = new QueryLoanAuditDto();
        queryDto.setOrderNos(List.of("ORDER456"));
        QueryLoanAuditResp expectedResp = new QueryLoanAuditResp();

        try (MockedStatic<LEGraySwitchUtil> mockedStatic = mockStatic(LEGraySwitchUtil.class)) {

            when(realriskMigrateFeignClient.queryLoanAuditStatus(queryDto)).thenReturn(expectedResp);

            // When
            QueryLoanAuditResp actualResp = riskBizCoreService.queryLoanAuditStatus(queryDto);

            // Then
            assertNotNull(actualResp);
            verify(realriskMigrateFeignClient, times(1)).queryLoanAuditStatus(queryDto);
            verify(loanAuditFeignClient, never()).queryLoanAudit(any());
        }
    }

    @Test
    public void testQueryLoanAuditStatus_UseOldApi() {
        // Given
        QueryLoanAuditDto queryDto = new QueryLoanAuditDto();
        queryDto.setOrderNos(List.of("ORDER456"));
        QueryLoanAuditResp expectedResp = new QueryLoanAuditResp();

        try (MockedStatic<LEGraySwitchUtil> mockedStatic = mockStatic(LEGraySwitchUtil.class)) {

            when(loanAuditFeignClient.queryLoanAudit(queryDto)).thenReturn(expectedResp);

            // When
            QueryLoanAuditResp actualResp = riskBizCoreService.queryLoanAuditStatus(queryDto);

            // Then
            assertNotNull(actualResp);
            verify(loanAuditFeignClient, times(1)).queryLoanAudit(queryDto);
            verify(realriskMigrateFeignClient, never()).queryLoanAuditStatus(any());
        }
    }

    // ===================== loanAuditV2 测试 =====================

    @Test
    public void testLoanAuditV2_UseMigrateApi() {
        // Given
        LoanAuditReq req = new LoanAuditReq();
        LoanAuditDto loanAuditDto = new LoanAuditDto();
        loanAuditDto.setUid("testUser123");
        req.setLoanAuditDto(loanAuditDto);

        LoanAuditResp expectedResp = new LoanAuditResp();
        expectedResp.setLoanAuditStatus(cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum.AUDIT);

        try (MockedStatic<LEGraySwitchUtil> mockedStatic = mockStatic(LEGraySwitchUtil.class)) {

            when(realriskMigrateFeignClient.loanAuditV2(req)).thenReturn(expectedResp);

            // When
            LoanAuditResp actualResp = riskBizCoreService.loanAuditV2(req);

            // Then
            assertNotNull(actualResp);
            assertEquals("AUDIT", actualResp.getLoanAuditStatus().name());
            verify(realriskMigrateFeignClient, times(1)).loanAuditV2(req);
            verify(loanAuditFeignClient, never()).loanAuditV2(any());
        }
    }

    @Test
    public void testLoanAuditV2_UseOldApi() {
        // Given
        LoanAuditReq req = new LoanAuditReq();
        cn.caijiajia.realrisk.common.req.LoanAuditDto loanAuditDto = new cn.caijiajia.realrisk.common.req.LoanAuditDto();
        loanAuditDto.setUid("testUser456");
        req.setLoanAuditDto(loanAuditDto);

        LoanAuditResp expectedResp = new LoanAuditResp();
        expectedResp.setLoanAuditStatus(cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum.REJECT);

        try (MockedStatic<LEGraySwitchUtil> mockedStatic = mockStatic(LEGraySwitchUtil.class)) {

            when(loanAuditFeignClient.loanAuditV2(req)).thenReturn(expectedResp);

            // When
            LoanAuditResp actualResp = riskBizCoreService.loanAuditV2(req);

            // Then
            assertNotNull(actualResp);
            verify(loanAuditFeignClient, times(1)).loanAuditV2(req);
            verify(realriskMigrateFeignClient, never()).loanAuditV2(any());
        }
    }

    // ===================== getRuleParam 测试 =====================

    @Test
    public void testGetRuleParam_UseMigrateApi() {
        // Given
        String uid = "testUser123";
        Map<String, Object> expectedMap = new HashMap<>();
        expectedMap.put("rule1", "value1");
        expectedMap.put("rule2", 100);

        try (MockedStatic<LEGraySwitchUtil> mockedStatic = mockStatic(LEGraySwitchUtil.class)) {

            when(realriskMigrateFeignClient.getRuleParam(uid)).thenReturn(expectedMap);

            // When
            Map<String, Object> actualMap = riskBizCoreService.getRuleParam(uid);

            // Then
            assertNotNull(actualMap);
            assertEquals(2, actualMap.size());
            assertEquals("value1", actualMap.get("rule1"));
            assertEquals(100, actualMap.get("rule2"));
            verify(realriskMigrateFeignClient, times(1)).getRuleParam(uid);
            verify(loanAuditFeignClient, never()).getRuleParam(anyString());
        }
    }

    @Test
    public void testGetRuleParam_UseOldApi() {
        // Given
        String uid = "testUser456";
        Map<String, Object> expectedMap = new HashMap<>();
        expectedMap.put("oldRule", "oldValue");

        try (MockedStatic<LEGraySwitchUtil> mockedStatic = mockStatic(LEGraySwitchUtil.class)) {

            when(loanAuditFeignClient.getRuleParam(uid)).thenReturn(expectedMap);

            // When
            Map<String, Object> actualMap = riskBizCoreService.getRuleParam(uid);

            // Then
            assertNotNull(actualMap);
            assertEquals(1, actualMap.size());
            assertEquals("oldValue", actualMap.get("oldRule"));
            verify(loanAuditFeignClient, times(1)).getRuleParam(uid);
            verify(realriskMigrateFeignClient, never()).getRuleParam(anyString());
        }
    }

    // ===================== lendReAudit 测试 =====================

    @Test
    public void testLendReAudit_StatusPass() {
        // Given
        LendReauditReq req = new LendReauditReq();
        req.setOrderNo("ORDER123");

        LendReauditResp resp = new LendReauditResp();
        resp.setAuditStatus(LoanAuditStatusEnum.PASS.name());
        resp.setRefuseReason("审核通过");

        when(riskbizcoreFeignClient.lendReAudit(req)).thenReturn(resp);

        // When
        LeLendReAuditResp result = riskBizCoreService.lendReAudit(req);

        // Then
        assertNotNull(result);
        assertNotNull(result.getStatus());
        assertTrue(result.getStatus().fetchVal().isPresent());
        assertEquals(LeLoanAuditStatusEnum.PASS, result.getStatus().fetchVal().get());
        assertEquals("审核通过", result.getRefuseReason());
        verify(riskbizcoreFeignClient, times(1)).lendReAudit(req);
    }

    @Test
    public void testLendReAudit_StatusSucc() {
        // Given
        LendReauditReq req = new LendReauditReq();
        req.setOrderNo("ORDER456");

        LendReauditResp resp = new LendReauditResp();
        resp.setAuditStatus(LoanAuditStatusEnum.SUCC.name());
        resp.setRefuseReason("成功");

        when(riskbizcoreFeignClient.lendReAudit(req)).thenReturn(resp);

        // When
        LeLendReAuditResp result = riskBizCoreService.lendReAudit(req);

        // Then
        assertNotNull(result);
        assertNotNull(result.getStatus());
        assertTrue(result.getStatus().fetchVal().isPresent());
        assertEquals(LeLoanAuditStatusEnum.PASS, result.getStatus().fetchVal().get());
        assertEquals("成功", result.getRefuseReason());
        verify(riskbizcoreFeignClient, times(1)).lendReAudit(req);
    }

    @Test
    public void testLendReAudit_StatusReject() {
        // Given
        LendReauditReq req = new LendReauditReq();
        req.setOrderNo("ORDER789");

        LendReauditResp resp = new LendReauditResp();
        resp.setAuditStatus(LoanAuditStatusEnum.REJECT.name());
        resp.setRefuseReason("信用评分不足");

        when(riskbizcoreFeignClient.lendReAudit(req)).thenReturn(resp);

        // When
        LeLendReAuditResp result = riskBizCoreService.lendReAudit(req);

        // Then
        assertNotNull(result);
        assertNotNull(result.getStatus());
        assertTrue(result.getStatus().fetchVal().isPresent());
        assertEquals(LeLoanAuditStatusEnum.REJECT, result.getStatus().fetchVal().get());
        assertEquals("信用评分不足", result.getRefuseReason());
        verify(riskbizcoreFeignClient, times(1)).lendReAudit(req);
    }

    @Test
    public void testLendReAudit_UnknownStatus() {
        // Given
        LendReauditReq req = new LendReauditReq();
        req.setOrderNo("ORDER999");

        LendReauditResp resp = new LendReauditResp();
        resp.setAuditStatus("UNKNOWN_STATUS");
        resp.setRefuseReason("未知状态");

        when(riskbizcoreFeignClient.lendReAudit(req)).thenReturn(resp);

        // When
        LeLendReAuditResp result = riskBizCoreService.lendReAudit(req);

        // Then
        assertNotNull(result);
        assertNotNull(result.getStatus());
        assertFalse(result.getStatus().fetchVal().isPresent());
        assertEquals("UNKNOWN_STATUS", result.getStatus().getRealVal());
        assertEquals("未知状态", result.getRefuseReason());
        verify(riskbizcoreFeignClient, times(1)).lendReAudit(req);
    }

    @Test
    public void testLendReAudit_NullRefuseReason() {
        // Given
        LendReauditReq req = new LendReauditReq();
        req.setOrderNo("ORDER111");

        LendReauditResp resp = new LendReauditResp();
        resp.setAuditStatus(LoanAuditStatusEnum.PASS.name());
        resp.setRefuseReason(null);

        when(riskbizcoreFeignClient.lendReAudit(req)).thenReturn(resp);

        // When
        LeLendReAuditResp result = riskBizCoreService.lendReAudit(req);

        // Then
        assertNotNull(result);
        assertEquals("无描述", result.getRefuseReason());
        verify(riskbizcoreFeignClient, times(1)).lendReAudit(req);
    }

    @Test
    public void testLendReAudit_EmptyRefuseReason() {
        // Given
        LendReauditReq req = new LendReauditReq();
        req.setOrderNo("ORDER222");

        LendReauditResp resp = new LendReauditResp();
        resp.setAuditStatus(LoanAuditStatusEnum.REJECT.name());
        resp.setRefuseReason("");

        when(riskbizcoreFeignClient.lendReAudit(req)).thenReturn(resp);

        // When
        LeLendReAuditResp result = riskBizCoreService.lendReAudit(req);

        // Then
        assertNotNull(result);
        assertEquals("无描述", result.getRefuseReason());
        verify(riskbizcoreFeignClient, times(1)).lendReAudit(req);
    }

    @Test
    public void testLendReAudit_BlankRefuseReason() {
        // Given
        LendReauditReq req = new LendReauditReq();
        req.setOrderNo("ORDER333");

        LendReauditResp resp = new LendReauditResp();
        resp.setAuditStatus(LoanAuditStatusEnum.PASS.name());
        resp.setRefuseReason("   ");

        when(riskbizcoreFeignClient.lendReAudit(req)).thenReturn(resp);

        // When
        LeLendReAuditResp result = riskBizCoreService.lendReAudit(req);

        // Then
        assertNotNull(result);
        assertEquals("无描述", result.getRefuseReason());
        verify(riskbizcoreFeignClient, times(1)).lendReAudit(req);
    }

    @Test(expected = Exception.class)
    public void testLendReAudit_NullAuditStatus() {
        // Given
        LendReauditReq req = new LendReauditReq();
        req.setOrderNo("ORDER444");

        LendReauditResp resp = new LendReauditResp();
        resp.setAuditStatus(null);
        resp.setRefuseReason("系统错误");

        when(riskbizcoreFeignClient.lendReAudit(req)).thenReturn(resp);

        // When
        LeLendReAuditResp result = riskBizCoreService.lendReAudit(req);

        // Then
        assertNotNull(result);
        assertNotNull(result.getStatus());
        assertFalse(result.getStatus().fetchVal().isPresent());
        assertEquals("系统错误", result.getRefuseReason());
        verify(riskbizcoreFeignClient, times(1)).lendReAudit(req);
    }
}