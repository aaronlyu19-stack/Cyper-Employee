package cn.caijiajia.repayengine.service.test.utils;

import cn.caijiajia.repayengine.service.test.constants.ConfplusTypeEnum;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Set;

/**
 * @author liMingLiang
 * @date 2020/7/23
 */
@Slf4j
public class FileUtil {

    private static final RELog RE_LOG = RELog.of(log);

    private FileUtil() {
    }

    public static void doWrite(Path path, String configName, Object configValue) {
        ConfplusTypeEnum valueType = ConfplusTypeEnum.calcFromBaseType(configValue);
        Path pathConfigItem = path.resolve(configName + "." + valueType.getExt());
        try (BufferedWriter writer = Files.newBufferedWriter(pathConfigItem, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            writer.write(configValue.toString());
            writer.flush();
        } catch (IOException e) {
            throw new RuntimeException("文件IO异常", e);
        }
    }


    public static Set<String> fetchConfigNameSetFromFileSystem(Path filePath) {
        Set<String> strSet = Sets.newHashSet();
        if (!Files.exists(filePath)) {
            return strSet;
        }
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            reader.lines().forEach(item -> {
                if (StringUtils.isBlank(item)) {
                    return;
                }
                if (StringUtils.startsWith(item, "#")) {
                    return;
                }
                strSet.add(item);
            });
        } catch (IOException e) {
            throw new RuntimeException("文件IO异常", e);
        }
        return strSet;
    }

    public static void mkDir(Path path) {
        File file = path.toFile();
        if (file.exists() && file.isDirectory()) {
            return;
        }
        if (file.mkdirs()) {
            RE_LOG.info(LogPayLoad.of("创建指定目录成功", path));
        } else {
            LogPayLoad msg = LogPayLoad.of("创建指定目录失败", path);
            RE_LOG.info(msg);
            throw new RuntimeException(JSON.toJSONString(msg));
        }
    }

    public static boolean delFileOrDir(Path path) {
        File file = path.toFile();
        if (!file.exists()) {
            return false;
        }

        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files == null) {
                return false;
            }
            for (File f : files) {
                delFileOrDir(f.toPath());
            }
        }
        return file.delete();
    }
}
