package cn.caijiajia.repayengine.service.test.utils;

import cn.caijiajia.repayengine.service.test.constants.CommonConstant;
import org.apache.commons.collections4.SetUtils;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * @author liMingLiang
 * @date 2020/7/23
 */
public class LogUtil {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private LogUtil() {
    }

    public static void doWriteLog(Path confplusLocalRootPath, String logName, Object logValue) {
        Path pathLog = fetchLogPath(confplusLocalRootPath);
        logName = calcFileName(logName);
        FileUtil.doWrite(pathLog, logName, logValue);
    }

    /**
     * @param touchedConfplusSet 本次触发的所有配置项
     * @param localConfplusSet   本地保存的已激活的配置项
     * @param idleIgnoreItemSet  配置的强制忽略的配置项
     */
    public static String buildForTouchConfplus(Set<String> touchedConfplusSet, Set<String> localConfplusSet, Set<String> idleIgnoreItemSet) {
        Set<String> differenceSet = SetUtils.difference(localConfplusSet, touchedConfplusSet);
        Set<String> differenceReverseSet = SetUtils.difference(touchedConfplusSet, localConfplusSet);

        StringBuilder builder = new StringBuilder();
        buildForLogChapter(builder, "「本地已启用配置」已触发", touchedConfplusSet);
        buildForLogChapter(builder, "「本地已启用配置」未触发", differenceSet);
        buildForLogChapter(builder, "已触发下列配置，但未存储在本地，获取到null", SetUtils.difference(differenceReverseSet, idleIgnoreItemSet));
        buildForLogChapter(builder, "已触发下列配置，但被排除在上一节之外", idleIgnoreItemSet);
        return builder.toString();
    }

    public static String buildForCreateConfplusLocal(List<String> writeSuccessList, List<String> writeIgnoreList) {
        StringBuilder builder = new StringBuilder();
        buildForLogChapter(builder, "成功生成", writeSuccessList);
        buildForLogChapter(builder, "忽略", writeIgnoreList);
        return builder.toString();
    }

    private static void buildForLogChapter(StringBuilder builder, String desc, Collection<String> valueList) {
        builder.append("# ").append(desc).append("\n");
        for (String str : valueList) {
            builder.append(str).append("\n");
        }
        builder.append("\n");
    }

    private static String calcFileName(String configName) {
        configName = "[" + DATE_TIME_FORMATTER.format(LocalDateTime.now()) + configName;
        return configName;
    }

    private static Path fetchLogPath(Path confplusLocalRootPath) {
        Path pathLog = confplusLocalRootPath.resolve(CommonConstant.confplusLogFolder());
        FileUtil.mkDir(pathLog);
        return pathLog;
    }
}
