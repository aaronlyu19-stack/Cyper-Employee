package cn.caijiajia.repayfront.audit.service.impl;

import cn.caijiajia.repayfront.audit.constants.FeatureCalculationRule;
import cn.caijiajia.repayfront.audit.constants.FeatureSubjectDomain;
import cn.caijiajia.repayfront.audit.dto.preauditpolicy.PreAuditPolicyBatchUpdateDTO;
import cn.caijiajia.repayfront.audit.dto.preauditpolicy.PreAuditPolicyDTO;
import cn.caijiajia.repayfront.audit.dto.preauditpolicy.PreAuditPolicyQueryDTO;
import cn.caijiajia.repayfront.mysql.domain.TPreAuditPolicy;
import cn.caijiajia.repayfront.mysql.mapper.TPreAuditPolicyMapper;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * PreAuditPolicyServiceImpl 单元测试
 *
 * @author repayfront-dev
 * @since 2026-03-05
 */
@RunWith(MockitoJUnitRunner.class)
public class PreAuditPolicyServiceImplTest {

    @Mock
    private TPreAuditPolicyMapper preAuditPolicyMapper;

    @InjectMocks
    private PreAuditPolicyServiceImpl preAuditPolicyService;

    private TPreAuditPolicy fixedRule1;
    private TPreAuditPolicy fixedRule2;
    private TPreAuditPolicy customRule1;

    @Before
    public void setUp() {
        // 准备固定规则测试数据
        fixedRule1 = TPreAuditPolicy.builder()
                .ruleId("FIXED_RULE_1")
                .ruleName("白名单规则")
                .ruleType("FIXED")
                .priority(1)
                .ruleCondition(null)
                .status("ONLINE")
                .description("白名单用户自动通过")
                .createdAt(new Date(System.currentTimeMillis() - 86400000))
                .updatedAt(new Date())
                .build();

        fixedRule2 = TPreAuditPolicy.builder()
                .ruleId("FIXED_RULE_2")
                .ruleName("无缝V2订单规则")
                .ruleType("FIXED")
                .priority(2)
                .ruleCondition(null)
                .status("ONLINE")
                .description("无缝V2订单自动通过")
                .createdAt(new Date(System.currentTimeMillis() - 86400000))
                .updatedAt(new Date())
                .build();

        // 准备可配置规则测试数据
        String ruleConditionJson = "{\"featureSubjectDomain\":\"UID\",\"featureName\":\"credit_score\","
                + "\"featureKey\":\"credit_score_key\","
                + "\"featureCalculationRule\":\">=\",\"featureThreshold\":600}";
        customRule1 = TPreAuditPolicy.builder()
                .ruleId("credit_score_1234567890")
                .ruleName("信用分规则")
                .ruleType("CUSTOM")
                .priority(11)
                .ruleCondition(ruleConditionJson)
                .status("ONLINE")
                .description("信用分大于等于600自动通过")
                .createdAt(new Date(System.currentTimeMillis() - 86400000))
                .updatedAt(new Date())
                .build();
    }

    /**
     * 测试查询规则列表 - 查询所有在线规则
     */
    @Test
    public void testGetPolicyList_OnlineOnly_Success() {
        // Arrange
        List<TPreAuditPolicy> allPolicies = Arrays.asList(fixedRule1, fixedRule2, customRule1);
        when(preAuditPolicyMapper.findAll()).thenReturn(allPolicies);

        PreAuditPolicyQueryDTO request = PreAuditPolicyQueryDTO.builder()
                .status("ONLINE")
                .build();

        // Act
        List<PreAuditPolicyDTO> result = preAuditPolicyService.getPolicyList(request);

        // Assert
        assertEquals(3, result.size());
        assertTrue(result.stream().allMatch(p -> "ONLINE".equals(p.getStatus())));
        verify(preAuditPolicyMapper, times(1)).findAll();
    }

