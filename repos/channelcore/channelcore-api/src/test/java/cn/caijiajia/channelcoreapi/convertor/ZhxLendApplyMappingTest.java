package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplyAuditBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyExtendFacts;
import cn.caijiajia.channelcoreapi.domain.lend.LeLendSubmitBO;
import cn.caijiajia.channelcoreapi.domain.lend.SyncLendResultBO;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * ZhxLendApplyMapping 单元测试
 *
 * @author wangtaotao
 * @date 2025-12-02
 */
public class ZhxLendApplyMappingTest {

    private static final String TEST_CUID = "test_channel_user_123";
    private static final String TEST_UID = "test_user_456";
    private static final String EXT_KEY_CHANNEL_UID = "api_channel_uid";

    /**
     * 测试buildExtInfoWithCuid方法 - 正常cuid场景
     * <p>验证点：当传入有效的cuid时，返回包含api_channel_uid键值对的Map</p>
     */
    @Test
    public void testBuildExtInfoWithCuid_WithValidCuid() {
        // Act
        Map<String, Object> result = ZhxLendApplyMapping.INSTANCE.buildExtInfoWithCuid(TEST_CUID);

        // Assert
        assertNotNull("返回的Map不应为null", result);
        assertEquals("Map应包含1个元素", 1, result.size());
        assertEquals("api_channel_uid的值应与输入的cuid一致", TEST_CUID, result.get(EXT_KEY_CHANNEL_UID));
    }

    /**
     * 测试buildExtInfoWithCuid方法 - null值场景
     * <p>验证点：当传入null时，返回空Map（空值防护）</p>
     */
    @Test
    public void testBuildExtInfoWithCuid_WithNullCuid() {
        // Act
        Map<String, Object> result = ZhxLendApplyMapping.INSTANCE.buildExtInfoWithCuid(null);

        // Assert
        assertNotNull("返回的Map不应为null", result);
        assertTrue("当cuid为null时，Map应为空", result.isEmpty());
    }

    /**
     * 测试buildExtInfoWithCuid方法 - 空字符串场景
     * <p>验证点：当传入空字符串时，返回空Map（空值防护）</p>
     */
    @Test
    public void testBuildExtInfoWithCuid_WithEmptyString() {
        // Act
        Map<String, Object> result = ZhxLendApplyMapping.INSTANCE.buildExtInfoWithCuid("");

        // Assert
        assertNotNull("返回的Map不应为null", result);
        assertTrue("当cuid为空字符串时，Map应为空", result.isEmpty());
    }

    /**
     * 测试buildExtInfoWithCuid方法 - 空格字符串场景
     * <p>验证点：当传入只包含空格的字符串时，返回空Map（空值防护）</p>
     */
    @Test
    public void testBuildExtInfoWithCuid_WithBlankString() {
        // Act
        Map<String, Object> result = ZhxLendApplyMapping.INSTANCE.buildExtInfoWithCuid("   ");

        // Assert
        assertNotNull("返回的Map不应为null", result);
        assertTrue("当cuid只包含空格时，Map应为空", result.isEmpty());
    }

    /**
     * 测试convertCreditApplyExtendFacts方法 - 完整数据场景
     * <p>验证点：</p>
     * <ul>
     *     <li>creditCoreData和channelParam被正确拍平</li>
     *     <li>cuid被正确添加到扩展信息中</li>
     *     <li>原creditCoreData和channelParam字段被移除</li>
     * </ul>
     */
    @Test
    public void testConvertCreditApplyExtendFacts_WithCompleteData() {
        // Arrange
        CreditApplyExtendFacts extendFacts = new CreditApplyExtendFacts();
        extendFacts.setCreditLimit(50000);

        Map<String, Object> creditCoreData = new HashMap<>();
        creditCoreData.put("key1", "value1");
        creditCoreData.put("key2", "value2");
        extendFacts.setCreditCoreData(creditCoreData);

        Map<String, Object> channelParam = new HashMap<>();
        channelParam.put("param1", "paramValue1");
        extendFacts.setChannelParam(channelParam);

        CreditApplyBO creditApplyBO = new CreditApplyBO();
        creditApplyBO.setCuid(TEST_CUID);
        creditApplyBO.setUid(TEST_UID);
        creditApplyBO.setCreditApplyExtendFacts(extendFacts);

        // Act
        Map<String, Object> result = ZhxLendApplyMapping.INSTANCE.convertCreditApplyExtendFacts(creditApplyBO);

        // Assert
        assertNotNull("返回的Map不应为null", result);
        assertFalse("返回的Map不应为空", result.isEmpty());
        assertEquals("应包含cuid", TEST_CUID, result.get(EXT_KEY_CHANNEL_UID));
        assertEquals("creditCoreData应被拍平到扩展信息中", "value1", result.get("key1"));
        assertEquals("creditCoreData应被拍平到扩展信息中", "value2", result.get("key2"));
        assertEquals("channelParam应被拍平到扩展信息中", "paramValue1", result.get("param1"));
        assertFalse("creditCoreData字段应被移除", result.containsKey("creditCoreData"));
        assertFalse("channelParam字段应被移除", result.containsKey("channelParam"));
    }

