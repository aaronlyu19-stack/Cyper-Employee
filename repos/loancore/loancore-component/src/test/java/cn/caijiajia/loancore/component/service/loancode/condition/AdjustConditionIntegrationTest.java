package cn.caijiajia.loancore.component.service.loancode.condition;

import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.component.bo.common.TermChangeBO;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeGenerateService;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import org.junit.Assert;
import org.junit.Test;

import java.lang.reflect.Method;

/**
 * adjustCondition方法集成测试
 * 测试LoanCodeGenerateService中的adjustCondition方法
 *
 * @author zfl
 * @date 2025/12/22
 */
public class AdjustConditionIntegrationTest {

    /**
     * 通过反射调用私有的adjustCondition方法
     */
    private boolean invokeAdjustCondition(LoanCodeConfigDO configDO, TermChangeBO termChangeBO) throws Exception {
        Method method = LoanCodeGenerateService.class.getDeclaredMethod("adjustCondition", LoanCodeConfigDO.class, TermChangeBO.class);
        method.setAccessible(true);
        return (Boolean) method.invoke(null, configDO, termChangeBO);
    }

    // ==================== 条件为空的测试 ====================

    /**
     * 测试条件为空时，返回true
     */
    @Test
    public void testAdjustCondition_EmptyCondition() throws Exception {
        LoanCodeConfigDO configDO = LoanCodeConfigDO.builder()
                .loanCode("TC001")
                .condition(null)
                .build();

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .build();

        boolean result = invokeAdjustCondition(configDO, termChangeBO);
        Assert.assertTrue(result);
    }

    /**
     * 测试条件为空字符串时，返回true
     */
    @Test
    public void testAdjustCondition_BlankCondition() throws Exception {
        LoanCodeConfigDO configDO = LoanCodeConfigDO.builder()
                .loanCode("TC001")
                .condition("")
                .build();

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .build();

        boolean result = invokeAdjustCondition(configDO, termChangeBO);
        Assert.assertTrue(result);
    }

    // ==================== 简单条件测试 ====================

    /**
     * 测试简单EQUALS条件 - 满足
     */
    @Test
    public void testAdjustCondition_SimpleEquals_Match() throws Exception {
        LoanCodeConfigDO configDO = LoanCodeConfigDO.builder()
                .loanCode("TC001")
                .condition("postOutAccountStatus == Y")
                .build();

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .build();

        boolean result = invokeAdjustCondition(configDO, termChangeBO);
        Assert.assertTrue(result);
    }

    /**
     * 测试简单EQUALS条件 - 不满足
     */
    @Test
    public void testAdjustCondition_SimpleEquals_NoMatch() throws Exception {
        LoanCodeConfigDO configDO = LoanCodeConfigDO.builder()
                .loanCode("TC001")
                .condition("postOutAccountStatus == Y")
                .build();

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.N)
                .build();

