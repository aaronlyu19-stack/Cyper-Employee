package cn.caijiajia.channelcore.service.util;

import com.google.gson.reflect.TypeToken;
import org.junit.Assert;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 17:00
 */
public class FactsUtilsTest {

    @Test
    public void getFactsString() {
        // Arrange
        Map<String, Object> facts = new HashMap<>();
        String key = "key";
        String value = "value";
        facts.put(key, value);

        // Act
        String result = FactsUtils.getFactsString(facts, key);

        // Assert
        Assert.assertEquals(value, result);
    }

    @Test
    public void testGetFactsString() {
        // Arrange
        Map<String, Object> facts = new HashMap<>();
        facts.put("key", "value");
        String key = "key";
        String defaultValue = "default";

        // Act
        String result = FactsUtils.getFactsString(facts, key, defaultValue);

        // Assert
        Assert.assertEquals("value", result);
    }

    @Test
    public void getFactsBoolean() {
        Map<String, Object> facts = new HashMap<>();
        facts.put("key", true);

        Boolean result = FactsUtils.getFactsBoolean(facts, "key");

        Assert.assertTrue(result);
    }

    @Test
    public void getFactsObj() {
        // Arrange
        Map<String, Object> facts = new HashMap<>();
        facts.put("key", "value");

        // Act
        String result = FactsUtils.getFactsObj(facts, "key", new TypeToken<String>() {});

        // Assert
        Assert.assertEquals("value", result);
    }
}