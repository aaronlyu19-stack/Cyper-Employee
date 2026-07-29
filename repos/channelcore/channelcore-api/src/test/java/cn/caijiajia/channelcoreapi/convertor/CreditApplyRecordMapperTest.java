package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyExtendFacts;
import com.alibaba.fastjson.JSON;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * CreditApplyRecordMapper 单元测试类
 * Testing the mapping methods for credit limits based on business type
 *
 * @author liuchenglong
 * @date 2023/9/27 10:07
 */
@ExtendWith(MockitoExtension.class)
class CreditApplyRecordMapperTest {

    // 创建被测类的实例
    private final CreditApplyRecordMapper mapper = CreditApplyRecordMapper.INSTANCE;

    /**
     * 测试 mapAssetLimit 方法 - 输入为 null
     * Test mapAssetLimit with null input
     */
    @Test
    void testMapAssetLimit_WhenInputIsNull_ThenReturnNull() {
        Integer result = mapper.mapAssetLimit(null);
        assertNull(result, "当输入为null时，应该返回null");
    }

    /**
     * 测试 mapAssetLimit 方法 - 输入为空字符串
     * Test mapAssetLimit with empty string input
     */
    @Test
    void testMapAssetLimit_WhenInputIsEmpty_ThenReturnNull() {
        Integer result = mapper.mapAssetLimit("");
        assertNull(result, "当输入为空字符串时，应该返回null");
    }

    /**
     * 测试 mapAssetLimit 方法 - 输入为纯空格字符串
     * Test mapAssetLimit with blank string input
     */
    @Test
    void testMapAssetLimit_WhenInputIsBlank_ThenReturnNull() {
        Integer result = mapper.mapAssetLimit("   ");
        assertNull(result, "当输入为纯空格字符串时，应该返回null");
    }

    /**
     * 测试 mapAssetLimit 方法 - creditApplyExtendFacts 为 null
     * Test mapAssetLimit when creditApplyExtendFacts is null
     */
    @Test
    void testMapAssetLimit_WhenExtendFactsIsNull_ThenReturnNull() {
        CreditApplyBO creditApplyBO = new CreditApplyBO();
        // creditApplyExtendFacts 默认为 null
        String json = JSON.toJSONString(creditApplyBO);

        Integer result = mapper.mapAssetLimit(json);
        assertNull(result, "当creditApplyExtendFacts为null时，应该返回null");
    }

    /**
     * 测试 mapAssetLimit 方法 - businessTypeEnum 为 null
     * Test mapAssetLimit when businessTypeEnum is null
     */
    @Test
    void testMapAssetLimit_WhenBusinessTypeIsNull_ThenReturnNull() {
        CreditApplyExtendFacts extendFacts = new CreditApplyExtendFacts();
        // businessTypeEnum 默认为 null
        extendFacts.setCreditLimit(10000);

        CreditApplyBO creditApplyBO = new CreditApplyBO();
        creditApplyBO.setCreditApplyExtendFacts(extendFacts);

        String json = JSON.toJSONString(creditApplyBO);

        Integer result = mapper.mapAssetLimit(json);
        assertNull(result, "当businessTypeEnum为null时，应该返回null");
    }

    /**
     * 测试 mapAssetLimit 方法 - creditLimit 为 null
     * Test mapAssetLimit when creditLimit is null
     */
    @Test
    void testMapAssetLimit_WhenCreditLimitIsNull_ThenReturnNull() {
        CreditApplyExtendFacts extendFacts = new CreditApplyExtendFacts();
        extendFacts.setBusinessTypeEnum(ApiBusinessTypeEnum.API_ASSET);
        // creditLimit 默认为 null

        CreditApplyBO creditApplyBO = new CreditApplyBO();
        creditApplyBO.setCreditApplyExtendFacts(extendFacts);

        String json = JSON.toJSONString(creditApplyBO);

        Integer result = mapper.mapAssetLimit(json);
        assertNull(result, "当creditLimit为null时，应该返回null");
    }

    /**
     * 测试 mapAssetLimit 方法 - businessTypeEnum 为 API_ASSET
     * Test mapAssetLimit when businessTypeEnum is API_ASSET
     */
    @Test
    void testMapAssetLimit_WhenBusinessTypeIsAsset_ThenReturnCreditLimit() {
        CreditApplyExtendFacts extendFacts = new CreditApplyExtendFacts();
        extendFacts.setBusinessTypeEnum(ApiBusinessTypeEnum.API_ASSET);
        extendFacts.setCreditLimit(10000);

        CreditApplyBO creditApplyBO = new CreditApplyBO();
        creditApplyBO.setCreditApplyExtendFacts(extendFacts);

        String json = JSON.toJSONString(creditApplyBO);

        Integer result = mapper.mapAssetLimit(json);
        assertEquals(10000, result, "当businessTypeEnum为API_ASSET时，应该返回creditLimit值");
    }

    /**
     * 测试 mapAssetLimit 方法 - businessTypeEnum 不是 API_ASSET
     * Test mapAssetLimit when businessTypeEnum is not API_ASSET
     */
    @Test
    void testMapAssetLimit_WhenBusinessTypeIsNotAsset_ThenReturnZero() {
        CreditApplyExtendFacts extendFacts = new CreditApplyExtendFacts();
        extendFacts.setBusinessTypeEnum(ApiBusinessTypeEnum.API_LIGHT); // 使用其他类型
        extendFacts.setCreditLimit(10000);

        CreditApplyBO creditApplyBO = new CreditApplyBO();
        creditApplyBO.setCreditApplyExtendFacts(extendFacts);

        String json = JSON.toJSONString(creditApplyBO);

        Integer result = mapper.mapAssetLimit(json);
        assertEquals(0, result, "当businessTypeEnum不是API_ASSET时，应该返回0");
    }

