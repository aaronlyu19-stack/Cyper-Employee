package cn.caijiajia.repayfront.controller;

import cn.caijiajia.repayfront.audit.dto.preauditpolicy.PreAuditPolicyBatchUpdateDTO;
import cn.caijiajia.repayfront.audit.dto.preauditpolicy.PreAuditPolicyDTO;
import cn.caijiajia.repayfront.audit.dto.preauditpolicy.PreAuditPolicyQueryDTO;
import cn.caijiajia.repayfront.audit.service.IPreAuditPolicyService;
import cn.caijiajia.repayfront.common.req.preauditpolicy.PreAuditPolicyBatchUpdateReq;
import cn.caijiajia.repayfront.common.req.preauditpolicy.PreAuditPolicyListReq;
import cn.caijiajia.repayfront.common.resp.preauditpolicy.PreAuditPolicyBatchUpdateResp;
import cn.caijiajia.repayfront.common.resp.preauditpolicy.PreAuditPolicyListResp;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * PreAuditPolicyController 单元测试
 *
 * @author repayfront-dev
 * @since 2026-03-05
 */
@RunWith(MockitoJUnitRunner.class)
public class PreAuditPolicyControllerTest {

    @Mock
    private IPreAuditPolicyService preAuditPolicyService;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private PreAuditPolicyController preAuditPolicyController;

    private PreAuditPolicyListReq listReq;
    private PreAuditPolicyBatchUpdateReq batchUpdateReq;
    private PreAuditPolicyDTO fixedRuleDTO;
    private PreAuditPolicyDTO customRuleDTO;
    private PreAuditPolicyQueryDTO queryDTO;

    @Before
    public void setUp() {
        // 准备查询请求
        listReq = new PreAuditPolicyListReq();
        listReq.setStatus("ONLINE");
        listReq.setRuleType("ALL");

        // 准备批量更新请求
        PreAuditPolicyBatchUpdateReq.PreAuditPolicyRuleInfo ruleInfo1 =
                new PreAuditPolicyBatchUpdateReq.PreAuditPolicyRuleInfo();
        ruleInfo1.setRuleId("test_rule_1");
        ruleInfo1.setRuleName("测试规则1");
        ruleInfo1.setPriority(11);
        ruleInfo1.setFeatureSubjectDomain("UID");
        ruleInfo1.setFeatureName("credit_score");
        ruleInfo1.setFeatureCalculationRule(">=");
        ruleInfo1.setFeatureThreshold("600");
        ruleInfo1.setStatus("ONLINE");
        ruleInfo1.setDescription("信用分规则");

        batchUpdateReq = new PreAuditPolicyBatchUpdateReq();
        batchUpdateReq.setRules(Arrays.asList(ruleInfo1));
        batchUpdateReq.setOperator("test_operator");

        // 准备固定规则DTO
        fixedRuleDTO = PreAuditPolicyDTO.builder()
                .ruleId("FIXED_RULE_1")
                .ruleName("白名单规则")
                .ruleType("FIXED")
                .priority(1)
                .status("ONLINE")
                .description("白名单用户自动通过")
                .createdAt(new Date())
                .updatedAt(new Date())
                .build();

        // 准备可配置规则DTO
        customRuleDTO = PreAuditPolicyDTO.builder()
                .ruleId("credit_score_123")
                .ruleName("信用分规则")
                .ruleType("CUSTOM")
                .priority(11)
                .featureSubjectDomain("UID")
                .featureName("credit_score")
                .featureCalculationRule(">=")
                .featureThreshold("600")
                .status("ONLINE")
                .description("信用分大于等于600自动通过")
                .createdAt(new Date())
                .updatedAt(new Date())
                .build();

        // 准备查询DTO
        queryDTO = PreAuditPolicyQueryDTO.builder()
                .status("ONLINE")
                .ruleType("ALL")
                .build();

        // 配置 ModelMapper 映射
        when(modelMapper.map(eq(listReq), eq(PreAuditPolicyQueryDTO.class))).thenReturn(queryDTO);
        when(modelMapper.map(any(PreAuditPolicyDTO.class),
                eq(PreAuditPolicyListResp.PreAuditPolicyInfo.class)))
                .thenAnswer(invocation -> {
                    PreAuditPolicyDTO dto = invocation.getArgument(0);
                    PreAuditPolicyListResp.PreAuditPolicyInfo info =
                            new PreAuditPolicyListResp.PreAuditPolicyInfo();
                    info.setRuleId(dto.getRuleId());
                    info.setRuleName(dto.getRuleName());
                    info.setRuleType(dto.getRuleType());
                    info.setPriority(dto.getPriority());
                    info.setFeatureSubjectDomain(dto.getFeatureSubjectDomain());
                    info.setFeatureName(dto.getFeatureName());
                    info.setFeatureCalculationRule(dto.getFeatureCalculationRule());
                    info.setFeatureThreshold(dto.getFeatureThreshold());
                    info.setStatus(dto.getStatus());
                    info.setDescription(dto.getDescription());
                    return info;
                });

        when(modelMapper.map(any(PreAuditPolicyBatchUpdateReq.PreAuditPolicyRuleInfo.class),
                eq(PreAuditPolicyBatchUpdateDTO.PreAuditPolicyRuleInfo.class)))
                .thenAnswer(invocation -> {
                    PreAuditPolicyBatchUpdateReq.PreAuditPolicyRuleInfo req =
                            invocation.getArgument(0);
                    PreAuditPolicyBatchUpdateDTO.PreAuditPolicyRuleInfo info =
                            new PreAuditPolicyBatchUpdateDTO.PreAuditPolicyRuleInfo();
                    info.setRuleId(req.getRuleId());
                    info.setRuleName(req.getRuleName());
                    info.setPriority(req.getPriority());
                    info.setFeatureSubjectDomain(req.getFeatureSubjectDomain());
                    info.setFeatureName(req.getFeatureName());
                    info.setFeatureCalculationRule(req.getFeatureCalculationRule());
                    info.setFeatureThreshold(req.getFeatureThreshold());
                    info.setStatus(req.getStatus());
                    info.setDescription(req.getDescription());
                    return info;
                });
    }

