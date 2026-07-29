package cn.caijiajia.hbloandeal.service.base;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@ActiveProfiles("local")
@Slf4j
public abstract class BaseMock {

    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * 可以转化json文件为jsonString
     *
     * @param path 文件路径
     * @return jsonString
     */
    protected String toJsonString(String path) {
        String jsonStr = "";
        try (InputStream is = this.getClass().getClassLoader().getResourceAsStream(path)) {
            assert is != null;
            int size = is.available();
            byte[] buffer = new byte[size];
            if (is.read(buffer) > 0) {
                jsonStr = new String(buffer, StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            // do nothing
        }
        jsonStr = jsonStr.replace(new String(Character.toChars(10)), "");
        return jsonStr;
    }

    /**
     * json文件转化为java类
     *
     * @param path      文件path
     * @param valueType clazz
     * @param <T>       class type
     * @return 类对象
     */
    public <T> T toObject(String path, Class<T> valueType) {
        try {
            return JSON.parseObject(toJsonString(path), valueType);

        } catch (Exception e) {
            log.error("文件【{}】转类失败：{}", path, e.getMessage());
            return null;
        }
    }

    /**
     * json文件转化为java List
     *
     * @param path      文件path
     * @param valueType clazz
     * @param <T>       class type
     * @return List对象
     */
    public <T> java.util.List<T> toList(String path, Class<T> valueType) {
        try {
            return JSON.parseArray(toJsonString(path), valueType);

        } catch (Exception e) {
            log.error("文件【{}】转List失败：{}", path, e.getMessage());
            return null;
        }
    }

}

