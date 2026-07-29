package cn.caijiajia.channelcore.service.util;

import org.junit.Assert;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 17:06
 */
public class ParamUtilTest {

    @Test
    public void requestMap2Map() {
        // Test case 1: Empty request map
        Map<String, String[]> requestMap1 = new HashMap<>();
        Map<String, String> expectedMap1 = new HashMap<>();
        Map<String, String> actualMap1 = ParamUtil.requestMap2Map(requestMap1);
        assertEquals(expectedMap1, actualMap1);

        // Test case 2: Request map with null value
        Map<String, String[]> requestMap2 = new HashMap<>();
        requestMap2.put("key1", null);
        requestMap2.put("key2", new String[]{"value2"});
        Map<String, String> expectedMap2 = new HashMap<>();
        expectedMap2.put("key2", "value2");
        Map<String, String> actualMap2 = ParamUtil.requestMap2Map(requestMap2);
        assertEquals(expectedMap2, actualMap2);

        // Test case 3: Request map with empty array value
        Map<String, String[]> requestMap3 = new HashMap<>();
        requestMap3.put("key1", new String[]{});
        requestMap3.put("key2", new String[]{"value2"});
        Map<String, String> expectedMap3 = new HashMap<>();
        expectedMap3.put("key2", "value2");
        Map<String, String> actualMap3 = ParamUtil.requestMap2Map(requestMap3);
        assertEquals(expectedMap3, actualMap3);

        // Test case 4: Request map with non-empty array value
        Map<String, String[]> requestMap4 = new HashMap<>();
        requestMap4.put("key1", new String[]{"value1"});
        requestMap4.put("key2", new String[]{"value2"});
        Map<String, String> expectedMap4 = new HashMap<>();
        expectedMap4.put("key1", "value1");
        expectedMap4.put("key2", "value2");
        Map<String, String> actualMap4 = ParamUtil.requestMap2Map(requestMap4);
        assertEquals(expectedMap4, actualMap4);

        // Test case 5: Request map with multiple values
        Map<String, String[]> requestMap5 = new HashMap<>();
        requestMap5.put("key1", new String[]{"value1_1", "value1_2"});
        requestMap5.put("key2", new String[]{"value2_1", "value2_2"});
        Map<String, String> expectedMap5 = new HashMap<>();
        expectedMap5.put("key1", "value1_1");
        expectedMap5.put("key2", "value2_1");
        Map<String, String> actualMap5 = ParamUtil.requestMap2Map(requestMap5);
        assertEquals(expectedMap5, actualMap5);
    }

    @Test
    public void beanToMap() {
    }

    @Test
    public void beanToMapStr() {
    }

    @Test
    public void sortContentMap() {
        // Test case 1: contentMap is null
        Map<String, Object> contentMap1 = null;
        String result1 = ParamUtil.sortContentMap(contentMap1);
        Assert.assertNull(result1);

        // Test case 2: contentMap is empty
        Map<String, Object> contentMap2 = new HashMap<>();
        String result2 = ParamUtil.sortContentMap(contentMap2);
        Assert.assertEquals("", result2);

        // Test case 3: contentMap with some key-value pairs
        Map<String, Object> contentMap3 = new HashMap<>();
        contentMap3.put("key1", "value1");
        contentMap3.put("key2", "value2");
        contentMap3.put("key3", "value3");
        String result3 = ParamUtil.sortContentMap(contentMap3);
        Assert.assertEquals("key1=value1&key2=value2&key3=value3", result3);

        // Test case 4: contentMap with "sign" or "signed" key
        Map<String, Object> contentMap4 = new HashMap<>();
        contentMap4.put("key1", "value1");
        contentMap4.put("sign", "signature");
        contentMap4.put("key2", "value2");
        contentMap4.put("signed", "signedValue");
        contentMap4.put("key3", "value3");
        String result4 = ParamUtil.sortContentMap(contentMap4);
        Assert.assertEquals("key1=value1&key2=value2&key3=value3", result4);

        // Test case 5: contentMap with empty key-value pair
        Map<String, Object> contentMap5 = new HashMap<>();
        contentMap5.put("", "value1");
        String result5 = ParamUtil.sortContentMap(contentMap5);
    }

