package cn.caijiajia.channelcore.utilities.test;

import cn.caijiajia.channelcore.utilities.json.JsonPathBuildUtils;
import com.jayway.jsonpath.DocumentContext;
import org.junit.Ignore;
import org.junit.Test;

import java.util.Map;

@Ignore
public class JsonPathBuildUtilsTest extends PowerMockBaseTest {

    @Test
    public void copyProperties() throws Exception {
        JsonPathBuildUtils.main(null);
        String json = "{\"store\":{\"book\":["
                + "{\"category\":\"我reference\",\"author\":\"我Nigel Rees\"},"
                + "{\"category\":\"我fiction\",\"author\":\"我Evelyn Waugh\"}"
                + "],\"bicycle\":\"1231\""
                + "}}";
        Object obj = JsonPathBuildUtils.read(json, "$.store.book", null);
        System.out.println("value = " + String.valueOf(JsonPathBuildUtils.read(json, "$.store.book", null)));

        String value = JsonPathBuildUtils.read(json, "$.store.bicycle1", null);
        System.out.println("value = " + value + obj);
        DocumentContext doc = JsonPathBuildUtils.buildJsonContextStr(json);
        String bicycle = doc.read("$.store.bicycle");
        System.out.println(">>>>bicycle : " + bicycle);
        Map<String, String> reference = doc.read("$.store.book[0]");
        System.out.println(">>>>reference : " + reference.get("category"));
    }
}