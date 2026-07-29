package cn.caijiajia.channelcoreapi.util;

import org.apache.commons.lang3.tuple.Pair;

/**
 * 文件路径解析工具
 *
 * @author liuchenglong
 * @date 2025-08-13 18:03
 */
public class PathParserUtil {

    /**
     * 解析给定的路径字符串，分离路径和文件名
     * <pre>
     * 对于输入 channelcore/GMJR/transfer/5595c30aa8e9455ead116d78af307a6e：
     * 路径部分：channelcore/GMJR/transfer
     * 文件名：5595c30aa8e9455ead116d78af307a6e
     * </pre>
     *
     * @param fullPath 完整路径
     * @return left: 路径，right: 文件名
     */
    public static Pair<String, String> parsePath(String fullPath) {
        if (fullPath == null || fullPath.isEmpty()) {
            return Pair.of("", "");
        }

        // 标准化路径分隔符
        String normalizedPath = fullPath.replace("\\", "/");

        // 查找最后一个路径分隔符
        int lastSeparatorIndex = normalizedPath.lastIndexOf("/");

        if (lastSeparatorIndex == -1) {
            // 没有路径分隔符，整个字符串是文件名
            return Pair.of("", normalizedPath);
        }

        // 分离路径和文件名
        String path = normalizedPath.substring(0, lastSeparatorIndex);
        String filename = normalizedPath.substring(lastSeparatorIndex + 1);

        return Pair.of(path, filename);
    }
}
