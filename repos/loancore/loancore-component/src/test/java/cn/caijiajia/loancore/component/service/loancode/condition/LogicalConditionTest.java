package cn.caijiajia.loancore.component.service.loancode.condition;

import cn.caijiajia.loancore.common.type.CompensateStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.component.bo.common.TermChangeBO;
import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

/**
 * 逻辑条件单元测试 (AndCondition, OrCondition, NotCondition)
 *
 * @author zfl
 * @date 2025/12/22
 */
public class LogicalConditionTest {

    // ==================== AndCondition 测试 ====================

    /**
     * 测试 AndCondition - 所有条件都满足
     */
    @Test
    public void testAndCondition_AllMatch() {
        FieldCondition condition1 = new FieldCondition("postOutAccountStatus", FieldCondition.Operator.EQUALS, "Y");
        FieldCondition condition2 = new FieldCondition("postCompensatedStatus", FieldCondition.Operator.EQUALS, "N");

        AndCondition andCondition = new AndCondition(Arrays.asList(condition1, condition2));

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.N)
                .build();

        Assert.assertTrue(andCondition.evaluate(termChangeBO));
    }

    /**
     * 测试 AndCondition - 第一个条件不满足
     */
    @Test
    public void testAndCondition_FirstNotMatch() {
        FieldCondition condition1 = new FieldCondition("postOutAccountStatus", FieldCondition.Operator.EQUALS, "Y");
        FieldCondition condition2 = new FieldCondition("postCompensatedStatus", FieldCondition.Operator.EQUALS, "N");

        AndCondition andCondition = new AndCondition(Arrays.asList(condition1, condition2));

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.N) // 不匹配
                .postCompensatedStatus(CompensateStatus.N)
                .build();

        Assert.assertFalse(andCondition.evaluate(termChangeBO));
    }

    /**
     * 测试 AndCondition - 第二个条件不满足
     */
    @Test
    public void testAndCondition_SecondNotMatch() {
        FieldCondition condition1 = new FieldCondition("postOutAccountStatus", FieldCondition.Operator.EQUALS, "Y");
        FieldCondition condition2 = new FieldCondition("postCompensatedStatus", FieldCondition.Operator.EQUALS, "N");

        AndCondition andCondition = new AndCondition(Arrays.asList(condition1, condition2));

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.Y) // 不匹配
                .build();

        Assert.assertFalse(andCondition.evaluate(termChangeBO));
    }

    /**
     * 测试 AndCondition - 所有条件都不满足
     */
    @Test
    public void testAndCondition_NoneMatch() {
        FieldCondition condition1 = new FieldCondition("postOutAccountStatus", FieldCondition.Operator.EQUALS, "Y");
        FieldCondition condition2 = new FieldCondition("postCompensatedStatus", FieldCondition.Operator.EQUALS, "N");

        AndCondition andCondition = new AndCondition(Arrays.asList(condition1, condition2));

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.N) // 不匹配
                .postCompensatedStatus(CompensateStatus.Y) // 不匹配
                .build();

        Assert.assertFalse(andCondition.evaluate(termChangeBO));
    }

    /**
     * 测试 AndCondition - 空条件列表
     */
    @Test
    public void testAndCondition_EmptyList() {
        AndCondition andCondition = new AndCondition(Collections.emptyList());

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .build();

        Assert.assertTrue(andCondition.evaluate(termChangeBO));
    }

    /**
     * 测试 AndCondition - null条件列表
     */
    @Test
    public void testAndCondition_NullList() {
        AndCondition andCondition = new AndCondition(null);

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .build();

        Assert.assertTrue(andCondition.evaluate(termChangeBO));
    }

    /**
     * 测试 AndCondition - 三个条件
     */
    @Test
    public void testAndCondition_ThreeConditions() {
        FieldCondition condition1 = new FieldCondition("postOutAccountStatus", FieldCondition.Operator.EQUALS, "Y");
        FieldCondition condition2 = new FieldCondition("postCompensatedStatus", FieldCondition.Operator.EQUALS, "N");
        FieldCondition condition3 = new FieldCondition("preOutAccountStatus", FieldCondition.Operator.EQUALS, "N");

        AndCondition andCondition = new AndCondition(Arrays.asList(condition1, condition2, condition3));

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.N)
                .preOutAccountStatus(Indicator.N)
                .build();

        Assert.assertTrue(andCondition.evaluate(termChangeBO));
    }

    // ==================== OrCondition 测试 ====================

    /**
     * 测试 OrCondition - 所有条件都满足
     */
    @Test
    public void testOrCondition_AllMatch() {
        FieldCondition condition1 = new FieldCondition("postOutAccountStatus", FieldCondition.Operator.EQUALS, "Y");
        FieldCondition condition2 = new FieldCondition("postCompensatedStatus", FieldCondition.Operator.EQUALS, "N");

        OrCondition orCondition = new OrCondition(Arrays.asList(condition1, condition2));

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.N)
                .build();

        Assert.assertTrue(orCondition.evaluate(termChangeBO));
    }

    /**
     * 测试 OrCondition - 第一个条件满足
     */
    @Test
    public void testOrCondition_FirstMatch() {
        FieldCondition condition1 = new FieldCondition("postOutAccountStatus", FieldCondition.Operator.EQUALS, "Y");
        FieldCondition condition2 = new FieldCondition("postCompensatedStatus", FieldCondition.Operator.EQUALS, "N");

        OrCondition orCondition = new OrCondition(Arrays.asList(condition1, condition2));

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y) // 匹配
                .postCompensatedStatus(CompensateStatus.Y) // 不匹配
                .build();

        Assert.assertTrue(orCondition.evaluate(termChangeBO));
    }

    /**
     * 测试 OrCondition - 第二个条件满足
     */
    @Test
    public void testOrCondition_SecondMatch() {
        FieldCondition condition1 = new FieldCondition("postOutAccountStatus", FieldCondition.Operator.EQUALS, "Y");
        FieldCondition condition2 = new FieldCondition("postCompensatedStatus", FieldCondition.Operator.EQUALS, "N");

        OrCondition orCondition = new OrCondition(Arrays.asList(condition1, condition2));

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.N) // 不匹配
                .postCompensatedStatus(CompensateStatus.N) // 匹配
                .build();

        Assert.assertTrue(orCondition.evaluate(termChangeBO));
    }

    /**
     * 测试 OrCondition - 所有条件都不满足
     */
    @Test
    public void testOrCondition_NoneMatch() {
        FieldCondition condition1 = new FieldCondition("postOutAccountStatus", FieldCondition.Operator.EQUALS, "Y");
        FieldCondition condition2 = new FieldCondition("postCompensatedStatus", FieldCondition.Operator.EQUALS, "N");

        OrCondition orCondition = new OrCondition(Arrays.asList(condition1, condition2));

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.N) // 不匹配
                .postCompensatedStatus(CompensateStatus.Y) // 不匹配
                .build();

        Assert.assertFalse(orCondition.evaluate(termChangeBO));
    }

    /**
     * 测试 OrCondition - 空条件列表
     */
    @Test
    public void testOrCondition_EmptyList() {
        OrCondition orCondition = new OrCondition(Collections.emptyList());

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .build();

        Assert.assertFalse(orCondition.evaluate(termChangeBO));
    }

    /**
     * 测试 OrCondition - null条件列表
     */
    @Test
    public void testOrCondition_NullList() {
        OrCondition orCondition = new OrCondition(null);

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .build();

        Assert.assertFalse(orCondition.evaluate(termChangeBO));
    }

    // ==================== NotCondition 测试 ====================

    /**
     * 测试 NotCondition - 子条件满足（取反后为false）
     */
    @Test
    public void testNotCondition_ChildMatch() {
        FieldCondition condition = new FieldCondition("postOutAccountStatus", FieldCondition.Operator.EQUALS, "Y");
        NotCondition notCondition = new NotCondition(condition);

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .build();

        Assert.assertFalse(notCondition.evaluate(termChangeBO));
    }

    /**
     * 测试 NotCondition - 子条件不满足（取反后为true）
     */
    @Test
    public void testNotCondition_ChildNotMatch() {
        FieldCondition condition = new FieldCondition("postOutAccountStatus", FieldCondition.Operator.EQUALS, "Y");
        NotCondition notCondition = new NotCondition(condition);

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.N)
                .build();

        Assert.assertTrue(notCondition.evaluate(termChangeBO));
    }

    /**
     * 测试 NotCondition - null子条件
     */
    @Test
    public void testNotCondition_NullChild() {
        NotCondition notCondition = new NotCondition(null);

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .build();

        Assert.assertFalse(notCondition.evaluate(termChangeBO));
    }

    // ==================== 嵌套逻辑测试 ====================

    /**
     * 测试嵌套逻辑 - (A && B) || C
     */
    @Test
    public void testNestedLogic_AndInsideOr() {
        FieldCondition conditionA = new FieldCondition("postOutAccountStatus", FieldCondition.Operator.EQUALS, "Y");
        FieldCondition conditionB = new FieldCondition("postCompensatedStatus", FieldCondition.Operator.EQUALS, "N");
        FieldCondition conditionC = new FieldCondition("preOutAccountStatus", FieldCondition.Operator.EQUALS, "N");

        AndCondition andCondition = new AndCondition(Arrays.asList(conditionA, conditionB));
        OrCondition orCondition = new OrCondition(Arrays.asList(andCondition, conditionC));

        // Case 1: A && B 满足
        TermChangeBO termChangeBO1 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.N)
                .preOutAccountStatus(Indicator.Y)
                .build();
        Assert.assertTrue(orCondition.evaluate(termChangeBO1));

        // Case 2: C 满足
        TermChangeBO termChangeBO2 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.N)
                .postCompensatedStatus(CompensateStatus.Y)
                .preOutAccountStatus(Indicator.N)
                .build();
        Assert.assertTrue(orCondition.evaluate(termChangeBO2));

        // Case 3: 都不满足
        TermChangeBO termChangeBO3 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.N)
                .postCompensatedStatus(CompensateStatus.Y)
                .preOutAccountStatus(Indicator.Y)
                .build();
        Assert.assertFalse(orCondition.evaluate(termChangeBO3));
    }

    /**
     * 测试嵌套逻辑 - !(A || B)
     */
    @Test
    public void testNestedLogic_NotWithOr() {
        FieldCondition conditionA = new FieldCondition("postOutAccountStatus", FieldCondition.Operator.EQUALS, "Y");
        FieldCondition conditionB = new FieldCondition("postCompensatedStatus", FieldCondition.Operator.EQUALS, "Y");

        OrCondition orCondition = new OrCondition(Arrays.asList(conditionA, conditionB));
        NotCondition notCondition = new NotCondition(orCondition);

        // Case 1: A满足（OR为true，NOT为false）
        TermChangeBO termChangeBO1 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.N)
                .build();
        Assert.assertFalse(notCondition.evaluate(termChangeBO1));

        // Case 2: 都不满足（OR为false，NOT为true）
        TermChangeBO termChangeBO2 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.N)
                .postCompensatedStatus(CompensateStatus.N)
                .build();
        Assert.assertTrue(notCondition.evaluate(termChangeBO2));
    }
}
