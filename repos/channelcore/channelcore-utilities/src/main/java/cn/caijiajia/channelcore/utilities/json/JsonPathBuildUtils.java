package cn.caijiajia.channelcore.utilities.json;

import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import com.jayway.jsonpath.Configuration;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.internal.ParseContextImpl;

public class JsonPathBuildUtils {
    /**
     * 构建JsonPth Document对象
     * </br>
     * com.jayway.jsonpath.Option.SUPPRESS_EXCEPTIONS
     * (如果读取异常返回null而不是PathNotFoundException异常)
     *
     * @param json
     * @return
     */
    public static DocumentContext buildJsonContextStr(String json) {
        Configuration configuration =
                Configuration.defaultConfiguration()/*.jsonProvider(
                        new JsonSmartJsonProvider())*/
                        .addOptions(com.jayway.jsonpath.Option.SUPPRESS_EXCEPTIONS);
        ParseContextImpl parseContext = new ParseContextImpl(configuration);
        return parseContext.parse(json);
    } ;

    /**
     * @param json
     * @param jsonPath
     * @param ifNullDefaultValue 当结果为空时返回的默认值
     * @return
     */
    public static <T> T read(String json, String jsonPath, T ifNullDefaultValue) {
        if (json.trim().equals("")) {
            json = StringUtils.defaultString(jsonPath, "{}");
        }
        T read = buildJsonContextStr(json).read(jsonPath);
        if ( read != null) {
            return read;
        }
        return ifNullDefaultValue;
    } ;

    public static void main(String[] args) {
        String json = "{\"store\":{\"book\":["
                + "{\"category\":\"我reference\",\"author\":\"我Nigel Rees\"},"
                + "{\"category\":\"我fiction\",\"author\":\"我Evelyn Waugh\"}"
                + "],\"bicycle\":\"1231\""
                + "}}";
        Object obj = read(json , "$.store.book" ,null) ;
        System.out.println("value = "+ String.valueOf(read(json , "$.store.book" ,null)));
        
        String value = read(json, "$.store.bicycle1", null);
        System.out.println("value = " + value + obj);
        DocumentContext doc = buildJsonContextStr(json);
        String bicycle = doc.read("$.store.bicycle");
        System.out.println(">>>>bicycle : " + bicycle);
        Map<String, String> reference = doc.read("$.store.book[0]");
        System.out.println(">>>>reference : " + reference.get("category"));
    } ;
}
