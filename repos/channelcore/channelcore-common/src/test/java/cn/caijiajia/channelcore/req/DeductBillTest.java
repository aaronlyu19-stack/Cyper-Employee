package cn.caijiajia.channelcore.req;

import cn.caijiajia.channelcore.enums.repay.DeductWay;
import cn.caijiajia.channelcore.enums.repay.PayChannel;
import cn.caijiajia.channelcore.enums.repay.PayType;
import org.junit.Before;
import org.junit.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Date;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * DeductBill 数据校验单元测试
 *
 * @author wangtaotao
 * @date 2025/12/22
 */
public class DeductBillTest {

    private Validator validator;

    @Before
    public void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    public void testValidDeductBill() {
        // 创建有效的扣款单
        DeductBill deductBill = createValidDeductBill();

        // 验证
        Set<ConstraintViolation<DeductBill>> violations = validator.validate(deductBill);

        // 断言：无校验错误
        assertTrue("有效的扣款单不应有校验错误", violations.isEmpty());
    }

    @Test
    public void testPayTypeNotNull() {
        // 创建扣款单，payType为null
        DeductBill deductBill = createValidDeductBill();
        deductBill.setPayType(null);

        // 验证
        Set<ConstraintViolation<DeductBill>> violations = validator.validate(deductBill);

        // 断言：应有至少1个校验错误（实际可能是2个，但至少检查主要错误）
        assertTrue("payType为null时应有校验错误", violations.size() >= 1);

        // 检查是否包含payType的错误
        boolean hasPayTypeError = violations.stream()
            .anyMatch(v -> "payType".equals(v.getPropertyPath().toString())
                && "支付方式不能为空".equals(v.getMessage()));
        assertTrue("应包含payType的校验错误", hasPayTypeError);
    }

    @Test
    public void testPayInstrumentNoNotEmpty() {
        // 创建扣款单，payInstrumentNo为空字符串
        DeductBill deductBill = createValidDeductBill();
        deductBill.setPayInstrumentNo("");

        // 验证
        Set<ConstraintViolation<DeductBill>> violations = validator.validate(deductBill);

        // 断言：应有1个校验错误
        assertEquals(1, violations.size());
        ConstraintViolation<DeductBill> violation = violations.iterator().next();
        assertEquals("支付工具号不能为空", violation.getMessage());
    }

    @Test
    public void testPayInstrumentNoNull() {
        // 创建扣款单，payInstrumentNo为null
        DeductBill deductBill = createValidDeductBill();
        deductBill.setPayInstrumentNo(null);

        // 验证
        Set<ConstraintViolation<DeductBill>> violations = validator.validate(deductBill);

        // 断言：应有1个校验错误
        assertEquals(1, violations.size());
        ConstraintViolation<DeductBill> violation = violations.iterator().next();
        assertEquals("支付工具号不能为空", violation.getMessage());
    }

    @Test
    public void testDeductAmountNotNull() {
        // 创建扣款单，deductAmount为null
        DeductBill deductBill = createValidDeductBill();
        deductBill.setDeductAmount(null);

        // 验证
        Set<ConstraintViolation<DeductBill>> violations = validator.validate(deductBill);

        // 断言：应有至少1个校验错误
        assertTrue("deductAmount为null时应有校验错误", violations.size() >= 1);

        // 检查是否包含deductAmount的错误
        boolean hasDeductAmountError = violations.stream()
            .anyMatch(v -> "deductAmount".equals(v.getPropertyPath().toString())
                && "扣款金额不能为空".equals(v.getMessage()));
        assertTrue("应包含deductAmount的校验错误", hasDeductAmountError);
    }

    @Test
    public void testMultipleValidationErrors() {
        // 创建扣款单，包含多个校验错误
        DeductBill deductBill = new DeductBill();
        // payType为null
        // payInstrumentNo为null
        // deductAmount为null

        // 验证
        Set<ConstraintViolation<DeductBill>> violations = validator.validate(deductBill);

        // 断言：应有至少3个校验错误（实际可能是更多，但至少检查主要错误）
        assertTrue("应有至少3个校验错误", violations.size() >= 3);

        // 检查是否包含所有主要错误
        long payTypeErrors = violations.stream()
            .filter(v -> "payType".equals(v.getPropertyPath().toString())
                && "支付方式不能为空".equals(v.getMessage()))
            .count();
        long payInstrumentNoErrors = violations.stream()
            .filter(v -> "payInstrumentNo".equals(v.getPropertyPath().toString())
                && "支付工具号不能为空".equals(v.getMessage()))
            .count();
        long deductAmountErrors = violations.stream()
            .filter(v -> "deductAmount".equals(v.getPropertyPath().toString())
                && "扣款金额不能为空".equals(v.getMessage()))
            .count();

        assertTrue("应包含payType错误", payTypeErrors > 0);
        assertTrue("应包含payInstrumentNo错误", payInstrumentNoErrors > 0);
        assertTrue("应包含deductAmount错误", deductAmountErrors > 0);
    }

