package cn.sunline.cls.own.batch.message;

import cn.sunline.cls.base.facility.message.consumer.bo.LoanArchRollbackMsg;
import cn.sunline.cls.own.batch.datamigrate.arch.LoanArchService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * LoanCommonConsumer unit test
 * 测试类: LoanCommonConsumer
 *
 * @author Test
 */
@RunWith(MockitoJUnitRunner.class)
public class LoanCommonConsumerTest {

    /**
     * Mock LoanArchService dependency
     * 模拟LoanArchService依赖
     */
    @Mock
    private LoanArchService loanArchService;

    /**
     * Inject mocks into the class under test
     * 将mock对象注入到被测试类中
     */
    @InjectMocks
    private LoanCommonConsumer loanCommonConsumer;

    /**
     * Test data
     * 测试数据
     */
    private LoanArchRollbackMsg testMsg;

    /**
     * Setup test data before each test
     * 在每个测试前设置测试数据
     */
    @Before
    public void setUp() {
        testMsg = new LoanArchRollbackMsg();
        testMsg.setOrderNo("TEST_BILL_NO_20250911");
    }

    /**
     * Test normal case: loanArchRollback with valid message
     * 测试正常情况: 使用有效的消息调用loanArchRollback方法
     *
     * Expected behavior:
     * 1. loanArchService.rollbackLoanInfo should be called with correct billNo
     * 2. 方法应该被正确调用，传入正确的billNo参数
     */
    @Test
    public void testLoanArchRollback_NormalCase() {
        // When: 调用被测试方法
        loanCommonConsumer.loanArchRollback(testMsg);

        // Then: 验证loanArchService.rollbackLoanInfo方法被调用了一次，且参数正确
        verify(loanArchService, times(1)).rollbackLoanInfo("TEST_BILL_NO_20250911");
    }

    /**
     * Test edge case: loanArchRollback with null message
     * 测试边界情况: 使用null消息调用loanArchRollback方法
     *
     * Expected behavior:
     * 1. Should handle null message gracefully (may throw NullPointerException)
     * 2. 应该能够处理null消息（可能会抛出空指针异常）
     */
    @Test(expected = NullPointerException.class)
    public void testLoanArchRollback_NullMessage() {
        // When: 调用被测试方法，期望抛出NullPointerException
        loanCommonConsumer.loanArchRollback(null);
    }

    /**
     * Test case with empty billNo
     * 测试billNo为空的情况
     *
     * Expected behavior:
     * 1. loanArchService.rollbackLoanInfo should be called with empty string
     * 2. 方法应该被调用，传入空字符串参数
     */
    @Test
    public void testLoanArchRollback_EmptyBillNo() {
        // Given: 设置billNo为空字符串
        testMsg.setOrderNo("");

        // When: 调用被测试方法
        loanCommonConsumer.loanArchRollback(testMsg);

        // Then: 验证loanArchService.rollbackLoanInfo方法被调用，参数为空字符串
        verify(loanArchService, times(1)).rollbackLoanInfo("");
    }
}