    /**
     * 测试convertCreditApplyExtendFacts方法 - extendFacts为null场景
     * <p>验证点：当extendFacts为null时，仍能正确返回包含cuid的Map</p>
     */
    @Test
    public void testConvertCreditApplyExtendFacts_WithNullExtendFacts() {
        // Arrange
        CreditApplyBO creditApplyBO = new CreditApplyBO();
        creditApplyBO.setCuid(TEST_CUID);
        creditApplyBO.setUid(TEST_UID);
        creditApplyBO.setCreditApplyExtendFacts(null);

        // Act
        Map<String, Object> result = ZhxLendApplyMapping.INSTANCE.convertCreditApplyExtendFacts(creditApplyBO);

        // Assert
        assertNotNull("返回的Map不应为null", result);
        assertEquals("应只包含cuid", 1, result.size());
        assertEquals("应包含cuid", TEST_CUID, result.get(EXT_KEY_CHANNEL_UID));
    }

    /**
     * 测试convertCreditApplyExtendFacts方法 - cuid为null场景
     * <p>验证点：当cuid为null时，不添加api_channel_uid字段，但仍能正确拍平扩展信息</p>
     */
    @Test
    public void testConvertCreditApplyExtendFacts_WithNullCuid() {
        // Arrange
        CreditApplyExtendFacts extendFacts = new CreditApplyExtendFacts();
        Map<String, Object> creditCoreData = new HashMap<>();
        creditCoreData.put("testKey", "testValue");
        extendFacts.setCreditCoreData(creditCoreData);

        CreditApplyBO creditApplyBO = new CreditApplyBO();
        creditApplyBO.setCuid(null);
        creditApplyBO.setCreditApplyExtendFacts(extendFacts);

        // Act
        Map<String, Object> result = ZhxLendApplyMapping.INSTANCE.convertCreditApplyExtendFacts(creditApplyBO);

        // Assert
        assertNotNull("返回的Map不应为null", result);
        assertFalse("cuid为null时不应包含api_channel_uid", result.containsKey(EXT_KEY_CHANNEL_UID));
        assertEquals("应包含拍平后的creditCoreData", "testValue", result.get("testKey"));
    }

    /**
     * 测试convertCreditApplyExtendFacts方法 - 空数据场景
     * <p>验证点：当extendFacts和cuid都为空时，返回空Map</p>
     */
    @Test
    public void testConvertCreditApplyExtendFacts_WithEmptyData() {
        // Arrange
        CreditApplyBO creditApplyBO = new CreditApplyBO();
        creditApplyBO.setCuid("");
        creditApplyBO.setCreditApplyExtendFacts(null);

        // Act
        Map<String, Object> result = ZhxLendApplyMapping.INSTANCE.convertCreditApplyExtendFacts(creditApplyBO);

        // Assert
        assertNotNull("返回的Map不应为null", result);
        assertTrue("当extendFacts和cuid都为空时，应返回空Map", result.isEmpty());
    }

