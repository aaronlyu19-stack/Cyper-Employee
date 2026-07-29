package cn.caijiajia.repayengine.service.test.constants;

import cn.caijiajia.repayengine.service.test.utils.CommonUtil;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * @author liMingLiang
 * @date 2020/7/23
 */
public class CommonConstant {
    /**
     * confplus服务地址
     */
    public static final String URL_CONFPLUS = "http://confplus.apps01.ali-bj-sit03.shuheo.net/confplus";
    /**
     * 应用classPath路径
     */
    private static final String URI_LOCAL_CLASS_PATH_RESOURCE = "classpath:/";
    /**
     * 应用源代码resources路径 by Spring
     */
    private static final String URI_LOCAL_SOURCE_RESOURCE_SPRING_PATH = System.getProperty("user.dir") + "/src/test/resources";
    /**
     * 应用源代码resources路径 by Java
     */
    private static final String URI_LOCAL_SOURCE_RESOURCE_JAVA_PATH = System.getProperty("user.dir") + "/repayengine/src/test/resources";

    //----------------- confplus 相关 -----------------
    private static final String RELATIVE_PATH_CONFPLUS = "configlocal";
    private static final String FOLDER_CURRENT_CONFIG = "confplus_all";
    private static final String FOLDER_MODIFIED_CONFIG = "confplus_udefine";
    private static final String FOLDER_IDLE_CONFIG = "confplus_unused";
    private static final String FOLDER_LOG = "log";
    private static final String FILE_INCLUDED_CONFIG_ITEM = "confplus_included_item";
    private static final String FILE_IDLE_IGNORE_CONFIG_ITEM = "confplus_ignore_item";

    //----------------- proplus 相关 -----------------
    private static final String FILE_PROPLUS_LOCAL = "proplus-local.properties";

    private CommonConstant() {
    }

    public static Path confplusLocalClassPath(ApplicationContext applicationContext) {
        Resource resource = applicationContext.getResource(CommonUtil.concatUri(CommonConstant.URI_LOCAL_CLASS_PATH_RESOURCE, CommonConstant.RELATIVE_PATH_CONFPLUS));
        try {
            return resource.getFile().toPath();
        } catch (IOException e) {
            throw new RuntimeException("文件IO异常", e);
        }
    }

    public static Path confplusLocalSourceFileSystemPathByJava() {
        return Paths.get(CommonUtil.concatUri(CommonConstant.URI_LOCAL_SOURCE_RESOURCE_JAVA_PATH, CommonConstant.RELATIVE_PATH_CONFPLUS));
    }

    public static Path confplusLocalSourceFileSystemPathBySpring() {
        return Paths.get(CommonUtil.concatUri(CommonConstant.URI_LOCAL_SOURCE_RESOURCE_SPRING_PATH, CommonConstant.RELATIVE_PATH_CONFPLUS));
    }

    /**
     * @return 在用confplus本地配置保存目录
     */

    public static String confplusLocalFolder() {
        return FOLDER_CURRENT_CONFIG;
    }

    /**
     * @return confplus本地配置变更目录
     */

    public static String confplusModifiedFolder() {
        return FOLDER_MODIFIED_CONFIG;
    }

    /**
     * @return 无用confplus本地配置保存目录
     */
    public static String confplusIdleLocalFolder() {
        return FOLDER_IDLE_CONFIG;
    }

    public static String confplusLogFolder() {
        return FOLDER_LOG;
    }

    public static String confplusFetchIncludedFileName() {
        return FILE_INCLUDED_CONFIG_ITEM;
    }

    public static String confplusFetchIdleIgnoreFileName() {
        return FILE_IDLE_IGNORE_CONFIG_ITEM;
    }

    public static String proplusLocalFileName() {
        return FILE_PROPLUS_LOCAL;
    }
}
