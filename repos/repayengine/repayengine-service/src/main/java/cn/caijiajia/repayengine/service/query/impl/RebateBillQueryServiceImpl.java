package cn.caijiajia.repayengine.service.query.impl;

import cn.caijiajia.repayengine.common.vo.RebateBillVo;
import cn.caijiajia.repayengine.domain.base.QueryRebateBillDef;
import cn.caijiajia.repayengine.repository.RebateBillRepository;
import cn.caijiajia.repayengine.repository.dto.TRebateBill;
import cn.caijiajia.repayengine.repository.query.RebateBillQuery;
import cn.caijiajia.repayengine.service.configuration.bo.ArchiveQueryConfig;
import cn.caijiajia.repayengine.service.query.IRebateBillQueryService;
import cn.caijiajia.repayengine.service.query.cold.ArchiveColdQueryGateway;
import cn.caijiajia.repayengine.service.query.mapper.RebateBillQueryMapper;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.caijiajia.tradecommon.tradeutil.PagingUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;

/**
 * REQ-34526 RE大表治理：优惠券返现单归档查询 Service 实现。
 *
 * <p>说明：归档查询复用 BaseArchiveQueryDef 继承链中的 timeStart/timeEnd
 * 作为 created_at 过滤条件。
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
@Slf4j
@Service
public class RebateBillQueryServiceImpl
        extends AbstractArchiveQueryService<QueryRebateBillDef, TRebateBill>
        implements IRebateBillQueryService {

    @Autowired
    private RebateBillRepository repository;

    @Autowired
    private ArchiveColdQueryGateway archiveColdQueryGateway;

    @Override
    public PagingResult<RebateBillVo> findByDef(QueryRebateBillDef def) {
        return findByDef(def, configs.getArchiveQueryConfig());
    }

    /**
     * 按指定归档配置查询优惠返现单记录。
     * 显式配置会传入抽象归档查询流程和冷存网关，支持双读校验单独覆盖冷数据源。
     *
     * @param def 优惠返现单查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 优惠返现单分页结果
     */
    @Override
    public PagingResult<RebateBillVo> findByDef(QueryRebateBillDef def, ArchiveQueryConfig archiveQueryConfig) {
        PagingResult<TRebateBill> raw = query(def, archiveQueryConfig);
        return PagingUtils.typedQueryResult(raw, RebateBillQueryMapper.INSTANCE::toVo);
    }

    @Override
    protected Comparator<TRebateBill> sortComparator() {
        return Comparator.comparing(TRebateBill::getCreatedAt,
                Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(TRebateBill::getId, Comparator.nullsLast(Comparator.reverseOrder()));
    }

    /**
     * 获取返现单冷数据缓存反序列化类型。
     *
     * @return 返现单持久化对象类型
     */
    @Override
    protected Class<TRebateBill> elementClass() {
        return TRebateBill.class;
    }

    /**
     * 获取返现单冷热合并去重 key。
     *
     * @param record 返现单记录
     * @return 返现单主键 id
     */
    @Override
    protected Object deduplicateKey(TRebateBill record) {
        return record == null ? null : record.getId();
    }

    @Override
    protected QueryContext extractContext(QueryRebateBillDef def) {
        return QueryContext.of(def.getUid(), def.getTimeStart(), def.getTimeEnd(),
                def.getQueryArchivedData(), def.getPageNum(), def.getPageSize());
    }

    @Override
    protected String requestTrace(QueryRebateBillDef def) {
        if (def == null) {
            return super.requestTrace(null);
        }
        return "rebateBillNo=" + traceValue(def.getRebateBillNo())
                + ",repayApplyNo=" + traceValue(def.getRepayApplyNo())
                + ",repayApplyNoList=" + traceValue(def.getRepayApplyNoList())
                + ",stageOrderNo=" + traceValue(def.getStageOrderNo());
    }

    @Override
    protected void applyTimeRange(QueryRebateBillDef def, Date timeStart, Date timeEnd) {
        def.setTimeStart(timeStart);
        def.setTimeEnd(timeEnd);
    }

    /**
     * 构建优惠返现单冷热查询加载器。
     * 热库查询使用优惠返现单 Repository，冷库查询通过 ArchiveColdQueryGateway 按本次配置路由。
     *
     * @param def 优惠返现单查询条件
     * @param archiveQueryConfig 本次查询使用的归档配置
     * @return 绑定好查询条件的冷热分页和计数加载器
     */
    @Override
    protected PageLoaders<TRebateBill> buildLoaders(QueryRebateBillDef def, ArchiveQueryConfig archiveQueryConfig) {
        RebateBillQuery query = toQuery(def);
        return PageLoaders.of(
                (offset, limit) -> repository.findHotPage(query, offset, limit),
                () -> repository.countHot(query),
                (offset, limit) -> archiveColdQueryGateway.findRebateBillPage(query, offset, limit, archiveQueryConfig),
                () -> archiveColdQueryGateway.countRebateBill(query, archiveQueryConfig));
    }

    /**
     * 将优惠返现单归档查询 Def 转换为 Repository 查询 DTO。
     * 查询时间复用 BaseArchiveQueryDef 的 timeStart/timeEnd，作为 created_at 过滤范围。
     *
     * @param def 优惠返现单查询条件
     * @return Repository 可直接使用的优惠返现单查询 DTO
     */
    private RebateBillQuery toQuery(QueryRebateBillDef def) {
        RebateBillQuery q = new RebateBillQuery();
        q.setUid(def.getUid());
        q.setTimeStart(def.getTimeStart());
        q.setTimeEnd(def.getTimeEnd());
        q.setStageOrderNo(def.getStageOrderNo());
        q.setRepayApplyNo(def.getRepayApplyNo());
        q.setRepayApplyNoList(def.getRepayApplyNoList());
        q.setRebateStatus(def.getRebateStatus() == null ? null : def.getRebateStatus().name());
        q.setRebateBillNo(def.getRebateBillNo());
        return q;
    }
}
