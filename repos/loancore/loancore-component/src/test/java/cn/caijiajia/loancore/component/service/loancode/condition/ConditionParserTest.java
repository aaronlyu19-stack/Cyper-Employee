package cn.caijiajia.loancore.component.service.loancode.condition;

import cn.caijiajia.loancore.common.type.CompensateStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.component.bo.common.TermChangeBO;
import org.junit.Assert;
import org.junit.Test;

/**
 * ConditionParser单元测试
 *
 * @author zfl
 * @date 2025/12/22
 */
public class ConditionParserTest {

    // ==================== 简单条件解析测试 ====================

    /**
     * 测试解析简单的 EQUALS 条件
     */
    @Test
    public void testParseSimpleEquals() {
        String expression = "postOutAccountStatus == Y";
        ConditionExpression condition = ConditionParser.parse(expression);

        Assert.assertNotNull(condition);
        Assert.assertTrue(condition instanceof FieldCondition);

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .build();

        Assert.assertTrue(condition.evaluate(termChangeBO));
    }

    /**
     * 测试解析简单的 NOT_EQUALS 条件
     */
    @Test
    public void testParseSimpleNotEquals() {
        String expression = "postCompensatedStatus != Y";
        ConditionExpression condition = ConditionParser.parse(expression);

        Assert.assertNotNull(condition);
        Assert.assertTrue(condition instanceof FieldCondition);

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postCompensatedStatus(CompensateStatus.N)
                .build();

        Assert.assertTrue(condition.evaluate(termChangeBO));
    }

    /**
     * 测试解析简单的 IN 条件
     */
    @Test
    public void testParseSimpleIn() {
        String expression = "postCompensatedStatus in N,P";
        ConditionExpression condition = ConditionParser.parse(expression);

        Assert.assertNotNull(condition);
        Assert.assertTrue(condition instanceof FieldCondition);

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postCompensatedStatus(CompensateStatus.P)
                .build();

        Assert.assertTrue(condition.evaluate(termChangeBO));
    }

    /**
     * 测试解析带空格的条件
     */
    @Test
    public void testParseWithSpaces() {
        String expression = "  postOutAccountStatus   ==   Y  ";
        ConditionExpression condition = ConditionParser.parse(expression);

        Assert.assertNotNull(condition);

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .build();

        Assert.assertTrue(condition.evaluate(termChangeBO));
    }

    // ==================== AND 条件解析测试 ====================

    /**
     * 测试解析 AND 条件
     */
    @Test
    public void testParseAndCondition() {
        String expression = "postOutAccountStatus == Y && postCompensatedStatus == N";
        ConditionExpression condition = ConditionParser.parse(expression);

        Assert.assertNotNull(condition);
        Assert.assertTrue(condition instanceof AndCondition);

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.N)
                .build();

