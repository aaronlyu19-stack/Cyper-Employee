package cn.caijiajia.repayengine.service.configuration.bo;

import com.google.common.collect.Lists;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * REQ-34526 RE大表治理：冷热数据查询配置。
 */
@Getter
@Setter
public class ArchiveQueryConfig {

    /**
     * 是否启用新查询逻辑（ArchiveQueryService）。
     * false：走原有查询逻辑
     * true：按 archiveQuerySwitch 分场景路由
     */
    private Boolean useNewQueryLogic = false;

    /**
     * 归档查询总开关：是否允许查询冷数据。
     * false：仅查热数据（MySQL）
     * true：按 archiveDatasourceType 路由到冷数据源
     */
    private Boolean archiveQuerySwitch = false;

    /**
     * 冷数据源类型。
     * COLD_MYSQL：冷库 MySQL
     * STARROCKS：StarRocks（Paimon 外部表）
     */
    private String archiveDatasourceType = "COLD_MYSQL";

    /**
     * 归档查询超时时间（毫秒），并行查询冷热数据时用。
     */
    private Long archiveQueryTimeoutMs = 5000L;

    /**
     * 冷数据查询结果缓存 TTL（秒）。
     */
    private Long archiveCacheTtlSeconds = 300L;

    /**
     * 热库保留天数，超过该天数的数据视为已归档到冷数据源。
     * 冷热边界 = currentDate - hotRetentionDays，边界日期当天仍属于热库。
     */
    private Integer hotRetentionDays = 90;

    /**
     * 归档查询灰度 uid 前缀列表（统一控制所有场景：repayApply / deductBill / refund / stagePlanItem / repaymentPayItem）。
     * 为空：archiveQuerySwitch 开启后全量生效。
     * 非空：仅 uid 命中任一前缀的请求允许查询归档数据。
     */
    private List<String> archiveQueryUidGrayPrefixes = Lists.newArrayList();

    /**
     * useNewQueryLogic 灰度 uid 前缀列表（统一控制 repayApply / deductBill / refund / rebate）。
     * 为空：useNewQueryLogic 开启后全量生效。
     * 非空:仅 uid 命中任一前缀的请求走新查询逻辑。
     */
    private List<String> newQueryLogicUidGrayPrefixes = Lists.newArrayList();

    /**
     * DataManageController 接口 uid 必传校验开关。
     * true：queryRepayApply / queryDeductBill / queryRefundBill / queryRebackInfo 接口 uid 为必传，为空时抛客户端异常。
     * false（默认）：不校验，保持原有行为。
     */
    private Boolean requireUidForDataManage = false;

    /**
     * 双读验证随机抽样权重（分子）。命中条件：random(totalSampleWeight) < dualReadSampleWeight。
     * 例：totalSampleWeight=100, dualReadSampleWeight=10 表示 10% 抽样。
     * 0（默认）：不触发双读验证。
     * 该字段只控制是否提交后台双读任务，不改变主接口返回链路。
     */
    private Integer dualReadSampleWeight = 0;

    /**
     * 双读验证随机抽样权重总数（分母）。
     * 默认 100，与 dualReadSampleWeight 配合使用。
     * 该字段只和 dualReadSampleWeight 一起计算抽样命中率，不参与冷数据查询路由。
     */
    private Integer totalSampleWeight = 100;

    /**
     * 双读验证专用归档查询开关。
     * null：复用 archiveQuerySwitch。
     * 非 null：仅双读验证异步查询使用该值，不影响主链路归档查询开关。
     * 该字段不会被归档查询决策器直接读取，而是在构建双读配置副本时覆盖到 archiveQuerySwitch；
     * 后续查询链路仍统一通过 archiveQuerySwitch 判断是否允许查询冷数据。
     */
    private Boolean dualReadArchiveQuerySwitch = null;

    /**
     * 双读验证专用冷数据源类型。
     * 为空：复用 archiveDatasourceType。
     * 非空：仅双读验证异步查询使用该值，可用于生产主链路不切流时单独压测 STARROCKS。
     * 该字段不会被冷数据网关直接读取，而是在构建双读配置副本时覆盖到 archiveDatasourceType；
     * 后续冷数据网关仍统一通过 archiveDatasourceType 路由 MySQL 冷存或 StarRocks。
     */
    private String dualReadArchiveDatasourceType = null;

    /**
     * 双读验证专用冷数据缓存 TTL（秒）。
     * null：复用 archiveCacheTtlSeconds。
     * 0：仅双读验证异步查询不使用缓存，便于验证真实查询耗时。
     * 该字段不会被归档查询服务直接读取，而是在构建双读配置副本时覆盖到 archiveCacheTtlSeconds；
     * 后续归档查询服务仍统一通过 archiveCacheTtlSeconds 控制冷数据缓存。
     */
    private Long dualReadArchiveCacheTtlSeconds = null;

    /**
     * queryAll 全量查询最大条数上限，防止 OOM。
     * 默认 10000。
     */
    private Integer queryAllMaxSize = 10000;

    /**
     * 归档查询缺少时间条件时，是否自动补齐默认时间范围。
     * false：保持原行为，缺少时间条件的冷存查询会被参数校验拦截。
     * true：按 defaultArchiveTimeRangeDays 自动补齐缺失的 timeStart/timeEnd。
     */
    private Boolean defaultArchiveTimeRangeEnabled = false;

    /**
     * 归档查询默认时间范围天数。
     * timeStart/timeEnd 均为空时查询最近 N 天；仅 timeEnd 存在时 timeStart = timeEnd - N 天。
     */
    private Integer defaultArchiveTimeRangeDays = 30;

    /**
     * 归档查询最大分页大小。
     */
    private Integer maxArchivePageSize = 100;

    /**
     * 冷热聚合时单侧最大拉取条数，约束 pageNum * pageSize，防止深分页拉取过多数据。
     */
    private Integer maxMergeFetchSize = 2000;
}
