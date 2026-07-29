package cn.caijiajia.payment.service.userpay;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.util.PayUtils;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * PayUtils.getEntityTypeByMerchSerial 主体识别逻辑单元测试
 *
 * 测试覆盖：
 * 1. getEntityTypeByMerchSerial 方法的正常场景
 * 2. getEntityTypeByMerchSerial 方法的边界场景（null、空字符串、特殊格式）
 * 3. 各种商户流水号格式的处理
 *
 * @author yude
 * @date 2026-01-07
 */
public class AbstractUserPayServiceEntityTypeTest {

    @Test
    public void testGetEntityTypeByMerchSerial_XD_Prefix_ShouldReturnXD() {
        // Arrange
        String merchSerial = "XD_20260107_1234567890123456";

        // Act
        EntityTypeEnum result = PayUtils.getEntityTypeByMerchSerial(merchSerial);

        // Assert
        assertEquals(EntityTypeEnum.XD, result);
    }

    @Test
    public void testGetEntityTypeByMerchSerial_SH_Prefix_ShouldReturnSH() {
        // Arrange - SH 前缀应该返回 SH（虽然实际逻辑是默认返回）
        String merchSerial = "SH_20260107_1234567890123456";

        // Act
        EntityTypeEnum result = PayUtils.getEntityTypeByMerchSerial(merchSerial);

        // Assert
        assertEquals(EntityTypeEnum.SH, result);
    }

    @Test
    public void testGetEntityTypeByMerchSerial_NoUnderscore_ShouldReturnDefaultSH() {
        // Arrange - 没有下划线的流水号
        String merchSerial = "202601071234567890123456";

        // Act
        EntityTypeEnum result = PayUtils.getEntityTypeByMerchSerial(merchSerial);

        // Assert
        assertEquals(EntityTypeEnum.SH, result);
    }

    @Test
    public void testGetEntityTypeByMerchSerial_Null_ShouldReturnDefaultSH() {
        // Arrange
        String merchSerial = null;

        // Act
        EntityTypeEnum result = PayUtils.getEntityTypeByMerchSerial(merchSerial);

        // Assert - null 输入应该返回默认值 SH
        assertEquals(EntityTypeEnum.SH, result);
    }

    @Test
    public void testGetEntityTypeByMerchSerial_EmptyString_ShouldReturnDefaultSH() {
        // Arrange
        String merchSerial = "";

        // Act
        EntityTypeEnum result = PayUtils.getEntityTypeByMerchSerial(merchSerial);

        // Assert
        assertEquals(EntityTypeEnum.SH, result);
    }

    @Test
    public void testGetEntityTypeByMerchSerial_OnlyUnderscore_ShouldReturnDefaultSH() {
        // Arrange
        String merchSerial = "_";

        // Act
        EntityTypeEnum result = PayUtils.getEntityTypeByMerchSerial(merchSerial);

        // Assert
        // split 后第一个元素是空字符串，不等于 "XD"，返回默认 SH
        assertEquals(EntityTypeEnum.SH, result);
    }

    @Test
    public void testGetEntityTypeByMerchSerial_EmptyPrefix_ShouldReturnDefaultSH() {
        // Arrange
        String merchSerial = "_20260107_1234567890123456";

        // Act
        EntityTypeEnum result = PayUtils.getEntityTypeByMerchSerial(merchSerial);

        // Assert
        assertEquals(EntityTypeEnum.SH, result);
    }

    @Test
    public void testGetEntityTypeByMerchSerial_MultipleUnderscores_ShouldCheckFirstSegment() {
        // Arrange
        String merchSerial = "XD_ABC_DEF_20260107";

        // Act
        EntityTypeEnum result = PayUtils.getEntityTypeByMerchSerial(merchSerial);

        // Assert
        assertEquals(EntityTypeEnum.XD, result);
    }

    @Test
    public void testGetEntityTypeByMerchSerial_LowercaseXD_ShouldReturnDefaultSH() {
        // Arrange - 测试大小写敏感性
        String merchSerial = "xd_20260107_1234567890123456";

        // Act
        EntityTypeEnum result = PayUtils.getEntityTypeByMerchSerial(merchSerial);

        // Assert
        // 当前实现是大小写敏感的，小写会返回默认 SH
        assertEquals(EntityTypeEnum.SH, result);
    }

    @Test
    public void testGetEntityTypeByMerchSerial_XDWithWhitespace_ShouldReturnDefaultSH() {
        // Arrange
        String merchSerial = " XD _20260107_1234567890123456";

        // Act
        EntityTypeEnum result = PayUtils.getEntityTypeByMerchSerial(merchSerial);

        // Assert
        // 带空格的前缀不等于 "XD"，返回默认 SH
        assertEquals(EntityTypeEnum.SH, result);
    }

