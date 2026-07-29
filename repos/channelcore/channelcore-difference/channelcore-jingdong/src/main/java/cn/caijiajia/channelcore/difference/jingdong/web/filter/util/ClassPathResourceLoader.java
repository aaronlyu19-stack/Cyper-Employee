package cn.caijiajia.channelcore.difference.jingdong.web.filter.util;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;

public class ClassPathResourceLoader {
    private static final String CLASS_PATH_PREFIX = "classpath:";

    /**
     * 加载指定路径下的数据输入流
     * @param path 路径
     * @return InputStream 数据输入流
     * */
    public static InputStream loadInputStream(String path) throws Exception {
        if (path.startsWith(CLASS_PATH_PREFIX)){
            return loadClassPathInputStream(path.substring(CLASS_PATH_PREFIX.length(), path.length()));
        }else {
            return loadFileInputStream(path);
        }
    }

    private static InputStream loadFileInputStream(String path) throws FileNotFoundException {
        return new FileInputStream(path);
    }

    private static InputStream loadClassPathInputStream(String classPathSource) throws Exception {
        return ClassPathResourceLoader.class.getClassLoader().getResourceAsStream(classPathSource);
    }


    /**
     * 加载指定路径下的文件为字节数组
     * @param path 文件路径
     * @return 读取文件内容得到的字节数组
     * */
    public static byte[] loadBytes(String path) throws Exception {
        try (InputStream inputStream = loadInputStream(path)) {
            byte[] bytes = new byte[inputStream.available()];
            inputStream.read(bytes);
            return bytes;
        }
    }
}
