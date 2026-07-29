package cn.caijiajia.payment.service.base;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@ActiveProfiles("local")
@Slf4j
public abstract class BaseMock {

    /**
     * json文件转化为map
     *
     * @param path           文件path
     * @param tTypeReference map类型
     * @param <T>            map
     * @return map对象
     */
    public <T> T toMap(String path, TypeReference<T> tTypeReference) {
        try {
            return JSON.parseObject(toJsonString(path), tTypeReference);
        } catch (Exception e) {
            log.error("文件【{}】转类失败：{}", path, e.getMessage());
            return null;
        }
    }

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

}
