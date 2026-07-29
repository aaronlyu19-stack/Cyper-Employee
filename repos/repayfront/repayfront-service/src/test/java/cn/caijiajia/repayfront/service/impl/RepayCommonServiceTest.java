package cn.caijiajia.repayfront.service.impl;

import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * 单测
 *
 * @author: wuqingwu
 * @create: 2025/10/29 13:37
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayCommonServiceTest {

    @InjectMocks
    private RepayCommonService repayCommonService;


    /**
     * 测试场景：只有repayBeforeFundPayOff为true，其他条件均不触发
     * 期望结果：返回true（验证新增条件生效）
     */
    @Test
    public void testCheckRepayRuleByFund_whenOnlyRepayBeforeFundPayOffIsTrue_shouldReturnTrue() {
        // Arrange
        RepayOrderBo repayOrderBo = new RepayOrderBo();
        RepayRuleBo repayRuleBo = RepayRuleBo.builder()
                .blockRepayBeforeDockingIncomeSuccess(null)
                .stageInPayment(null)
                .afterDebtTransferPartRepay(false)
                .afterPartRepayExceedBeforeDebtTransfer(false)
                .afterOverdueBeforeDebtTransferRepay(false)
                .blockPartRepayClaimed(null)
                .blockPartRepayUnclaimed(null)
                .appAfterDebtTransferPartRepay(null)
                .appAfterPartRepayExceedBeforeDebtTransfer(null)
                .appBeforePartRepayExceed(null)
                .repayAfterFundPayOff(false)
                .repayBeforeFundPayOff(true)
                .build();
        repayOrderBo.setRepayRule(repayRuleBo);

        // Act
        boolean result = repayCommonService.checkRepayRuleByFund(repayOrderBo);

        // Assert
        assertTrue(result);
    }

    /**
     * 测试场景：所有条件均为false或null
     * 期望结果：返回false
     */
    @Test
    public void testCheckRepayRuleByFund_whenAllConditionsAreFalseOrNull_shouldReturnFalse() {
        // Arrange
        RepayOrderBo repayOrderBo = new RepayOrderBo();
        RepayRuleBo repayRuleBo = RepayRuleBo.builder()
                .blockRepayBeforeDockingIncomeSuccess(false)
                .stageInPayment(false)
                .afterDebtTransferPartRepay(false)
                .afterPartRepayExceedBeforeDebtTransfer(false)
                .afterOverdueBeforeDebtTransferRepay(false)
                .blockPartRepayClaimed(false)
                .blockPartRepayUnclaimed(false)
                .appAfterDebtTransferPartRepay(true)
                .appAfterPartRepayExceedBeforeDebtTransfer(true)
                .appBeforePartRepayExceed(true)
                .repayAfterFundPayOff(false)
                .repayBeforeFundPayOff(false)
                .build();
        repayOrderBo.setRepayRule(repayRuleBo);

        // Act
        boolean result = repayCommonService.checkRepayRuleByFund(repayOrderBo);

        // Assert
        assertFalse(result);
    }



}
