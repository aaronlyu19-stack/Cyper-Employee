package cn.caijiajia.repayfront.audit.dto.preauditpolicy;

import cn.caijiajia.repayfront.audit.constants.FeatureCalculationRule;
import cn.caijiajia.repayfront.audit.constants.FeatureSubjectDomain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;

/**
 * RuleCondition 单元测试
 *
 * @author repayfront-dev
 * @since 2026-03-05
 */
@RunWith(MockitoJUnitRunner.class)
public class RuleConditionTest {

    private RuleCondition validRuleCondition;

    @BeforeEach
    public void setUp() {
        // 准备一个有效的规则条件对象
        validRuleCondition = RuleCondition.builder()
            .featureSubjectDomain(FeatureSubjectDomain.UID.getCode())
            .featureName("credit_score")
            .featureKey("credit_score_key")
            .featureCalculationRule(FeatureCalculationRule.GREATER_THAN_OR_EQUAL.getCode())
            .featureThreshold(600)
            .build();
    }

    /**
     * 测试解析有效的 JSON
     */
    @Test
    public void testParse_ValidJson_Success() {
        String json = "{\"featureSubjectDomain\":\"UID\",\"featureName\":\"credit_score\","
            + "\"featureKey\":\"credit_score_key\","
            + "\"featureCalculationRule\":\">=\",\"featureThreshold\":600}";

        RuleCondition condition = RuleCondition.parse(json);

        assertNotNull(condition);
        assertEquals(FeatureSubjectDomain.UID.getCode(), condition.getFeatureSubjectDomain());
        assertEquals("credit_score", condition.getFeatureName());
        assertEquals("credit_score_key", condition.getFeatureKey());
        assertEquals(FeatureCalculationRule.GREATER_THAN_OR_EQUAL.getCode(), condition.getFeatureCalculationRule());
        assertEquals(600, condition.getFeatureThreshold());
    }

    /**
     * 测试解析 null 字符串
     */
    @Test
    public void testParse_NullString_ReturnsNull() {
        RuleCondition condition = RuleCondition.parse(null);
        assertNull(condition);
    }

    /**
     * 测试解析空字符串
     */
    @Test
    public void testParse_EmptyString_ReturnsNull() {
        RuleCondition condition = RuleCondition.parse("   ");
        assertNull(condition);
    }

    /**
     * 测试解析无效的 JSON
     */
    @Test
    public void testParse_InvalidJson_ThrowsException() {
        String invalidJson = "{invalid json}";

        try {
            RuleCondition.parse(invalidJson);
            fail("应该抛出异常");
        } catch (RuntimeException e) {
            assertTrue(e.getMessage().contains("解析规则条件失败"));
        }
    }

    /**
     * 测试转换为 JSON
     */
    @Test
    public void testToJson_Success() {
        String json = validRuleCondition.toJson();

        assertNotNull(json);
        assertTrue(json.contains("\"featureSubjectDomain\":\"UID\""));
        assertTrue(json.contains("\"featureName\":\"credit_score\""));
        assertTrue(json.contains("\"featureKey\":\"credit_score_key\""));
        assertTrue(json.contains("\"featureCalculationRule\":\">=\""));
        assertTrue(json.contains("\"featureThreshold\":600"));
    }

    /**
     * 测试主题域验证 - 有效主题域
     */
    @Test
    public void testIsSubjectDomainValid_ValidDomain_ReturnsTrue() {
        assertTrue(validRuleCondition.isSubjectDomainValid());
        assertEquals(FeatureSubjectDomain.UID, validRuleCondition.getSubjectDomainEnum());
    }

    /**
     * 测试主题域验证 - 无效主题域
     */
    @Test
    public void testIsSubjectDomainValid_InvalidDomain_ReturnsFalse() {
        RuleCondition condition = RuleCondition.builder()
            .featureSubjectDomain("INVALID_DOMAIN")
            .featureName("test_feature")
            .featureCalculationRule(FeatureCalculationRule.EQUAL.getCode())
            .featureThreshold("value")
            .build();

        assertFalse(condition.isSubjectDomainValid());
        assertNull(condition.getSubjectDomainEnum());
    }

    /**
     * 测试操作符验证 - 有效操作符
     */
    @Test
    public void testIsCalculationRuleValid_ValidRule_ReturnsTrue() {
        assertTrue(validRuleCondition.isCalculationRuleValid());
        assertEquals(FeatureCalculationRule.GREATER_THAN_OR_EQUAL, validRuleCondition.getCalculationRuleEnum());
    }