    /**
     * 测试convertCreditApplyExtendFacts方法 - 子Map为null场景
     * <p>验证点：当creditCoreData和channelParam都为null时，方法仍能正常处理</p>
     */
    @Test
    public void testConvertCreditApplyExtendFacts_WithNullSubMaps() {
        // Arrange
        CreditApplyExtendFacts extendFacts = new CreditApplyExtendFacts();
        extendFacts.setCreditCoreData(null);
        extendFacts.setChannelParam(null);

        CreditApplyBO creditApplyBO = new CreditApplyBO();
        creditApplyBO.setCuid(TEST_CUID);
        creditApplyBO.setCreditApplyExtendFacts(extendFacts);

        // Act
        Map<String, Object> result = ZhxLendApplyMapping.INSTANCE.convertCreditApplyExtendFacts(creditApplyBO);

        // Assert
        assertNotNull("返回的Map不应为null", result);
        assertEquals("应包含cuid", TEST_CUID, result.get(EXT_KEY_CHANNEL_UID));
    }

    /**
     * 测试convertLendSubmitExtfield方法 - 完整数据场景
     * <p>验证点：</p>
     * <ul>
     *     <li>channelParam正确提取并保留</li>
     *     <li>额度字段正确合并到结果中</li>
     *     <li>cuid正确添加到扩展信息</li>
     * </ul>
     */
    @Test
    public void testConvertLendSubmitExtfield_WithCompleteData() {
        // Arrange
        Map<String, Object> channelParam = new HashMap<>();
        channelParam.put("existingParam", "existingValue");

        Map<String, Object> extField = new HashMap<>();
        extField.put("channelParam", channelParam);
        extField.put("api_appen_lend_available_limit", 30000);
        extField.put("api_appen_lend_credit_limit", 50000);

        LeLendSubmitBO leLendSubmitBO = new LeLendSubmitBO();
        leLendSubmitBO.setCuid(TEST_CUID);
        leLendSubmitBO.setExtField(extField);

        // Act
        Map<String, Object> result = ZhxLendApplyMapping.INSTANCE.convertLendSubmitExtfield(leLendSubmitBO);

        // Assert
        assertNotNull("返回的Map不应为null", result);
        assertEquals("应包含cuid", TEST_CUID, result.get(EXT_KEY_CHANNEL_UID));
        assertEquals("应包含原有的channelParam", "existingValue", result.get("existingParam"));
        assertEquals("应包含api_appen_lend_available_limit", 30000, result.get("api_appen_lend_available_limit"));
        assertEquals("应包含api_appen_lend_credit_limit", 50000, result.get("api_appen_lend_credit_limit"));
    }

    /**
     * 测试convertLendSubmitExtfield方法 - extField为null场景
     * <p>验证点：当extField为null时，仍能正确返回包含cuid的Map</p>
     */
    @Test
    public void testConvertLendSubmitExtfield_WithNullExtField() {
        // Arrange
        LeLendSubmitBO leLendSubmitBO = new LeLendSubmitBO();
        leLendSubmitBO.setCuid(TEST_CUID);
        leLendSubmitBO.setExtField(null);

        // Act
        Map<String, Object> result = ZhxLendApplyMapping.INSTANCE.convertLendSubmitExtfield(leLendSubmitBO);

        // Assert
        assertNotNull("返回的Map不应为null", result);
        assertEquals("应只包含cuid", 1, result.size());
        assertEquals("应包含cuid", TEST_CUID, result.get(EXT_KEY_CHANNEL_UID));
    }

    /**
     * 测试convertLendSubmitExtfield方法 - cuid为null场景
     * <p>验证点：当cuid为null时，不添加api_channel_uid字段，但仍能正确处理extField</p>
     */
    @Test
    public void testConvertLendSubmitExtfield_WithNullCuid() {
        // Arrange
        Map<String, Object> extField = new HashMap<>();
        extField.put("api_appen_lend_available_limit", 30000);

        LeLendSubmitBO leLendSubmitBO = new LeLendSubmitBO();
        leLendSubmitBO.setCuid(null);
        leLendSubmitBO.setExtField(extField);

        // Act
        Map<String, Object> result = ZhxLendApplyMapping.INSTANCE.convertLendSubmitExtfield(leLendSubmitBO);

        // Assert
        assertNotNull("返回的Map不应为null", result);
        assertFalse("cuid为null时不应包含api_channel_uid", result.containsKey(EXT_KEY_CHANNEL_UID));
        assertEquals("应包含额度信息", 30000, result.get("api_appen_lend_available_limit"));
    }