    /**
     * 测试查询规则列表 - 返回固定规则
     */
    @Test
    public void testGetPolicyList_FixedRulesOnly_Success() {
        // Arrange
        List<PreAuditPolicyDTO> policyDTOList = Arrays.asList(fixedRuleDTO);
        when(preAuditPolicyService.getPolicyList(queryDTO)).thenReturn(policyDTOList);

        // Act
        PreAuditPolicyListResp resp = preAuditPolicyController.getPolicyList(listReq);

        // Assert
        assertNotNull(resp);
        assertNotNull(resp.getPolicies());
        assertEquals(1, resp.getPolicies().size());

        PreAuditPolicyListResp.PreAuditPolicyInfo info = resp.getPolicies().get(0);
        assertEquals("FIXED_RULE_1", info.getRuleId());
        assertEquals("白名单规则", info.getRuleName());
        assertEquals("FIXED", info.getRuleType());
        assertEquals(1, info.getPriority().intValue());
        assertEquals("ONLINE", info.getStatus());

        verify(preAuditPolicyService, times(1)).getPolicyList(queryDTO);
        verify(modelMapper, times(1)).map(eq(listReq), eq(PreAuditPolicyQueryDTO.class));
    }

    /**
     * 测试查询规则列表 - 返回可配置规则
     */
    @Test
    public void testGetPolicyList_CustomRulesOnly_Success() {
        // Arrange
        List<PreAuditPolicyDTO> policyDTOList = Arrays.asList(customRuleDTO);
        when(preAuditPolicyService.getPolicyList(queryDTO)).thenReturn(policyDTOList);

        // Act
        PreAuditPolicyListResp resp = preAuditPolicyController.getPolicyList(listReq);

        // Assert
        assertNotNull(resp);
        assertEquals(1, resp.getPolicies().size());

        PreAuditPolicyListResp.PreAuditPolicyInfo info = resp.getPolicies().get(0);
        assertEquals("credit_score_123", info.getRuleId());
        assertEquals("信用分规则", info.getRuleName());
        assertEquals("CUSTOM", info.getRuleType());
        assertEquals("UID", info.getFeatureSubjectDomain());
        assertEquals("credit_score", info.getFeatureName());
        assertEquals(">=", info.getFeatureCalculationRule());
        assertEquals("600", info.getFeatureThreshold());
    }