        boolean result = invokeAdjustCondition(configDO, termChangeBO);
        Assert.assertFalse(result);
    }

    /**
     * 测试代偿状态条件
     */
    @Test
    public void testAdjustCondition_CompensateStatus() throws Exception {
        LoanCodeConfigDO configDO = LoanCodeConfigDO.builder()
                .loanCode("TC002")
                .condition("postCompensatedStatus != Y")
                .build();

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postCompensatedStatus(CompensateStatus.N)
                .build();

        boolean result = invokeAdjustCondition(configDO, termChangeBO);
        Assert.assertTrue(result);
    }

    /**
     * 测试IN条件 - 满足
     */
    @Test
    public void testAdjustCondition_InCondition_Match() throws Exception {
        LoanCodeConfigDO configDO = LoanCodeConfigDO.builder()
                .loanCode("TC003")
                .condition("postCompensatedStatus in N,P")
                .build();

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postCompensatedStatus(CompensateStatus.P)
                .build();

        boolean result = invokeAdjustCondition(configDO, termChangeBO);
        Assert.assertTrue(result);
    }

    /**
     * 测试IN条件 - 不满足
     */
    @Test
    public void testAdjustCondition_InCondition_NoMatch() throws Exception {
        LoanCodeConfigDO configDO = LoanCodeConfigDO.builder()
                .loanCode("TC003")
                .condition("postCompensatedStatus in N,P")
                .build();

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postCompensatedStatus(CompensateStatus.Y)
                .build();

        boolean result = invokeAdjustCondition(configDO, termChangeBO);
        Assert.assertFalse(result);
    }

    // ==================== AND条件测试 ====================

    /**
     * 测试AND条件 - 所有条件满足
     */
    @Test
    public void testAdjustCondition_AndCondition_AllMatch() throws Exception {
        LoanCodeConfigDO configDO = LoanCodeConfigDO.builder()
                .loanCode("TC004")
                .condition("postOutAccountStatus == Y && postCompensatedStatus == N")
                .build();

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.N)
                .build();

        boolean result = invokeAdjustCondition(configDO, termChangeBO);
        Assert.assertTrue(result);
    }

    /**
     * 测试AND条件 - 部分条件不满足
     */
    @Test
    public void testAdjustCondition_AndCondition_PartialMatch() throws Exception {
        LoanCodeConfigDO configDO = LoanCodeConfigDO.builder()
                .loanCode("TC004")
                .condition("postOutAccountStatus == Y && postCompensatedStatus == N")
                .build();

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.Y)
                .build();

        boolean result = invokeAdjustCondition(configDO, termChangeBO);
        Assert.assertFalse(result);
    }

    // ==================== OR条件测试 ====================

    /**
     * 测试OR条件 - 第一个条件满足
     */
    @Test
    public void testAdjustCondition_OrCondition_FirstMatch() throws Exception {
        LoanCodeConfigDO configDO = LoanCodeConfigDO.builder()
                .loanCode("TC005")
                .condition("postOutAccountStatus == Y || postCompensatedStatus == Y")
                .build();

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.N)
                .build();

        boolean result = invokeAdjustCondition(configDO, termChangeBO);
        Assert.assertTrue(result);
    }

    /**
     * 测试OR条件 - 第二个条件满足
     */
    @Test
    public void testAdjustCondition_OrCondition_SecondMatch() throws Exception {
        LoanCodeConfigDO configDO = LoanCodeConfigDO.builder()
                .loanCode("TC005")
                .condition("postOutAccountStatus == Y || postCompensatedStatus == Y")
                .build();

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.N)
                .postCompensatedStatus(CompensateStatus.Y)
                .build();

        boolean result = invokeAdjustCondition(configDO, termChangeBO);
        Assert.assertTrue(result);
    }

    /**
     * 测试OR条件 - 都不满足
     */
    @Test
    public void testAdjustCondition_OrCondition_NoneMatch() throws Exception {
        LoanCodeConfigDO configDO = LoanCodeConfigDO.builder()
                .loanCode("TC005")
                .condition("postOutAccountStatus == Y || postCompensatedStatus == Y")
                .build();

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.N)
                .postCompensatedStatus(CompensateStatus.N)
                .build();

        boolean result = invokeAdjustCondition(configDO, termChangeBO);
        Assert.assertFalse(result);
    }

    // ==================== 复杂条件测试 ====================

    /**
     * 测试复杂条件 - 带括号的OR和AND组合
     */
    @Test
    public void testAdjustCondition_ComplexCondition() throws Exception {
        LoanCodeConfigDO configDO = LoanCodeConfigDO.builder()
                .loanCode("TC006")
                .condition("(postOutAccountStatus == Y || postOutAccountStatus == N) && postCompensatedStatus != Y")
                .build();

        // Case 1: 满足条件
        TermChangeBO termChangeBO1 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.N)
                .build();
        boolean result1 = invokeAdjustCondition(configDO, termChangeBO1);
        Assert.assertTrue(result1);

        // Case 2: 不满足条件
        TermChangeBO termChangeBO2 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.Y)
                .build();
        boolean result2 = invokeAdjustCondition(configDO, termChangeBO2);
        Assert.assertFalse(result2);
    }

    // ==================== 业务场景测试 ====================

    /**
     * 业务场景1: 只在出账且未代偿时生成账务码
     */
    @Test
    public void testBusinessScenario1_OutAccountAndNotCompensated() throws Exception {
        LoanCodeConfigDO configDO = LoanCodeConfigDO.builder()
                .loanCode("TC_OUT_NOT_COMP")
                .loanCodeName("出账未代偿账务码")
                .condition("postOutAccountStatus == Y && postCompensatedStatus == N")
                .build();

        // Case 1: 出账且未代偿 - 应该生成
        TermChangeBO termChangeBO1 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.N)
                .build();
        Assert.assertTrue(invokeAdjustCondition(configDO, termChangeBO1));

        // Case 2: 出账但已代偿 - 不应该生成
        TermChangeBO termChangeBO2 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .postCompensatedStatus(CompensateStatus.Y)
                .build();
        Assert.assertFalse(invokeAdjustCondition(configDO, termChangeBO2));

        // Case 3: 未出账 - 不应该生成
        TermChangeBO termChangeBO3 = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.N)
                .postCompensatedStatus(CompensateStatus.N)
                .build();
        Assert.assertFalse(invokeAdjustCondition(configDO, termChangeBO3));
    }

    /**
     * 业务场景2: 代偿状态为N或P时生成账务码
     */
    @Test
    public void testBusinessScenario2_CompensateStatusInNOrP() throws Exception {
        LoanCodeConfigDO configDO = LoanCodeConfigDO.builder()
                .loanCode("TC_COMP_NP")
                .loanCodeName("未代偿或预代偿账务码")
                .condition("postCompensatedStatus in N,P")
                .build();

        // Case 1: N - 应该生成
        TermChangeBO termChangeBO1 = TermChangeBO.builder()
                .postCompensatedStatus(CompensateStatus.N)
                .build();
        Assert.assertTrue(invokeAdjustCondition(configDO, termChangeBO1));

        // Case 2: P - 应该生成
        TermChangeBO termChangeBO2 = TermChangeBO.builder()
                .postCompensatedStatus(CompensateStatus.P)
                .build();
        Assert.assertTrue(invokeAdjustCondition(configDO, termChangeBO2));

        // Case 3: Y - 不应该生成
        TermChangeBO termChangeBO3 = TermChangeBO.builder()
                .postCompensatedStatus(CompensateStatus.Y)
                .build();
        Assert.assertFalse(invokeAdjustCondition(configDO, termChangeBO3));
    }

    /**
     * 业务场景3: 回购状态测试
     */
    @Test
    public void testBusinessScenario3_BuybackStatus() throws Exception {
        LoanCodeConfigDO configDO = LoanCodeConfigDO.builder()
                .loanCode("TC_BUYBACK")
                .loanCodeName("回购账务码")
                .condition("postBuybackStatus == Y && preOwnedOrg != postOwnedOrg")
                .build();

        // Case 1: 已回购且归属主体变更 - 应该生成
        TermChangeBO termChangeBO1 = TermChangeBO.builder()
                .postBuybackStatus(BuybackStatus.Y)
                .preOwnedOrg("ORG001")
                .postOwnedOrg("ORG002")
                .build();
        Assert.assertTrue(invokeAdjustCondition(configDO, termChangeBO1));

        // Case 2: 已回购但归属主体未变更 - 不应该生成
        TermChangeBO termChangeBO2 = TermChangeBO.builder()
                .postBuybackStatus(BuybackStatus.Y)
                .preOwnedOrg("ORG001")
                .postOwnedOrg("ORG001")
                .build();
        Assert.assertFalse(invokeAdjustCondition(configDO, termChangeBO2));

        // Case 3: 未回购 - 不应该生成
        TermChangeBO termChangeBO3 = TermChangeBO.builder()
                .postBuybackStatus(BuybackStatus.N)
                .preOwnedOrg("ORG001")
                .postOwnedOrg("ORG002")
                .build();
        Assert.assertFalse(invokeAdjustCondition(configDO, termChangeBO3));
    }

    // ==================== 异常情况测试 ====================

    /**
     * 测试无效的条件表达式 - 应该抛出异常
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAdjustCondition_InvalidExpression() throws Exception {
        LoanCodeConfigDO configDO = LoanCodeConfigDO.builder()
                .loanCode("TC_INVALID")
                .condition("invalid expression without operator")
                .build();

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .build();

        invokeAdjustCondition(configDO, termChangeBO);
    }

    /**
     * 测试不存在的字段 - 应该返回false
     */
    @Test
    public void testAdjustCondition_NonExistentField() throws Exception {
        LoanCodeConfigDO configDO = LoanCodeConfigDO.builder()
                .loanCode("TC_NONEXIST")
                .condition("nonExistentField == Y")
                .build();

        TermChangeBO termChangeBO = TermChangeBO.builder()
                .postOutAccountStatus(Indicator.Y)
                .build();

        boolean result = invokeAdjustCondition(configDO, termChangeBO);
        Assert.assertFalse(result);
    }
}