    /**
     * 测试 mapLightLimit 方法 - 输入为 null
     * Test mapLightLimit with null input
     */
    @Test
    void testMapLightLimit_WhenInputIsNull_ThenReturnNull() {
        Integer result = mapper.mapLightLimit(null);
        assertNull(result, "当输入为null时，应该返回null");
    }

    /**
     * 测试 mapLightLimit 方法 - 输入为空字符串
     * Test mapLightLimit with empty string input
     */
    @Test
    void testMapLightLimit_WhenInputIsEmpty_ThenReturnNull() {
        Integer result = mapper.mapLightLimit("");
        assertNull(result, "当输入为空字符串时，应该返回null");
    }

    /**
     * 测试 mapLightLimit 方法 - 输入为纯空格字符串
     * Test mapLightLimit with blank string input
     */
    @Test
    void testMapLightLimit_WhenInputIsBlank_ThenReturnNull() {
        Integer result = mapper.mapLightLimit("   ");
        assertNull(result, "当输入为纯空格字符串时，应该返回null");
    }

    /**
     * 测试 mapLightLimit 方法 - creditApplyExtendFacts 为 null
     * Test mapLightLimit when creditApplyExtendFacts is null
     */
    @Test
    void testMapLightLimit_WhenExtendFactsIsNull_ThenReturnNull() {
        CreditApplyBO creditApplyBO = new CreditApplyBO();
        // creditApplyExtendFacts 默认为 null
        String json = JSON.toJSONString(creditApplyBO);

        Integer result = mapper.mapLightLimit(json);
        assertNull(result, "当creditApplyExtendFacts为null时，应该返回null");
    }

    /**
     * 测试 mapLightLimit 方法 - businessTypeEnum 为 null
     * Test mapLightLimit when businessTypeEnum is null
     */
    @Test
    void testMapLightLimit_WhenBusinessTypeIsNull_ThenReturnNull() {
        CreditApplyExtendFacts extendFacts = new CreditApplyExtendFacts();
        // businessTypeEnum 默认为 null
        extendFacts.setCreditLimit(10000);

        CreditApplyBO creditApplyBO = new CreditApplyBO();
        creditApplyBO.setCreditApplyExtendFacts(extendFacts);

        String json = JSON.toJSONString(creditApplyBO);

        Integer result = mapper.mapLightLimit(json);
        assertNull(result, "当businessTypeEnum为null时，应该返回null");
    }

    /**
     * 测试 mapLightLimit 方法 - creditLimit 为 null
     * Test mapLightLimit when creditLimit is null
     */
    @Test
    void testMapLightLimit_WhenCreditLimitIsNull_ThenReturnNull() {
        CreditApplyExtendFacts extendFacts = new CreditApplyExtendFacts();
        extendFacts.setBusinessTypeEnum(ApiBusinessTypeEnum.API_LIGHT);
        // creditLimit 默认为 null

        CreditApplyBO creditApplyBO = new CreditApplyBO();
        creditApplyBO.setCreditApplyExtendFacts(extendFacts);

        String json = JSON.toJSONString(creditApplyBO);

        Integer result = mapper.mapLightLimit(json);
        assertNull(result, "当creditLimit为null时，应该返回null");
    }

    /**
     * 测试 mapLightLimit 方法 - businessTypeEnum 为 API_LIGHT
     * Test mapLightLimit when businessTypeEnum is API_LIGHT
     */
    @Test
    void testMapLightLimit_WhenBusinessTypeIsLight_ThenReturnCreditLimit() {
        CreditApplyExtendFacts extendFacts = new CreditApplyExtendFacts();
        extendFacts.setBusinessTypeEnum(ApiBusinessTypeEnum.API_LIGHT);
        extendFacts.setCreditLimit(5000);

        CreditApplyBO creditApplyBO = new CreditApplyBO();
        creditApplyBO.setCreditApplyExtendFacts(extendFacts);

        String json = JSON.toJSONString(creditApplyBO);

        Integer result = mapper.mapLightLimit(json);
        assertEquals(5000, result, "当businessTypeEnum为API_LIGHT时，应该返回creditLimit值");
    }

    /**
     * 测试 mapLightLimit 方法 - businessTypeEnum 不是 API_LIGHT
     * Test mapLightLimit when businessTypeEnum is not API_LIGHT
     */
    @Test
    void testMapLightLimit_WhenBusinessTypeIsNotLight_ThenReturnZero() {
        CreditApplyExtendFacts extendFacts = new CreditApplyExtendFacts();
        extendFacts.setBusinessTypeEnum(ApiBusinessTypeEnum.API_ASSET); // 使用其他类型
        extendFacts.setCreditLimit(5000);

        CreditApplyBO creditApplyBO = new CreditApplyBO();
        creditApplyBO.setCreditApplyExtendFacts(extendFacts);

        String json = JSON.toJSONString(creditApplyBO);

        Integer result = mapper.mapLightLimit(json);
        assertEquals(0, result, "当businessTypeEnum不是API_LIGHT时，应该返回0");
    }
}