    /**
     * 测试操作符验证 - 无效操作符
     */
    @Test
    public void testIsCalculationRuleValid_InvalidRule_ReturnsFalse() {
        RuleCondition condition = RuleCondition.builder()
            .featureSubjectDomain(FeatureSubjectDomain.UID.getCode())
            .featureName("test_feature")
            .featureCalculationRule("INVALID_OPERATOR")
            .featureThreshold("value")
            .build();

        assertFalse(condition.isCalculationRuleValid());
        assertNull(condition.getCalculationRuleEnum());
    }

    /**
     * 测试完整验证 - 有效规则
     */
    @Test
    public void testIsValid_ValidRule_ReturnsTrue() {
        assertTrue(validRuleCondition.isValid());
    }

    /**
     * 测试完整验证 - 缺少主题域
     */
    @Test
    public void testIsValid_MissingSubjectDomain_ReturnsFalse() {
        RuleCondition condition = RuleCondition.builder()
            .featureName("test_feature")
            .featureCalculationRule(FeatureCalculationRule.EQUAL.getCode())
            .featureThreshold("value")
            .build();

        assertFalse(condition.isValid());
    }

    /**
     * 测试完整验证 - 缺少特征名
     */
    @Test
    public void testIsValid_MissingFeatureName_ReturnsFalse() {
        RuleCondition condition = RuleCondition.builder()
            .featureSubjectDomain(FeatureSubjectDomain.UID.getCode())
            .featureName(null)
            .featureCalculationRule(FeatureCalculationRule.EQUAL.getCode())
            .featureThreshold("value")
            .build();

        assertFalse(condition.isValid());
    }

    /**
     * 测试完整验证 - 特征名为空字符串
     */
    @Test
    public void testIsValid_EmptyFeatureName_ReturnsFalse() {
        RuleCondition condition = RuleCondition.builder()
            .featureSubjectDomain(FeatureSubjectDomain.UID.getCode())
            .featureName("   ")
            .featureCalculationRule(FeatureCalculationRule.EQUAL.getCode())
            .featureThreshold("value")
            .build();

        assertFalse(condition.isValid());
    }

    /**
     * 测试完整验证 - 缺少阈值
     */
    @Test
    public void testIsValid_MissingThreshold_ReturnsFalse() {
        RuleCondition condition = RuleCondition.builder()
            .featureSubjectDomain(FeatureSubjectDomain.UID.getCode())
            .featureName("test_feature")
            .featureCalculationRule(FeatureCalculationRule.EQUAL.getCode())
            .featureThreshold(null)
            .build();

        assertFalse(condition.isValid());
    }

    /**
     * 测试获取阈值字符串 - 整数阈值
     */
    @Test
    public void testGetFeatureThresholdAsString_IntegerThreshold() {
        assertEquals("600", validRuleCondition.getFeatureThresholdAsString());
    }

    /**
     * 测试获取阈值字符串 - 字符串阈值
     */
    @Test
    public void testGetFeatureThresholdAsString_StringThreshold() {
        RuleCondition condition = RuleCondition.builder()
            .featureSubjectDomain(FeatureSubjectDomain.UID.getCode())
            .featureName("test_feature")
            .featureCalculationRule(FeatureCalculationRule.EQUAL.getCode())
            .featureThreshold("test_value")
            .build();

        assertEquals("test_value", condition.getFeatureThresholdAsString());
    }

    /**
     * 测试获取阈值字符串 - null 阈值
     */
    @Test
    public void testGetFeatureThresholdAsString_NullThreshold() {
        RuleCondition condition = RuleCondition.builder()
            .featureSubjectDomain(FeatureSubjectDomain.UID.getCode())
            .featureName("test_feature")
            .featureCalculationRule(FeatureCalculationRule.EQUAL.getCode())
            .featureThreshold(null)
            .build();

        assertNull(condition.getFeatureThresholdAsString());
    }

    /**
     * 测试主题域枚举 - UID
     */
    @Test
    public void testGetSubjectDomainEnum_UID() {
        RuleCondition condition = RuleCondition.builder()
            .featureSubjectDomain(FeatureSubjectDomain.UID.getCode())
            .build();

        assertEquals(FeatureSubjectDomain.UID, condition.getSubjectDomainEnum());
    }

    /**
     * 测试主题域枚举 - STG_ORD_NO
     */
    @Test
    public void testGetSubjectDomainEnum_STG_ORD_NO() {
        RuleCondition condition = RuleCondition.builder()
            .featureSubjectDomain(FeatureSubjectDomain.STG_ORD_NO.getCode())
            .build();

        assertEquals(FeatureSubjectDomain.STG_ORD_NO, condition.getSubjectDomainEnum());
    }

