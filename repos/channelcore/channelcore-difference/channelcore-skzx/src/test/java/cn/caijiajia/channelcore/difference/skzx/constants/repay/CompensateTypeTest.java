package cn.caijiajia.channelcore.difference.skzx.constants.repay;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * CompensateType枚举测试类
 *
 * @author wangtaotao
 * @date 2025/12/24
 */
public class CompensateTypeTest {

    @Test
    public void testGetByCode_validCodes() {
        // 测试所有有效的代偿类型编码
        assertEquals(CompensateType.NCP, CompensateType.getByCode("NCP"));
        assertEquals(CompensateType.ECP, CompensateType.getByCode("ECP"));
        assertEquals(CompensateType.OCP, CompensateType.getByCode("OCP"));
        assertEquals(CompensateType.TCP, CompensateType.getByCode("TCP"));
    }

    @Test
    public void testGetByCode_nullCode() {
        // 测试null编码
        assertNull(CompensateType.getByCode(null));
    }

    @Test
    public void testGetByCode_invalidCode() {
        // 测试无效的编码
        assertNull(CompensateType.getByCode("INVALID"));
        assertNull(CompensateType.getByCode(""));
        assertNull(CompensateType.getByCode("ncp")); // 测试大小写敏感
    }

    @Test
    public void testIsCompensated() {
        // 测试是否已代偿
        assertFalse(CompensateType.NCP.isCompensated());
        assertTrue(CompensateType.ECP.isCompensated());
        assertTrue(CompensateType.OCP.isCompensated());
        assertTrue(CompensateType.TCP.isCompensated());
    }

    @Test
    public void testGetCode() {
        // 测试获取编码
        assertEquals("NCP", CompensateType.NCP.getCode());
        assertEquals("ECP", CompensateType.ECP.getCode());
        assertEquals("OCP", CompensateType.OCP.getCode());
        assertEquals("TCP", CompensateType.TCP.getCode());
    }

    @Test
    public void testGetCaption() {
        // 测试获取描述
        assertEquals("未代偿", CompensateType.NCP.getCaption());
        assertEquals("提前代偿", CompensateType.ECP.getCaption());
        assertEquals("逾期代偿", CompensateType.OCP.getCaption());
        assertEquals("按期代偿", CompensateType.TCP.getCaption());
    }

    @Test
    public void testEnumValues() {
        // 测试枚举值的数量
        CompensateType[] values = CompensateType.values();
        assertEquals(4, values.length);
    }
}