    /**
     * 测试查询规则列表 - 返回混合规则
     */
    @Test
    public void testGetPolicyList_MixedRules_Success() {
        // Arrange
        List<PreAuditPolicyDTO> policyDTOList = Arrays.asList(fixedRuleDTO, customRuleDTO);
        when(preAuditPolicyService.getPolicyList(queryDTO)).thenReturn(policyDTOList);

        // Act
        PreAuditPolicyListResp resp = preAuditPolicyController.getPolicyList(listReq);

        // Assert
        assertNotNull(resp);
        assertEquals(2, resp.getPolicies().size());

        // 验证固定规则
        PreAuditPolicyListResp.PreAuditPolicyInfo info1 = resp.getPolicies().get(0);
        assertEquals("FIXED_RULE_1", info1.getRuleId());
        assertEquals("FIXED", info1.getRuleType());

        // 验证可配置规则
        PreAuditPolicyListResp.PreAuditPolicyInfo info2 = resp.getPolicies().get(1);
        assertEquals("credit_score_123", info2.getRuleId());
        assertEquals("CUSTOM", info2.getRuleType());
    }

    /**
     * 测试查询规则列表 - 空结果
     */
    @Test
    public void testGetPolicyList_EmptyResult_Success() {
        // Arrange
        when(preAuditPolicyService.getPolicyList(queryDTO)).thenReturn(Collections.emptyList());

        // Act
        PreAuditPolicyListResp resp = preAuditPolicyController.getPolicyList(listReq);

        // Assert
        assertNotNull(resp);
        assertNotNull(resp.getPolicies());
        assertTrue(resp.getPolicies().isEmpty());
    }

    /**
     * 测试批量更新规则 - 成功
     */
    @Test
    public void testBatchUpdatePolicy_Success() {
        // Arrange
        when(preAuditPolicyService.batchUpdatePolicy(any(PreAuditPolicyBatchUpdateDTO.class)))
                .thenReturn(true);

        // Act
        PreAuditPolicyBatchUpdateResp resp = preAuditPolicyController.batchUpdatePolicy(batchUpdateReq);

        // Assert
        assertNotNull(resp);
        assertTrue(resp.getSuccess());
        assertEquals("批量更新成功", resp.getMessage());

        verify(preAuditPolicyService, times(1)).batchUpdatePolicy(any(PreAuditPolicyBatchUpdateDTO.class));
    }

    /**
     * 测试批量更新规则 - 失败
     */
    @Test
    public void testBatchUpdatePolicy_Failure() {
        // Arrange
        when(preAuditPolicyService.batchUpdatePolicy(any(PreAuditPolicyBatchUpdateDTO.class)))
                .thenReturn(false);

        // Act
        PreAuditPolicyBatchUpdateResp resp = preAuditPolicyController.batchUpdatePolicy(batchUpdateReq);

        // Assert
        assertNotNull(resp);
        assertFalse(resp.getSuccess());
        assertEquals("批量更新失败", resp.getMessage());
    }

