package cn.sunline.cls.base.facility.loan;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanTag;
import cn.sunline.cls.param.constants.ShuHeCommonConstans;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.common.enums.Indicator;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.when;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/9/15 4:55 PM
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class LoanManagerTest {

    @InjectMocks
    private LoanManager loanManager;

    @Mock
    private LoanCoreAppConfig loanCoreAppConfig;

    private ClsLoanReg clsLoanReg;
    private ClsLoan clsLoan;
    private ClsLoanTag clsLoanTag;

    @Before
    public void setUp() {
        clsLoanReg = new ClsLoanReg();
        clsLoan = new ClsLoan();
        clsLoanTag = new ClsLoanTag();
        when(loanCoreAppConfig.getNotLendingBankList())
                .thenReturn(Lists.newArrayList(ShuHeCommonConstans.DDBXBANK));
    }

    /**
     * TC001: 贷款注册状态为 F（失败待重提），应返回 N
     */
    @Test
    public void testIsLending_LoanRegStatusIsF_ShouldReturnN() {
        clsLoanReg.setLoanRegStatus(LoanRegStatus.F);
        String result = loanManager.isLending(clsLoanReg, null, null);
        Assert.assertEquals(Indicator.N.name(), result);
    }

    /**
     * TC002: 贷款状态为已结束（isEnd = true），应返回 N
     */
    @Test
    public void testIsLending_LoanStatusIsEnd_ShouldReturnN() {
        clsLoan.setLoanStatus(LoanStatus.S); // S 表示已结清，isEnd = true
        String result = loanManager.isLending(null, clsLoan, null);
        Assert.assertEquals(Indicator.N.name(), result);
    }

    /**
     * TC003: 贷款银行为大地银行（DDBXBANK），应返回 N
     */
    @Test
    public void testIsLending_BankIsDDBXBANK_ShouldReturnN() {
        clsLoan.setLoanStatus(LoanStatus.N);
        clsLoan.setBank(ShuHeCommonConstans.DDBXBANK);
        String result = loanManager.isLending(null, clsLoan, null);
        Assert.assertEquals(Indicator.N.name(), result);
    }

    /**
     * TC004: 所有条件都不满足，应返回 Y
     */
    @Test
    public void testIsLending_NormalCondition_ShouldReturnY() {
        clsLoanReg.setLoanRegStatus(LoanRegStatus.P); // 正常状态
        clsLoan.setLoanStatus(LoanStatus.N); // 正常状态
        clsLoan.setBank("OTHER_BANK");
        String result = loanManager.isLending(clsLoanReg, clsLoan, clsLoanTag);
        Assert.assertEquals(Indicator.Y.name(), result);
    }
}
