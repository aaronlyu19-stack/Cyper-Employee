package base;


import cn.caijiajia.config.starter.core.bigconf.Configs;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import org.mockito.Mock;
import org.modelmapper.ModelMapper;
import org.springframework.context.ApplicationContext;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 提供了测试案例的通用逻辑，将mock数据放到json文件，读取json文件转化为java的mock类
 *
 * @author 林选伟
 * @date 2024/05/15
 **/
public abstract class BaseMock {
    @Mock
    protected ApplicationContext applicationContext;

    @Mock
    protected Configs configs;

    @Mock
    protected DistributedLock distributedLock;

    @Mock
    protected ModelMapper modelMapper;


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
            return null;
        }
    }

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
            return null;
        }
    }

    /**
     * json文件转化为list列表
     *
     * @param path      文件path
     * @param valueType clazz
     * @param <T>       class type
     * @return 类对象
     */
    public <T> List<T> toList(String path, Class<T> valueType) {
        try {
            return JSON.parseArray(toJsonString(path), valueType);
        } catch (Exception e) {
            return null;
        }
    }

}