        Assert.assertTrue(condition.evaluate(termChangeBO));
    }

    /**
     * 测试解析多个 AND 条件
     */
    @Test
    public void testParseMultipleAndConditions() {
        String expression = "postOutAccountStatus == Y && postCompensatedStatus == N && preOutAccountStatus == N";
        ConditionExpression condition = ConditionParser.parse(expression);

        Assert.assertNotNull(condition);
        Assert.assertTrue(condition instanceof AndCondition);

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.N)
                .preOutAccountStatus(Indicator.N)
                .build();

        Assert.assertTrue(condition.evaluate(termChangeBO));
    }

    // ==================== OR 条件解析测试 ====================

    /**
     * 测试解析 OR 条件
     */
    @Test
    public void testParseOrCondition() {
        String expression = "postOutAccountStatus == Y || postCompensatedStatus == Y";
        ConditionExpression condition = ConditionParser.parse(expression);

        Assert.assertNotNull(condition);
        Assert.assertTrue(condition instanceof OrCondition);

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.N)
                .build();

        Assert.assertTrue(condition.evaluate(termChangeBO));
    }

    /**
     * 测试解析多个 OR 条件
     */
    @Test
    public void testParseMultipleOrConditions() {
        String expression = "postOutAccountStatus == Y || postCompensatedStatus == Y || preOutAccountStatus == Y";
        ConditionExpression condition = ConditionParser.parse(expression);

        Assert.assertNotNull(condition);
        Assert.assertTrue(condition instanceof OrCondition);

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.N)
                .postCompensatedStatus(CompensateStatus.Y)
                .preOutAccountStatus(Indicator.N)
                .build();

        Assert.assertTrue(condition.evaluate(termChangeBO));
    }

    // ==================== NOT 条件解析测试 ====================

    /**
     * 测试解析 NOT 条件
     */
    @Test
    public void testParseNotCondition() {
        String expression = "!(postOutAccountStatus == Y)";
        ConditionExpression condition = ConditionParser.parse(expression);

        Assert.assertNotNull(condition);
        Assert.assertTrue(condition instanceof NotCondition);

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.N)
                .build();

        Assert.assertTrue(condition.evaluate(termChangeBO));
    }

    /**
     * 测试解析 NOT 条件（不带括号）
     */
    @Test
    public void testParseNotConditionWithoutParentheses() {
        String expression = "!postOutAccountStatus == Y";
        ConditionExpression condition = ConditionParser.parse(expression);

        Assert.assertNotNull(condition);
        Assert.assertTrue(condition instanceof NotCondition);
    }

    // ==================== 括号分组测试 ====================

    /**
     * 测试解析带括号的简单条件
     */
    @Test
    public void testParseParentheses() {
        String expression = "(postOutAccountStatus == Y)";
        ConditionExpression condition = ConditionParser.parse(expression);

        Assert.assertNotNull(condition);
        Assert.assertTrue(condition instanceof FieldCondition);

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .build();

        Assert.assertTrue(condition.evaluate(termChangeBO));
    }

    /**
     * 测试解析复杂括号分组 - (A || B) && C
     */
    @Test
    public void testParseComplexParentheses_OrAndAnd() {
        String expression = "(postOutAccountStatus == Y || postOutAccountStatus == N) && postCompensatedStatus != Y";
        ConditionExpression condition = ConditionParser.parse(expression);

        Assert.assertNotNull(condition);
        Assert.assertTrue(condition instanceof AndCondition);

        // Case 1: postOutAccountStatus = Y, postCompensatedStatus = N
        TermChangeBO termChangeBO1 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.N)
                .build();
        Assert.assertTrue(condition.evaluate(termChangeBO1));

        // Case 2: postOutAccountStatus = N, postCompensatedStatus = Y (应该失败)
        TermChangeBO termChangeBO2 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.N)
                .postCompensatedStatus(CompensateStatus.Y)
                .build();
        Assert.assertFalse(condition.evaluate(termChangeBO2));
    }

    /**
     * 测试解析复杂括号分组 - A && (B || C)
     */
    @Test
    public void testParseComplexParentheses_AndAndOr() {
        String expression = "postOutAccountStatus == Y && (postCompensatedStatus == N || postCompensatedStatus == P)";
        ConditionExpression condition = ConditionParser.parse(expression);

        Assert.assertNotNull(condition);

        // Case 1: postOutAccountStatus = Y, postCompensatedStatus = N
        TermChangeBO termChangeBO1 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.N)
                .build();
        Assert.assertTrue(condition.evaluate(termChangeBO1));

        // Case 2: postOutAccountStatus = Y, postCompensatedStatus = P
        TermChangeBO termChangeBO2 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.P)
                .build();
        Assert.assertTrue(condition.evaluate(termChangeBO2));

        // Case 3: postOutAccountStatus = N (应该失败)
        TermChangeBO termChangeBO3 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.N)
                .postCompensatedStatus(CompensateStatus.N)
                .build();
        Assert.assertFalse(condition.evaluate(termChangeBO3));
    }

    /**
     * 测试解析嵌套括号 - ((A && B) || C)
     */
    @Test
    public void testParseNestedParentheses() {
        String expression = "((postOutAccountStatus == Y && preOutAccountStatus == N) || postCompensatedStatus == Y)";
        ConditionExpression condition = ConditionParser.parse(expression);

        Assert.assertNotNull(condition);

        // Case 1: 第一个括号内条件满足
        TermChangeBO termChangeBO1 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .preOutAccountStatus(Indicator.N)
                .postCompensatedStatus(CompensateStatus.N)
                .build();
        Assert.assertTrue(condition.evaluate(termChangeBO1));

        // Case 2: 第二个条件满足
        TermChangeBO termChangeBO2 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.N)
                .preOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.Y)
                .build();
        Assert.assertTrue(condition.evaluate(termChangeBO2));

        // Case 3: 都不满足
        TermChangeBO termChangeBO3 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.N)
                .preOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.N)
                .build();
        Assert.assertFalse(condition.evaluate(termChangeBO3));
    }

    // ==================== 混合操作符优先级测试 ====================

    /**
     * 测试操作符优先级 - OR 优先级低于 AND
     * A || B && C 应该解析为 A || (B && C)
     */
    @Test
    public void testOperatorPrecedence_OrAndAnd() {
        String expression = "postOutAccountStatus == N || postCompensatedStatus == N && preOutAccountStatus == Y";
        ConditionExpression condition = ConditionParser.parse(expression);

        Assert.assertNotNull(condition);
        Assert.assertTrue(condition instanceof OrCondition);

        // Case 1: postOutAccountStatus = N (第一个条件满足，整个OR为true)
        TermChangeBO termChangeBO1 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.N)
                .postCompensatedStatus(CompensateStatus.Y)
                .preOutAccountStatus(Indicator.N)
                .build();
        Assert.assertTrue(condition.evaluate(termChangeBO1));

        // Case 2: B && C 满足
        TermChangeBO termChangeBO2 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.N)
                .preOutAccountStatus(Indicator.Y)
                .build();
        Assert.assertTrue(condition.evaluate(termChangeBO2));

        // Case 3: 都不满足
        TermChangeBO termChangeBO3 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.Y)
                .preOutAccountStatus(Indicator.N)
                .build();
        Assert.assertFalse(condition.evaluate(termChangeBO3));
    }

    // ==================== 边界情况测试 ====================

    /**
     * 测试空字符串
     */
    @Test
    public void testParseEmptyString() {
        String expression = "";
        ConditionExpression condition = ConditionParser.parse(expression);

        Assert.assertNull(condition);
    }

    /**
     * 测试null字符串
     */
    @Test
    public void testParseNullString() {
        ConditionExpression condition = ConditionParser.parse(null);

        Assert.assertNull(condition);
    }

    /**
     * 测试只有空格的字符串
     */
    @Test
    public void testParseWhitespaceOnly() {
        String expression = "   ";
        ConditionExpression condition = ConditionParser.parse(expression);

        Assert.assertNull(condition);
    }

    /**
     * 测试无效的表达式（缺少操作符）
     */
    @Test(expected = IllegalArgumentException.class)
    public void testParseInvalidExpression_NoOperator() {
        String expression = "postOutAccountStatus Y";
        ConditionParser.parse(expression);
    }

    /**
     * 测试无效的表达式（只有字段名）
     */
    @Test(expected = IllegalArgumentException.class)
    public void testParseInvalidExpression_OnlyFieldName() {
        String expression = "postOutAccountStatus";
        ConditionParser.parse(expression);
    }

    // ==================== 实际业务场景测试 ====================

    /**
     * 业务场景1: 出账且未代偿
     */
    @Test
    public void testBusinessScenario1_OutAccountAndNotCompensated() {
        String expression = "postOutAccountStatus == Y && postCompensatedStatus == N";
        ConditionExpression condition = ConditionParser.parse(expression);

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.N)
                .build();

        Assert.assertTrue(condition.evaluate(termChangeBO));
    }

    /**
     * 业务场景2: 代偿状态为N或P
     */
    @Test
    public void testBusinessScenario2_CompensateStatusInNOrP() {
        String expression = "postCompensatedStatus in N,P";
        ConditionExpression condition = ConditionParser.parse(expression);

        // Case 1: N
        TermChangeBO termChangeBO1 = TermChangeBO.builder()
                .postCompensatedStatus(CompensateStatus.N)
                .build();
        Assert.assertTrue(condition.evaluate(termChangeBO1));

        // Case 2: P
        TermChangeBO termChangeBO2 = TermChangeBO.builder()
                .postCompensatedStatus(CompensateStatus.P)
                .build();
        Assert.assertTrue(condition.evaluate(termChangeBO2));

        // Case 3: Y (不满足)
        TermChangeBO termChangeBO3 = TermChangeBO.builder()
                .postCompensatedStatus(CompensateStatus.Y)
                .build();
        Assert.assertFalse(condition.evaluate(termChangeBO3));
    }

    /**
     * 业务场景3: 出账状态变更或代偿状态变更
     */
    @Test
    public void testBusinessScenario3_OutAccountOrCompensateChange() {
        String expression = "(postOutAccountStatus == Y && preOutAccountStatus == N) || (postCompensatedStatus == Y && preCompensatedStatus == N)";
        ConditionExpression condition = ConditionParser.parse(expression);

        // Case 1: 出账状态变更
        TermChangeBO termChangeBO1 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .preOutAccountStatus(Indicator.N)
                .postCompensatedStatus(CompensateStatus.N)
                .preCompensatedStatus(CompensateStatus.N)
                .build();
        Assert.assertTrue(condition.evaluate(termChangeBO1));

        // Case 2: 代偿状态变更
        TermChangeBO termChangeBO2 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.N)
                .preOutAccountStatus(Indicator.N)
                .postCompensatedStatus(CompensateStatus.Y)
                .preCompensatedStatus(CompensateStatus.N)
                .build();
        Assert.assertTrue(condition.evaluate(termChangeBO2));

        // Case 3: 都没有变更
        TermChangeBO termChangeBO3 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.N)
                .preOutAccountStatus(Indicator.N)
                .postCompensatedStatus(CompensateStatus.N)
                .preCompensatedStatus(CompensateStatus.N)
                .build();
        Assert.assertFalse(condition.evaluate(termChangeBO3));
    }
}