    /**
     * 测试convertLendSubmitExtfield方法 - channelParam非Map类型场景
     * <p>验证点：当channelParam不是Map类型时，方法仍能正常处理其他字段</p>
     */
    @Test
    public void testConvertLendSubmitExtfield_WithNonMapChannelParam() {
        // Arrange
        Map<String, Object> extField = new HashMap<>();
        extField.put("channelParam", "invalidValue"); // 非Map类型
        extField.put("api_appen_lend_available_limit", 30000);

        LeLendSubmitBO leLendSubmitBO = new LeLendSubmitBO();
        leLendSubmitBO.setCuid(TEST_CUID);
        leLendSubmitBO.setExtField(extField);

        // Act
        Map<String, Object> result = ZhxLendApplyMapping.INSTANCE.convertLendSubmitExtfield(leLendSubmitBO);

        // Assert
        assertNotNull("返回的Map不应为null", result);
        assertEquals("应包含cuid", TEST_CUID, result.get(EXT_KEY_CHANNEL_UID));
        assertEquals("应包含额度信息", 30000, result.get("api_appen_lend_available_limit"));
    }

    /**
     * 测试convertLendSubmitExtfield方法 - 空数据场景
     * <p>验证点：当extField和cuid都为空时，返回空Map</p>
     */
    @Test
    public void testConvertLendSubmitExtfield_WithEmptyData() {
        // Arrange
        LeLendSubmitBO leLendSubmitBO = new LeLendSubmitBO();
        leLendSubmitBO.setCuid("");
        leLendSubmitBO.setExtField(null);

        // Act
        Map<String, Object> result = ZhxLendApplyMapping.INSTANCE.convertLendSubmitExtfield(leLendSubmitBO);

        // Assert
        assertNotNull("返回的Map不应为null", result);
        assertTrue("当extField和cuid都为空时，应返回空Map", result.isEmpty());
    }

    /**
     * 测试convertAuditSyncExtInfo方法 - 正常cuid场景
     * <p>验证点：当传入有效的cuid时，返回包含api_channel_uid的Map</p>
     */
    @Test
    public void testConvertAuditSyncExtInfo_WithValidCuid() {
        // Arrange
        CreditApplyAuditBO creditApplyAuditBO = new CreditApplyAuditBO();
        creditApplyAuditBO.setCuid(TEST_CUID);

        // Act
        Map<String, Object> result = ZhxLendApplyMapping.INSTANCE.convertAuditSyncExtInfo(creditApplyAuditBO);

        // Assert
        assertNotNull("返回的Map不应为null", result);
        assertEquals("Map应包含1个元素", 1, result.size());
        assertEquals("应包含正确的cuid", TEST_CUID, result.get(EXT_KEY_CHANNEL_UID));
    }

    /**
     * 测试convertAuditSyncExtInfo方法 - cuid为null场景
     * <p>验证点：当cuid为null时，返回空Map</p>
     */
    @Test
    public void testConvertAuditSyncExtInfo_WithNullCuid() {
        // Arrange
        CreditApplyAuditBO creditApplyAuditBO = new CreditApplyAuditBO();
        creditApplyAuditBO.setCuid(null);

        // Act
        Map<String, Object> result = ZhxLendApplyMapping.INSTANCE.convertAuditSyncExtInfo(creditApplyAuditBO);

        // Assert
        assertNotNull("返回的Map不应为null", result);
        assertTrue("cuid为null时应返回空Map", result.isEmpty());
    }

    /**
     * 测试convertAuditSyncExtInfo方法 - cuid为空字符串场景
     * <p>验证点：当cuid为空字符串时，返回空Map</p>
     */
    @Test
    public void testConvertAuditSyncExtInfo_WithEmptyCuid() {
        // Arrange
        CreditApplyAuditBO creditApplyAuditBO = new CreditApplyAuditBO();
        creditApplyAuditBO.setCuid("");

        // Act
        Map<String, Object> result = ZhxLendApplyMapping.INSTANCE.convertAuditSyncExtInfo(creditApplyAuditBO);

        // Assert
        assertNotNull("返回的Map不应为null", result);
        assertTrue("cuid为空字符串时应返回空Map", result.isEmpty());
    }

