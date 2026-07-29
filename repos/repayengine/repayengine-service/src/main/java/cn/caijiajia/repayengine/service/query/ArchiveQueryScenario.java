package cn.caijiajia.repayengine.service.query;

/**
 * REQ-34526 RE大表治理：冷热查询场景枚举。
 *
 * 由 {@link ArchiveQueryScenarioDecider} 基于 queryArchivedData 标志、
 * 时间范围和热数据保留窗口决定。
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
public enum ArchiveQueryScenario {
    /**
     * 只查热库(MySQL)，不触达冷数据
     */
    HOT_ONLY,

    /**
     * 只查冷库(冷 MySQL / Paimon)
     */
    COLD_ONLY,

    /**
     * 冷热并行查询并合并结果
     */
    MERGED
}