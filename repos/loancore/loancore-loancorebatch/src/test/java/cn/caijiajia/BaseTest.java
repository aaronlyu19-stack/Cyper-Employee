package cn.caijiajia;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.junit.Before;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * @author zfl
 * @date 2024/12/10 16:31
 */
@Slf4j
public class BaseTest {
    private static final String BASE_PATH = "src/test/resources/";

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
        initData();
    }
    public void initData() {
    }

    public static Map<String, String> loadProperties(String fileName){
        try {
            InputStream inputStream = ClassLoader.getSystemResourceAsStream(fileName);
            Properties properties = new Properties();
            properties.load(inputStream);

            return properties.entrySet().stream().collect(Collectors.toMap(
                    e ->{
                        String key = (String) e.getKey();
                        return key.substring(key.lastIndexOf(".") + 1);
                    }, e -> (String) e.getValue()));
        } catch (IOException e) {
            return Maps.newHashMap();
        }
    }

    protected static String readFile(String fileName) {
        try {
            Path path = Paths.get(BASE_PATH + fileName);
            StringBuilder read = new StringBuilder();
            for (String line : Files.readAllLines(path)) {
                read.append(line);
            }
            return read.toString();
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            return null;
        }
    }

    protected static <T> T readFile(String fileName, Class<T> clz) {
        return JSONObject.parseObject(readFile(fileName), clz);
    }

    protected static <T> List<T> readFileList(String fileName, Class<T> clz) {
        return JSONObject.parseArray(readFile(fileName), clz);
    }

    protected static <T> Map<String, T> readFileMap(String fileName, Class<T> clz) {
        Map<String, JSONObject> map = JSONObject.parseObject(readFile(fileName), Map.class);
        assert map != null;
        return map.entrySet().stream().collect(Collectors.toMap(
                        Map.Entry::getKey, ent -> JSONObject.parseObject(ent.getValue().toJSONString(), clz)
                )
        );
    }

    /**
     * 读取文件并转换为 Map<String, List<T>> 类型
     * 用于解决 readFileMap 返回的 Map<String, T> 与某些方法需要 Map<String, List<T>> 类型不匹配的问题
     *
     * @param fileName 文件名
     * @param clz 对象类型
     * @param <T> 泛型类型
     * @return Map<String, List<T>>
     */
    protected static <T> Map<String, List<T>> readFileMapList(String fileName, Class<T> clz) {
        Map<String, T> map = readFileMap(fileName, clz);
        return map.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> java.util.Collections.singletonList(entry.getValue())
                ));
    }


}
