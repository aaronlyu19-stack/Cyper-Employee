package cn.caijiajia;

import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Charsets;
import org.apache.commons.lang3.StringUtils;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DataFileUtil {
    public static String readFile(String fileName) {
        try {
            ClassLoader classLoader = DataFileUtil.class.getClassLoader();
            InputStream resource = classLoader.getResourceAsStream(fileName);
            byte[] data = new byte[resource.available()];
            resource.read(data);
            String json = StringUtils.toEncodedString(data, Charsets.UTF_8);
            resource.close();
            return json;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public static <T> T readFile(String fileName, Class<T> clz) {
        return JSONObject.parseObject(readFile(fileName), clz);
    }

    public static  <T> List<T> readFileList(String fileName, Class<T> clz) {
        return JSONObject.parseArray(readFile(fileName), clz);
    }

    public static <T> Map<String, T> readFileMap(String fileName, Class<T> clz) {
        Map<String, JSONObject> map = JSONObject.parseObject(readFile(fileName), Map.class);
        return map.entrySet().stream().collect(Collectors.toMap(
                        Map.Entry::getKey, ent -> JSONObject.parseObject(ent.getValue().toJSONString(), clz)
                )
        );
    }
}
