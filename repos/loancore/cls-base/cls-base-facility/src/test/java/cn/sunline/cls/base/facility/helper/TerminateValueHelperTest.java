package cn.sunline.cls.base.facility.helper;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.param.enums.LoanStatus;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

/**
 * TerminateValueHelper 单元测试
 * 验证 getEffectiveTerminateValue 方法基于 pen_stop_days 字段的取值逻辑
 */
@RunWith(MockitoJUnitRunner.class)
public class TerminateValueHelperTest {

    private TerminateValueHelper terminateValueHelper;
    private ClsLoan loan;

    @Before
    public void setUp() {
        terminateValueHelper = new TerminateValueHelper();
        loan = new ClsLoan();
    }

    /**
     * UT-01: pen_stop_days 有值时使用固化值
     */
    @Test
    public void testPenStopDaysHasValue_shouldReturnFixedValue() {
        loan.setLoanStatus(LoanStatus.T);
        loan.setPenStopDays(90);
        int result = terminateValueHelper.getEffectiveTerminateValue(loan, 365);
        Assert.assertEquals(90, result);
    }

    /**
     * UT-02: pen_stop_days 为 null 时使用产品配置
     */
    @Test
    public void testPenStopDaysNull_shouldReturnProductValue() {
        loan.setPenStopDays(null);
        int result = terminateValueHelper.getEffectiveTerminateValue(loan, 365);
        Assert.assertEquals(365, result);
    }

    /**
     * UT-03: pen_stop_days 为 0 时使用产品配置
     */
    @Test
    public void testPenStopDaysZero_shouldReturnProductValue() {
        loan.setPenStopDays(0);
        int result = terminateValueHelper.getEffectiveTerminateValue(loan, 365);
        Assert.assertEquals(365, result);
    }

    /**
     * UT-04: pen_stop_days 为负数时使用产品配置
     */
    @Test
    public void testPenStopDaysNegative_shouldReturnProductValue() {
        loan.setPenStopDays(-1);
        int result = terminateValueHelper.getEffectiveTerminateValue(loan, 365);
        Assert.assertEquals(365, result);
    }

    /**
     * UT-05: pen_stop_days 有值且产品配置也有值，优先使用固化值
     */
    @Test
    public void testPenStopDaysOverridesProductValue() {
        loan.setPenStopDays(180);
        loan.setLoanStatus(LoanStatus.T);
        int result = terminateValueHelper.getEffectiveTerminateValue(loan, 90);
        Assert.assertEquals(180, result);
    }
}
