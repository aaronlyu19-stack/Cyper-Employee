package cn.caijiajia.repayfront.util;

import com.alibaba.fastjson.JSON;
import org.apache.commons.io.IOUtils;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 文件加载工具
 * </pre>
 * Created by wangtaotao on 2024/3/14.
 */
public class ResourceUtil {

    /**
     * 加载文件数据
     *
     * @param sourceFile
     * @return
     * @throws IOException
     */
    public static String load(String sourceFile) throws IOException {
        ClassPathResource classPathResource = new ClassPathResource(sourceFile);
        return IOUtils.toString(classPathResource.getInputStream(), Charset.defaultCharset());
    }

    /**
     * 加载文件转成对象
     *
     * @param filePath
     * @param clazz
     * @param <T>
     * @return
     * @throws IOException
     */
    public static <T> T load(String filePath, Class<T> clazz) throws IOException {
        String data = load(filePath);
        return JSON.parseObject(data, clazz);
    }

    /**
     * 加载文件转成对象
     *
     * @param filePath
     * @param clazz
     * @param <T>
     * @return
     * @throws IOException
     */
    public static <T> List<T> loadList(String filePath, Class<T> clazz) throws IOException {
        String data = load(filePath);
        return new ArrayList<>(JSON.parseArray(data, clazz));
    }
}
