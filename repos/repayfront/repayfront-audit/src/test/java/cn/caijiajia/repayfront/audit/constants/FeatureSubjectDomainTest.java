package cn.caijiajia.repayfront.audit.constants;

import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;

/**
 * FeatureSubjectDomain 单元测试
 *
 * @author repayfront-dev
 * @since 2026-03-05
 */
@RunWith(MockitoJUnitRunner.class)
public class FeatureSubjectDomainTest {

    /**
     * 测试 fromCode - UID
     */
    @Test
    public void testFromCode_UID_Success() {
        FeatureSubjectDomain domain = FeatureSubjectDomain.fromCode("UID");
        assertEquals(FeatureSubjectDomain.UID, domain);
        assertEquals("UID", domain.getCode());
        assertEquals("用户主题域", domain.getDescription());
    }

    /**
     * 测试 fromCode - STG_ORD_NO
     */
    @Test
    public void testFromCode_STG_ORD_NO_Success() {
        FeatureSubjectDomain domain = FeatureSubjectDomain.fromCode("STG_ORD_NO");
        assertEquals(FeatureSubjectDomain.STG_ORD_NO, domain);
        assertEquals("STG_ORD_NO", domain.getCode());
        assertEquals("订单主题域", domain.getDescription());
    }

    /**
     * 测试 fromCode - 无效代码
     */
    @Test
    public void testFromCode_InvalidCode_ReturnsNull() {
        FeatureSubjectDomain domain = FeatureSubjectDomain.fromCode("INVALID_CODE");
        assertNull(domain);
    }

    /**
     * 测试 fromCode - null
     */
    @Test
    public void testFromCode_Null_ReturnsNull() {
        FeatureSubjectDomain domain = FeatureSubjectDomain.fromCode(null);
        assertNull(domain);
    }

    /**
     * 测试 fromCode - 空字符串
     */
    @Test
    public void testFromCode_EmptyString_ReturnsNull() {
        FeatureSubjectDomain domain = FeatureSubjectDomain.fromCode("");
        assertNull(domain);
    }

    /**
     * 测试 isValid - 有效代码
     */
    @Test
    public void testIsValid_ValidCode_ReturnsTrue() {
        assertTrue(FeatureSubjectDomain.isValid("UID"));
        assertTrue(FeatureSubjectDomain.isValid("STG_ORD_NO"));
    }

    /**
     * 测试 isValid - 无效代码
     */
    @Test
    public void testIsValid_InvalidCode_ReturnsFalse() {
        assertFalse(FeatureSubjectDomain.isValid("INVALID"));
        assertFalse(FeatureSubjectDomain.isValid("uid"));  // 大小写敏感
        assertFalse(FeatureSubjectDomain.isValid("stg_ord_no"));  // 大小写敏感
        assertFalse(FeatureSubjectDomain.isValid(""));
    }

    /**
     * 测试 isValid - null
     */
    @Test
    public void testIsValid_Null_ReturnsFalse() {
        assertFalse(FeatureSubjectDomain.isValid((String) null));
    }

    /**
     * 测试枚举值的完整性
     */
    @Test
    public void testEnumValues_Completeness() {
        FeatureSubjectDomain[] values = FeatureSubjectDomain.values();
        assertEquals(2, values.length);

        // 验证包含所有预期的枚举值
        boolean hasUid = false;
        boolean hasStgOrdNo = false;

        for (FeatureSubjectDomain domain : values) {
            if (domain == FeatureSubjectDomain.UID) {
                hasUid = true;
            }
            if (domain == FeatureSubjectDomain.STG_ORD_NO) {
                hasStgOrdNo = true;
            }
        }

        assertTrue(hasUid);
        assertTrue(hasStgOrdNo);
    }

    /**
     * 测试所有枚举的代码和描述
     */
    @Test
    public void testAllEnumCodesAndDescriptions() {
        // UID
        assertEquals("UID", FeatureSubjectDomain.UID.getCode());
        assertEquals("用户主题域", FeatureSubjectDomain.UID.getDescription());

        // STG_ORD_NO
        assertEquals("STG_ORD_NO", FeatureSubjectDomain.STG_ORD_NO.getCode());
        assertEquals("订单主题域", FeatureSubjectDomain.STG_ORD_NO.getDescription());
    }

    /**
     * 测试大小写敏感性
     */
    @Test
    public void testCaseSensitivity() {
        // 有效代码必须完全匹配大小写
        assertNotNull(FeatureSubjectDomain.fromCode("UID"));
        assertNull(FeatureSubjectDomain.fromCode("uid"));
        assertNull(FeatureSubjectDomain.fromCode("Uid"));

        assertNotNull(FeatureSubjectDomain.fromCode("STG_ORD_NO"));
        assertNull(FeatureSubjectDomain.fromCode("stg_ord_no"));
        assertNull(FeatureSubjectDomain.fromCode("Stg_Ord_No"));
    }

    /**
     * 测试枚举的 name() 方法
     */
    @Test
    public void testEnumName() {
        assertEquals("UID", FeatureSubjectDomain.UID.name());
        assertEquals("STG_ORD_NO", FeatureSubjectDomain.STG_ORD_NO.name());
    }

    /**
     * 测试枚举的 ordinal() 方法
     */
    @Test
    public void testEnumOrdinal() {
        assertEquals(0, FeatureSubjectDomain.UID.ordinal());
        assertEquals(1, FeatureSubjectDomain.STG_ORD_NO.ordinal());
    }

    /**
     * 测试枚举的 valueOf() 方法
     */
    @Test
    public void testEnumValueOf() {
        assertEquals(FeatureSubjectDomain.UID, FeatureSubjectDomain.valueOf("UID"));
        assertEquals(FeatureSubjectDomain.STG_ORD_NO, FeatureSubjectDomain.valueOf("STG_ORD_NO"));
    }

    /**
     * 测试 valueOf() 方法传入无效值
     */
    @Test
    public void testEnumValueOf_InvalidValue_ThrowsException() {
        try {
            FeatureSubjectDomain.valueOf("INVALID");
            fail("应该抛出 IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // 预期行为
            assertTrue(e.getMessage().contains("No enum constant"));
        }
    }
}