    /**
     * 测试convertGuaranteeLendConfirmExtInfo方法 - 正常cuid场景
     * <p>验证点：当传入有效的cuid时，返回包含api_channel_uid的Map</p>
     */
    @Test
    public void testConvertGuaranteeLendConfirmExtInfo_WithValidCuid() {
        // Arrange
        SyncLendResultBO syncLendResultBO = new SyncLendResultBO();
        syncLendResultBO.setCuid(TEST_CUID);

        // Act
        Map<String, Object> result = ZhxLendApplyMapping.INSTANCE.convertGuaranteeLendConfirmExtInfo(syncLendResultBO);

        // Assert
        assertNotNull("返回的Map不应为null", result);
        assertEquals("Map应包含1个元素", 1, result.size());
        assertEquals("应包含正确的cuid", TEST_CUID, result.get(EXT_KEY_CHANNEL_UID));
    }

    /**
     * 测试convertGuaranteeLendConfirmExtInfo方法 - cuid为null场景
     * <p>验证点：当cuid为null时，返回空Map</p>
     */
    @Test
    public void testConvertGuaranteeLendConfirmExtInfo_WithNullCuid() {
        // Arrange
        SyncLendResultBO syncLendResultBO = new SyncLendResultBO();
        syncLendResultBO.setCuid(null);

        // Act
        Map<String, Object> result = ZhxLendApplyMapping.INSTANCE.convertGuaranteeLendConfirmExtInfo(syncLendResultBO);

        // Assert
        assertNotNull("返回的Map不应为null", result);
        assertTrue("cuid为null时应返回空Map", result.isEmpty());
    }

    /**
     * 测试convertGuaranteeLendConfirmExtInfo方法 - cuid为空字符串场景
     * <p>验证点：当cuid为空字符串时，返回空Map</p>
     */
    @Test
    public void testConvertGuaranteeLendConfirmExtInfo_WithEmptyCuid() {
        // Arrange
        SyncLendResultBO syncLendResultBO = new SyncLendResultBO();
        syncLendResultBO.setCuid("");

        // Act
        Map<String, Object> result = ZhxLendApplyMapping.INSTANCE.convertGuaranteeLendConfirmExtInfo(syncLendResultBO);

        // Assert
        assertNotNull("返回的Map不应为null", result);
        assertTrue("cuid为空字符串时应返回空Map", result.isEmpty());
    }

    /**
     * 边界测试 - convertCreditApplyExtendFacts返回的Map应是可修改的
     * <p>验证点：返回的Map不是不可变Map（如Collections.emptyMap()），可以执行put操作</p>
     * <p>这是修复MapUtil.empty()问题后的关键测试，确保不会抛出UnsupportedOperationException</p>
     */
    @Test
    public void testReturnedMapIsMutable() {
        // Arrange
        CreditApplyBO creditApplyBO = new CreditApplyBO();
        creditApplyBO.setCuid(TEST_CUID);
        creditApplyBO.setCreditApplyExtendFacts(null);

        // Act
        Map<String, Object> result = ZhxLendApplyMapping.INSTANCE.convertCreditApplyExtendFacts(creditApplyBO);

        // Assert - 验证返回的Map可以修改
        try {
            result.put("newKey", "newValue");
            result.put("anotherKey", 123);
            assertEquals("应能成功添加新的键值对", "newValue", result.get("newKey"));
            assertEquals("应能成功添加新的键值对", 123, result.get("anotherKey"));
        } catch (UnsupportedOperationException e) {
            fail("返回的Map应该是可修改的，不应抛出UnsupportedOperationException");
        }
    }

    /**
     * 边界测试 - convertLendSubmitExtfield返回的Map应是可修改的
     * <p>验证点：返回的Map不是不可变Map，可以执行put操作</p>
     * <p>这是修复MapUtil.empty()问题后的关键测试，确保不会抛出UnsupportedOperationException</p>
     */
    @Test
    public void testConvertLendSubmitExtfield_ReturnedMapIsMutable() {
        // Arrange
        LeLendSubmitBO leLendSubmitBO = new LeLendSubmitBO();
        leLendSubmitBO.setCuid(TEST_CUID);
        leLendSubmitBO.setExtField(null);

        // Act
        Map<String, Object> result = ZhxLendApplyMapping.INSTANCE.convertLendSubmitExtfield(leLendSubmitBO);

        // Assert - 验证返回的Map可以修改
        try {
            result.put("testKey", "testValue");
            assertEquals("应能成功添加新的键值对", "testValue", result.get("testKey"));
        } catch (UnsupportedOperationException e) {
            fail("返回的Map应该是可修改的，不应抛出UnsupportedOperationException");
        }
    }
}
