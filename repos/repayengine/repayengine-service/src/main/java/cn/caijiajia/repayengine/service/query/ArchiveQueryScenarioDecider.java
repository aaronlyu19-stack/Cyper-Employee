package cn.caijiajia.repayengine.service.query;

import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.configuration.bo.ArchiveQueryConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * REQ-34526 RE大表治理：冷热查询场景决策器。
 * <p>
 * 决策输入：
 * - queryArchivedData：调用方显式声明是否查询归档数据
 * - timeStart / timeEnd：查询时间范围
 * - uid：用于查询白名单校验
 * - 配置：archive_query_config（总开关、白名单、热库保留天数）
 * <p>
 * 决策输出：HOT_ONLY / COLD_ONLY / MERGED 三种场景之一。
 * <p>
 * 决策规则（优先级从高到低）：
 * 1. 归档查询总开关关闭 → HOT_ONLY
 * 2. queryArchivedData != true 且 timeStart/timeEnd 均为空 → HOT_ONLY
 *    （调用方未声明查归档且无时间范围时，视为只查热库；有时间范围则继续后续判断）
 * 3. uid 不在白名单 → HOT_ONLY
     * 4. timeEnd 日期早于热库保留边界日期 → COLD_ONLY
     * 5. timeStart 日期不早于热库保留边界日期 → HOT_ONLY
 * 6. 其他跨边界场景 → MERGED
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
@Slf4j
@Component
public class ArchiveQueryScenarioDecider {

    /**
     * 默认热库保留天数（配置缺失时兜底）。
     */
    private static final int DEFAULT_HOT_RETENTION_DAYS = 90;

    @Autowired
    private Configs configs;

    /**
     * 是否启用新查询逻辑（ArchiveQueryService 路由）。
     * <p>
     * 规则:
     * 1. 配置缺失或 useNewQueryLogic != true → false
     * 2. newQueryLogicUidGrayPrefixes 为空 → true（全量生效）
     * 3. uid 命中任一前缀 → true，否则 false
     *
     * @param uid 用户 id,可空
     * @return true 表示本次请求使用归档新查询逻辑；false 表示继续使用原查询逻辑
     */
    public boolean useNewQueryLogic(String uid) {
        return useNewQueryLogic(uid, configs.getArchiveQueryConfig());
    }

    /**
     * 是否启用新查询逻辑，支持调用方显式传入本次生效配置。
     *
     * @param uid 用户 id,可空
     * @param config 本次查询使用的归档配置
     * @return true 表示本次请求使用归档新查询逻辑；false 表示继续使用原查询逻辑
     */
    public boolean useNewQueryLogic(String uid, ArchiveQueryConfig config) {
        if (config == null || !Boolean.TRUE.equals(config.getUseNewQueryLogic())) {
            return false;
        }
        return matchesAnyPrefix(uid, config.getNewQueryLogicUidGrayPrefixes());
    }

    /**
     * 决策查询场景。
     *
     * @param queryArchivedData 调用方声明是否查询归档（null 视为 false）
     * @param timeStart         查询起始时间，可空
     * @param timeEnd           查询截止时间，可空
     * @param uid               用户 id（用于灰度前缀校验）
     * @return 查询场景
     */
    public ArchiveQueryScenario decideArchiveQueryScenario(Boolean queryArchivedData,
                                                           Date timeStart,
                                                           Date timeEnd,
                                                           String uid) {
        return decideArchiveQueryScenario(queryArchivedData, timeStart, timeEnd, uid, configs.getArchiveQueryConfig());
    }

    /**
     * 决策查询场景，支持调用方显式传入本次生效配置。
     *
     * @param queryArchivedData 调用方声明是否查询归档（null 视为 false）
     * @param timeStart         查询起始时间，可空
     * @param timeEnd           查询截止时间，可空
     * @param uid               用户 id（用于灰度前缀校验）
     * @param config            本次查询使用的归档配置
     * @return 查询场景
     */
    public ArchiveQueryScenario decideArchiveQueryScenario(Boolean queryArchivedData,
                                                           Date timeStart,
                                                           Date timeEnd,
                                                           String uid,
                                                           ArchiveQueryConfig config) {
        if (config == null || !Boolean.TRUE.equals(config.getArchiveQuerySwitch())) {
            return ArchiveQueryScenario.HOT_ONLY;
        }
        if (!Boolean.TRUE.equals(queryArchivedData) && timeEnd == null && timeStart == null) {
            return ArchiveQueryScenario.HOT_ONLY;
        }
        if (!inArchiveQuery(uid, config)) {
            return ArchiveQueryScenario.HOT_ONLY;
        }

        Date hotBoundary = hotRetentionBoundaryDate(config);
        boolean endBeforeHot = timeEnd != null && timeEnd.before(hotBoundary);
        boolean startAfterHot = timeStart != null && !timeStart.before(hotBoundary);

        if (endBeforeHot) {
            return ArchiveQueryScenario.COLD_ONLY;
        }
        if (startAfterHot) {
            return ArchiveQueryScenario.HOT_ONLY;
        }
        return ArchiveQueryScenario.MERGED;
    }

    /**
     * 计算冷热边界日零点。
     * 边界按“当前日期零点 - hotRetentionDays”计算，边界当天及之后属于热库，
     * 边界之前属于冷数据源。
     *
     * @param config 本次查询使用的归档配置
     * @return 冷热边界日零点
     */
    private Date hotRetentionBoundaryDate(ArchiveQueryConfig config) {
        int days = (config.getHotRetentionDays() == null || config.getHotRetentionDays() <= 0)
                ? DEFAULT_HOT_RETENTION_DAYS
                : config.getHotRetentionDays();
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, -days);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }

    /**
     * 判断 uid 是否命中归档查询灰度范围。
     * 当灰度前缀列表为空时视为全量放行；列表非空时必须命中任一前缀。
     *
     * @param uid 用户 id，可空
     * @param config 本次查询使用的归档配置
     * @return true 表示允许本次请求查询归档数据
     */
    private boolean inArchiveQuery(String uid, ArchiveQueryConfig config) {
        return matchesAnyPrefix(uid, config.getArchiveQueryUidGrayPrefixes());
    }

    /**
     * uid 命中前缀列表返回 true；列表为空视为全量放行（返回 true）；uid 为 null 且列表非空返回 false。
     *
     * @param uid 用户 id，可空
     * @param prefixes 灰度前缀列表，可空
     * @return true 表示命中前缀或列表为空；false 表示未命中
     */
    private boolean matchesAnyPrefix(String uid, List<String> prefixes) {
        if (prefixes == null || prefixes.isEmpty()) {
            return true;
        }
        if (uid == null) {
            return false;
        }
        for (String prefix : prefixes) {
            if (prefix != null && !prefix.isEmpty() && uid.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

}
