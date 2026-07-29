package cn.caijiajia.repayengine.service.query.impl;

import cn.caijiajia.repayengine.common.vo.RepayApplyStagePlanItemVo;
import cn.caijiajia.repayengine.domain.base.QueryStagePlanItemDef;
import cn.caijiajia.repayengine.repository.RepayApplyStagePlanItemRepository;
import cn.caijiajia.repayengine.repository.dto.TRepayApplyStagePlanItem;
import cn.caijiajia.repayengine.repository.query.RepayApplyStagePlanItemQuery;
import cn.caijiajia.repayengine.service.configuration.bo.ArchiveQueryConfig;
import cn.caijiajia.repayengine.service.query.IRepayApplyStagePlanItemQueryService;
import cn.caijiajia.repayengine.service.query.cold.ArchiveColdQueryGateway;
import cn.caijiajia.repayengine.service.query.mapper.RepayApplyStagePlanItemQueryMapper;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.caijiajia.tradecommon.tradeutil.PagingUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REQ-34526 RE大表治理：分期计划项归档查询 Service 实现。
 * <p>
 * 职责:
 * 1. 将 {@link QueryStagePlanItemDef} 转换为 {@link RepayApplyStagePlanItemQuery}
 * 2. 委托 {@link AbstractArchiveQueryService} 完成 HOT_ONLY / COLD_ONLY / MERGED 分发
 * 3. {@link TRepayApplyStagePlanItem} → {@link RepayApplyStagePlanItemVo} 由 MapStruct 完成
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
@Slf4j
@Service
public class RepayApplyStagePlanItemQueryServiceImpl
        extends AbstractArchiveQueryService<QueryStagePlanItemDef, TRepayApplyStagePlanItem>
        implements IRepayApplyStagePlanItemQueryService {

    @Autowired
    private RepayApplyStagePlanItemRepository repository;

    @Autowired
    private ArchiveColdQueryGateway archiveColdQueryGateway;

    @Override
    public PagingResult<RepayApplyStagePlanItemVo> findByDef(QueryStagePlanItemDef def) {
        return findByDef(def, configs.getArchiveQueryConfig());
    }

    /**
     * 按指定归档配置分页查询还款申请期次计划明细。
     *
     * @param def 期次计划明细查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 还款申请期次计划明细分页结果
     */
    @Override
    public PagingResult<RepayApplyStagePlanItemVo> findByDef(QueryStagePlanItemDef def,
                                                             ArchiveQueryConfig archiveQueryConfig) {
        final PagingResult<TRepayApplyStagePlanItem> rawResult = query(def, archiveQueryConfig);
        return PagingUtils.typedQueryResult(rawResult, RepayApplyStagePlanItemQueryMapper.INSTANCE::toVo);
    }

    @Override
    public List<RepayApplyStagePlanItemVo> findAllByDef(QueryStagePlanItemDef def) {
        return findAllByDef(def, configs.getArchiveQueryConfig());
    }

    /**
     * 按指定归档配置全量查询还款申请期次计划明细。
     * 该方法主要服务于还款申请按 stageOrderNo 反查 repayApplyNo 的场景，必须与主查询共用同一配置。
     *
     * @param def 期次计划明细查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 还款申请期次计划明细列表
     */
    @Override
    public List<RepayApplyStagePlanItemVo> findAllByDef(QueryStagePlanItemDef def,
                                                        ArchiveQueryConfig archiveQueryConfig) {
        final List<TRepayApplyStagePlanItem> repayApplyStagePlanItemList = queryAll(def, archiveQueryConfig);
        if (CollectionUtils.isEmpty(repayApplyStagePlanItemList)) {
            return Lists.newArrayList();
        }
        return repayApplyStagePlanItemList.stream().map(RepayApplyStagePlanItemQueryMapper.INSTANCE::toVo).collect(Collectors.toList());
    }

    @Override
    protected Comparator<TRepayApplyStagePlanItem> sortComparator() {
        return Comparator.comparing(TRepayApplyStagePlanItem::getCreateAt, Comparator.nullsLast(Comparator.reverseOrder()));
    }

    /**
     * 获取还款申请期次计划明细冷数据缓存反序列化类型。
     *
     * @return 还款申请期次计划明细持久化对象类型
     */
    @Override
    protected Class<TRepayApplyStagePlanItem> elementClass() {
        return TRepayApplyStagePlanItem.class;
    }

    /**
     * 获取还款申请期次计划明细冷热合并去重 key。
     *
     * @param record 还款申请期次计划明细记录
     * @return 还款申请期次计划明细主键 id
     */
    @Override
    protected Object deduplicateKey(TRepayApplyStagePlanItem record) {
        return record == null ? null : record.getId();
    }

    @Override
    protected QueryContext extractContext(QueryStagePlanItemDef def) {
        return QueryContext.of(def.getUid(), def.getTimeStart(), def.getTimeEnd(),
                def.getQueryArchivedData(), def.getPageNum(), def.getPageSize());
    }

    @Override
    protected String requestTrace(QueryStagePlanItemDef def) {
        if (def == null) {
            return super.requestTrace(null);
        }
        return "repayApplyNo=" + traceValue(def.getRepayApplyNo())
                + ",repayApplyNoList=" + traceValue(def.getRepayApplyNoList())
                + ",stageOrderNoList=" + traceValue(def.getStageOrderNoList());
    }

    @Override
    protected void applyTimeRange(QueryStagePlanItemDef def, Date timeStart, Date timeEnd) {
        def.setTimeStart(timeStart);
        def.setTimeEnd(timeEnd);
    }

    /**
     * 构建还款申请期次计划明细冷热查询加载器。
     * 冷数据加载器会按 archiveQueryConfig 路由到 MySQL 冷存或 StarRocks。
     *
     * @param def 期次计划明细查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 绑定好查询条件的冷热分页和计数加载器
     */
    @Override
    protected PageLoaders<TRepayApplyStagePlanItem> buildLoaders(QueryStagePlanItemDef def,
                                                                 ArchiveQueryConfig archiveQueryConfig) {
        RepayApplyStagePlanItemQuery query = toQuery(def);
        return PageLoaders.of(
                (offset, limit) -> repository.findHotPage(query, offset, limit),
                () -> repository.countHot(query),
                (offset, limit) -> archiveColdQueryGateway.findRepayApplyStagePlanItemPage(
                        query, offset, limit, archiveQueryConfig),
                () -> archiveColdQueryGateway.countRepayApplyStagePlanItem(query, archiveQueryConfig));
    }

    /**
     * 将还款申请期次计划明细 Def 转换为 Repository 查询 DTO。
     *
     * @param def 期次计划明细查询条件
     * @return Repository 可直接使用的还款申请期次计划明细查询 DTO
     */
    private RepayApplyStagePlanItemQuery toQuery(QueryStagePlanItemDef def) {
        RepayApplyStagePlanItemQuery q = new RepayApplyStagePlanItemQuery();
        q.setUid(def.getUid());
        q.setTimeStart(def.getTimeStart());
        q.setTimeEnd(def.getTimeEnd());
        q.setRepayApplyNo(def.getRepayApplyNo());
        q.setRepayApplyNoList(def.getRepayApplyNoList());
        q.setStageOrderNoList(def.getStageOrderNoList());
        return q;
    }
}
