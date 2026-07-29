package cn.caijiajia.repayengine.service.query.impl;

import cn.caijiajia.repayengine.common.vo.RepaymentStagePlanItemArchiveVo;
import cn.caijiajia.repayengine.domain.base.QueryRepaymentStagePlanItemDef;
import cn.caijiajia.repayengine.repository.RepaymentStagePlanItemRepository;
import cn.caijiajia.repayengine.repository.dto.TRepaymentStagePlanItem;
import cn.caijiajia.repayengine.repository.query.RepaymentStagePlanItemQuery;
import cn.caijiajia.repayengine.service.configuration.bo.ArchiveQueryConfig;
import cn.caijiajia.repayengine.service.query.IRepaymentStagePlanItemQueryService;
import cn.caijiajia.repayengine.service.query.cold.ArchiveColdQueryGateway;
import cn.caijiajia.repayengine.service.query.mapper.RepaymentStagePlanItemQueryMapper;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.caijiajia.tradecommon.tradeutil.PagingUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * REQ-34526 RE大表治理：分期计划项归档查询 Service 实现。
 *
 * @author wangtaotao
 * @date 2026-04-22
 */
@Slf4j
@Service
public class RepaymentStagePlanItemQueryServiceImpl
        extends AbstractArchiveQueryService<QueryRepaymentStagePlanItemDef, TRepaymentStagePlanItem>
        implements IRepaymentStagePlanItemQueryService {

    private static final int DEFAULT_ENRICH_ARCHIVE_TIME_RANGE_DAYS = 30;

    @Autowired
    private RepaymentStagePlanItemRepository repository;

    @Autowired
    private ArchiveColdQueryGateway archiveColdQueryGateway;

    @Override
    public PagingResult<RepaymentStagePlanItemArchiveVo> findByDef(QueryRepaymentStagePlanItemDef def) {
        return findByDef(def, configs.getArchiveQueryConfig());
    }

    /**
     * 按指定归档配置分页查询还款计划明细。
     *
     * @param def 还款计划明细查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 还款计划明细分页结果
     */
    @Override
    public PagingResult<RepaymentStagePlanItemArchiveVo> findByDef(QueryRepaymentStagePlanItemDef def,
                                                                   ArchiveQueryConfig archiveQueryConfig) {
        final PagingResult<TRepaymentStagePlanItem> rawResult = query(def, archiveQueryConfig);
        return PagingUtils.typedQueryResult(rawResult, RepaymentStagePlanItemQueryMapper.INSTANCE::toVo);
    }

    @Override
    public List<RepaymentStagePlanItemArchiveVo> findAllByDef(QueryRepaymentStagePlanItemDef def) {
        return findAllByDef(def, configs.getArchiveQueryConfig());
    }

    /**
     * 按指定归档配置全量查询还款计划明细。
     * 该方法主要用于扣款单结果富化 stageOrderNoList/stagePlanNoList，需与扣款单主查询共用同一配置。
     *
     * @param def 还款计划明细查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 还款计划明细列表
     */
    @Override
    public List<RepaymentStagePlanItemArchiveVo> findAllByDef(QueryRepaymentStagePlanItemDef def,
                                                              ArchiveQueryConfig archiveQueryConfig) {
        final List<TRepaymentStagePlanItem> repaymentStagePlanItemList = queryAll(def, archiveQueryConfig);
        if (CollectionUtils.isEmpty(repaymentStagePlanItemList)) {
            return Lists.newArrayList();
        }
        return repaymentStagePlanItemList.stream().map(RepaymentStagePlanItemQueryMapper.INSTANCE::toVo).collect(Collectors.toList());
    }

    /**
     * 按 uid 和还款账单号列表查询还款计划明细，用于扣款单结果字段补充。
     *
     * <p>热库查询只按 uid + repaymentBillNo 精确匹配；冷库查询在此基础上追加默认归档时间范围，
     * 保证冷数据源查询始终携带 uid 与 create_at 条件。
     *
     * @param uid 用户 ID
     * @param repaymentBillNoList 还款账单号列表
     * @param queryArchivedData 是否需要查询归档数据
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 合并去重后的还款计划明细视图对象列表
     */
    @Override
    public List<RepaymentStagePlanItemArchiveVo> findByRepaymentBillNosForEnrich(String uid,
                                                                                 List<String> repaymentBillNoList,
                                                                                 Boolean queryArchivedData,
                                                                                 ArchiveQueryConfig archiveQueryConfig) {
        if (CollectionUtils.isEmpty(repaymentBillNoList)) {
            return Lists.newArrayList();
        }

        Map<Object, TRepaymentStagePlanItem> byKey = new LinkedHashMap<>();
        List<TRepaymentStagePlanItem> hotItems = repository.findAllFromHotByRepaymentBillNos(uid, repaymentBillNoList);
        if (CollectionUtils.isNotEmpty(hotItems)) {
            hotItems.stream()
                    .filter(item -> item != null)
                    .forEach(item -> byKey.put(enrichDeduplicateKey(item), item));
        }

        if (Boolean.TRUE.equals(queryArchivedData)
                && archiveQueryConfig != null
                && Boolean.TRUE.equals(archiveQueryConfig.getArchiveQuerySwitch())) {
            Date timeEnd = new Date();
            Date timeStart = addDaysForEnrichRange(timeEnd, -enrichArchiveTimeRangeDays(archiveQueryConfig));
            List<TRepaymentStagePlanItem> coldItems = archiveColdQueryGateway
                    .findRepaymentStagePlanItemByRepaymentBillNos(
                            uid, repaymentBillNoList, timeStart, timeEnd, archiveQueryConfig);
            if (CollectionUtils.isNotEmpty(coldItems)) {
                coldItems.stream()
                        .filter(item -> item != null)
                        .forEach(item -> byKey.putIfAbsent(enrichDeduplicateKey(item), item));
            }
        }

        return byKey.values().stream()
                .sorted(sortComparator())
                .map(RepaymentStagePlanItemQueryMapper.INSTANCE::toVo)
                .collect(Collectors.toList());
    }

    /**
     * 生成扣款单补充明细查询的去重 key。
     *
     * <p>优先使用主键 id；当冷库或 StarRocks 查询结果没有主键时，
     * 使用 repaymentBillNo + stagePlanNo 保证同一还款计划项不会重复回填。
     *
     * @param item 还款计划明细记录
     * @return 用于冷热合并去重的 key
     */
    private Object enrichDeduplicateKey(TRepaymentStagePlanItem item) {
        if (item.getId() != null) {
            return item.getId();
        }
        return item.getRepaymentBillNo() + "#" + item.getStagePlanNo();
    }

    /**
     * 获取扣款单补充明细查询使用的默认冷库时间窗口天数。
     *
     * <p>补充明细查询不能复用扣款单主查询时间范围，否则可能过滤掉关联明细。
     * 这里优先使用归档配置中的默认时间范围，配置缺失或非法时使用兜底值。
     *
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 冷库补充查询的时间窗口天数
     */
    private int enrichArchiveTimeRangeDays(ArchiveQueryConfig archiveQueryConfig) {
        if (archiveQueryConfig == null
                || archiveQueryConfig.getDefaultArchiveTimeRangeDays() == null
                || archiveQueryConfig.getDefaultArchiveTimeRangeDays() <= 0) {
            return DEFAULT_ENRICH_ARCHIVE_TIME_RANGE_DAYS;
        }
        return archiveQueryConfig.getDefaultArchiveTimeRangeDays();
    }

    /**
     * 在指定日期基础上增减天数。
     *
     * @param date 基准日期
     * @param days 增减天数，负数表示向前推
     * @return 计算后的日期
     */
    private Date addDaysForEnrichRange(Date date, int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DATE, days);
        return calendar.getTime();
    }

    @Override
    protected Comparator<TRepaymentStagePlanItem> sortComparator() {
        return Comparator.comparing(TRepaymentStagePlanItem::getCreateAt, Comparator.nullsLast(Comparator.reverseOrder()));
    }

    /**
     * 获取还款计划明细冷数据缓存反序列化类型。
     *
     * @return 还款计划明细持久化对象类型
     */
    @Override
    protected Class<TRepaymentStagePlanItem> elementClass() {
        return TRepaymentStagePlanItem.class;
    }

    /**
     * 获取还款计划明细冷热合并去重 key。
     *
     * @param record 还款计划明细记录
     * @return 还款计划明细主键 id
     */
    @Override
    protected Object deduplicateKey(TRepaymentStagePlanItem record) {
        return record == null ? null : record.getId();
    }

    @Override
    protected QueryContext extractContext(QueryRepaymentStagePlanItemDef def) {
        return QueryContext.of(def.getUid(), def.getTimeStart(), def.getTimeEnd(),
                def.getQueryArchivedData(), def.getPageNum(), def.getPageSize());
    }

    @Override
    protected String requestTrace(QueryRepaymentStagePlanItemDef def) {
        if (def == null) {
            return super.requestTrace(null);
        }
        return "repaymentBillNo=" + traceValue(def.getRepaymentBillNo())
                + ",repaymentBillNoList=" + traceValue(def.getRepaymentBillNoList())
                + ",stageOrderNoList=" + traceValue(def.getStageOrderNoList());
    }

    @Override
    protected void applyTimeRange(QueryRepaymentStagePlanItemDef def, Date timeStart, Date timeEnd) {
        def.setTimeStart(timeStart);
        def.setTimeEnd(timeEnd);
    }

    /**
     * 构建还款计划明细冷热查询加载器。
     * 冷数据加载器会按 archiveQueryConfig 路由到 MySQL 冷存或 StarRocks。
     *
     * @param def 还款计划明细查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 绑定好查询条件的冷热分页和计数加载器
     */
    @Override
    protected PageLoaders<TRepaymentStagePlanItem> buildLoaders(QueryRepaymentStagePlanItemDef def,
                                                                ArchiveQueryConfig archiveQueryConfig) {
        RepaymentStagePlanItemQuery query = toQuery(def);
        return PageLoaders.of(
                (offset, limit) -> repository.findHotPage(query, offset, limit),
                () -> repository.countHot(query),
                (offset, limit) -> archiveColdQueryGateway.findRepaymentStagePlanItemPage(
                        query, offset, limit, archiveQueryConfig),
                () -> archiveColdQueryGateway.countRepaymentStagePlanItem(query, archiveQueryConfig));
    }

    /**
     * 将还款计划明细 Def 转换为 Repository 查询 DTO。
     *
     * @param def 还款计划明细查询条件
     * @return Repository 可直接使用的还款计划明细查询 DTO
     */
    private RepaymentStagePlanItemQuery toQuery(QueryRepaymentStagePlanItemDef def) {
        RepaymentStagePlanItemQuery q = new RepaymentStagePlanItemQuery();
        q.setUid(def.getUid());
        q.setTimeStart(def.getTimeStart());
        q.setTimeEnd(def.getTimeEnd());
        q.setRepaymentBillNo(def.getRepaymentBillNo());
        q.setRepaymentBillNoList(def.getRepaymentBillNoList());
        q.setStageOrderNoList(def.getStageOrderNoList());
        return q;
    }

}
