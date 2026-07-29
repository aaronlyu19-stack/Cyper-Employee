package cn.caijiajia.channelcoreapi.service.lend;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LendTrialStatus;
import cn.caijiajia.channelcoreapi.domain.lend.LendTrialResultBO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * LendTrialResultBO
 *
 * @author liuchenglong
 * @date 2025-06-06 12:23
 */
class LendTrialResultBOUnitTest {

    /**
     * 测试用例TC01: message为null时使用ResponseEnum默认消息
     */
    @Test
    void testTrialFailedWithNullMessage() {
        // Arrange
        ResponseEnum responseEnum = ResponseEnum.PARAM_ERROR;

        // Act
        LendTrialResultBO result = LendTrialResultBO.trialFailed(responseEnum, null);

        // Assert
        assertNotNull(result);
        assertEquals(LendTrialStatus.FAIL, result.getLendTrialStatus());
        assertEquals(responseEnum, result.getCode());
        assertEquals("参数异常", result.getMsg());
    }

    /**
     * 测试用例TC02: message非空时拼接消息
     */
    @Test
    void testTrialFailedWithCustomMessage() {
        // Arrange
        ResponseEnum responseEnum = ResponseEnum.CREDIT_REPEAT;
        String customMessage = "详细错误";

        // Act
        LendTrialResultBO result = LendTrialResultBO.trialFailed(responseEnum, customMessage);

        // Assert
        assertNotNull(result);
        assertEquals(LendTrialStatus.FAIL, result.getLendTrialStatus());
        assertEquals(responseEnum, result.getCode());
        assertEquals("重复进件-详细错误", result.getMsg());
    }

    /**
     * 测试用例TC03: message为空字符串时使用ResponseEnum默认消息
     */
    @Test
    void testTrialFailedWithEmptyMessage() {
        // Arrange
        ResponseEnum responseEnum = ResponseEnum.CREDIT_REPEAT;

        // Act
        LendTrialResultBO result = LendTrialResultBO.trialFailed(responseEnum, "");

        // Assert
        assertNotNull(result);
        assertEquals(LendTrialStatus.FAIL, result.getLendTrialStatus());
        assertEquals(responseEnum, result.getCode());
        assertEquals("重复进件", result.getMsg());
    }

    /**
     * 测试用例TC04: message包含空格时使用拼接消息
     */
    @Test
    void testTrialFailedWithWhitespaceMessage() {
        // Arrange
        ResponseEnum responseEnum = ResponseEnum.USER_HAS_OVERDUE;
        String whitespaceMessage = " 用户逾期详情 ";

        // Act
        LendTrialResultBO result = LendTrialResultBO.trialFailed(responseEnum, whitespaceMessage);

        // Assert
        assertNotNull(result);
        assertEquals(LendTrialStatus.FAIL, result.getLendTrialStatus());
        assertEquals(responseEnum, result.getCode());
        assertEquals("用户逾期- 用户逾期详情 ", result.getMsg());
    }
}