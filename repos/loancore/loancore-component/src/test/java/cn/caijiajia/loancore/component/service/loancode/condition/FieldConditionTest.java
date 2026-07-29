package cn.caijiajia.loancore.component.service.loancode.condition;

import cn.caijiajia.loancore.common.type.BuybackStatus;
import cn.caijiajia.loancore.common.type.CompensateStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.component.bo.common.TermChangeBO;
import org.junit.Assert;
import org.junit.Test;

/**
 * FieldCondition单元测试
 *
 * @author zfl
 * @date 2025/12/22
 */
public class FieldConditionTest {

    /**
     * 测试 EQUALS 操作符 - 匹配成功
     */
    @Test
    public void testEqualsOperator_Match() {
        FieldCondition condition = new FieldCondition("postOutAccountStatus", FieldCondition.Operator.EQUALS, "Y");

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .build();

        Assert.assertTrue(condition.evaluate(termChangeBO));
    }

    /**
     * 测试 EQUALS 操作符 - 匹配失败
     */
    @Test
    public void testEqualsOperator_NoMatch() {
        FieldCondition condition = new FieldCondition("postOutAccountStatus", FieldCondition.Operator.EQUALS, "Y");

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.N)
                .build();

        Assert.assertFalse(condition.evaluate(termChangeBO));
    }

    /**
     * 测试 NOT_EQUALS 操作符 - 匹配成功
     */
    @Test
    public void testNotEqualsOperator_Match() {
        FieldCondition condition = new FieldCondition("postCompensatedStatus", FieldCondition.Operator.NOT_EQUALS, "Y");

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postCompensatedStatus(CompensateStatus.N)
                .build();

        Assert.assertTrue(condition.evaluate(termChangeBO));
    }

    /**
     * 测试 NOT_EQUALS 操作符 - 匹配失败
     */
    @Test
    public void testNotEqualsOperator_NoMatch() {
        FieldCondition condition = new FieldCondition("postCompensatedStatus", FieldCondition.Operator.NOT_EQUALS, "Y");

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postCompensatedStatus(CompensateStatus.Y)
                .build();

        Assert.assertFalse(condition.evaluate(termChangeBO));
    }

    /**
     * 测试 IN 操作符 - 匹配成功（第一个值）
     */
    @Test
    public void testInOperator_MatchFirst() {
        FieldCondition condition = new FieldCondition("postCompensatedStatus", FieldCondition.Operator.IN, "N,P");

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postCompensatedStatus(CompensateStatus.N)
                .build();

        Assert.assertTrue(condition.evaluate(termChangeBO));
    }

    /**
     * 测试 IN 操作符 - 匹配成功（第二个值）
     */
    @Test
    public void testInOperator_MatchSecond() {
        FieldCondition condition = new FieldCondition("postCompensatedStatus", FieldCondition.Operator.IN, "N,P");

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postCompensatedStatus(CompensateStatus.P)
                .build();

        Assert.assertTrue(condition.evaluate(termChangeBO));
    }

    /**
     * 测试 IN 操作符 - 匹配失败
     */
    @Test
    public void testInOperator_NoMatch() {
        FieldCondition condition = new FieldCondition("postCompensatedStatus", FieldCondition.Operator.IN, "N,P");

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postCompensatedStatus(CompensateStatus.Y)
                .build();

        Assert.assertFalse(condition.evaluate(termChangeBO));
    }

    /**
     * 测试 IN 操作符 - 带空格的值列表
     */
    @Test
    public void testInOperator_WithSpaces() {
        FieldCondition condition = new FieldCondition("postCompensatedStatus", FieldCondition.Operator.IN, "N, P, Y");

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postCompensatedStatus(CompensateStatus.Y)
                .build();

        Assert.assertTrue(condition.evaluate(termChangeBO));
    }

    /**
     * 测试多个不同字段 - postBuybackStatus
     */
    @Test
    public void testDifferentFields_PostBuybackStatus() {
        FieldCondition condition = new FieldCondition("postBuybackStatus", FieldCondition.Operator.EQUALS, "Y");

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postBuybackStatus(BuybackStatus.Y)
                .build();

        Assert.assertTrue(condition.evaluate(termChangeBO));
    }

    /**
     * 测试多个不同字段 - preOutAccountStatus
     */
    @Test
    public void testDifferentFields_PreOutAccountStatus() {
        FieldCondition condition = new FieldCondition("preOutAccountStatus", FieldCondition.Operator.EQUALS, "N");

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .preOutAccountStatus(Indicator.N)
                .build();

        Assert.assertTrue(condition.evaluate(termChangeBO));
    }

    /**
     * 测试 postOwnedOrg 字段
     */
    @Test
    public void testDifferentFields_PostOwnedOrg() {
        FieldCondition condition = new FieldCondition("postOwnedOrg", FieldCondition.Operator.EQUALS, "ORG001");

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOwnedOrg("ORG001")
                .build();

        Assert.assertTrue(condition.evaluate(termChangeBO));
    }

    /**
     * 测试空值情况 - TermChangeBO为null
     */
    @Test
    public void testNullTermChangeBO() {
        FieldCondition condition = new FieldCondition("postOutAccountStatus", FieldCondition.Operator.EQUALS, "Y");

        Assert.assertFalse(condition.evaluate(null));
    }

    /**
     * 测试空值情况 - 字段名为空
     */
    @Test
    public void testEmptyFieldName() {
        FieldCondition condition = new FieldCondition("", FieldCondition.Operator.EQUALS, "Y");

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .build();

        Assert.assertFalse(condition.evaluate(termChangeBO));
    }

    /**
     * 测试空值情况 - 字段名为null
     */
    @Test
    public void testNullFieldName() {
        FieldCondition condition = new FieldCondition(null, FieldCondition.Operator.EQUALS, "Y");

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .build();

        Assert.assertFalse(condition.evaluate(termChangeBO));
    }

    /**
     * 测试不存在的字段
     */
    @Test
    public void testNonExistentField() {
        FieldCondition condition = new FieldCondition("nonExistentField", FieldCondition.Operator.EQUALS, "Y");

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .build();

        Assert.assertFalse(condition.evaluate(termChangeBO));
    }

    /**
     * 测试字段值为null的情况
     */
    @Test
    public void testNullFieldValue() {
        FieldCondition condition = new FieldCondition("postOutAccountStatus", FieldCondition.Operator.EQUALS, "Y");

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(null)
                .build();

        Assert.assertFalse(condition.evaluate(termChangeBO));
    }
}