    /**
     * 测试所有操作符枚举
     */
    @Test
    public void testAllCalculationRuleEnums() {
        RuleCondition condition = RuleCondition.builder()
            .featureSubjectDomain(FeatureSubjectDomain.UID.getCode())
            .featureName("test_feature")
            .featureThreshold(100)
            .build();

        // 测试大于
        condition.setFeatureCalculationRule(FeatureCalculationRule.GREATER_THAN.getCode());
        assertEquals(FeatureCalculationRule.GREATER_THAN, condition.getCalculationRuleEnum());

        // 测试大于等于
        condition.setFeatureCalculationRule(FeatureCalculationRule.GREATER_THAN_OR_EQUAL.getCode());
        assertEquals(FeatureCalculationRule.GREATER_THAN_OR_EQUAL, condition.getCalculationRuleEnum());

        // 测试等于
        condition.setFeatureCalculationRule(FeatureCalculationRule.EQUAL.getCode());
        assertEquals(FeatureCalculationRule.EQUAL, condition.getCalculationRuleEnum());

        // 测试小于
        condition.setFeatureCalculationRule(FeatureCalculationRule.LESS_THAN.getCode());
        assertEquals(FeatureCalculationRule.LESS_THAN, condition.getCalculationRuleEnum());

        // 测试小于等于
        condition.setFeatureCalculationRule(FeatureCalculationRule.LESS_THAN_OR_EQUAL.getCode());
        assertEquals(FeatureCalculationRule.LESS_THAN_OR_EQUAL, condition.getCalculationRuleEnum());

        // 测试不等于
        condition.setFeatureCalculationRule(FeatureCalculationRule.NOT_EQUAL.getCode());
        assertEquals(FeatureCalculationRule.NOT_EQUAL, condition.getCalculationRuleEnum());
    }

    /**
     * 测试序列化和反序列化往返
     */
    @Test
    public void testSerialization_RoundTrip_Success() {
        String json = validRuleCondition.toJson();
        RuleCondition parsed = RuleCondition.parse(json);

        assertEquals(validRuleCondition.getFeatureSubjectDomain(), parsed.getFeatureSubjectDomain());
        assertEquals(validRuleCondition.getFeatureName(), parsed.getFeatureName());
        assertEquals(validRuleCondition.getFeatureKey(), parsed.getFeatureKey());
        assertEquals(validRuleCondition.getFeatureCalculationRule(), parsed.getFeatureCalculationRule());
        assertEquals(validRuleCondition.getFeatureThreshold(), parsed.getFeatureThreshold());
    }

    /**
     * 测试订单主题域规则条件
     */
    @Test
    public void testOrderSubjectDomainRuleCondition() {
        RuleCondition condition = RuleCondition.builder()
            .featureSubjectDomain(FeatureSubjectDomain.STG_ORD_NO.getCode())
            .featureName("order_amount")
            .featureCalculationRule(FeatureCalculationRule.LESS_THAN.getCode())
            .featureThreshold(10000)
            .build();

        assertTrue(condition.isValid());
        assertEquals(FeatureSubjectDomain.STG_ORD_NO, condition.getSubjectDomainEnum());
        assertEquals("order_amount", condition.getFeatureName());
        assertEquals(FeatureCalculationRule.LESS_THAN, condition.getCalculationRuleEnum());
        assertEquals("10000", condition.getFeatureThresholdAsString());
    }

    /**
     * 测试使用字符串阈值的规则条件
     */
    @Test
    public void testStringThresholdRuleCondition() {
        RuleCondition condition = RuleCondition.builder()
            .featureSubjectDomain(FeatureSubjectDomain.UID.getCode())
            .featureName("user_level")
            .featureCalculationRule(FeatureCalculationRule.EQUAL.getCode())
            .featureThreshold("VIP")
            .build();

        assertTrue(condition.isValid());
        assertEquals("VIP", condition.getFeatureThresholdAsString());
    }

    /**
     * 测试使用小数阈值的规则条件
     */
    @Test
    public void testDecimalThresholdRuleCondition() {
        RuleCondition condition = RuleCondition.builder()
            .featureSubjectDomain(FeatureSubjectDomain.STG_ORD_NO.getCode())
            .featureName("order_amount")
            .featureCalculationRule(FeatureCalculationRule.GREATER_THAN.getCode())
            .featureThreshold(999.99)
            .build();

        assertTrue(condition.isValid());
        assertEquals("999.99", condition.getFeatureThresholdAsString());
    }
}