    /**
     * 测试查询规则列表 - 只查询固定规则
     */
    @Test
    public void testGetPolicyList_FixedRulesOnly_Success() {
        // Arrange
        List<TPreAuditPolicy> allPolicies = Arrays.asList(fixedRule1, fixedRule2, customRule1);
        when(preAuditPolicyMapper.findAll()).thenReturn(allPolicies);

        PreAuditPolicyQueryDTO request = PreAuditPolicyQueryDTO.builder()
                .ruleType("FIXED")
                .build();

        // Act
        List<PreAuditPolicyDTO> result = preAuditPolicyService.getPolicyList(request);

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(p -> "FIXED".equals(p.getRuleType())));
        verify(preAuditPolicyMapper, times(1)).findAll();
    }

    /**
     * 测试查询规则列表 - 只查询可配置规则
     */
    @Test
    public void testGetPolicyList_CustomRulesOnly_Success() {
        // Arrange
        List<TPreAuditPolicy> allPolicies = Arrays.asList(fixedRule1, fixedRule2, customRule1);
        when(preAuditPolicyMapper.findAll()).thenReturn(allPolicies);

        PreAuditPolicyQueryDTO request = PreAuditPolicyQueryDTO.builder()
                .ruleType("CUSTOM")
                .build();

        // Act
        List<PreAuditPolicyDTO> result = preAuditPolicyService.getPolicyList(request);

        // Assert
        assertEquals(1, result.size());
        assertEquals("CUSTOM", result.get(0).getRuleType());
        assertEquals("credit_score_1234567890", result.get(0).getRuleId());
        assertEquals("UID", result.get(0).getFeatureSubjectDomain());
        assertEquals("credit_score", result.get(0).getFeatureName());
        assertEquals("credit_score_key", result.get(0).getFeatureKey());
        assertEquals(">=", result.get(0).getFeatureCalculationRule());
        assertEquals("600", result.get(0).getFeatureThreshold());
        verify(preAuditPolicyMapper, times(1)).findAll();
    }

    /**
     * 测试查询规则列表 - 空结果
     */
    @Test
    public void testGetPolicyList_EmptyResult_Success() {
        // Arrange
        when(preAuditPolicyMapper.findAll()).thenReturn(Collections.emptyList());

        PreAuditPolicyQueryDTO request = PreAuditPolicyQueryDTO.builder()
                .status("OFFLINE")
                .build();

        // Act
        List<PreAuditPolicyDTO> result = preAuditPolicyService.getPolicyList(request);

        // Assert
        assertTrue(result.isEmpty());
        verify(preAuditPolicyMapper, times(1)).findAll();
    }

    /**
     * 测试批量更新规则 - 新增规则
     */
    @Test
    public void testBatchUpdatePolicy_InsertNew_Success() {
        // Arrange
        when(preAuditPolicyMapper.findAll()).thenReturn(Collections.emptyList());

        PreAuditPolicyBatchUpdateDTO request = PreAuditPolicyBatchUpdateDTO.builder()
                .operator("test_operator")
                .rules(Arrays.asList(
                        new PreAuditPolicyBatchUpdateDTO.PreAuditPolicyRuleInfo(
                                "test_rule_1",
                                "测试规则1",
                                11,
                                FeatureSubjectDomain.UID.getCode(),
                                "test_feature",
                                "test_feature_key",
                                FeatureCalculationRule.GREATER_THAN.getCode(),
                                "100",
                                "ONLINE",
                                "测试描述"
                        )
                ))
                .build();

        // Act
        boolean result = preAuditPolicyService.batchUpdatePolicy(request);

        // Assert
        assertTrue(result);
        verify(preAuditPolicyMapper, times(1)).save(any(TPreAuditPolicy.class));
    }

    /**
     * 测试批量更新规则 - 自动生成ruleId
     */
    @Test
    public void testBatchUpdatePolicy_AutoGenerateRuleId_Success() {
        // Arrange
        when(preAuditPolicyMapper.findAll()).thenReturn(Collections.emptyList());

        PreAuditPolicyBatchUpdateDTO request = PreAuditPolicyBatchUpdateDTO.builder()
                .operator("test_operator")
                .rules(Arrays.asList(
                        new PreAuditPolicyBatchUpdateDTO.PreAuditPolicyRuleInfo(
                                null,
                                null,
                                11,
                                FeatureSubjectDomain.UID.getCode(),
                                "auto_feature_name",
                                "auto_feature_key",
                                FeatureCalculationRule.GREATER_THAN.getCode(),
                                "100",
                                "ONLINE",
                                "自动生成ID的测试规则"
                        )
                ))
                .build();

        // Act
        boolean result = preAuditPolicyService.batchUpdatePolicy(request);

        // Assert
        assertTrue(result);

        ArgumentCaptor<TPreAuditPolicy> captor = ArgumentCaptor.forClass(TPreAuditPolicy.class);
        verify(preAuditPolicyMapper, times(1)).save(captor.capture());

        TPreAuditPolicy savedPolicy = captor.getValue();
        assertNotNull(savedPolicy.getRuleId());
        assertTrue(savedPolicy.getRuleId().startsWith("auto_feature_name_"));
        assertEquals("auto_feature_name", savedPolicy.getRuleName());
    }

    /**
     * 测试批量更新规则 - 更新现有规则
     */
    @Test
    public void testBatchUpdatePolicy_UpdateExisting_Success() {
        // Arrange
        TPreAuditPolicy existingRule = TPreAuditPolicy.builder()
                .ruleId("existing_rule")
                .ruleName("旧规则名")
                .priority(11)
                .ruleCondition("{\"featureSubjectDomain\":\"UID\",\"featureName\":\"old_feature\","
                        + "\"featureCalculationRule\":\">\",\"featureThreshold\":100}")
                .status("ONLINE")
                .description("旧描述")
                .createdBy("old_operator")
                .updatedBy("old_operator")
                .build();

        when(preAuditPolicyMapper.findAll()).thenReturn(Collections.singletonList(existingRule));

        PreAuditPolicyBatchUpdateDTO request = PreAuditPolicyBatchUpdateDTO.builder()
                .operator("new_operator")
                .rules(Arrays.asList(
                        new PreAuditPolicyBatchUpdateDTO.PreAuditPolicyRuleInfo(
                                "existing_rule",
                                "新规则名",
                                12,
                                FeatureSubjectDomain.STG_ORD_NO.getCode(),
                                "new_feature",
                                "new_feature_key",
                                FeatureCalculationRule.LESS_THAN.getCode(),
                                "200",
                                "OFFLINE",
                                "新描述"
                        )
                ))
                .build();

        // Act
        boolean result = preAuditPolicyService.batchUpdatePolicy(request);

        // Assert
        assertTrue(result);
        verify(preAuditPolicyMapper, times(1)).updateByPrimaryKey(any(TPreAuditPolicy.class));
        verify(preAuditPolicyMapper, never()).save(any(TPreAuditPolicy.class));
    }

    /**
     * 测试批量更新规则 - 无效的featureSubjectDomain
     */
    @Test
    public void testBatchUpdatePolicy_InvalidFeatureSubjectDomain_ThrowsException() {
        // Arrange
        when(preAuditPolicyMapper.findAll()).thenReturn(Collections.emptyList());

        PreAuditPolicyBatchUpdateDTO request = PreAuditPolicyBatchUpdateDTO.builder()
                .operator("test_operator")
                .rules(Arrays.asList(
                        new PreAuditPolicyBatchUpdateDTO.PreAuditPolicyRuleInfo(
                                "test_rule",
                                null,
                                11,
                                "INVALID_DOMAIN",
                                "test_feature",
                                "test_feature_key",
                                FeatureCalculationRule.GREATER_THAN.getCode(),
                                "100",
                                "ONLINE",
                                null
                        )
                ))
                .build();

        // Act & Assert
        try {
            preAuditPolicyService.batchUpdatePolicy(request);
            fail("应该抛出 IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("无效的 featureSubjectDomain"));
        }

        verify(preAuditPolicyMapper, never()).save(any(TPreAuditPolicy.class));
    }

    /**
     * 测试批量更新规则 - 无效的featureCalculationRule
     */
    @Test
    public void testBatchUpdatePolicy_InvalidFeatureCalculationRule_ThrowsException() {
        // Arrange
        when(preAuditPolicyMapper.findAll()).thenReturn(Collections.emptyList());

        PreAuditPolicyBatchUpdateDTO request = PreAuditPolicyBatchUpdateDTO.builder()
                .operator("test_operator")
                .rules(Arrays.asList(
                        new PreAuditPolicyBatchUpdateDTO.PreAuditPolicyRuleInfo(
                                "test_rule",
                                null,
                                11,
                                FeatureSubjectDomain.UID.getCode(),
                                "test_feature",
                                "test_feature_key",
                                "INVALID_OPERATOR",
                                "100",
                                "ONLINE",
                                null
                        )
                ))
                .build();

        // Act & Assert
        try {
            preAuditPolicyService.batchUpdatePolicy(request);
            fail("应该抛出 IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("无效的 featureCalculationRule"));
        }

        verify(preAuditPolicyMapper, never()).save(any(TPreAuditPolicy.class));
    }

    /**
     * 测试批量更新规则 - 空规则列表
     */
    @Test
    public void testBatchUpdatePolicy_EmptyRules_ThrowsException() {
        // Arrange
        PreAuditPolicyBatchUpdateDTO request = PreAuditPolicyBatchUpdateDTO.builder()
                .operator("test_operator")
                .rules(Collections.emptyList())
                .build();

        // Act & Assert
        try {
            preAuditPolicyService.batchUpdatePolicy(request);
            fail("应该抛出 IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("规则列表不能为空"));
        }

        verify(preAuditPolicyMapper, never()).save(any(TPreAuditPolicy.class));
    }

    /**
     * 测试批量更新规则 - 混合新增和更新
     */
    @Test
    public void testBatchUpdatePolicy_MixedInsertAndUpdate_Success() {
        // Arrange
        TPreAuditPolicy existingRule = TPreAuditPolicy.builder()
                .ruleId("existing_rule")
                .ruleName("已存在的规则")
                .priority(11)
                .ruleCondition("{\"featureSubjectDomain\":\"UID\",\"featureName\":\"existing\","
                        + "\"featureCalculationRule\":\">\",\"featureThreshold\":100}")
                .status("ONLINE")
                .description("已存在的描述")
                .build();

        when(preAuditPolicyMapper.findAll()).thenReturn(Collections.singletonList(existingRule));

        PreAuditPolicyBatchUpdateDTO request = PreAuditPolicyBatchUpdateDTO.builder()
                .operator("test_operator")
                .rules(Arrays.asList(
                        new PreAuditPolicyBatchUpdateDTO.PreAuditPolicyRuleInfo(
                                "existing_rule",
                                "更新的规则名",
                                12,
                                FeatureSubjectDomain.UID.getCode(),
                                "updated_feature",
                                "updated_feature_key",
                                FeatureCalculationRule.GREATER_THAN.getCode(),
                                "200",
                                "OFFLINE",
                                "更新的描述"
                        ),
                        new PreAuditPolicyBatchUpdateDTO.PreAuditPolicyRuleInfo(
                                "new_rule",
                                null,
                                13,
                                FeatureSubjectDomain.STG_ORD_NO.getCode(),
                                "new_feature",
                                "new_feature_key",
                                FeatureCalculationRule.LESS_THAN.getCode(),
                                "300",
                                "ONLINE",
                                "新增的规则"
                        )
                ))
                .build();

        // Act
        boolean result = preAuditPolicyService.batchUpdatePolicy(request);

        // Assert
        assertTrue(result);
        verify(preAuditPolicyMapper, times(1)).updateByPrimaryKey(any(TPreAuditPolicy.class));
        verify(preAuditPolicyMapper, times(1)).save(any(TPreAuditPolicy.class));
    }
}
