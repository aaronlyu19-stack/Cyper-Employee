package cn.caijiajia.repayengine.service.test.utils;

import cn.caijiajia.repayengine.service.test.constants.CommonConstant;
import cn.caijiajia.repayengine.service.test.constants.ConfplusTypeEnum;
import cn.caijiajia.repayengine.service.test.entity.TestConfplusItem;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.ApplicationContext;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Function;

/**
 * @author liMingLiang
 * @date 2020/7/22
 */
public class ConfplusReader {

    private ConfplusReader() {
    }

    /**
     * 读取本地 confplus 配置
     */
    public static List<TestConfplusItem> readConfplusLocal(ApplicationContext applicationContext) {
        Path pathConfig = CommonConstant.confplusLocalClassPath(applicationContext).resolve(CommonConstant.confplusLocalFolder());
        return doReadConfplusLocal(pathConfig, ConfplusReader::doReadConfplusItemWithFileContent);
    }

    /**
     * 仅统计本地 confplus 配置信息，不读取具体配置内容
     */
    public static List<TestConfplusItem> statConfplusInfo(ApplicationContext applicationContext) {
        Path pathConfig = CommonConstant.confplusLocalClassPath(applicationContext).resolve(CommonConstant.confplusLocalFolder());
        return doReadConfplusLocal(pathConfig, ConfplusReader::doCalcConfplusItemWithoutFileContent);
    }

    /**
     * @param configName 本地confplus配置存储目录
     */
    public static TestConfplusItem safetyDoReadConfplusByName(ApplicationContext applicationContext, String configName) {
        Path pathConfig = CommonConstant.confplusLocalClassPath(applicationContext).resolve(CommonConstant.confplusModifiedFolder());
        List<TestConfplusItem> testConfplusItemList = doReadConfplusByName(pathConfig, configName, ConfplusReader::doReadConfplusItemWithFileContent);
        if (CollectionUtils.size(testConfplusItemList) != 1) {
            throw new RuntimeException("指定配置读取出现异常");
        }
        return testConfplusItemList.get(0);
    }

    /**
     * @param configLocalDirPath 本地confplus配置存储目录
     */
    private static List<TestConfplusItem> doReadConfplusLocal(Path configLocalDirPath, Function<Path, TestConfplusItem> function) {
        List<TestConfplusItem> testConfplusItemList = Lists.newArrayList();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(configLocalDirPath)) {
            stream.forEach(configFilePath -> testConfplusItemList.add(function.apply(configFilePath)));
        } catch (IOException e) {
            throw new RuntimeException("文件IO异常", e);
//            return Lists.newArrayList();
        }
        return testConfplusItemList;
    }

    /**
     * @param configLocalDirPath 本地confplus配置存储目录
     * @param configName         配置名
     * @param function           配置读取方法
     */
    private static List<TestConfplusItem> doReadConfplusByName(Path configLocalDirPath, String configName, Function<Path, TestConfplusItem> function) {
        List<TestConfplusItem> testConfplusItemList = Lists.newArrayList();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(configLocalDirPath)) {
            stream.forEach(configFilePath -> {
                if (configFilePath.getFileName().toString().contains(configName))
                    testConfplusItemList.add(function.apply(configFilePath));
            });
        } catch (IOException e) {
            throw new RuntimeException("文件IO异常", e);
//            return Lists.newArrayList();
        }
        return testConfplusItemList;
    }

    private static TestConfplusItem doReadConfplusItemWithFileContent(Path configFilePath) {
        TestConfplusItem confPlusTestConfplusItem = doCalcConfplusItemWithoutFileContent(configFilePath);
        String valueStr = doReadConfplusItemFileContent(configFilePath);
        confPlusTestConfplusItem.setConfigValue(ConfplusTypeEnum.parse(valueStr, confPlusTestConfplusItem.getType()));
        return confPlusTestConfplusItem;
    }

    private static TestConfplusItem doCalcConfplusItemWithoutFileContent(Path configFilePath) {
        String fileName = configFilePath.getFileName().toString();
        int index = StringUtils.lastIndexOf(fileName, ".");
        if (index <= 0) {
            throw new RuntimeException("文件路径异常：" + configFilePath);
        }
        String extStr = fileName.substring(index + 1);
        String configName = fileName.substring(0, index);
        if (configName.length() >= fileName.length()) {
            throw new RuntimeException("文件读取操作异常：" + configFilePath);
        }
        ConfplusTypeEnum extType = ConfplusTypeEnum.calcFromExt(extStr);
        return TestConfplusItem.builder()
                .configName(configName)
                .configValue(null)
                .type(extType)
                .build();
    }

    private static String doReadConfplusItemFileContent(Path configFilePath) {
        try (BufferedReader reader = Files.newBufferedReader(configFilePath)) {
            StringBuilder builder = new StringBuilder();
            reader.lines().forEach(builder::append);
            return StringUtils.trim(builder.toString());
        } catch (IOException e) {
            throw new RuntimeException("文件IO异常", e);
        }
    }
}
