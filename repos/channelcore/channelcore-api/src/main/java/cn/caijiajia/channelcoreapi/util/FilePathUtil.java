package cn.caijiajia.channelcoreapi.util;

import org.apache.commons.lang3.StringUtils;

import java.io.File;

/**
 * 文件路径工具类
 * @author xiayu
 */
public final class FilePathUtil {
    private FilePathUtil() {}

    /**
     * 转换为系统兼容的路径间隔符
     * @param path
     * @return
     */
    public static String standard(String path) {
        if (StringUtils.isBlank(path)) {
            return File.separator;
        }
        path = path.trim().replace('\\','/');
        if (path.endsWith(File.separator)) {
            path = path.substring(0,path.length() - 1);
        }
        return path;
    }

    /**
     * 转化为 WEB 兼容的路径间隔符 /
     * @param path
     * @return
     */
    public static String changeToWebStandard(String path, boolean cutEndSeparator) {
        if (StringUtils.isBlank(path)) {
            return "/";
        }
        path =  path.trim().replace('\\','/');
        if (cutEndSeparator && path.endsWith("/")) {
            path = path.substring(0,path.length() - 1);
        }
        return path;
    }

    /**
     * 将 {folder} 和 {fileName} 拼接成系统兼容的文件路径
     * @param folder
     * @param fileName
     * @return
     */
    public static String concat(String folder,String fileName) {
        return standard(folder).concat(File.separator).concat(fileName);
    }

    /**
     * 获取路径的最后一级,可以是文件名或者最后一层文件夹名称
     * 如果 path 的标准路径为 {File.separator} 则返回 null
     * @param path
     * @return
     */
    public static String lastPathNode(String path) {
        path = standard(path);
        if (File.separator.equalsIgnoreCase(path)) {
            return null;
        }
        return path.substring(path.lastIndexOf(File.separator) + 1);
    }

    /**
     * 获取去掉最后一级路径的路径
     * 如果 path 的标准路径为 {File.separator} 则返回 null
     * @param path
     * @return
     */
    public static String cutLastPathNode(String path) {
        String lastPathNode = lastPathNode(path);
        if (null == lastPathNode) {
            return null;
        }
        return path.substring(0,path.length() - (lastPathNode.length() + 1));
    }


}