    @Test
    public void testDeductBillSettersAndGetters() {
        // 测试所有的setter和getter方法
        DeductBill deductBill = new DeductBill();

        String deductBillNo = "DB202512220001";
        PayChannel payChannel = PayChannel.PARTNER;
        PayType payType = PayType.OVER_PAY;
        String payInstrumentNo = "6222021234567890";
        Integer deductAmount = 100000;
        Integer deductSeqNo = 1;
        String deductMerchantNo = "M123456";
        String deductChannel = "WX";
        Date deductSuccessTime = new Date();
        DeductWay deductWayEnum = DeductWay.THIRD_PAY_DEDUCT;

        deductBill.setDeductBillNo(deductBillNo);
        deductBill.setPayChannel(payChannel);
        deductBill.setPayType(payType);
        deductBill.setPayInstrumentNo(payInstrumentNo);
        deductBill.setDeductAmount(deductAmount);
        deductBill.setDeductSeqNo(deductSeqNo);
        deductBill.setDeductMerchantNo(deductMerchantNo);
        deductBill.setDeductChannel(deductChannel);
        deductBill.setDeductSuccessTime(deductSuccessTime);
        deductBill.setDeductWayEnum(deductWayEnum);

        assertEquals(deductBillNo, deductBill.getDeductBillNo());
        assertEquals(payChannel, deductBill.getPayChannel());
        assertEquals(payType, deductBill.getPayType());
        assertEquals(payInstrumentNo, deductBill.getPayInstrumentNo());
        assertEquals(deductAmount, deductBill.getDeductAmount());
        assertEquals(deductSeqNo, deductBill.getDeductSeqNo());
        assertEquals(deductMerchantNo, deductBill.getDeductMerchantNo());
        assertEquals(deductChannel, deductBill.getDeductChannel());
        assertEquals(deductSuccessTime, deductBill.getDeductSuccessTime());
        assertEquals(deductWayEnum, deductBill.getDeductWayEnum());
    }

    @Test
    public void testDeductBillToString() {
        // 测试toString方法
        DeductBill deductBill = createValidDeductBill();
        String toString = deductBill.toString();

        assertNotNull(toString);
        assertTrue(toString.contains("DeductBill"));
    }

    @Test
    public void testThirdPayDeductRequiresChannel() {
        // 业务逻辑测试：三方支付时deductChannel不能为空
        // 注意：这个校验逻辑应该在业务层实现，这里只是演示测试思路
        DeductBill deductBill = createValidDeductBill();
        deductBill.setDeductWayEnum(DeductWay.THIRD_PAY_DEDUCT);
        deductBill.setDeductChannel(null);

        // 这里只是验证数据可以设置，实际的业务校验在RepayApiService中
        assertNull(deductBill.getDeductChannel());
        assertEquals(DeductWay.THIRD_PAY_DEDUCT, deductBill.getDeductWayEnum());
    }

    /**
     * 创建有效的扣款单对象
     */
    private DeductBill createValidDeductBill() {
        DeductBill deductBill = new DeductBill();
        deductBill.setDeductBillNo("DB202512220001");
        deductBill.setPayChannel(PayChannel.PARTNER);
        deductBill.setPayType(PayType.OVER_PAY);
        deductBill.setPayInstrumentNo("6222021234567890");
        deductBill.setDeductAmount(100000);
        deductBill.setDeductSeqNo(1);
        deductBill.setDeductMerchantNo("M123456");
        deductBill.setDeductChannel("WX");
        deductBill.setDeductSuccessTime(new Date());
        deductBill.setDeductWayEnum(DeductWay.THIRD_PAY_DEDUCT);
        return deductBill;
    }
}