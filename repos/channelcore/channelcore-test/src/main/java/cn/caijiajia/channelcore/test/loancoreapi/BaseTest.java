package cn.caijiajia.channelcore.test.loancoreapi;

import com.alibaba.fastjson.JSON;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 测试基类
 *
 * @author wangtaotao
 * @date 2025/1/24
 */
@Slf4j
public class BaseTest {

    /**
     * 解析json文件
     *
     * @param file 路径
     */
    @SneakyThrows
    protected String getResource(String file) {
        Resource resource = new ClassPathResource(file);
        if (resource.exists()) {
            return IOUtils.toString(resource.getInputStream(), StandardCharsets.UTF_8);
        }
        log.warn("{}: 文件不存在", file);
        return null;
    }

    /**
     * 解析json文件
     *
     * @param file 路径
     * @param type 对象
     * @param <T>  对象类型
     * @return T
     */
    protected <T> T parseObject(String file, Type type) {
        Resource resource = new ClassPathResource(file);
        if (resource.exists()) {
            return this.parseObject(resource, type);
        }
        log.warn("{}: 文件不存在", file);
        return null;
    }

    /**
     * 解析json文件
     *
     * @param file   路径
     * @param tClass 对象
     * @param <T>    对象类型
     * @return T
     */
    protected <T> T parseObject(String file, Class<T> tClass) {
        Resource resource = new ClassPathResource(file);
        if (resource.exists()) {
            return this.parseObject(resource, tClass);
        }
        log.warn("{}: 文件不存在", file);
        return null;
    }

    /**
     * 解析json文件
     *
     * @param file   路径
     * @param tClass 对象
     * @param <T>    对象类型
     * @return T
     */
    protected <T> List<T> parseArray(String file, Class<T> tClass) {
        Resource resource = new ClassPathResource(file);
        if (resource.exists()) {
            return this.parseArray(resource, tClass);
        }
        log.warn("{}: 文件不存在", file);
        return null;
    }

    @SneakyThrows
    private <T> T parseObject(Resource resource, Class<T> tClass) {
        String data = IOUtils.toString(resource.getInputStream(), StandardCharsets.UTF_8);
        return JSON.parseObject(data, tClass);
    }

    @SneakyThrows
    private <T> T parseObject(Resource resource, Type type) {
        String data = IOUtils.toString(resource.getInputStream(), StandardCharsets.UTF_8);
        return JSON.parseObject(data, type);
    }

    @SneakyThrows
    private <T> List<T> parseArray(Resource resource, Class<T> tClass) {
        String data = IOUtils.toString(resource.getInputStream(), StandardCharsets.UTF_8);
        return JSON.parseArray(data, tClass);
    }
}