    @Test
    public void testGetEntityTypeByMerchSerial_InvalidPrefix_ShouldReturnDefaultSH() {
        // Arrange - 无效的前缀
        String merchSerial = "INVALID_20260107_1234567890123456";

        // Act
        EntityTypeEnum result = PayUtils.getEntityTypeByMerchSerial(merchSerial);

        // Assert
        assertEquals(EntityTypeEnum.SH, result);
    }

    @Test
    public void testGetEntityTypeByMerchSerial_RealWeChatFormat_ShouldIdentifyCorrectly() {
        // Arrange - 模拟真实的微信支付流水号格式
        String xdMerchSerial = "XD_SIT_WX202601070000000000000001";
        String shMerchSerial = "SIT_WX202601070000000000000001";

        // Act
        EntityTypeEnum xdResult = PayUtils.getEntityTypeByMerchSerial(xdMerchSerial);
        EntityTypeEnum shResult = PayUtils.getEntityTypeByMerchSerial(shMerchSerial);

        // Assert
        assertEquals(EntityTypeEnum.XD, xdResult);
        assertEquals(EntityTypeEnum.SH, shResult);
    }

    @Test
    public void testGetEntityTypeByMerchSerial_RealAlipayFormat_ShouldIdentifyCorrectly() {
        // Arrange - 模拟真实的支付宝流水号格式
        String xdMerchSerial = "XD_202601070000000000000001";
        String shMerchSerial = "202601070000000000000001";

        // Act
        EntityTypeEnum xdResult = PayUtils.getEntityTypeByMerchSerial(xdMerchSerial);
        EntityTypeEnum shResult = PayUtils.getEntityTypeByMerchSerial(shMerchSerial);

        // Assert
        assertEquals(EntityTypeEnum.XD, xdResult);
        assertEquals(EntityTypeEnum.SH, shResult);
    }

    @Test
    public void testGetEntityTypeByMerchSerial_OnlyXD_ShouldReturnXD() {
        // Arrange - 只有前缀没有后缀
        String merchSerial = "XD_";

        // Act
        EntityTypeEnum result = PayUtils.getEntityTypeByMerchSerial(merchSerial);

        // Assert
        assertEquals(EntityTypeEnum.XD, result);
    }

    @Test
    public void testGetEntityTypeByMerchSerial_BatchProcessing_ShouldBeConsistent() {
        // Arrange - 批量测试，验证一致性
        String[] xdSerials = {
            "XD_A", "XD_B", "XD_123", "XD_20260107_001"
        };
        String[] shSerials = {
            "SH_A", "ABC", "123", "20260107_001"
        };

        // Act & Assert - XD 流水号
        for (String serial : xdSerials) {
            EntityTypeEnum result = PayUtils.getEntityTypeByMerchSerial(serial);
            assertEquals("Serial: " + serial, EntityTypeEnum.XD, result);
        }

        // Act & Assert - SH 流水号
        for (String serial : shSerials) {
            EntityTypeEnum result = PayUtils.getEntityTypeByMerchSerial(serial);
            assertEquals("Serial: " + serial, EntityTypeEnum.SH, result);
        }
    }

    @Test
    public void testGetEntityTypeByMerchSerial_PerformanceTest() {
        // Arrange
        String merchSerial = "XD_20260107_1234567890123456";
        int iterations = 10000;

        // Act - 性能测试
        long startTime = System.currentTimeMillis();
        for (int i = 0; i < iterations; i++) {
            PayUtils.getEntityTypeByMerchSerial(merchSerial);
        }
        long endTime = System.currentTimeMillis();

        // Assert - 10000次调用应该在合理时间内完成（比如100ms）
        long duration = endTime - startTime;
        assertTrue("Performance issue: " + duration + "ms for " + iterations + " calls",
                   duration < 100);
    }

    @Test
    public void testGetEntityTypeByMerchSerial_SpecialCharacters_ShouldHandleGracefully() {
        // Arrange - 测试特殊字符
        String[] specialSerials = {
            "XD@123", "XD#456", "XD-789", "XD.001"
        };

        // Act & Assert - 这些都不包含下划线，应该返回 SH
        for (String serial : specialSerials) {
            EntityTypeEnum result = PayUtils.getEntityTypeByMerchSerial(serial);
            assertEquals("Serial: " + serial, EntityTypeEnum.SH, result);
        }
    }
}