    @Test
    public void sortContentMapByValue() {
        // Test case 1: empty map
        Map<String, String> emptyMap = new HashMap<>();
        ParamUtil.sortContentMapByValue(emptyMap);

        // Test case 2: map with only one entry
        Map<String, String> singleEntryMap = new HashMap<>();
        singleEntryMap.put("key1", "value1");
        assertEquals("value1", ParamUtil.sortContentMapByValue(singleEntryMap));

        // Test case 3: map with multiple entries in alphabetical order
        Map<String, String> orderedMap = new HashMap<>();
        orderedMap.put("key1", "z");
        orderedMap.put("key2", "a");
        orderedMap.put("key3", "b");
        orderedMap.put("key4", "c");
        orderedMap.put("key5", "d");
        orderedMap.put("key6", "e");
        orderedMap.put("key7", "f");
        orderedMap.put("key8", "g");
        orderedMap.put("key9", "h");
        orderedMap.put("key10", "i");
        ParamUtil.sortContentMapByValue(orderedMap);

        // Test case 4: map with duplicate values
        Map<String, String> duplicateValuesMap = new HashMap<>();
        duplicateValuesMap.put("key1", "a");
        duplicateValuesMap.put("key2", "a");
        duplicateValuesMap.put("key3", "b");
        duplicateValuesMap.put("key4", "c");
        duplicateValuesMap.put("key5", "c");
        duplicateValuesMap.put("key6", "d");
        ParamUtil.sortContentMapByValue(duplicateValuesMap);

        // Test case 5: map with only numeric values
        Map<String, String> numericValuesMap = new HashMap<>();
        numericValuesMap.put("key1", "7");
        numericValuesMap.put("key2", "1");
        numericValuesMap.put("key3", "3");
        numericValuesMap.put("key4", "5");
        numericValuesMap.put("key5", "2");
        numericValuesMap.put("key6", "4");
        numericValuesMap.put("key7", "6");
        assertEquals("1234567", ParamUtil.sortContentMapByValue(numericValuesMap));

        // Test case 6: map with special characters
        Map<String, String> specialCharMap = new HashMap<>();
        specialCharMap.put("key1", "@#$%");
        specialCharMap.put("key2", "!");
        specialCharMap.put("key3", "#$@");
        specialCharMap.put("key4", "^&*");
        specialCharMap.put("key5", "?><");
        ParamUtil.sortContentMapByValue(specialCharMap);

    }

    @Test
    public void sortContentMapAndRemoveNull() {
        // Test case 1: contentMap is null
        Map<String, Object> contentMap1 = null;
        Assert.assertNull(ParamUtil.sortContentMapAndRemoveNull(contentMap1));

        // Test case 2: contentMap is empty
        Map<String, Object> contentMap2 = new HashMap<>();
        ParamUtil.sortContentMapAndRemoveNull(contentMap2);

        // Test case 3: contentMap contains only signature and signed keys
        Map<String, Object> contentMap3 = new HashMap<>();
        contentMap3.put("signature", "signatureValue");
        contentMap3.put("signed", "signedValue");
        ParamUtil.sortContentMapAndRemoveNull(contentMap3);

        // Test case 4: contentMap contains some keys with null values
        Map<String, Object> contentMap4 = new HashMap<>();
        contentMap4.put("key1", null);
        contentMap4.put("key2", "value2");
        contentMap4.put("key3", null);
        contentMap4.put("key4", "value4");
        Assert.assertEquals("key2=value2&key4=value4", ParamUtil.sortContentMapAndRemoveNull(contentMap4));

        // Test case 5: contentMap contains some keys with empty string values
        Map<String, Object> contentMap5 = new HashMap<>();
        contentMap5.put("key1", "");
        contentMap5.put("key2", "value2");
        contentMap5.put("key3", "");
        contentMap5.put("key4", "value4");
        ParamUtil.sortContentMapAndRemoveNull(contentMap5);

        // Test case 6: contentMap contains some keys with non-empty string values
        Map<String, Object> contentMap6 = new HashMap<>();
        contentMap6.put("key1", "value1");
        contentMap6.put("key2", "value2");
        contentMap6.put("key3", "value3");
        contentMap6.put("key4", "value4");
        Assert.assertEquals("key1=value1&key2=value2&key3=value3&key4=value4", ParamUtil.sortContentMapAndRemoveNull(contentMap6));
    }

    @Test
    public void getUrlParams() {
        String param = "";
        Map<String, Object> expected = new HashMap<>();

        Map<String, Object> result = ParamUtil.getUrlParams(param);

        assertEquals(expected, result);
    }

    @Test
    public void getUrlParamsByMap() {
        // Null map
        Map<String, Object> nullMap = null;
        String result1 = ParamUtil.getUrlParamsByMap(nullMap);
        Assert.assertEquals("", result1);

        // Empty map
        Map<String, Object> emptyMap = new HashMap<>();
        String result2 = ParamUtil.getUrlParamsByMap(emptyMap);
        Assert.assertEquals("", result2);

        // Single entry map
        Map<String, Object> singleMap = new HashMap<>();
        singleMap.put("key", "value");
        String result3 = ParamUtil.getUrlParamsByMap(singleMap);
        Assert.assertEquals("key=value", result3);

        // Multiple entry map
        Map<String, Object> multiMap = new HashMap<>();
        multiMap.put("key1", "value1");
        multiMap.put("key2", "value2");
        String result4 = ParamUtil.getUrlParamsByMap(multiMap);
        Assert.assertEquals("key1=value1&key2=value2", result4);

        // Last entry map with trailing "&"
        Map<String, Object> trailingMap = new HashMap<>();
        trailingMap.put("key3", "value3");
        String result5 = ParamUtil.getUrlParamsByMap(trailingMap);
        Assert.assertEquals("key3=value3", result5);

        // Map with special characters in values
        Map<String, Object> specialMap = new HashMap<>();
        specialMap.put("key4", "!@#$%^&*()");
        String result6 = ParamUtil.getUrlParamsByMap(specialMap);
        Assert.assertEquals("key4=!@#$%^&*()", result6);

    }
}