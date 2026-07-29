package cn.caijiajia.hbloandeal.card.service.base;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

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
            return mapper.readValue(toJsonString(path), valueType);

        } catch (Exception e) {
            log.error("文件【{}】转类失败：{}", path, e.getMessage());
            return null;
        }
    }

    /**
     * jsonString转化为java类
     *
     * @param jsonStr   json 字符串
     * @param valueType clazz
     * @param <T>       class type
     * @return 类对象
     */
    public <T> T toObjectFromJsonString(String jsonStr, Class<T> valueType) {
        try {
            return mapper.readValue(jsonStr, valueType);

        } catch (Exception e) {
            log.error("json【{}】转类失败：{}", jsonStr, e.getMessage());
            return null;
        }
    }

    /**
     * json文件转化为List
     *
     * @param path      文件path
     * @param valueType clazz
     * @param <T>       class type
     * @return List对象
     */
    public <T> List<T> toList(String path, Class<T> valueType) {
        try {
            return mapper.readValue(toJsonString(path),
                    mapper.getTypeFactory().constructCollectionType(List.class, valueType));
        } catch (Exception e) {
            log.error("文件【{}】转List失败：{}", path, e.getMessage());
            return null;
        }
    }

    /**
     * json文件转化为Map
     *
     * @param path            文件path
     * @param tTypeReference  TypeReference
     * @param <T>             type
     * @return Map对象
     */
    public <T> T toMap(String path, TypeReference<T> tTypeReference) {
        try {
            return mapper.readValue(toJsonString(path), tTypeReference);
        } catch (Exception e) {
            log.error("文件【{}】转Map失败：{}", path, e.getMessage());
            return null;
        }
    }

}