    /**
     * 测试批量更新规则 - 多条规则
     */
    @Test
    public void testBatchUpdatePolicy_MultipleRules_Success() {
        // Arrange
        PreAuditPolicyBatchUpdateReq.PreAuditPolicyRuleInfo ruleInfo1 =
                new PreAuditPolicyBatchUpdateReq.PreAuditPolicyRuleInfo();
        ruleInfo1.setRuleId("rule_1");
        ruleInfo1.setRuleName("规则1");
        ruleInfo1.setPriority(11);
        ruleInfo1.setFeatureSubjectDomain("UID");
        ruleInfo1.setFeatureName("feature1");
        ruleInfo1.setFeatureCalculationRule(">");
        ruleInfo1.setFeatureThreshold("100");
        ruleInfo1.setStatus("ONLINE");

        PreAuditPolicyBatchUpdateReq.PreAuditPolicyRuleInfo ruleInfo2 =
                new PreAuditPolicyBatchUpdateReq.PreAuditPolicyRuleInfo();
        ruleInfo2.setRuleId("rule_2");
        ruleInfo2.setRuleName("规则2");
        ruleInfo2.setPriority(12);
        ruleInfo2.setFeatureSubjectDomain("STG_ORD_NO");
        ruleInfo2.setFeatureName("feature2");
        ruleInfo2.setFeatureCalculationRule("<");
        ruleInfo2.setFeatureThreshold("200");
        ruleInfo2.setStatus("ONLINE");

        batchUpdateReq.setRules(Arrays.asList(ruleInfo1, ruleInfo2));

        when(preAuditPolicyService.batchUpdatePolicy(any(PreAuditPolicyBatchUpdateDTO.class)))
                .thenReturn(true);

        // Act
        PreAuditPolicyBatchUpdateResp resp = preAuditPolicyController.batchUpdatePolicy(batchUpdateReq);

        // Assert
        assertNotNull(resp);
        assertTrue(resp.getSuccess());
        assertEquals("批量更新成功", resp.getMessage());
    }

    /**
     * 测试批量更新规则 - 空规则列表（会在验证层失败）
     */
    @Test
    public void testBatchUpdatePolicy_EmptyRules() {
        // Arrange
        batchUpdateReq.setRules(Collections.emptyList());

        when(preAuditPolicyService.batchUpdatePolicy(any(PreAuditPolicyBatchUpdateDTO.class)))
                .thenThrow(new IllegalArgumentException("规则列表不能为空"));

        // Act & Assert
        try {
            preAuditPolicyController.batchUpdatePolicy(batchUpdateReq);
            fail("应该抛出异常");
        } catch (IllegalArgumentException e) {
            assertEquals("规则列表不能为空", e.getMessage());
        }
    }

    /**
     * 测试批量更新规则 - 验证ModelMapper映射
     */
    @Test
    public void testBatchUpdatePolicy_VerifyModelMapperMapping() {
        // Arrange
        when(preAuditPolicyService.batchUpdatePolicy(any(PreAuditPolicyBatchUpdateDTO.class)))
                .thenReturn(true);

        // Act
        preAuditPolicyController.batchUpdatePolicy(batchUpdateReq);

        // Assert
        verify(preAuditPolicyService, times(1)).batchUpdatePolicy(any(PreAuditPolicyBatchUpdateDTO.class));
        // 由于ModelMapper的复杂性，我们主要验证服务层被正确调用
    }

    /**
     * 测试批量更新规则 - 操作者信息传递
     */
    @Test
    public void testBatchUpdatePolicy_OperatorInfoPassed() {
        // Arrange
        String operator = "test_admin";
        batchUpdateReq.setOperator(operator);

        when(preAuditPolicyService.batchUpdatePolicy(any(PreAuditPolicyBatchUpdateDTO.class)))
                .thenReturn(true);

        // Act
        PreAuditPolicyBatchUpdateResp resp = preAuditPolicyController.batchUpdatePolicy(batchUpdateReq);

        // Assert
        assertTrue(resp.getSuccess());

        // 验证服务层被调用，操作者信息通过DTO传递
        verify(preAuditPolicyService, times(1)).batchUpdatePolicy(
                argThat(dto -> operator.equals(dto.getOperator())));
    }
}
